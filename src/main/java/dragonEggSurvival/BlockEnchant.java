package dragonEggSurvival;

import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.MerchantInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class BlockEnchant extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
    }

    @EventHandler
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        ItemStack result = event.getResult();
        if (result == null) return;

        if (result.containsEnchantment(Enchantment.MENDING) || result.containsEnchantment(Enchantment.ARROW_INFINITE)) {
            event.setResult(null);
        }
    }

    @EventHandler
    public void onVillagerTrade(InventoryClickEvent event) {
        Inventory inv = event.getInventory();
        if (!(inv instanceof MerchantInventory)) return;

        // 구매 슬롯은 2번 슬롯 (결과 슬롯)
        if (event.getRawSlot() != 2) return;

        ItemStack result = event.getCurrentItem();
        if (result == null) return;

        if (result.containsEnchantment(Enchantment.MENDING) || result.containsEnchantment(Enchantment.ARROW_INFINITE)) {
            event.setCancelled(true);
            if (event.getWhoClicked() instanceof Player) {
                Player player = (Player) event.getWhoClicked();
                player.sendMessage("§c수선과 무한 인첸트가 붙은 아이템은 주민에게서 구매할 수 없습니다.");
            }
        }
    }
}
