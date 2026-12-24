/*
 * This file is part of Carpet DDS Addition, licensed under LGPL-3.0.
 */
package carpetddsaddition.network;

import carpet.CarpetServer;
//#if MC >= 12111
//#if MC >= 260400
//$$ import net.minecraft.commands.CommandPermissionLevels;
//#else
//$$ import net.minecraft.commands.Commands;
//#endif
//#endif
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
//#if MC >= 11601
//$$ import net.minecraft.world.level.storage.LevelResource;
//#endif
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.FileTime;
import java.security.CodeSource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Opt-in, read-only Carpet rule facts. Never accepts a rule mutation.
 * A missing default, owner or persistence field is explicitly UNKNOWN.
 */
public final class CarpetRuleMetadataSync {
    public static final String REQUEST_C2S="carpet_rule_info_request_v1";
    public static final String PAGE_S2C="carpet_rule_info_page_v1";
    public static final int SCHEMA=1, PAGE_SIZE=20, MAX_RULES=4096, MAX_PAGES=205;
    private static final int MAX_SUGGESTIONS=16, MAX_SUGGESTION_LENGTH=80;
    private static final Map<ServerPlayer,Long> LAST_REQUEST=new WeakHashMap<>();
    private static final long MIN_REQUEST_INTERVAL_MS=5000L;
    private static final Object CACHE_LOCK=new Object();
    private static final Map<Object,StaticRuleMetadata> RULE_METADATA=new IdentityHashMap<>();
    private static final Map<Class<?>,Optional<String>> VERIFIED_OWNERS=new HashMap<>();
    private static final Map<String,Optional<String>> OWNER_NAMES=new HashMap<>();
    private static final Map<Path,ConfigFileSnapshot> CONFIG_FILES=new HashMap<>();
    private static WeakReference<MinecraftServer> cachedServer=new WeakReference<>(null);
    private CarpetRuleMetadataSync(){}

    /** Clear server-bound metadata when a world is loaded, reloaded or closed.
     * 在世界加载、重载或关闭时清理服务端元数据缓存。
     */
    static void resetCaches(){
        synchronized(CACHE_LOCK){
            clearCacheEntries();
            cachedServer=new WeakReference<>(null);
        }
    }

    private static void prepareServer(MinecraftServer server){
        synchronized(CACHE_LOCK){
            if(cachedServer.get()==server)return;
            clearCacheEntries();
            cachedServer=new WeakReference<>(server);
        }
    }

    private static void clearCacheEntries(){
        RULE_METADATA.clear();
        VERIFIED_OWNERS.clear();
        OWNER_NAMES.clear();
        CONFIG_FILES.clear();
    }

    static StaticRuleMetadata cachedRuleMetadata(Object rule,Supplier<StaticRuleMetadata> loader){
        synchronized(CACHE_LOCK){
            StaticRuleMetadata cached=RULE_METADATA.get(rule);
            if(cached!=null)return cached;
        }
        StaticRuleMetadata loaded=loader.get();
        synchronized(CACHE_LOCK){
            StaticRuleMetadata cached=RULE_METADATA.get(rule);
            if(cached!=null)return cached;
            RULE_METADATA.put(rule,loaded);
            return loaded;
        }
    }

    static String cachedOwner(Class<?> definition,Function<Class<?>,String> resolver){
        synchronized(CACHE_LOCK){
            Optional<String> cached=VERIFIED_OWNERS.get(definition);
            if(cached!=null)return cached.orElse(null);
        }
        String resolved=resolver.apply(definition);
        synchronized(CACHE_LOCK){
            Optional<String> cached=VERIFIED_OWNERS.get(definition);
            if(cached!=null)return cached.orElse(null);
            VERIFIED_OWNERS.put(definition,Optional.ofNullable(resolved));
            return resolved;
        }
    }

