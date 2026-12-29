package pl.koks.pvp;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

final class HitEffects {
	static long hitTime;
	static boolean crit;
	static LivingEntity target;

	static void onHit(Player player, LivingEntity entity) {
		crit = player.getAttackStrengthScale(0.5F) > 0.9F && player.fallDistance > 0 && !player.onGround()
				&& !player.onClimbable() && !player.isInWater() && !player.isSprinting();
		hitTime = System.currentTimeMillis();
		target = entity;

		Minecraft mc = Minecraft.getInstance();
		if (!Config.on(Feature.HIT_EFFECTS) || mc.level == null) return;

		double x = entity.getX();
		double y = entity.getY() + entity.getBbHeight() * 0.6;
		double z = entity.getZ();
		DustParticleOptions dust = new DustParticleOptions(crit ? 0xFFC53D : 0xE8E8FF, 0.8F);
		for (int i = 0; i < 24; i++) {
			double a = Math.PI * 2 * i / 24;
			mc.level.addParticle(dust, x + Math.cos(a) * 0.7, y, z + Math.sin(a) * 0.7, 0, 0, 0);
		}
		if (crit) {
			for (int i = 0; i < 12; i++) {
				double a = Math.PI * 2 * i / 12;
				mc.level.addParticle(ParticleTypes.CRIT, x, y, z, Math.cos(a) * 0.6, 0.3, Math.sin(a) * 0.6);
			}
		}
	}
}
