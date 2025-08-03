package dragonEggSurvival;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.*;

public class FootPrint extends JavaPlugin implements Listener {
    private F3Block F3Block;
    private Worldborders Worldborders;
    private EggParticle EggParticle2;
    private CustomUpgradePlateRecipe CustomUpgradePlateRecipe;

    private final HashMap<UUID, Long> lastPrintTime = new HashMap<>();
    private final HashMap<UUID, List<PositionRecord>> nightPositions = new HashMap<>();
    private final HashMap<UUID, List<Footprint>> footprints = new HashMap<>();
    private static class Footprint {
        public final TextDisplay display;
        public final long worldTime;

        public Footprint(TextDisplay display, long worldTime) {
            this.display = display;
            this.worldTime = worldTime;
        }
    }

    private static class PositionRecord {
        public final Location location;
        public final float yaw;

        public PositionRecord(Location location, float yaw) {
            this.location = location;
            this.yaw = yaw;
        }
    }

    @Override
    public void onEnable() {
        F3Block = new F3Block();
        F3Block.F3Block();  // 리스너 초기화 메서드 직접 호출
        Bukkit.getPluginManager().registerEvents(F3Block, this);

        Worldborders = new Worldborders();
        Worldborders.Worldborders();  // 리스너 초기화 메서드 직접 호출
        Bukkit.getPluginManager().registerEvents(Worldborders, this);

        EggParticle2 = new EggParticle(this);
        EggParticle2.EggParticle2();  // 리스너 초기화 메서드 직접 호출
        Bukkit.getPluginManager().registerEvents(EggParticle2, this);

        CustomUpgradePlateRecipe = new CustomUpgradePlateRecipe();
        CustomUpgradePlateRecipe.CustomUpgradePlateRecipe();  // 리스너 초기화 메서드 직접 호출
        Bukkit.getPluginManager().registerEvents(CustomUpgradePlateRecipe, this);





        Altar altar = new Altar(this);  // 제단을 위한
        Bukkit.getPluginManager().registerEvents(altar, this);  // 제단을 위한
        altar.startTimer();  // 제단을 위한

        TradingLimit tradingLimit = new TradingLimit(this);  // 거래제한을 위한
        Bukkit.getPluginManager().registerEvents(tradingLimit, this);  // 거래제한을 위한
        tradingLimit.startTimertrading();  // 거래제한을 위한

        EggParticle EggParticle = new EggParticle(this);  // 알파티클을 위한
        Bukkit.getPluginManager().registerEvents(EggParticle, this);  // 알파티클을 위한
        EggParticle.EggParticle32();  // 알파티클을 위한

        Bukkit.getPluginManager().registerEvents(this, this);
        Bukkit.getPluginManager().registerEvents(new Worldborders(), this);
        Bukkit.getPluginManager().registerEvents(new F3Block(), this);
        Bukkit.getPluginManager().registerEvents(new BlockEnchant(), this);
        Bukkit.getPluginManager().registerEvents(new BlockItem(), this);
        Bukkit.getPluginManager().registerEvents(new CustomExplosionDamage(), this);
        Bukkit.getPluginManager().registerEvents(new CustomUpgradePlateRecipe(), this);
        Bukkit.getPluginManager().registerEvents(new EggClick(), this);
        Bukkit.getPluginManager().registerEvents(new ExperiencePass(), this);
        Bukkit.getPluginManager().registerEvents(new EggPortalBlock(), this);
        Bukkit.getPluginManager().registerEvents(new PotionCountLimit(), this);
        getServer().getPluginManager().registerEvents(new CustomApple(this), this);
        Bukkit.getPluginManager().registerEvents(new EggDropBlock(), this);

        startFootprintCleanupTask();
        startDayNightMonitorTask();
    }

