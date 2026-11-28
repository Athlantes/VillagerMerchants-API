package org.riftlabs.villagerMerchants.api.event;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.riftlabs.villagerMerchants.api.ShopInfo;

/**
 * A shop's rent ended and the shop no longer exists: the NPC slot is free again. Fired after the shop was removed.
 * Informational: it cannot be cancelled. The {@link #getShop() snapshot} is the shop as it was just before.
 * <p>
 * Thread: whichever thread ended the rent. For {@link Reason#EXPIRED} that is the global scheduler, for
 * {@link Reason#CANCELLED} the owner's thread, for {@link Reason#ADMIN_REMOVED} the admin's. Not asynchronous.
 */
public class ShopRentEndEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();

    public enum Reason {
        /** Rent ran out and the grace period passed. */
        EXPIRED,
        /** The owner cancelled the rent from the owner menu. */
        CANCELLED,
        /** An admin removed the NPC slot (/vm remove, /vm mm remove, /vm meg remove). */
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
    /** True if the stock was saved for the owner to collect with /vm claim. */
    public boolean areItemsKept() { return itemsKept; }

    @Override public @NotNull HandlerList getHandlers() { return HANDLERS; }
    public static @NotNull HandlerList getHandlerList() { return HANDLERS; }
}
