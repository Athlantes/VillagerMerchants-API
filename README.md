# VillagerMerchants – Developer API

API-ul îți permite să te legi de VillagerMerchants din propriul plugin: recompense custom, quest-uri, log-uri în sisteme interne, statistici, dashboard-uri.

- **Pachet:** `org.riftlabs.villagerMerchants.api` (și `.api.event`)
- **Versiune API:** `1` (`VillagerMerchantsAPI.API_VERSION`)
- **Platforme:** Paper / Folia 1.21+, Java 21
- **Regulă de aur:** tot ce e în afara pachetului `api` este intern și se poate schimba fără anunț.

---

## 1. Adaugă API-ul în proiectul tău

Nu ai nevoie de jar-ul pluginului. API-ul e un artifact separat, descărcat automat de Maven/Gradle.

### plugin.yml (obligatoriu)

```yaml
# dacă pluginul tău NU funcționează fără VillagerMerchants:
depend: [VillagerMerchants]

# dacă integrarea e opțională:
softdepend: [VillagerMerchants]
```

`depend` / `softdepend` îți încarcă pluginul *după* VillagerMerchants și îi dă acces la clasele API-ului la rulare. Fără ele primești `NoClassDefFoundError`.

### Gradle (Kotlin DSL)

```kotlin
repositories {
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://jitpack.io")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")
    compileOnly("com.github.USER_GITHUB:VillagerMerchants-API:1.0.0")
}
```

### Maven

```xml
<repositories>
    <repository>
        <id>papermc</id>
        <url>https://repo.papermc.io/repository/maven-public/</url>
    </repository>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>io.papermc.paper</groupId>
        <artifactId>paper-api</artifactId>
        <version>1.21.4-R0.1-SNAPSHOT</version>
        <scope>provided</scope>
    </dependency>
    <dependency>
        <groupId>com.github.USER_GITHUB</groupId>
        <artifactId>VillagerMerchants-API</artifactId>
        <version>1.0.0</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

> **Mereu `compileOnly` / `provided`.** Nu include (shade) API-ul în pluginul tău: dacă clasele ajung de două ori pe server, primești `ClassCastException` sau evenimentele nu ajung la listener-ele tale.

## 2. Obține API-ul

```java
import org.riftlabs.villagerMerchants.api.VillagerMerchantsAPI;

@Override
public void onEnable() {
    if (!VillagerMerchantsAPI.isAvailable()) {
        getLogger().warning("VillagerMerchants lipsește, integrarea e oprită.");
        return;
    }
    VillagerMerchantsAPI api = VillagerMerchantsAPI.get();
}
```

Alternativ, prin Bukkit Services:

```java
var reg = getServer().getServicesManager().getRegistration(VillagerMerchantsAPI.class);
if (reg != null) { VillagerMerchantsAPI api = reg.getProvider(); }
```

`get()` aruncă `IllegalStateException` dacă pluginul nu e pornit. Nu o apela dintr-un inițializator `static`.

---

## 3. Evenimente

Toate sunt **informative** (nu se pot anula) și se declanșează *după* ce acțiunea s-a întâmplat. Se ascultă ca orice eveniment Bukkit.

| Eveniment | Când se declanșează | Date principale |
|---|---|---|
| `ShopCreateEvent` | Un jucător a închiriat un shop liber (după plată și salvare) | `getRenter()`, `getShop()`, `getRentDays()`, `getRentPrice()` |
| `ShopBuyEvent` | Un client a cumpărat de la un shop (după ce banii/itemele s-au mutat) | `getBuyer()`, `getShop()`, `getTrade()`, `getTimes()`, `getUnitPrice()`, `getTotalPrice()`, `getTotalItemCount()`, `isMoneyTrade()` |
| `ShopRentEndEvent` | Chiria s-a terminat și shop-ul nu mai există | `getShop()`, `getReason()`, `areItemsKept()` |

`ShopRentEndEvent.Reason`:

- `EXPIRED` – chiria a expirat și perioada de grație a trecut
- `CANCELLED` – ownerul a anulat chiria din meniu
- `ADMIN_REMOVED` – un admin a șters NPC-ul (`/vm remove`, `/vm mm remove`, `/vm meg remove`)

### Exemplu: recompensă la primul shop

```java
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.riftlabs.villagerMerchants.api.VillagerMerchantsAPI;
import org.riftlabs.villagerMerchants.api.event.ShopCreateEvent;

