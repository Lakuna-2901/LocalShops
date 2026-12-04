package net.milkbowl.vault.item;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

/**
 * Item lookup used by LocalShops; a from-scratch replacement for the class
 * Vault 1.2.x used to bundle (removed from modern Vault).
 *
 * <p>Items are the {@link Material}s that can exist in an inventory
 * ({@link Material#isItem()}), ordered by registry key. The 1-based position
 * in that order is the storage id used in shop files: it is stable for a
 * given Minecraft version family and reversible via {@link #itemById(int)},
 * but it is <em>not</em> the pre-1.13 numeric id. Lookups by name use the
 * display name derived from the material key (e.g. {@code RED_WOOL} becomes
 * "Red Wool"); matching ignores case, spaces and underscores.
 */
public final class Items {

    private static final List<Material> BY_ID = new ArrayList<>();
    private static final List<ItemInfo> INFOS = new ArrayList<>();

    static {
        for (Material material : Material.values()) {
            if (material.isItem()) {
                BY_ID.add(material);
            }
        }
        BY_ID.sort(Comparator.comparing(m -> m.getKey().toString()));
        for (Material material : BY_ID) {
            INFOS.add(new ItemInfo(material));
        }
    }

    private Items() {
    }

    static int idOf(Material material) {
        int index = BY_ID.indexOf(material);
        return index < 0 ? 0 : index + 1;
    }

    static String nameOf(Material material) {
        String key = material.getKey().getKey().replace('_', ' ');
        StringBuilder sb = new StringBuilder(key.length());
        boolean capitalize = true;
        for (char c : key.toCharArray()) {
            if (capitalize) {
                sb.append(Character.toUpperCase(c));
                capitalize = false;
            } else {
                sb.append(c);
            }
            if (c == ' ') {
                capitalize = true;
            }
        }
        return sb.toString();
    }

    private static String normalize(String name) {
        return name.toLowerCase(Locale.ENGLISH).replace(" ", "").replace("_", "");
    }

    public static ItemInfo itemById(int id) {
        if (id < 1 || id > INFOS.size()) {
            return null;
        }
        return INFOS.get(id - 1);
    }

    public static ItemInfo itemById(int id, short subType) {
        // After the flattening there are no sub types; legacy "id:data"
        // entries with a non-zero data value have no modern equivalent.
        if (subType != 0) {
            return null;
        }
        return itemById(id);
    }

    public static ItemInfo itemByName(String name) {
        ItemInfo[] found = itemsByName(name, true);
        return found.length == 0 ? null : found[0];
    }

    public static ItemInfo[] itemsByName(String name, boolean partial) {
        if (name == null) {
            return new ItemInfo[0];
        }
        String query = normalize(name);
        List<ItemInfo> exact = new ArrayList<>();
        List<ItemInfo> partialMatches = new ArrayList<>();
        for (ItemInfo info : INFOS) {
            String candidate = normalize(info.getName());
            if (candidate.equals(query)) {
                exact.add(info);
            } else if (candidate.contains(query)) {
                partialMatches.add(info);
            }
        }
        if (!exact.isEmpty()) {
            return exact.toArray(new ItemInfo[0]);
        }
        if (partial) {
            return partialMatches.toArray(new ItemInfo[0]);
        }
        return new ItemInfo[0];
    }

    public static ItemInfo itemByStack(ItemStack stack) {
        if (stack == null || stack.getType() == Material.AIR) {
            return null;
        }
        return new ItemInfo(stack.getType());
    }

    /** Parses a sign line: either an item name or a storage "id[:0]". */
    public static ItemInfo itemByString(String string) {
        if (string == null) {
            return null;
        }
        String trimmed = string.trim();
        if (trimmed.matches("\\d+(:\\d+)?")) {
            String[] parts = trimmed.split(":");
            int id = Integer.parseInt(parts[0]);
            short subType = parts.length > 1 ? Short.parseShort(parts[1]) : 0;
            return itemById(id, subType);
        }
        return itemByName(trimmed);
    }
}
