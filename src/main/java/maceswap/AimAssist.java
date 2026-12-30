package maceswap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** Плавная наводка на мобов во время падения с булавой. Игроки не выбираются. */
public final class AimAssist {
    public static final String[] COLOR_NAMES = {"красный", "оранжевый", "жёлтый", "зелёный", "голубой", "фиолетовый", "белый"};
    public static final int[] COLORS = {0xFF3040, 0xFF9020, 0xFFE030, 0x40FF60, 0x30D0FF, 0xC050FF, 0xFFFFFF};
    private static final double RANGE = 12;

    public static boolean enabled = true;
    public static int color = 4;
    private static int age;

    public static void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (!MaceSwap.enabled || !enabled || player == null || mc.level == null || mc.gui.screen() != null) return;
        if (player.onGround() || player.getDeltaMovement().y > -0.4 || !hasMace(player)) return;

        LivingEntity target = null;
        double best = RANGE * RANGE;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity living) || entity instanceof Player || entity instanceof ArmorStand) continue;
            double distance = player.distanceToSqr(entity);
            if (!living.isAlive() || entity.getY() > player.getY() || distance > best || !player.hasLineOfSight(entity)) continue;
            target = living;
            best = distance;
        }
        if (target == null) return;

        Vec3 delta = target.getBoundingBox().getCenter().subtract(player.getEyePosition());
        float yaw = (float) Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90;
        float pitch = (float) -Math.toDegrees(Math.atan2(delta.y, Math.hypot(delta.x, delta.z)));
        player.setYRot(player.getYRot() + Mth.wrapDegrees(yaw - player.getYRot()) * 0.35F);
        player.setXRot(player.getXRot() + (pitch - player.getXRot()) * 0.35F);
        ring(mc, target);
    }

    /** Два крутящихся цветных огонька образуют кольцо вокруг цели. */
    private static void ring(Minecraft mc, LivingEntity target) {
        age++;
        DustParticleOptions dust = new DustParticleOptions(COLORS[color], 0.7F);
        double radius = target.getBbWidth() * 0.8 + 0.25;
        double y = target.getY() + target.getBbHeight() * (0.5 + 0.4 * Math.sin(age * 0.2));
        for (int i = 0; i < 12; i++) {
            double angle = age * 0.25 + i * Math.PI / 6;
            mc.level.addParticle(dust, target.getX() + Math.cos(angle) * radius, y,
                target.getZ() + Math.sin(angle) * radius, 0, 0, 0);
        }
    }

    private static boolean hasMace(LocalPlayer player) {
        var inventory = player.getInventory();
        if (inventory.getItem(inventory.getSelectedSlot()).is(Items.MACE)) return true;
        for (int slot = 0; slot < 9; slot++) {
            if (inventory.getItem(slot).is(Items.MACE)) return true;
        }
        return false;
    }
}
