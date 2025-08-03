package dragonEggSurvival;

import org.bukkit.Bukkit;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class CustomExplosionDamage extends JavaPlugin implements Listener {


    @EventHandler
    public void onEntityExplode(EntityExplodeEvent event) {
        EntityType type = event.getEntityType();

        // 엔드 수정
        if (type == EntityType.ENDER_CRYSTAL) {
            event.setYield(event.getYield() * 0.25f);
        }

        // 침대 / 리스폰 앵커는 EntityType이 PrimedTNT로 나오지 않고 BlockExplode가 안뜨기 때문에
        // 폭발 데미지를 개별로 감지
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        // 폭발 데미지
        if (event.getCause() == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION ||
                event.getCause() == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION) {
            event.setDamage(event.getDamage() * 0.25);
        }
    }
}
