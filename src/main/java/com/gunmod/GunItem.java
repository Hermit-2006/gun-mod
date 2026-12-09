package com.gunmod;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class GunItem extends Item {
	private final float damage;
	private final double range;
	private final int cooldown;

	public GunItem(Properties props, float damage, double range, int cooldown) {
		super(props);
		this.damage = damage;
		this.range = range;
		this.cooldown = cooldown;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack gun = player.getItemInHand(hand);
		if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(gun);

		// ammo = iron nugget (creative needs none)
		if (!player.isCreative()) {
			int slot = findAmmo(player);
			if (slot < 0) return InteractionResultHolder.fail(gun);
			if (!level.isClientSide) player.getInventory().getItem(slot).shrink(1);
		}

		if (!level.isClientSide) {
			Vec3 start = player.getEyePosition();
			Vec3 dir = player.getLookAngle();
			Vec3 end = start.add(dir.scale(range));

			// bullets stop at walls
			BlockHitResult wall = level.clip(new ClipContext(start, end,
					ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
			double wallDistSq = wall.getType() == HitResult.Type.MISS
					? range * range : wall.getLocation().distanceToSqr(start);

			AABB box = player.getBoundingBox().expandTowards(dir.scale(range)).inflate(1);
			EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, start, end, box,
					e -> !e.isSpectator() && e.isPickable() && e != player, range * range);

			if (hit != null && hit.getLocation().distanceToSqr(start) <= wallDistSq) {
				hit.getEntity().hurt(level.damageSources().playerAttack(player), damage);
			}
			level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST,
					SoundSource.PLAYERS, 1f, 1.5f);
		}

		player.getCooldowns().addCooldown(this, cooldown);
		return InteractionResultHolder.sidedSuccess(gun, level.isClientSide);
	}

	private static int findAmmo(Player p) {
		for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
			if (p.getInventory().getItem(i).is(Items.IRON_NUGGET)) return i;
		}
		return -1;
	}
}
