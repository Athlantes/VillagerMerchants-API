package org.riftlabs.villagerMerchants.api.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.riftlabs.villagerMerchants.api.ShopInfo;

/**
 * Fired after a player successfully rents and creates a new shop.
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

    public @NotNull Player getRenter() { return renter; }

    public @NotNull ShopInfo getShop() { return shop; }

    public int getRentDays() { return rentDays; }

    public double getRentPrice() { return rentPrice; }

    @Override
    public @NotNull HandlerList getHandlers() { return HANDLERS; }

    public static @NotNull HandlerList getHandlerList() { return HANDLERS; }
}