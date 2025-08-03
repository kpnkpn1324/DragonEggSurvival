package dragonEggSurvival;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.MerchantInventory;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.UUID;

public class TradingLimit implements Listener {

    private final JavaPlugin plugin2; // ✅ plugin 필드 추가
    public TradingLimit(JavaPlugin plugin) {
        this.plugin2 = plugin;
    }

    private final HashMap<UUID, Integer> tradeCount = new HashMap<>();
    private boolean wasNight = false;

    public void startTimertrading() {

        // 밤 → 낮 전환 감지용 타이머
        new BukkitRunnable() {
            @Override
            public void run() {
                World world = Bukkit.getWorlds().get(0); // 오버월드 기준
                long time = world.getTime(); // 0 ~ 23999

                boolean isNight = time >= 13000 && time <= 23000;

                if (wasNight && !isNight) {
                    tradeCount.clear(); // 초기화
                    Bukkit.getLogger().info("밤에서 낮으로 넘어감 - 거래횟수 초기화됨");
                }

                wasNight = isNight;
            }
        }.runTaskTimer(plugin2, 0L, 40L); // 약 2초마다 체크
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!(event.getInventory() instanceof MerchantInventory)) return;
        if (event.getSlotType() != InventoryType.SlotType.RESULT) return;

        UUID uuid = player.getUniqueId();
        int count = tradeCount.getOrDefault(uuid, 0);

        if (count >= 20) {
            event.setCancelled(true);
            player.sendActionBar(Component.text("하루에 가능한 주민 거래 횟수는 최대 20회입니다!")
                    .color(NamedTextColor.RED));
            return;
        }

        tradeCount.put(uuid, count + 1);
    }
}
