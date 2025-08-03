package dragonEggSurvival;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.EnumSet;
import java.util.Set;

public class PotionCountLimit extends JavaPlugin implements Listener {

    private final Set<Material> potionTypes = EnumSet.of(
            Material.POTION,
            Material.SPLASH_POTION,
            Material.LINGERING_POTION
    );

    @Override
    public void onEnable() {
    }

    private int countTotalPotions(Inventory inventory) {
        int count = 0;
        for (ItemStack item : inventory.getContents()) {
            if (item != null && potionTypes.contains(item.getType())) {
                count += item.getAmount();
            }
        }
        return count;
    }

    private void sendActionBar(Player player, String message) {
        player.sendActionBar(Component.text(message, NamedTextColor.RED));
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        ItemStack movingItem = null;

        switch (event.getAction()) {
            case MOVE_TO_OTHER_INVENTORY:
                movingItem = event.getCurrentItem();
                break;
            case PICKUP_ALL:
            case PICKUP_HALF:
            case PICKUP_SOME:
            case PICKUP_ONE:
            case PLACE_ALL:
            case PLACE_ONE:
            case PLACE_SOME:
            case SWAP_WITH_CURSOR:
                movingItem = event.getCursor();
                break;
            default:
                break;
        }

        if (movingItem != null && potionTypes.contains(movingItem.getType())) {
            int count = countTotalPotions(player.getInventory());
            int amount = movingItem.getAmount();
            if (count + amount > 2) {
                event.setCancelled(true);
                sendActionBar(player, "포션은 최대 2개 까지 입니다!");
            }
        }
    }

    @EventHandler
    public void onItemPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        Item item = event.getItem();
        ItemStack stack = item.getItemStack();

        if (potionTypes.contains(stack.getType())) {
            int potionCount = countTotalPotions(player.getInventory());
            if (potionCount + stack.getAmount() > 2) {
                event.setCancelled(true);
                sendActionBar(player, "포션은 최대 2개 까지 입니다!");
            }
        }
    }

    @EventHandler
    public void onInventoryMoveItem(InventoryMoveItemEvent event) {
        ItemStack item = event.getItem();
        if (!potionTypes.contains(item.getType())) return;

        Inventory destination = event.getDestination();
        InventoryHolder holder = destination.getHolder();

        if (holder instanceof Player player) {
            int potionCount = countTotalPotions(player.getInventory());
            if (potionCount + item.getAmount() > 2) {
                event.setCancelled(true);
                sendActionBar(player, "포션은 최대 2개 까지 입니다!");
            }
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        ItemStack dragged = event.getOldCursor(); // 드래그하는 아이템

        if (dragged != null && potionTypes.contains(dragged.getType())) {
            int potionCount = countTotalPotions(player.getInventory());
            int totalDragAmount = dragged.getAmount();

            if (potionCount + totalDragAmount > 2) {
                event.setCancelled(true);
                sendActionBar(player, "포션은 최대 2개 까지 입니다!");
            }
        }
    }
}
