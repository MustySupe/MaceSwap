package maceswap;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class MaceSwapClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("maceswap", "main"));
        KeyMapping toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.maceswap.toggle", InputConstants.KEY_K,
            category));
        KeyMapping aim = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.maceswap.aim", InputConstants.KEY_J, category));
        KeyMapping color = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.maceswap.color", InputConstants.KEY_H, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (toggle.consumeClick()) MaceSwap.enabled = !MaceSwap.enabled;
            while (aim.consumeClick()) AimAssist.enabled = !AimAssist.enabled;
            while (color.consumeClick()) AimAssist.color = (AimAssist.color + 1) % AimAssist.COLORS.length;
            MaceSwap.tick(mc);
            AimAssist.tick(mc);
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("maceswap", "hud"), (graphics, delta) -> {
            if (Minecraft.getInstance().player == null) return;
            String text = MaceSwap.enabled ? "MaceSwap: ВКЛ" : "MaceSwap: ВЫКЛ";
            graphics.text(Minecraft.getInstance().font, text, 4, 4, MaceSwap.enabled ? 0xFF55FF55 : 0xFFFF5555);
            String aimText = AimAssist.enabled ? "Наводка: " + AimAssist.COLOR_NAMES[AimAssist.color] : "Наводка: ВЫКЛ";
            graphics.text(Minecraft.getInstance().font, aimText, 4, 15, 0xFF000000 | AimAssist.COLORS[AimAssist.color]);
        });
    }
}
