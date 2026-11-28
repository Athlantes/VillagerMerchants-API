package org.riftlabs.villagerMerchants.api;

import org.bukkit.inventory.ItemStack;

/**
 * Immutable snapshot of one offer of a shop. Every {@link ItemStack} here is a private copy: change it freely.
 *
 * @param slot   the trade's slot number in the shop editor (0-based)
 * @param result what the customer receives, per purchase
 * @param pay1   first payment item, or {@code null} for a money trade
 * @param pay2   second payment item, or {@code null}
 * @param price  money price per purchase (sale NOT applied); 0 for an item trade
 */
public record TradeInfo(int slot, ItemStack result, ItemStack pay1, ItemStack pay2, double price) {

    /** True if the customer pays money (Vault), false if they pay with items. */
    public boolean isMoney() { return price > 0; }
}
