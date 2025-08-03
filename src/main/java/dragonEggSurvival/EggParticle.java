package dragonEggSurvival;

import org.bukkit.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

public class EggParticle extends JavaPlugin implements Listener {

    private final JavaPlugin plugin3; // ✅ plugin 필드 추가
    public EggParticle(JavaPlugin plugin3) {
        this.plugin3 = plugin3;
    }

    private final Set<Location> dragonEggLocations = new HashSet<>();


    // 오버월드에 있는 모든 드래곤알 찾기
    public void EggParticle2() {
        for (World world : getServer().getWorlds()) {
            if (!world.getEnvironment().equals(World.Environment.NORMAL)) continue;

            for (Chunk chunk : world.getLoadedChunks()) {
                for (BlockState state : chunk.getTileEntities()) {
                    if (state.getType() == Material.DRAGON_EGG) {
                        dragonEggLocations.add(state.getLocation());
                    }
                }

                for (int x = 0; x < 16; x++) {
                    for (int y = 0; y < world.getMaxHeight(); y++) {
                        for (int z = 0; z < 16; z++) {
                            Block block = chunk.getBlock(x, y, z);
                            if (block.getType() == Material.DRAGON_EGG) {
                                dragonEggLocations.add(block.getLocation());
                            }
                        }
                    }
                }
            }
        }
        getLogger().info("드래곤알 위치 스캔 완료: " + dragonEggLocations.size() + "개");
    }

    // 플레이어가 드래곤알 설치하면 위치 추가
    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        if (event.getBlock().getType() == Material.DRAGON_EGG) {
            dragonEggLocations.add(event.getBlock().getLocation());
        }
    }

    // 주기적으로 파티클과 신호기 효과음 출력
    public void EggParticle32() {
        new BukkitRunnable() {
            @Override
            public void run() {
                Iterator<Location> iterator = dragonEggLocations.iterator();

                while (iterator.hasNext()) {
                    Location loc = iterator.next();

                    if (loc.getBlock().getType() != Material.DRAGON_EGG) {
                        // 드래곤알이 없어졌으면 리스트에서 제거
                        iterator.remove();
                        continue;
                    }

                    World world = loc.getWorld();

                    // 파티클 생성
                    world.spawnParticle(Particle.PORTAL, loc.clone().add(0.5, 0, 0.5), 100, 0.1, 0.3, 0.3, 0.3);

                    // 신호기 효과음 재생 (볼륨 1.0, 피치 1.0)
                    world.playSound(loc, Sound.BLOCK_BEACON_AMBIENT, 1.0f, 1.0f);
                }
            }
        }.runTaskTimer(plugin3, 0L, 20L); // 20 tick마다 실행 (1초)
    }
}
