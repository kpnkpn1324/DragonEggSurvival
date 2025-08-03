package dragonEggSurvival;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class ExperiencePass extends JavaPlugin implements Listener {

    // 경험치 계산 함수
    private int getTotalExperience(Player player) {
        int level = player.getLevel();
        float progress = player.getExp(); // 0.0 ~ 1.0

        int expToCurrentLevel = getExpToLevel(level);
        return getExpAtLevel(level) + Math.round(progress * expToCurrentLevel);
    }

    private int getExpAtLevel(int level) {
        int exp = 0;
        for (int i = 0; i < level; i++) {
            exp += getExpToLevel(i);
        }
        return exp;
    }

    private int getExpToLevel(int level) {
        if (level <= 15) {
            return 2 * level + 7;
        } else if (level <= 30) {
            return 5 * level - 38;
        } else {
            return 9 * level - 158;
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();

        // 기본 경험치 드롭 방지
        event.setDroppedExp(0);

        // 전체 경험치 계산
        int totalExp = getTotalExperience(player);

        // 경험치 오브 드롭
        Location loc = player.getLocation();
        player.getWorld().spawn(loc, ExperienceOrb.class, orb -> orb.setExperience(totalExp));
    }
}
