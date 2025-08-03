package dragonEggSurvival;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Stairs;
import org.bukkit.entity.TextDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.joml.Vector3f;
import org.joml.Quaternionf;

import java.util.*;

public class Altar implements Listener {
    private final JavaPlugin plugin; // ✅ plugin 필드 추가
    public Altar(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    private static class AltarData {
        Set<String> blockKeys = new HashSet<>();
        Location baseLocation;
        TextDisplay textDisplay;
        long createTime;
    }

    private final List<AltarData> altars = new ArrayList<>();


    public void startTimer() {
        new BukkitRunnable() {
            @Override
            public void run() {
                long now = System.currentTimeMillis();
                Iterator<AltarData> iterator = altars.iterator();

                while (iterator.hasNext()) {
                    AltarData altar = iterator.next();
                    long elapsedMillis = now - altar.createTime;
                    long remainingMillis = 50 * 60 * 1000 - elapsedMillis;

                    if (remainingMillis <= 0) {
                        removeAltarBlocks(altar);
                        if (altar.textDisplay != null && !altar.textDisplay.isDead()) {
                            altar.textDisplay.remove();
                        }
                        iterator.remove();
                        continue;
                    }

                    long minutes = remainingMillis / 60000;
                    long seconds = (remainingMillis / 1000) % 60;

                    if (altar.textDisplay != null && !altar.textDisplay.isDead()) {
                        altar.textDisplay.setText("§e§l   신호기 소멸까지     약 " + minutes + "분 " + seconds + "초 남음");
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        boolean hadDragonEgg = false;

        List<ItemStack> drops = event.getDrops();
        Iterator<ItemStack> iterator = drops.iterator();
        while (iterator.hasNext()) {
            ItemStack item = iterator.next();
            if (item != null && item.getType() == Material.DRAGON_EGG) {
                iterator.remove();
                hadDragonEgg = true;
            }
        }
        if (!hadDragonEgg) return;

        Location deathLoc = event.getEntity().getLocation().getBlock().getLocation();

        // 드래곤알 먼저 소환 (Y+1)
        Location eggBlockLoc = deathLoc.clone().add(0, 1, 0);
        eggBlockLoc.getBlock().setType(Material.DRAGON_EGG);

        // 제단 기준을 드래곤알 아래 (Y+0)로 설정
        Location base = eggBlockLoc.clone().add(0, -1, 0);

        AltarData altar = new AltarData();
        altar.baseLocation = eggBlockLoc;

        // 계단 설치 (Y+0 기준)
        setStairWithShape(base.clone().add(-1, 0, -1), Material.STONE_BRICK_STAIRS, BlockFace.EAST);
        setStairWithShape(base.clone().add(-1, 0, 0), Material.STONE_BRICK_STAIRS, BlockFace.EAST);
        setStairWithShape(base.clone().add(-1, 0, 1), Material.MOSSY_STONE_BRICK_STAIRS, BlockFace.NORTH);
        setStairWithShape(base.clone().add(0, 0, -1), Material.MOSSY_STONE_BRICK_STAIRS, BlockFace.SOUTH);
        setStairWithShape(base.clone().add(0, 0, 1), Material.STONE_BRICK_STAIRS, BlockFace.NORTH);
        setStairWithShape(base.clone().add(1, 0, -1), Material.STONE_BRICK_STAIRS, BlockFace.SOUTH);
        setStairWithShape(base.clone().add(1, 0, 0), Material.STONE_BRICK_STAIRS, BlockFace.WEST);
        setStairWithShape(base.clone().add(1, 0, 1), Material.MOSSY_STONE_BRICK_STAIRS, BlockFace.WEST);

        // 중앙 보라색 유리 (Y-1)
        base.clone().add(0, -1, 0).getBlock().setType(Material.PURPLE_STAINED_GLASS);

        // 마젠타 유리 (Y+0)
        base.clone().add(0, 0, 0).getBlock().setType(Material.MAGENTA_STAINED_GLASS);

        // 신호기 (Y-2)
        Location beaconLoc = base.clone().add(0, -2, 0);
        beaconLoc.getBlock().setType(Material.BEACON);
        altar.blockKeys.add(getBlockKey(beaconLoc));

        // 3x3 철블럭 기반 (Y-3)
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                Location ironLoc = base.clone().add(x, -3, z);
                ironLoc.getBlock().setType(Material.IRON_BLOCK);
                altar.blockKeys.add(getBlockKey(ironLoc));
            }
        }

        // 광선 확보: 위 공중 뚫기
        Location beamTop = eggBlockLoc.clone().add(0, 1, 0);
        int maxY = beamTop.getWorld().getMaxHeight();
        for (int y = beamTop.getBlockY(); y < maxY; y++) {
            beamTop.getWorld().getBlockAt(beamTop.getBlockX(), y, beamTop.getBlockZ()).setType(Material.AIR);
        }

        // 텍스트디스플레이: 드래곤알 위 한칸 중앙
        Location displayLoc = eggBlockLoc.clone().add(0.5, 2, 0.5);
        altar.textDisplay = base.getWorld().spawn(displayLoc, TextDisplay.class);
        altar.textDisplay.setBillboard(TextDisplay.Billboard.CENTER);
        altar.textDisplay.setLineWidth(1000);
        altar.textDisplay.setShadowStrength(0.3f);
        altar.textDisplay.setTransformation(new Transformation(
                new Vector3f(0, 0, 0),
                new Quaternionf(),
                new Vector3f(1.5f, 1.5f, 1.5f),
                new Quaternionf()
        ));
        altar.textDisplay.setText("§e§l신호기 소멸까지 약 50분 0초 남음");

        altar.createTime = System.currentTimeMillis();
        altars.add(altar);
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Location loc = event.getBlock().getLocation();
        if (isAltarBlock(loc)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockDrop(BlockDropItemEvent event) {
        Location loc = event.getBlockState().getBlock().getLocation();
        if (isAltarBlock(loc)) {
            event.setCancelled(true);
        }
    }

    private boolean isAltarBlock(Location loc) {
        String key = getBlockKey(loc);
        for (AltarData altar : altars) {
            if (altar.blockKeys.contains(key)) return true;
        }
        return false;
    }

    private void removeAltarBlocks(AltarData altar) {
        for (String key : altar.blockKeys) {
            Location loc = parseKeyToLocation(key);
            if (loc != null) {
                loc.getBlock().setType(Material.AIR);
            }
        }
    }

    private Location parseKeyToLocation(String key) {
        try {
            String[] split1 = key.split(":");
            String worldName = split1[0];
            String[] coords = split1[1].split(",");
            int x = Integer.parseInt(coords[0]);
            int y = Integer.parseInt(coords[1]);
            int z = Integer.parseInt(coords[2]);
            return Bukkit.getWorld(worldName).getBlockAt(x, y, z).getLocation();
        } catch (Exception e) {
            return null;
        }
    }

    private String getBlockKey(Location loc) {
        return loc.getWorld().getName() + ":" + loc.getBlockX() + "," + loc.getBlockY() + "," + loc.getBlockZ();
    }

    private void setStairWithShape(Location loc, Material stairType, BlockFace facing) {
        Block block = loc.getBlock();
        block.setType(stairType);
        BlockData data = block.getBlockData();

        if (!(data instanceof Stairs stairs)) return;

        stairs.setFacing(facing);
        stairs.setHalf(Stairs.Half.BOTTOM);

        BlockFace left = getLeft(facing);
        BlockFace right = getRight(facing);

        Block leftBlock = block.getRelative(left);
        Block rightBlock = block.getRelative(right);

        boolean leftIsStair = isStairFacing(leftBlock, left);
        boolean rightIsStair = isStairFacing(rightBlock, right);

        if (leftIsStair && rightIsStair) {
            stairs.setShape(Stairs.Shape.STRAIGHT);
        } else if (leftIsStair) {
            stairs.setShape(Stairs.Shape.OUTER_LEFT);
        } else if (rightIsStair) {
            stairs.setShape(Stairs.Shape.OUTER_RIGHT);
        } else {
            stairs.setShape(Stairs.Shape.STRAIGHT);
        }

        block.setBlockData(stairs);
    }

    private boolean isStairFacing(Block block, BlockFace facing) {
        BlockData data = block.getBlockData();
        if (data instanceof Stairs stairs) {
            return stairs.getFacing() == facing;
        }
        return false;
    }

    private BlockFace getLeft(BlockFace facing) {
        return switch (facing) {
            case NORTH -> BlockFace.WEST;
            case SOUTH -> BlockFace.EAST;
            case WEST -> BlockFace.SOUTH;
            case EAST -> BlockFace.NORTH;
            default -> BlockFace.NORTH;
        };
    }

    private BlockFace getRight(BlockFace facing) {
        return switch (facing) {
            case NORTH -> BlockFace.EAST;
            case SOUTH -> BlockFace.WEST;
            case WEST -> BlockFace.NORTH;
            case EAST -> BlockFace.SOUTH;
            default -> BlockFace.NORTH;
        };
    }
}
