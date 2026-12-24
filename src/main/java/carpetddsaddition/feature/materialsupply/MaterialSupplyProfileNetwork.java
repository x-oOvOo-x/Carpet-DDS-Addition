/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.materialsupply;

import carpetddsaddition.feature.playershulkerrestock.PlayerShulkerRestock;
import carpetddsaddition.feature.materialsupply.compat.MaterialSupplyProfileNbtCompat;
import carpetddsaddition.feature.materialsupply.compat.MaterialSupplyAvailability;
import carpetddsaddition.feature.materialsupply.compat.MaterialSupplyRemoteRestock;
import carpetddsaddition.feature.materialsupply.network.MaterialSupplySmsNetwork;
import carpetddsaddition.network.DdsPacketRegistry;
import carpetddsaddition.network.DdsServerNetwork;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Connection-scoped active group synchronization; no inventory actions are exposed.
 * 活跃来源组随连接保存，服务器只确认配置有效性，绝不据此直接扣除库存。
 */
public final class MaterialSupplyProfileNetwork {
    private static final Logger LOGGER=LogManager.getLogger("Carpet DDS Addition");
    public static final String PROFILE_C2S="material_supply_profile_c2s";
    public static final String STATUS_S2C="material_supply_profile_status_s2c";
    private static final long MIN_UPDATE_NANOS=300_000_000L;
    private static final Map<ServerGamePacketListenerImpl,MaterialSupplyProfileWire.Snapshot> ACTIVE=new WeakHashMap<>();
    private static final Map<ServerGamePacketListenerImpl,Boolean> REMOTE_CONSENT=new WeakHashMap<>();
    private static final Map<ServerGamePacketListenerImpl,Integer> LAST_SERIAL=new WeakHashMap<>();
    private static final Map<ServerGamePacketListenerImpl,Long> LAST_UPDATE=new WeakHashMap<>();

    private MaterialSupplyProfileNetwork(){}

    public static void registerPackets(){
        if(!MaterialSupplyAvailability.isSupported())return;
        // The client implementation belongs to DT, never to CDA's server-only build.
        // 客户端实现位于 DT；CDA 仅注册服务端处理和回执能力。
        DdsPacketRegistry.registerC2S(PROFILE_C2S,MaterialSupplyProfileNetwork::receive,
                true,false,false);
        DdsPacketRegistry.registerS2C(STATUS_S2C,false);
    }
    public static void reset(){
        ACTIVE.clear();REMOTE_CONSENT.clear();LAST_SERIAL.clear();LAST_UPDATE.clear();
        MaterialSupplyRemoteRestock.reset();
        MaterialSupplySmsNetwork.reset();
    }

    /**
     * Geometry may be considered only for this negotiated connection and an enabled rule.
     * This method does not authorize withdrawals; actual inventory actions need separate gates.
     * 仅返回同连接、协议能力及规则允许的区域快照；取材仍需独立授权。
     */
    public static MaterialSupplySelection activeSelection(ServerPlayer player){
        if(!MaterialSupplyAvailability.isSupported()||player==null||player.connection==null
                ||PlayerShulkerRestock.mode()==PlayerShulkerRestock.Mode.OFF
                ||!DdsServerNetwork.doesClientSupport(player,PROFILE_C2S)
                ||!DdsServerNetwork.doesClientSupportS2C(player,STATUS_S2C))return null;
        MaterialSupplyProfileWire.Snapshot snapshot=ACTIVE.get(player.connection);
        return snapshot==null?null:snapshot.selection;
    }

    /**
     * A synced geometry snapshot alone is not consent to consume shared storage.
     * Legacy format-1 clients are always read-only, including in server ALWAYS mode.
     * 区域同步不等于扣料授权；旧版协议永远不能通过此入口取材。
     */
    public static MaterialSupplySelection activeRemoteSelection(ServerPlayer player){
        MaterialSupplySelection selection=activeSelection(player);
        return selection!=null&&Boolean.TRUE.equals(REMOTE_CONSENT.get(player.connection))
                ?selection:null;
    }

