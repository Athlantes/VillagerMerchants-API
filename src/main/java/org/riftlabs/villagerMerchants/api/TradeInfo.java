package org.riftlabs.villagerMerchants.api;

import org.bukkit.inventory.ItemStack;

/**
 * Immutable snapshot of a shop offer.
 * Internal ItemStacks are cloned and safe to manipulate.
 */
public record TradeInfo(
        int slot,
        ItemStack result,
        ItemStack pay1,
        ItemStack pay2,
        double price
) {

    public boolean isMoney() {
        return price > 0;
    }
}