    /** Read and cache a config only while its file stamp remains unchanged.
     * 仅在配置文件标记未变化时复用已解析的配置。
     */
    static Set<String> readConfigFile(Path config) throws java.io.IOException {
        Path key=config.toAbsolutePath().normalize();
        FileTime modified=Files.getLastModifiedTime(key);
        long size=Files.size(key);
        synchronized(CACHE_LOCK){
            ConfigFileSnapshot cached=CONFIG_FILES.get(key);
            if(cached!=null&&cached.modified.equals(modified)&&cached.size==size)
                return cached.names;
        }
        Set<String> names=new HashSet<>();
        for(String raw:Files.readAllLines(key,StandardCharsets.UTF_8)){
            String line=raw.trim();
            if(line.isEmpty()||line.startsWith("#")||"locked".equalsIgnoreCase(line))continue;
            int pos=-1;
            for(int i=0;i<line.length();i++)
                if(Character.isWhitespace(line.charAt(i))){pos=i;break;}
            if(pos>0&&!line.substring(pos).trim().isEmpty())names.add(line.substring(0,pos));
        }
        Set<String> snapshot=Collections.unmodifiableSet(names);
        synchronized(CACHE_LOCK){
            CONFIG_FILES.put(key,new ConfigFileSnapshot(modified,size,snapshot));
        }
        return snapshot;
    }

    private static StaticRuleMetadata metadata(Object rule){
        return cachedRuleMetadata(rule,()->{
            String name=null,defaultValue=null;
            try{name=text(invoke(rule,"name","getName"));}
            catch(ReflectiveOperationException|RuntimeException ignored){}
            if(name==null||name.isEmpty()||name.length()>128)
                return new StaticRuleMetadata(name,null,null,null,Collections.emptyList(),
                        Collections.emptyList());
            try{defaultValue=text(invoke(rule,"defaultValue","getDefaultValue"));}
            catch(ReflectiveOperationException|RuntimeException ignored){}
            String owner=verifiedOwner(rule);
            return new StaticRuleMetadata(name,defaultValue,owner,ownerName(owner),
                    readSuggestions(rule),readCategories(rule));
        });
    }

    public static void registerPackets(){
        // The requester is DT, not CDA's bundled client. Keep the server
        // capability available for negotiation without advertising a local client.
        DdsPacketRegistry.registerC2S(REQUEST_C2S,CarpetRuleMetadataSync::handleRequest,
                true,false,false);
        DdsPacketRegistry.registerS2C(PAGE_S2C,false);
    }

    private static void handleRequest(ServerPlayer player,CompoundTag request){
        if(!DdsServerNetwork.doesClientSupportS2C(player,PAGE_S2C))return;
        int nonce=number(request,"nonce");
        if(nonce<=0)return;
        long now=System.currentTimeMillis();
        Long previous=LAST_REQUEST.get(player);
        if(previous!=null&&now-previous<MIN_REQUEST_INTERVAL_MS)return;
        LAST_REQUEST.put(player,now);
        MinecraftServer server=CarpetServer.minecraft_server;
        if(server==null)return;
        List<Record> rules=collect(server,mayReadPersistentConfiguration(player));
        if(rules==null)return;
        int pages=Math.max(1,(rules.size()+PAGE_SIZE-1)/PAGE_SIZE);
        if(pages>MAX_PAGES)return;
        for(int page=0;page<pages;page++){
            CompoundTag part=new CompoundTag();
            part.putInt("schema",SCHEMA);
            part.putInt("nonce",nonce);
            part.putInt("page",page);
            part.putInt("pages",pages);
            part.putInt("total",rules.size());
            int begin=page*PAGE_SIZE, count=Math.min(PAGE_SIZE,rules.size()-begin);
            part.putInt("count",count);
            for(int i=0;i<count;i++)rules.get(begin+i).write(part,i);
            if(!DdsServerNetwork.send(player,PAGE_S2C,part))break;
        }
    }

    /** Config membership is visible only to players with gamemaster permissions. */
    private static boolean mayReadPersistentConfiguration(ServerPlayer player){
        //#if MC >= 260400
        //$$ return CommandPermissionLevels.LEVEL_GAMEMASTERS.check(player.permissions());
        //#elseif MC >= 12111
        //$$ return Commands.LEVEL_GAMEMASTERS.check(player.permissions());
        //#else
        return player.hasPermissions(2);
        //#endif
    }

    private static int number(CompoundTag data,String key){
        //#if MC >= 12105
        //$$ return data.getIntOr(key,-1);
        //#else
        return data.getInt(key);
        //#endif
    }

    /** Server-thread snapshot, capped before sorting and before packet allocation. */
    static List<Record> collect(MinecraftServer server,boolean includePersistence){
        if(server==null)return null;
        prepareServer(server);
        List<Record> records=new ArrayList<>();
        try {
            Class<?> carpet=Class.forName("carpet.CarpetServer");
            Method foreach;
            try {foreach=carpet.getMethod("forEachManager",Consumer.class);}
            catch(NoSuchMethodException old){
                Field primary=carpet.getField("settingsManager");
                collectManager(primary.get(null),server,records,includePersistence);
                return boundedSorted(records);
            }
            foreach.invoke(null,(Consumer<Object>)manager->
                    collectManager(manager,server,records,includePersistence));
            return boundedSorted(records);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ex){
            return null;
        }
    }