    private boolean hasDragonEgg(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == Material.DRAGON_EGG) {
                return true;
            }
        }
        return false;
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!hasDragonEgg(player)) return;

        UUID uuid = player.getUniqueId();
        Location to = event.getTo();
        if (to == null) return;

        long now = System.currentTimeMillis();
        Long lastTime = lastPrintTime.get(uuid);
        if (lastTime != null && now - lastTime < 1000) return;
        lastPrintTime.put(uuid, now);

        long time = player.getWorld().getTime();

        if (time >= 0 && time <= 12000) {
            // 낮
            removeCurrentDisplays(uuid);

            List<PositionRecord> savedPositions = nightPositions.get(uuid);
            if (savedPositions != null) {
                for (PositionRecord record : savedPositions) {
                    spawnFootprint(record.location, player.getWorld(), record.yaw, uuid);
                }
            }

            nightPositions.computeIfAbsent(uuid, k -> new ArrayList<>());
            List<PositionRecord> positions = nightPositions.get(uuid);

            boolean alreadySaved = positions.stream()
                    .anyMatch(rec -> rec.location.distanceSquared(to) < 1);

            if (!alreadySaved) {
                positions.add(new PositionRecord(to.clone(), player.getLocation().getYaw()));
            }

            spawnFootprint(to, player.getWorld(), player.getLocation().getYaw(), uuid);

        } else {
            // 밤
            nightPositions.computeIfAbsent(uuid, k -> new ArrayList<>());
            List<PositionRecord> positions = nightPositions.get(uuid);

            if (positions.isEmpty() ||
                    positions.get(positions.size() - 1).location.distanceSquared(to) > 1) {
                positions.add(new PositionRecord(to.clone(), player.getLocation().getYaw()));
            }
        }
    }

    private void startDayNightMonitorTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (UUID uuid : new HashSet<>(nightPositions.keySet())) {
                    Player player = Bukkit.getPlayer(uuid);

                    long time = (player != null) ? player.getWorld().getTime() : -1;
                    boolean isDay = (time >= 0 && time <= 12000);

                    if (isDay) {
                        // 낮
                        removeCurrentDisplays(uuid);

                        List<PositionRecord> positions = nightPositions.get(uuid);
                        if (positions == null) continue;

                        World world = (player != null) ? player.getWorld() : null;
                        if (world == null) continue;

                        for (PositionRecord pos : positions) {
                            spawnFootprint(pos.location, world, pos.yaw, uuid);
                        }

                    } else {
                        // 밤
                        removeCurrentDisplays(uuid);
                    }
                }
            }
        }.runTaskTimer(this, 0L, 20L); // 1초마다
    }

    private void removeCurrentDisplays(UUID uuid) {
        List<Footprint> list = footprints.get(uuid);
        if (list != null) {
            for (Footprint fp : list) {
                if (!fp.display.isDead()) {
                    fp.display.remove();
                }
            }
            list.clear();
        }
    }

    private void spawnFootprint(Location loc, World world, float yaw, UUID uuid) {
        Location baseLoc = loc.clone();
        baseLoc.setY(loc.getBlockY() + 0.01);

        TextDisplay display = world.spawn(baseLoc, TextDisplay.class);

        Location neutralLoc = display.getLocation();
        neutralLoc.setPitch(0);
        neutralLoc.setYaw(0);
        display.teleport(neutralLoc);

        display.setText("§d^");
        display.setSeeThrough(false);
        display.setShadowed(false);
        display.setViewRange(180f);

        Quaternionf rotation = new Quaternionf()
                .rotateY((float) Math.toRadians(-yaw + 180))
                .rotateX((float) Math.toRadians(-90));

        display.setTransformation(new Transformation(
                new Vector3f(),
                rotation,
                new Vector3f(6, 6, 6),
                new Quaternionf()
        ));

        long worldTime = world.getFullTime(); // 월드 전체 시간 기준 저장
        Footprint footprint = new Footprint(display, worldTime);
        footprints.computeIfAbsent(uuid, k -> new ArrayList<>()).add(footprint);
    }

    private void startFootprintCleanupTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (UUID uuid : new HashSet<>(footprints.keySet())) {
                    List<Footprint> list = footprints.get(uuid);
                    if (list == null) continue;

                    list.removeIf(fp -> {
                        World world = fp.display.getWorld();
                        if (world == null) return true;

                        long now = world.getFullTime(); // 발자국이 존재하는 월드 기준
                        long expireAfterTicks = 72000L; // 3일

                        if (now - fp.worldTime > expireAfterTicks) {
                            if (!fp.display.isDead()) {
                                fp.display.remove();
                            }
                            return true;
                        }
                        return false;
                    });
                }
            }
        }.runTaskTimer(this, 20L * 60, 20L * 60); // 1분마다
    }
}
