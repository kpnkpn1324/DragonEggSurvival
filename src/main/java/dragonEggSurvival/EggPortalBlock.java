package dragonEggSurvival;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class EggPortalBlock extends JavaPlugin implements Listener {

    @EventHandler
    public void onPortal(PlayerPortalEvent event) {
        Player player = event.getPlayer();

        // 인벤토리에 드래곤 알이 있는지 확인
        boolean hasDragonEgg = false;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == Material.DRAGON_EGG) {
                hasDragonEgg = true;
                break;
            }
        }

        if (hasDragonEgg) {
            // 포탈 이동 취소
            event.setCancelled(true);

            // 액션바 메시지 전송
            player.sendActionBar(ChatColor.RED + "드래곤 알을 인벤토리에 보유한 상태에서 차원이동을 할 수 없습니다");
        }
    }
}