    private static List<Record> boundedSorted(List<Record> records){
        if(records.size()>MAX_RULES)return null;
        records.sort(Comparator.comparing((Record r)->r.manager).thenComparing(r->r.name));
        for(int i=1;i<records.size();i++)
            if(records.get(i).manager.equals(records.get(i-1).manager)
                    &&records.get(i).name.equals(records.get(i-1).name))return null;
        return records;
    }

    private static void collectManager(Object manager,MinecraftServer server,List<Record> out,
                                       boolean includePersistence){
        if(manager==null||out.size()>MAX_RULES)return;
        try{
            String id=text(invoke(manager,"identifier","getIdentifier"));
            if(id==null||id.isEmpty()||id.length()>128)return;
            Object collection=invoke(manager,"getCarpetRules","getRules");
            if(!(collection instanceof Collection))return;
            Set<String> configured=includePersistence?readConfig(server,id):null;
            for(Object rule:(Collection<?>)collection){
                if(out.size()>MAX_RULES)return;
                try{
                    // Stable rule facts are shared across players; the effective value stays live.
                    // 稳定规则元数据由多个玩家共享；当前生效值仍在每次请求时读取。
                    StaticRuleMetadata metadata=metadata(rule);
                    String name=metadata.name;
                    if(name==null||name.isEmpty()||name.length()>128)continue;
                    String current=text(invoke(rule,"value","getAsString"));
                    if(current==null)continue;
                    // 0 unknown, 1 explicit, 2 definitely absent.
                    int persistent=persistenceState(configured,name);
                    out.add(new Record(id,name,current,metadata.defaultValue,metadata.owner,
                            metadata.ownerName,persistent,metadata.suggestions,metadata.categories,
                            combinationEmpty(id,name,metadata.owner)));
                }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){
                    // Other managers must still be available.
                }
            }
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
    }

    static int persistenceState(Set<String> configured,String name){
        return configured==null?0:configured.contains(name)?1:2;
    }

    /** Only these audited DDS rule implementations support comma-separated selection. */
    static String combinationEmpty(String manager,String name,String owner){
        if(!"carpet-dds-addition".equals(manager)||!manager.equals(owner))return null;
        switch(name){
            case "explosionNoBlockDamage":
            case "naturalPassiveSpawning":return "none";
            case "easyMining":return "false";
            default:return null;
        }
    }

    /** Use public interfaces or superclasses to access package-private rule implementations. */
    static Object invoke(Object object,String first,String second)
            throws ReflectiveOperationException{
        for(String candidate:new String[]{first,second}){
            for(Class<?> type=object.getClass();type!=null;type=type.getSuperclass()){
                for(Class<?> api:type.getInterfaces()){
                    if(!Modifier.isPublic(api.getModifiers()))continue;
                    try{return api.getMethod(candidate).invoke(object);}
                    catch(NoSuchMethodException ignored){}
                }
                if(Modifier.isPublic(type.getModifiers())){
                    try{return type.getMethod(candidate).invoke(object);}
                    catch(NoSuchMethodException ignored){}
                }
            }
        }
        throw new NoSuchMethodException(first);
    }

    private static String ownerName(String owner){
        if(owner==null)return null;
        synchronized(CACHE_LOCK){
            Optional<String> cached=OWNER_NAMES.get(owner);
            if(cached!=null)return cached.orElse(null);
            String name=FabricLoader.getInstance().getModContainer(owner)
                    .map(mod->mod.getMetadata().getName())
                    .filter(value->value!=null&&!value.trim().isEmpty()&&value.length()<=128)
                    .orElse(null);
            OWNER_NAMES.put(owner,Optional.ofNullable(name));
            return name;
        }
    }

    private static String text(Object value){
        if(value==null)return null;
        String s=value.toString();
        return s.length()>256?null:s;
    }

