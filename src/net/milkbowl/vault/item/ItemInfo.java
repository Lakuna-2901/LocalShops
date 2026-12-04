package net.milkbowl.vault.item;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

/**
 * Item identity used by LocalShops.
 *
 * <p>This is a from-scratch replacement for the class that Vault 1.2.x used to
 * bundle (the {@code net.milkbowl.vault.item} package was removed from Vault
 * long ago). An item is now identified by its flattened {@link Material}; the
 * numeric id is a stable synthetic storage id assigned by {@link Items} (it
 * is <em>not</em> a pre-1.13 legacy id), and the sub type is always 0 because
 * variants are distinct materials after the flattening.
 */
public class ItemInfo {

    private final Material type;

    public ItemInfo(Material type) {
        this.type = type;
    }

    public Material getType() {
        return type;
    }

    /** Stable synthetic storage id (see {@link Items}); not a legacy id. */
    public int getId() {
        return Items.idOf(type);
    }

    /** Always 0: after the flattening, variants are separate materials. */
    public short getSubTypeId() {
        return 0;
    }

    public String getName() {
        return Items.nameOf(type);
    }

    public int getStackSize() {
        return type.getMaxStackSize();
    }

    public boolean isDurable() {
        return type.getMaxDurability() > 0;
    }

    public ItemStack toStack() {
        return new ItemStack(type);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ItemInfo)) {
            return false;
        }
        return type == ((ItemInfo) obj).type;
    }

    @Override
    public int hashCode() {
        return type.hashCode();
    }

    @Override
    public String toString() {
        return getName();
    }
}
