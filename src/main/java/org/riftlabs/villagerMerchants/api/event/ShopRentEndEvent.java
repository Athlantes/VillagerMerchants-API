package org.riftlabs.villagerMerchants.api.event;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.riftlabs.villagerMerchants.api.ShopInfo;

/**
 * Fired after a shop's rent has ended and the NPC slot is freed.
 */
public class ShopRentEndEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();

    public enum Reason {
        EXPIRED,
        CANCELLED,
        ADMIN_REMOVED
    }

    private final ShopInfo shop;
    private final Reason reason;
    private final boolean itemsKept;

    public ShopRentEndEvent(@NotNull ShopInfo shop, @NotNull Reason reason, boolean itemsKept) {
        this.shop = shop;
        this.reason = reason;
        this.itemsKept = itemsKept;
    }

    public @NotNull ShopInfo getShop() { return shop; }

    public @NotNull Reason getReason() { return reason; }

    /**
     * @return True if the stock was saved for the owner to collect with /vm claim.
     */
    public boolean areItemsKept() { return itemsKept; }

    @Override
    public @NotNull HandlerList getHandlers() { return HANDLERS; }

    public static @NotNull HandlerList getHandlerList() { return HANDLERS; }
}