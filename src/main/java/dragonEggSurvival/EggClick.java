package dragonEggSurvival;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public final class EggClick extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler
    public void onDragonEggClick(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_BLOCK && action != Action.LEFT_CLICK_BLOCK) return;

        Block clickedBlock = event.getClickedBlock();
        if (clickedBlock == null) return;

        if (clickedBlock.getType() != Material.DRAGON_EGG) return;

        Player player = event.getPlayer();

        // 블럭 제거
        clickedBlock.setType(Material.AIR);

        // 인벤토리에 드래곤알 추가
        player.getInventory().addItem(new ItemStack(Material.DRAGON_EGG));

        // 기본 행동 취소 (예: 푸쉬 이동 등)
        event.setCancelled(true);
    }
}