    private static void receive(ServerPlayer player,CompoundTag data){
        if(player==null||player.connection==null||data==null)return;
        ServerGamePacketListenerImpl connection=player.connection;
        // An explicit opt-out revokes warehouse withdrawal immediately, even when a
        // geometry update is rate-limited or an earlier ACK has not completed.
        // 关闭远程补货的请求即使被限流，也必须先撤销上一轮扣料授权。
        if(MaterialSupplyProfileNbtCompat.intOr(data,"format",0)==MaterialSupplyProfileWire.FORMAT
                &&data.contains("remote_restock")
                &&MaterialSupplyProfileNbtCompat.intOr(data,"remote_restock",-1)==0){
            REMOTE_CONSENT.remove(connection);
            MaterialSupplyRemoteRestock.clearSources(connection);
        }
        int id=MaterialSupplyProfileNbtCompat.intOr(data,"request_id",0);
        int previous=LAST_SERIAL.containsKey(connection)?LAST_SERIAL.get(connection):0;
        long now=System.nanoTime();
        Long last=LAST_UPDATE.get(connection);
        if(id<=0||id<=previous||last!=null&&now-last<MIN_UPDATE_NANOS){
            sendStatus(player,id,false,"stale_or_busy",0);
            return;
        }
        LAST_SERIAL.put(connection,id);
        LAST_UPDATE.put(connection,now);
        MaterialSupplyProfileWire.Snapshot snapshot;
        boolean consent;
        try{
            int format=MaterialSupplyProfileNbtCompat.intOr(data,"format",0);
            if(format==MaterialSupplyProfileWire.FORMAT){
                if(data.size()!=5||!data.contains("remote_restock"))
                    throw new IllegalArgumentException("Missing remote consent");
                int enabled=MaterialSupplyProfileNbtCompat.intOr(data,"remote_restock",-1);
                if(enabled!=0&&enabled!=1)
                    throw new IllegalArgumentException("Invalid remote consent");
                consent=enabled==1;
            }else if(format==MaterialSupplyProfileWire.LEGACY_FORMAT){
                if(data.size()!=4)throw new IllegalArgumentException("Unexpected legacy profile fields");
                consent=false;
            }else throw new IllegalArgumentException("Unsupported profile format");
            snapshot=MaterialSupplyProfileWire.decode(
                    format,MaterialSupplyProfileNbtCompat.stringOr(data,"active_group",""),
                    MaterialSupplyProfileNbtCompat.stringOr(data,"regions",""));
            // Empty groups may sync geometry, but cannot authorize withdrawal.
            consent=consent&&snapshot.activeGroupId!=null&&snapshot.regionCount>0;
        }catch(IllegalArgumentException|ClassCastException error){
            ACTIVE.remove(connection);REMOTE_CONSENT.remove(connection);
            MaterialSupplyRemoteRestock.clearSources(connection);
            MaterialSupplySmsNetwork.clearSources(connection);
            sendStatus(player,id,false,"invalid",0);
            return;
        }
        // Never treat this ACK as permission or a successful inventory withdrawal.
        // 此处确认的是来源组数据，不包含源槽位、库存修改或物品授权。
        if(!DdsServerNetwork.doesClientSupport(player,PROFILE_C2S)
                ||!DdsServerNetwork.doesClientSupportS2C(player,STATUS_S2C)){
            ACTIVE.remove(connection);
            REMOTE_CONSENT.remove(connection);
            MaterialSupplyRemoteRestock.clearSources(connection);
            MaterialSupplySmsNetwork.clearSources(connection);
            return;
        }
        ACTIVE.put(connection,snapshot);
        MaterialSupplyRemoteRestock.clearSources(connection);
        MaterialSupplySmsNetwork.clearSources(connection);
        REMOTE_CONSENT.put(connection,consent);
        // An ACK is only configuration acceptance; this marker never claims a withdrawal.
        LOGGER.debug("[CDA/MaterialSupply] profile=stored regions={} remoteConsent={}",
                snapshot.regionCount,consent);
        sendStatus(player,id,true,"stored",snapshot.regionCount);
    }

    private static void sendStatus(ServerPlayer player,int requestId,boolean accepted,
                                   String status,int areaCount){
        CompoundTag response=new CompoundTag();
        response.putInt("request_id",requestId);
        response.putInt("accepted",accepted?1:0);
        response.putString("status",status);
        response.putInt("regions",areaCount);
        // Reflect the actual connection-scoped consent, not mere geometry receipt.
        response.putInt("remote_restock",Boolean.TRUE.equals(REMOTE_CONSENT.get(player.connection))?1:0);
        response.putString("server_mode",PlayerShulkerRestock.mode().name().toLowerCase(java.util.Locale.ROOT));
        DdsServerNetwork.send(player,STATUS_S2C,response);
    }
}
