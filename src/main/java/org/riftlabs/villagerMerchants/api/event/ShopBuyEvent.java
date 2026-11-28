package org.riftlabs.villagerMerchants.api.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.riftlabs.villagerMerchants.api.ShopInfo;
import org.riftlabs.villagerMerchants.api.TradeInfo;

/**
 * A customer bought from a shop. Fired once per click, after the money / items already moved, so a shift-click that
 * bought 10 times is ONE event with {@link #getTimes()} == 10. Informational: it cannot be cancelled.
 * <p>
 * Thread: the buyer's own thread (on Folia, their region thread). Not asynchronous. Keep your listener fast.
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
    /** The shop, as it was right after the purchase. */
    public @NotNull ShopInfo getShop() { return shop; }
    /** The offer that was bought. */
    public @NotNull TradeInfo getTrade() { return trade; }
    /** How many times the offer was executed by this click (1, or more with shift-click). */
    public int getTimes() { return times; }
    /** True if the buyer paid money, false if they paid with items. */
    public boolean isMoneyTrade() { return trade.isMoney(); }
    /** Money paid per execution, sale already applied. 0 for item trades. */
    public double getUnitPrice() { return unitPrice; }
    /** Money paid in total ({@code unitPrice * times}). 0 for item trades. */
    public double getTotalPrice() { return totalPrice; }
    /** Total number of items the buyer received ({@code result amount * times}). */
    public int getTotalItemCount() { return trade.result().getAmount() * times; }

    @Override public @NotNull HandlerList getHandlers() { return HANDLERS; }
    public static @NotNull HandlerList getHandlerList() { return HANDLERS; }
}
