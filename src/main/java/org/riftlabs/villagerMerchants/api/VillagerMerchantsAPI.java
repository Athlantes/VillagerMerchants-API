package org.riftlabs.villagerMerchants.api;

import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Public API for VillagerMerchants.
 * Reading is safe from any thread (results are immutable snapshots).
 * Mutation methods must be called from the server's main thread (or a global-region task on Folia).
 *
 * <pre>{@code
 * VillagerMerchantsAPI api = VillagerMerchantsAPI.get();
 * api.getShop(shopId).ifPresent(shop -> getLogger().info(shop.ownerName() + " has " + shop.totalSales() + " sales"));
 * }</pre>
 */
public interface VillagerMerchantsAPI {

    int API_VERSION = 1;

    /**
     * @throws IllegalStateException if VillagerMerchants is not enabled.
     */
    static @NotNull VillagerMerchantsAPI get() {
        VillagerMerchantsAPI api = VillagerMerchantsProvider.get();
        if (api == null) throw new IllegalStateException("VillagerMerchants is not enabled");
        return api;
    }

    static boolean isAvailable() {
        return VillagerMerchantsProvider.get() != null;
    }

    int getApiVersion();

    @NotNull Optional<ShopInfo> getShop(@NotNull UUID shopId);

    @NotNull Optional<ShopInfo> getShopByNpc(@NotNull String npcId);

    @NotNull Optional<ShopInfo> getShopByEntity(@NotNull UUID entityId);

    @NotNull Collection<ShopInfo> getShops();

    @NotNull List<ShopInfo> getShopsOwnedBy(@NotNull UUID owner);

    int countShopsOwned(@NotNull UUID owner);

    boolean isShopMember(@NotNull UUID shopId, @NotNull UUID player);

    @NotNull List<TradeInfo> getTrades(@NotNull UUID shopId);

    long getServerTotalSales();

    double getServerTotalMoney();

    /**
     * Gives a shop extra rent days for free, bypassing maximum rent caps.
     * Must be called on the main thread.
     *
     * @return false if the shop does not exist or days is not positive
     */
    boolean addRentDays(@NotNull UUID shopId, int days);
}