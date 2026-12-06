/*
 * This file is part of Carpet DDS Addition, licensed under LGPL-3.0.
 */
package carpetddsaddition.network;

import carpet.CarpetServer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
//#if MC >= 12111 && MC < 260000
//$$ import net.minecraft.commands.Commands;
//$$ import net.minecraft.core.registries.BuiltInRegistries;
//$$ import net.minecraft.world.level.gamerules.GameRule;
//$$ import net.minecraft.world.level.gamerules.GameRules;
//#endif
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Optional read-only gamerule snapshot for DT clients on versions without the
 * vanilla 26.x gamerule request. Never accepts a modification command.
 * Remote snapshots require the same gamemaster permission as vanilla 26.x.
 */
public final class VanillaGameRuleSync {
    public static final String REQUEST_C2S="vanilla_gamerule_info_request_v1";
    public static final String PAGE_S2C="vanilla_gamerule_info_page_v1";
    static final int SCHEMA=1,PAGE_SIZE=20,MAX_RULES=512,MAX_PAGES=26;
    private static final long MIN_REQUEST_INTERVAL_MS=3000L;
    private static final Map<ServerPlayer,Long> LAST_REQUEST=new WeakHashMap<>();

    private VanillaGameRuleSync(){}

    public static void registerPackets(){
        //#if MC < 260000
        DdsPacketRegistry.registerC2S(REQUEST_C2S,VanillaGameRuleSync::handleRequest,
                true,false,false,VanillaGameRuleSync::mayRead);
        DdsPacketRegistry.registerS2C(PAGE_S2C,false);
        //#endif
    }

    //#if MC < 260000
    private static boolean mayRead(ServerPlayer player){
        if(player==null)return false;
        //#if MC >= 12111
        //$$ return Commands.LEVEL_GAMEMASTERS.check(player.permissions());
        //#else
        return player!=null&&player.hasPermissions(2);
        //#endif
    }

    private static void handleRequest(ServerPlayer player,CompoundTag request){
        if(!mayRead(player)||!DdsServerNetwork.doesClientSupportS2C(player,PAGE_S2C))
            return;
        int nonce=number(request,"nonce");
        if(nonce<=0)return;
        long now=System.currentTimeMillis();
        Long previous=LAST_REQUEST.get(player);
        if(previous!=null&&now-previous<MIN_REQUEST_INTERVAL_MS)return;
        LAST_REQUEST.put(player,now);
        MinecraftServer server=CarpetServer.minecraft_server;
        if(server==null)return;
        List<Record> rules=collect(server);
        if(rules==null)return;
        int pages=Math.max(1,(rules.size()+PAGE_SIZE-1)/PAGE_SIZE);
        if(pages>MAX_PAGES)return;
        for(int page=0;page<pages;page++){
            CompoundTag packet=new CompoundTag();
            packet.putInt("schema",SCHEMA);
            packet.putInt("nonce",nonce);
            packet.putInt("page",page);
            packet.putInt("pages",pages);
            packet.putInt("total",rules.size());
            int from=page*PAGE_SIZE,count=Math.min(PAGE_SIZE,rules.size()-from);
            packet.putInt("count",count);
            for(int i=0;i<count;i++)rules.get(from+i).write(packet,i);
            if(!DdsServerNetwork.send(player,PAGE_S2C,packet))break;
        }
    }

    private static int number(CompoundTag data,String key){
        //#if MC >= 12105
        //$$ return data.getIntOr(key,-1);
        //#else
        return data.getInt(key);
        //#endif
    }

    /** Read live world state on the server thread. Missing entries remain unknown. */
    static List<Record> collect(MinecraftServer server){
        Map<String,Record> entries=new HashMap<>();
        try{
            //#if MC >= 12111
            //$$ GameRules rules=server.overworld().getGameRules();
            //$$ for(GameRule<?> rule:rules.availableRules().toArray(GameRule[]::new)){
            //$$     addRegistered(entries,rules,rule);
            //$$     if(entries.size()>MAX_RULES)return null;
            //$$ }
            //$$ if(entries.isEmpty())for(GameRule<?> rule:BuiltInRegistries.GAME_RULE){
            //$$     addRegistered(entries,rules,rule);
            //$$     if(entries.size()>MAX_RULES)return null;
            //$$ }
            //#else
            CompoundTag saved=server.getGameRules().createTag();
            if(saved==null)return null;
            //#if MC >= 12105
            //$$ java.util.Set<String> keys=saved.keySet();
            //#else
            java.util.Set<String> keys=saved.getAllKeys();
            //#endif
            if(keys.size()>MAX_RULES)return null;
            for(String id:keys){
                if(!validId(id))continue;
                //#if MC >= 12105
                //$$ String value=saved.getStringOr(id,"");
                //#else
                String value=saved.getString(id);
                //#endif
                if(!validValue(value))continue;
                boolean bool="true".equals(value)||"false".equals(value);
                entries.put(id,new Record(id,value,null,bool,"minecraft",null));
            }
            //#endif
        }catch(RuntimeException ex){return null;}
        if(entries.isEmpty())return null;
        List<Record> result=new ArrayList<>(entries.values());
        result.sort(Comparator.comparing(record->record.id));
        return result;
    }

    //#if MC >= 12111
    //$$ private static void addRegistered(Map<String,Record> out,GameRules rules,GameRule<?> rule){
    //$$     try{
    //$$         String id=rule.getIdentifier().toString();
    //$$         String value=serialize(rules,rule);
    //$$         String fallback=serializeDefault(rule);
    //$$         if(!validId(id)||!validValue(value))return;
    //$$         String category=rule.category().id().getPath();
    //$$         String label=rule.getDescriptionId();
    //$$         if(category==null||label==null||category.length()>64||label.length()>128)return;
    //$$         boolean isBoolean=rule.valueClass()==Boolean.class;
    //$$         out.putIfAbsent(id,new Record(id,value,
    //$$                 validValue(fallback)?fallback:null,
    //$$                 isBoolean,category,label));
    //$$     }catch(RuntimeException ignored){
    //$$         // Broken third-party registration must not empty every other rule.
    //$$     }
    //$$ }
    //$$ private static <T> String serialize(GameRules rules,GameRule<T> rule){
    //$$     return rule.serialize(rules.get(rule));
    //$$ }
    //$$ private static <T> String serializeDefault(GameRule<T> rule){
    //$$     return rule.serialize(rule.defaultValue());
    //$$ }
    //#endif

    static boolean validId(String id){
        return id!=null&&id.matches("[A-Za-z0-9_:.\\-]{1,128}");
    }
    static boolean validValue(String value){
        if(value==null||value.isEmpty()||value.length()>256)return false;
        if("true".equals(value)||"false".equals(value))return true;
        try{Integer.parseInt(value);return true;}
        catch(NumberFormatException ignored){return false;}
    }

    static final class Record {
        final String id,value,definition,category,titleKey;
        final boolean bool;
        Record(String id,String value,String definition,boolean bool,
               String category,String titleKey){
            this.id=id;this.value=value;this.definition=definition;
            this.bool=bool;this.category=category;this.titleKey=titleKey;
        }
        void write(CompoundTag data,int index){
            String k=Integer.toString(index);
            data.putString("i"+k,id);
            data.putString("v"+k,value);
            data.putInt("b"+k,bool?1:0);
            data.putString("c"+k,category);
            if(definition!=null)data.putString("d"+k,definition);
            if(titleKey!=null)data.putString("t"+k,titleKey);
        }
    }
    //#endif
}
