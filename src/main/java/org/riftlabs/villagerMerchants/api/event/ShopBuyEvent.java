package org.riftlabs.villagerMerchants.api.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.riftlabs.villagerMerchants.api.ShopInfo;
import org.riftlabs.villagerMerchants.api.TradeInfo;

/**
 * Fired when a customer completes a purchase from a shop.
 * This is fired once per transaction, after money and items have been exchanged.
 */
public class ShopBuyEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();

    private final Player buyer;
    private final ShopInfo shop;
    private final TradeInfo trade;
    private final int times;
    private final double unitPrice;
    private final double totalPrice;

    public ShopBuyEvent(@NotNull Player buyer, @NotNull ShopInfo shop, @NotNull TradeInfo trade,
                        int times, double unitPrice, double totalPrice) {
        this.buyer = buyer;
        this.shop = shop;
        this.trade = trade;
        this.times = times;
        this.unitPrice = unitPrice;
        this.totalPrice = totalPrice;
    }

    public @NotNull Player getBuyer() { return buyer; }

    public @NotNull ShopInfo getShop() { return shop; }

    public @NotNull TradeInfo getTrade() { return trade; }

    /**
     * @return How many times the offer was executed by this click.
     */
    public int getTimes() { return times; }

    public boolean isMoneyTrade() { return trade.isMoney(); }

    /**
     * @return Money paid per execution (sale already applied). 0 for item trades.
     */
    public double getUnitPrice() { return unitPrice; }

    /**
     * @return Money paid in total. 0 for item trades.
     */
    public double getTotalPrice() { return totalPrice; }

    /**
     * @return Total number of items the buyer received.
     */
    public int getTotalItemCount() { return trade.result().getAmount() * times; }

    @Override
    public @NotNull HandlerList getHandlers() { return HANDLERS; }

    public static @NotNull HandlerList getHandlerList() { return HANDLERS; }
}