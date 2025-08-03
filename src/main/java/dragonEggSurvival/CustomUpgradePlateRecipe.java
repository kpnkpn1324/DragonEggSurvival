package dragonEggSurvival;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.event.Listener;

public final class CustomUpgradePlateRecipe extends JavaPlugin implements Listener {

    public void CustomUpgradePlateRecipe() {
        // 결과: 네더라이트 업그레이드 형판
        ItemStack result = new ItemStack(Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE);

        // 고유 키 설정
        NamespacedKey key = new NamespacedKey(this, "custom_netherite_template");

        // 조합법 정의
        ShapedRecipe recipe = new ShapedRecipe(key, result);
        recipe.shape("DND", "DRD", "DDD");
        recipe.setIngredient('D', Material.DIAMOND);
        recipe.setIngredient('N', Material.NETHERITE_INGOT);
        recipe.setIngredient('R', Material.NETHERRACK);

        // 등록
        Bukkit.addRecipe(recipe);
    }
}