    /** Carpet suggestions are server-defined values, not client-side guesses. */
    static List<String> readSuggestions(Object rule){
        try{
            Object result=invoke(rule,"suggestions","getSuggestions");
            if(!(result instanceof Collection))return Collections.emptyList();
            Collection<?> raw=(Collection<?>)result;
            if(raw.size()>MAX_SUGGESTIONS)return Collections.emptyList();
            List<String> out=new ArrayList<>(raw.size());
            for(Object value:raw){
                if(!(value instanceof String))return Collections.emptyList();
                String option=(String)value;
                if(option.isEmpty()||option.length()>MAX_SUGGESTION_LENGTH
                        ||option.indexOf('\n')>=0||option.indexOf('\r')>=0
                        ||option.indexOf('\0')>=0)return Collections.emptyList();
                if(!out.contains(option))out.add(option);
            }
            return out;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){
            return Collections.emptyList();
        }
    }

    /** Categories are Carpet tags, not mod ownership. Unreadable tags remain unknown. */
    static List<String> readCategories(Object rule){
        try{
            Object result=invoke(rule,"categories","getCategories");
            if(!(result instanceof Collection))return Collections.emptyList();
            Collection<?> raw=(Collection<?>)result;
            if(raw.size()>16)return Collections.emptyList();
            List<String> tags=new ArrayList<>(raw.size());
            for(Object value:raw){
                if(!(value instanceof String))return Collections.emptyList();
                String tag=(String)value;
                if(tag.isEmpty()||tag.length()>64||tag.indexOf('\n')>=0
                        ||tag.indexOf('\r')>=0||tag.indexOf('\0')>=0)
                    return Collections.emptyList();
                if(!tags.contains(tag))tags.add(tag);
            }
            return tags;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){
            return Collections.emptyList();
        }
    }

    /** Resolve the definition class once, then cache its unique Fabric owner. */
    private static String verifiedOwner(Object rule){
        Class<?> clazz=null;
        try{
            Object definition=rule.getClass().getField("field").get(rule);
            if(definition instanceof Field)clazz=((Field)definition).getDeclaringClass();
        }catch(ReflectiveOperationException|RuntimeException ignored){}
        if(clazz==null){
            // Modern CarpetRule implementations may be addon-owned classes.
            // 现代 CarpetRule 实现也可能直接由附属模组定义。
            clazz=rule.getClass();
            if(clazz.getName().startsWith("carpet."))return null;
        }
        return cachedOwner(clazz,CarpetRuleMetadataSync::resolveVerifiedOwner);
    }

    /** Only a unique Java rule-definition class -> Fabric mod origin is verified. */
    private static String resolveVerifiedOwner(Class<?> clazz){
        try{
            Path source=null;
            CodeSource cs=clazz.getProtectionDomain().getCodeSource();
            URL url=cs==null?null:cs.getLocation();
            if(url!=null&&"file".equals(url.getProtocol()))
                source=Paths.get(url.toURI()).toAbsolutePath().normalize();
            String found=null;
            for(ModContainer mod:FabricLoader.getInstance().getAllMods()){
                boolean match=false;
                if(source!=null)try{
                    Object origin=mod.getClass().getMethod("getOrigin").invoke(mod);
                    Object roots=origin.getClass().getMethod("getPaths").invoke(origin);
                    if(roots instanceof Collection)
                        for(Object candidate:(Collection<?>)roots)
                            if(candidate instanceof Path
                                    &&source.equals(((Path)candidate).toAbsolutePath().normalize()))
                                match=true;
                }catch(ReflectiveOperationException|RuntimeException ignored){}
                if(!match)try{
                    Object path=mod.getClass().getMethod("findPath",String.class)
                            .invoke(mod,clazz.getName().replace('.','/')+".class");
                    match=path instanceof java.util.Optional&&((java.util.Optional<?>)path).isPresent();
                }catch(ReflectiveOperationException|RuntimeException ignored){}
                if(match){
                    if(found!=null)return null;
                    found=mod.getMetadata().getId();
                }
            }
            return found;
        }catch(Exception|LinkageError ignored){return null;}
    }

