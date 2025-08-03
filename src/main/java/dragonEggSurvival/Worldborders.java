package dragonEggSurvival;

import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class Worldborders extends JavaPlugin implements Listener {

    public void Worldborders() {
        getLogger().info("✅ FootFrint onEnable 호출됨!");
        //f3 좌표 무시
        for (World world : Bukkit.getWorlds()) {
            world.setGameRule(GameRule.REDUCED_DEBUG_INFO, true);
        }
        // 리스너 등록

        // 오버월드: 중심 0,0 / 크기 1000x1000
        World overworld = Bukkit.getWorld("world");
        if (overworld != null) {
            WorldBorder border = overworld.getWorldBorder();
            border.setCenter(0, 0);
            border.setSize(1000);
        }

        // 네더: 중심 0,0 / 크기 500x500
        World nether = Bukkit.getWorld("world_nether");
        if (nether != null) {
            WorldBorder border = nether.getWorldBorder();
            border.setCenter(0, 0);
            border.setSize(500);
        }

        // 엔더: 중심 0,0 / 크기 500x500
        World end = Bukkit.getWorld("world_the_end");
        if (end != null) {
            WorldBorder border = end.getWorldBorder();
            border.setCenter(0, 0);
            border.setSize(500);
        }

        getLogger().info("월드보더 설정이 완료되었습니다.");
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    // [1] 발전 과제 메시지 비활성화
    @EventHandler
    public void onAdvancement(PlayerAdvancementDoneEvent event) {
        // 메시지 안 띄우게 처리
        event.message(null);
    }

}
