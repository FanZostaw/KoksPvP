package pl.koks.pvp;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import org.lwjgl.glfw.GLFW;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;

public final class KoksPvP implements ClientModInitializer {
	private static boolean boosted;
	private static boolean oldShadows;
	private static CloudStatus oldClouds;

	@Override
	public void onInitializeClient() {
		Config.load();

		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("kokspvp", "main"));
		KeyMapping open = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.kokspvp.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, category));

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (open.consumeClick()) {
				mc.gui.setScreen(new PanelScreen());
			}
			Hud.tick(mc);
			applyBoost(mc);
		});

		AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			if (level.isClientSide() && player == Minecraft.getInstance().player
					&& !player.isSpectator() && entity instanceof LivingEntity target) {
				HitEffects.onHit(player, target);
			}
			return InteractionResult.PASS;
		});

		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("kokspvp", "hud"), Hud::draw);
	}

	private static void applyBoost(Minecraft mc) {
		boolean want = Config.on(Feature.FPS_BOOST);
		if (want == boosted) return;
		if (want) {
			oldShadows = mc.options.entityShadows().get();
			oldClouds = mc.options.cloudStatus().get();
			mc.options.entityShadows().set(false);
			mc.options.cloudStatus().set(CloudStatus.OFF);
		} else {
			mc.options.entityShadows().set(oldShadows);
			mc.options.cloudStatus().set(oldClouds);
		}
		boosted = want;
	}
}
