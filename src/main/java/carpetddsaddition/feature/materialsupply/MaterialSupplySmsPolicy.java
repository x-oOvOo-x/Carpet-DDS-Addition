package carpetddsaddition.feature.materialsupply;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class MaterialSupplySmsPolicy {
    public static final int MAX_IDS = 128;
    public static final int MAX_ID_LENGTH = 128;
    public static final int MAX_ENCODED_LENGTH = 8192;

    private MaterialSupplySmsPolicy() {}

    public static boolean validItemId(String itemId) {
        return itemId != null && itemId.length() <= MAX_ID_LENGTH
                && itemId.matches("[a-z0-9._-]+:[a-z0-9/._-]+");
    }

    public static boolean validIds(List<String> ids) {
        if (ids == null || ids.size() > MAX_IDS) return false;
        Set<String> unique = new HashSet<>();
        int encodedLength = 0;
        for (String id : ids) {
            if (!validItemId(id) || !unique.add(id)) return false;
            encodedLength += id.length() + (unique.size() > 1 ? 1 : 0);
            if (encodedLength > MAX_ENCODED_LENGTH) return false;
        }
        return true;
    }

    public static boolean allows(String itemId, boolean blockItem, boolean tool, int maxStackSize,
                                 boolean allowTools, boolean allowNonStackable,
                                 String filterMode, List<String> ids) {
        if (!validItemId(itemId) || !blockItem || maxStackSize <= 0 || maxStackSize > 64
                || filterMode == null || !validIds(ids)) return false;
        if (tool && !allowTools) return false;
        if (maxStackSize <= 1 && !allowNonStackable) return false;
        if ("all".equals(filterMode)) return ids.isEmpty();
        if ("whitelist".equals(filterMode)) return ids.contains(itemId);
        if ("blacklist".equals(filterMode)) return !ids.contains(itemId);
        return false;
    }
}