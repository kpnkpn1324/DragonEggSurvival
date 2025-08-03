package dragonEggSurvival;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPortalEvent;
import org.bukkit.inventory.ItemStack;

public class EggDropBlock extends JavaPlugin implements Listener {

    // 드롭 방지
    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        if (event.getItemDrop().getItemStack().getType() == Material.DRAGON_EGG) {
            event.setCancelled(true);
        }
    }

    // 클릭 이동 방지
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        ItemStack current = event.getCurrentItem();
        ItemStack cursor = event.getCursor();

        // 드래곤 알을 움직이려는 경우
        if ((current != null && current.getType() == Material.DRAGON_EGG) ||
                (cursor != null && cursor.getType() == Material.DRAGON_EGG)) {
            // 단, 플레이어 인벤토리 안에서의 클릭은 허용 (예: 슬롯 위치 바꾸기)
            if (!(event.getClickedInventory() != null &&
                    event.getWhoClicked().getInventory().equals(event.getClickedInventory()))) {
                event.setCancelled(true);
            }
        }
    }

    // 드래그 이동 방지
    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        ItemStack dragged = event.getOldCursor();
        if (dragged != null && dragged.getType() == Material.DRAGON_EGG) {
            // 플레이어 인벤토리 외에 드래그할 경우만 방지
            for (int slot : event.getRawSlots()) {
                if (slot >= event.getView().getTopInventory().getSize()) continue;
                event.setCancelled(true);
                break;
            }
        }
    }

}

