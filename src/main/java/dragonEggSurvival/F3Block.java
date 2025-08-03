package dragonEggSurvival;

import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;


public class F3Block extends JavaPlugin implements Listener {
    public void F3Block() {
        //f3 좌표 무시
        for (World world : Bukkit.getWorlds()) {
            world.setGameRule(GameRule.REDUCED_DEBUG_INFO, true);
        }
    }
}
