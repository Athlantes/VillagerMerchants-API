package org.riftlabs.villagerMerchants.api;

import java.util.Map;
import java.util.UUID;

/**
 * Immutable snapshot of a shop at the moment it was read. It never changes afterwards and is safe to keep or to
 * hand to another thread; call {@link VillagerMerchantsAPI#getShop(UUID)} again for fresh numbers.
 *
 * @param id            stable shop id (survives restarts; this is NOT the NPC's entity UUID)
 * @param owner         UUID of the renter
 * @param ownerName     last known name of the owner, may be {@code null}
 * @param npcId         the NPC slot the shop is rented at (the id used in /vm create), may be {@code null}
 * @param location      "world;x;y;z;yaw;pitch" of the NPC slot
 * @param rentExpiry    epoch millis when the rent runs out
 * @param open          true while the rent is paid (false = in the grace period, shop is closed)
 * @param onSale        a sale is running right now
 * @param salePercent   discount of the running sale, 0 when none
 * @param featured      the shop has a paid featured listing right now
 * @param ratingAverage average star rating (0 when unrated)
 * @param ratingCount   number of ratings
 * @param totalSales    trades executed in this shop by its current owner, ever
 * @param tradeCount    number of complete offers
 * @param staff         staff member UUID -> role name (unmodifiable copy)
 */
public record ShopInfo(UUID id, UUID owner, String ownerName, String npcId, String location, long rentExpiry,
                       boolean open, boolean onSale, int salePercent, boolean featured,
                       double ratingAverage, int ratingCount, long totalSales, int tradeCount,
                       Map<UUID, String> staff) {

    /** Owner or staff. */
    public boolean isMember(UUID player) { return owner.equals(player) || staff.containsKey(player); }

    /** Milliseconds of paid rent left (0 once expired). */
    public long rentTimeLeftMillis() { return Math.max(0L, rentExpiry - System.currentTimeMillis()); }
}