public class ShopRewards implements Listener {

    @EventHandler
    public void onCreate(ShopCreateEvent e) {
        var player = e.getRenter();
        if (VillagerMerchantsAPI.get().countShopsOwned(player.getUniqueId()) == 1) {
            player.sendMessage("Primul tău shop! Ai primit 1000 de puncte de quest.");
            // ... recompensa ta
        }
    }
}
```

### Exemplu: quest „vinde 100 de iteme”

```java
@EventHandler
public void onBuy(ShopBuyEvent e) {
    UUID seller = e.getShop().owner();
    questManager.addProgress(seller, "sell-items", e.getTotalItemCount());
}
```

### Exemplu: log intern la sfârșitul chiriei

```java
@EventHandler
public void onRentEnd(ShopRentEndEvent e) {
    getLogger().info("Shop " + e.getShop().id() + " (" + e.getShop().ownerName() + ") "
            + "s-a închis: " + e.getReason());
}
```

### Detalii importante despre `ShopBuyEvent`

- Un **click = un eveniment**. Un shift-click care cumpără de 10 ori dă un singur eveniment cu `getTimes() == 10`.
- `getUnitPrice()` conține reducerea (sale) deja aplicată.
- La trade-uri cu iteme (fără bani), `getUnitPrice()` și `getTotalPrice()` sunt `0`; plata e în `getTrade().pay1()` / `pay2()` (per execuție, înmulțește cu `getTimes()`).
- `getShop()` este starea shop-ului *imediat după* cumpărare.

---

## 4. Thread-uri și Folia

Evenimentele **nu sunt asincrone** și rulează pe thread-ul unde s-a întâmplat acțiunea:

| Eveniment | Thread |
|---|---|
| `ShopCreateEvent`, `ShopBuyEvent` | thread-ul jucătorului (pe Folia: regiunea lui) |
| `ShopRentEndEvent` | `EXPIRED`: scheduler-ul global · `CANCELLED`: thread-ul ownerului · `ADMIN_REMOVED`: thread-ul adminului |

Reguli:

1. Ține listener-ul **rapid**. Pentru lucruri lente (bază de date, HTTP) mută munca pe un thread async.
2. Pe Folia, nu atinge entități/lumea altor jucători direct din listener; folosește scheduler-ul regiunii respective.
3. Citirile din API (`getShop`, `getShops`, ...) sunt sigure de pe orice thread, pentru că returnează **snapshot-uri imutabile**.
4. Metodele care *modifică* ceva (ex. `addRentDays`) se apelează doar de pe thread-ul principal (pe Folia: task global).

---

## 5. Metodele din `VillagerMerchantsAPI`

| Metodă | Ce face |
|---|---|
| `getApiVersion()` | Versiunea API a pluginului instalat |
| `getShop(UUID shopId)` | Shop după id-ul stabil (`Optional<ShopInfo>`) |
| `getShopByNpc(String npcId)` | Shop-ul închiriat pe slotul NPC (id-ul din `/vm create`) |
| `getShopByEntity(UUID entityId)` | Shop-ul după UUID-ul entității pe care dă click jucătorul |
| `getShops()` | Toate shop-urile închiriate |
| `getShopsOwnedBy(UUID owner)` | Shop-urile unui jucător |
| `countShopsOwned(UUID owner)` | Câte shop-uri are un jucător |
| `isShopMember(UUID shopId, UUID player)` | Owner sau staff |
| `getTrades(UUID shopId)` | Ofertele complete ale unui shop (`List<TradeInfo>`) |
| `getServerTotalSales()` | Tranzacții pe tot serverul, din totdeauna |
| `getServerTotalMoney()` | Bani câștigați de toate shop-urile, din totdeauna |
| `addRentDays(UUID shopId, int days)` | Adaugă zile de chirie gratis (recompensă). Ignoră limita maximă de chirie a ownerului |

### Exemplu: afișează shop-urile unui jucător

```java
var api = VillagerMerchantsAPI.get();
for (ShopInfo shop : api.getShopsOwnedBy(player.getUniqueId())) {
    player.sendMessage(shop.npcId() + " – " + shop.totalSales() + " vânzări, "
            + shop.ratingAverage() + "★ (" + shop.ratingCount() + ")");
}
```

### Exemplu: recompensă = 3 zile de chirie

```java
// pe thread-ul principal
VillagerMerchantsAPI.get().addRentDays(shopId, 3);
```

---

## 6. Obiectele returnate

### `ShopInfo` (record imutabil)

| Câmp | Descriere |
|---|---|
| `id` | id stabil al shop-ului (rămâne la fel după restart; **nu** e UUID-ul entității NPC) |
| `owner`, `ownerName` | UUID și ultimul nume cunoscut (poate fi `null`) |
| `npcId` | slotul NPC pe care e închiriat |
| `location` | `world;x;y;z;yaw;pitch` |
| `rentExpiry` | momentul expirării chiriei (epoch millis) |
| `open` | `true` cât timp chiria e plătită (`false` = perioadă de grație, shop închis) |
| `onSale`, `salePercent` | dacă rulează o reducere, și cât |
| `featured` | dacă are listare promovată |
| `ratingAverage`, `ratingCount` | scor mediu și numărul de voturi |
| `totalSales` | tranzacții făcute de ownerul curent în acest shop |
| `tradeCount` | numărul de oferte complete |
| `staff` | UUID → nume rol (copie nemodificabilă) |

Metode utile: `isMember(UUID)`, `rentTimeLeftMillis()`.

### `TradeInfo` (record imutabil)

`slot`, `result`, `pay1`, `pay2`, `price`, plus `isMoney()`. Toate `ItemStack`-urile sunt **copii**: le poți modifica liber.

---

## 7. Plugin de exemplu (complet)

`plugin.yml`:

```yaml
name: ShopQuests
main: com.exemplu.shopquests.ShopQuests
version: 1.0
api-version: '1.21'
depend: [VillagerMerchants]
```

`ShopQuests.java`:

```java
package com.exemplu.shopquests;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.riftlabs.villagerMerchants.api.VillagerMerchantsAPI;
import org.riftlabs.villagerMerchants.api.event.ShopBuyEvent;
import org.riftlabs.villagerMerchants.api.event.ShopCreateEvent;
import org.riftlabs.villagerMerchants.api.event.ShopRentEndEvent;

