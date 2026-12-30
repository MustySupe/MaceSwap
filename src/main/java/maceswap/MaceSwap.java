package maceswap;

import net.minecraft.client.Minecraft;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;

public final class MaceSwap {
    public static boolean enabled = true;
    private static int swordSlot = -1;
    private static int maceSlot = -1;

    /** Перед ударом: если в руке меч, берём булаву из хотбара. */
    public static void beforeAttack(Entity target) {
        Minecraft mc = Minecraft.getInstance();
        if (!enabled || mc.player == null || !(target instanceof LivingEntity)) return;
        Inventory inventory = mc.player.getInventory();
        if (!inventory.getItem(inventory.getSelectedSlot()).is(ItemTags.SWORDS)) return;
        for (int slot = 0; slot < 9; slot++) {
            if (inventory.getItem(slot).is(Items.MACE)) {
                swordSlot = inventory.getSelectedSlot();
                maceSlot = slot;
                inventory.setSelectedSlot(slot);
                return;
            }
        }
    }

    /** На следующем тике возвращаем меч. */
    public static void tick(Minecraft mc) {
        if (swordSlot < 0) return;
        if (mc.player != null && mc.player.getInventory().getSelectedSlot() == maceSlot) {
            mc.player.getInventory().setSelectedSlot(swordSlot);
        }
        swordSlot = -1;
    }
}
