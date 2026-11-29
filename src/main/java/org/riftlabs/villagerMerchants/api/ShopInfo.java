package org.riftlabs.villagerMerchants.api;

import java.util.Map;
import java.util.UUID;

/**
 * Immutable snapshot of a shop's state.
 * To get updated values, request a new snapshot from {@link VillagerMerchantsAPI#getShop(UUID)}.
 */
public record ShopInfo(
        UUID id,
        UUID owner,
        String ownerName,
        String npcId,
        String location,
        long rentExpiry,
        boolean open,
        boolean onSale,
        int salePercent,
        boolean featured,
        double ratingAverage,
        int ratingCount,
        long totalSales,
        int tradeCount,
        Map<UUID, String> staff
) {

    public boolean isMember(UUID player) {
        return owner.equals(player) || staff.containsKey(player);
    }

    public long rentTimeLeftMillis() {
        return Math.max(0L, rentExpiry - System.currentTimeMillis());
    }
}