    /** Standard SettingsManager files only; nonstandard or unreadable means UNKNOWN. */
    private static Set<String> readConfig(MinecraftServer server,String id){
        if(!id.matches("[A-Za-z0-9_.-]{1,80}"))return null;
        try{
            Path world;
            //#if MC >= 11601
            //$$ world=server.getWorldPath(LevelResource.ROOT);
            //#else
            world=server.getStorageSource().getBaseDir().resolve(server.getLevelIdName());
            //#endif
            Path config=world.resolve(id+".conf");
            if(!Files.exists(config)){
                // Not readable is UNKNOWN, not proof that the world config is absent.
                if(!Files.notExists(config))return null;
                // In integrated/client environments Carpet may load its fallback
                // default_<manager>.conf when the world-specific file is absent.
                Path fallback=FabricLoader.getInstance().getConfigDir()
                        .resolve("carpet/default_"+id+".conf");
                if("CLIENT".equals(FabricLoader.getInstance().getEnvironmentType().toString())
                        &&Files.isRegularFile(fallback))config=fallback;
                else{
                    // The fallback might exist but be inaccessible or non-regular.
                    if("CLIENT".equals(FabricLoader.getInstance().getEnvironmentType().toString())
                            &&!Files.notExists(fallback))return null;
                    // Carpet and CDA use the standard config convention. Other
                    // managers may use their own storage and remain UNKNOWN.
                    return "carpet".equals(id)||"carpet-dds-addition".equals(id)
                            ?Collections.emptySet():null;
                }
            }
            if(!Files.isRegularFile(config)||Files.size(config)>262144)return null;
            return readConfigFile(config);
        }catch(Exception|LinkageError ignored){return null;}
    }

    static final class StaticRuleMetadata{
        final String name,defaultValue,owner,ownerName;
        final List<String> suggestions,categories;
        StaticRuleMetadata(String name,String defaultValue,String owner,String ownerName,
                           List<String> suggestions,List<String> categories){
            this.name=name;this.defaultValue=defaultValue;this.owner=owner;this.ownerName=ownerName;
            this.suggestions=Collections.unmodifiableList(new ArrayList<>(suggestions));
            this.categories=Collections.unmodifiableList(new ArrayList<>(categories));
        }
    }

    private static final class ConfigFileSnapshot{
        final FileTime modified;
        final long size;
        final Set<String> names;
        ConfigFileSnapshot(FileTime modified,long size,Set<String> names){
            this.modified=modified;this.size=size;this.names=names;
        }
    }

    static final class Record {
        final String manager,name,value,defaultValue,owner,ownerName,combinationEmpty;
        final int persistent;
        final List<String> suggestions,categories;
        Record(String manager,String name,String value,String defaultValue,String owner,
               int persistent,List<String> suggestions){
            this(manager,name,value,defaultValue,owner,null,persistent,suggestions,Collections.emptyList(),null);
        }
        Record(String manager,String name,String value,String defaultValue,String owner,
               String ownerName,int persistent,List<String> suggestions){
            this(manager,name,value,defaultValue,owner,ownerName,persistent,suggestions,
                    Collections.emptyList(),null);
        }
        Record(String manager,String name,String value,String defaultValue,String owner,
               String ownerName,int persistent,List<String> suggestions,List<String> categories){
            this(manager,name,value,defaultValue,owner,ownerName,persistent,suggestions,categories,null);
        }
        Record(String manager,String name,String value,String defaultValue,String owner,
               String ownerName,int persistent,List<String> suggestions,List<String> categories,
               String combinationEmpty){
            this.manager=manager;this.name=name;this.value=value;
            this.defaultValue=defaultValue;this.owner=owner;this.ownerName=ownerName;
            this.persistent=persistent;this.suggestions=suggestions;this.categories=categories;
            this.combinationEmpty=combinationEmpty;
        }
        void write(CompoundTag packet,int index){
            String k=Integer.toString(index);
            packet.putString("m"+k,manager);
            packet.putString("n"+k,name);
            packet.putString("v"+k,value);
            if(defaultValue!=null)packet.putString("d"+k,defaultValue);
            if(owner!=null)packet.putString("o"+k,owner);
            if(owner!=null&&ownerName!=null)packet.putString("l"+k,ownerName);
            packet.putInt("p"+k,persistent);
            packet.putInt("q"+k,suggestions.size());
            for(int j=0;j<suggestions.size();j++)
                packet.putString("s"+k+"_"+j,suggestions.get(j));
            packet.putInt("t"+k,categories.size());
            for(int j=0;j<categories.size();j++)
                packet.putString("c"+k+"_"+j,categories.get(j));
            if(combinationEmpty!=null&&suggestions.size()>=3
                &&suggestions.contains(combinationEmpty)&&suggestions.contains("all")){
                packet.putString("e"+k,combinationEmpty);
                packet.putString("a"+k,"all");
            }
        }
    }
}
