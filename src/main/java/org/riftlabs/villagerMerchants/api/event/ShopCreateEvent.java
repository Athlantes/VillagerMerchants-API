package org.riftlabs.villagerMerchants.api.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.riftlabs.villagerMerchants.api.ShopInfo;

/**
 * A player rented a free shop NPC and a new shop now exists. Fired after the player was charged and the shop was
 * saved. Informational: it cannot be cancelled.
 * <p>
 * Thread: the renter's own thread (on Folia, their region thread). Not asynchronous.
 */
public class ShopCreateEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();

    private final Player renter;
    private final ShopInfo shop;
    private final int rentDays;
    private final double rentPrice;

    public ShopCreateEvent(@NotNull Player renter, @NotNull ShopInfo shop, int rentDays, double rentPrice) {
        this.renter = renter;
        this.shop = shop;
        this.rentDays = rentDays;
        this.rentPrice = rentPrice;
    }

    /** The player who rented the shop (also the shop's owner). */
    public @NotNull Player getRenter() { return renter; }
    /** The new shop. */
    public @NotNull ShopInfo getShop() { return shop; }
    /** Days of rent the player got for this payment. */
    public int getRentDays() { return rentDays; }
    /** What the player paid (Vault money). */
    public double getRentPrice() { return rentPrice; }

    @Override public @NotNull HandlerList getHandlers() { return HANDLERS; }
    public static @NotNull HandlerList getHandlerList() { return HANDLERS; }
}