public final class ShopQuests extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("Conectat la VillagerMerchants, API v"
                + VillagerMerchantsAPI.get().getApiVersion());
    }

    @EventHandler
    public void onCreate(ShopCreateEvent e) {
        getLogger().info(e.getRenter().getName() + " a închiriat " + e.getShop().npcId()
                + " pentru " + e.getRentDays() + " zile (" + e.getRentPrice() + ")");
    }

    @EventHandler
    public void onBuy(ShopBuyEvent e) {
        if (e.isMoneyTrade() && e.getTotalPrice() >= 10_000) {
            getLogger().info("Vânzare mare: " + e.getBuyer().getName() + " → "
                    + e.getShop().ownerName() + " · " + e.getTotalPrice());
        }
    }

    @EventHandler
    public void onRentEnd(ShopRentEndEvent e) {
        getLogger().info("Shop închis (" + e.getReason() + "): " + e.getShop().ownerName());
    }
}
```

---

## 8. Întrebări frecvente

**Pot anula o cumpărare?**
Nu. Evenimentele sunt informative. Pentru blocarea anumitor trade-uri există deja setările anti-abuse din `config.yml`.

**Primesc evenimente și când un shop e reîncărcat la restart?**
Nu. `ShopCreateEvent` apare doar la o închiriere nouă, iar `ShopRentEndEvent` doar când un shop este șters.

**Ce fac dacă folosesc `softdepend`?**
Verifică `VillagerMerchantsAPI.isAvailable()` și ține tot codul care folosește API-ul într-o clasă separată (altfel JVM-ul poate da `NoClassDefFoundError` când pluginul lipsește).

**API-ul se schimbă între versiuni?**
`API_VERSION` crește când se adaugă ceva. Poți compara `getApiVersion()` cu versiunea pentru care ai compilat, ca să știi dacă o metodă nouă e disponibilă.

**Unde cer un eveniment sau o metodă nouă?**
Folosește canalul de suport al pluginului (completează aici linkul tău de suport).
