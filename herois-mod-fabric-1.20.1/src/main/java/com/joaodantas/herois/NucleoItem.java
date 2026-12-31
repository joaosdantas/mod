package com.joaodantas.herois;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

public class NucleoItem extends PoderItem {
    public NucleoItem(Settings settings) {
        super(settings);
    }

    @Override
    protected void primario(ServerWorld world, PlayerEntity user) {
        Vec3d v = user.getRotationVec(1f).multiply(1.4);
        user.addVelocity(v.x, v.y + 0.3, v.z);
        user.velocityModified = true;
        user.onLanding();
        world.spawnParticles(ParticleTypes.FLAME, user.getX(), user.getY(), user.getZ(), 40, 0.2, 0.1, 0.2, 0.05);
        som(world, user, SoundEvents.ENTITY_BLAZE_SHOOT);
    }

    @Override
    protected void secundario(ServerWorld world, PlayerEntity user) {
        raio(world, user, ParticleTypes.ELECTRIC_SPARK, 14f);
        som(world, user, SoundEvents.BLOCK_BEACON_ACTIVATE);
    }

    @Override
    protected void passivo(PlayerEntity user) {
        efeito(user, StatusEffects.RESISTANCE, 1);
        efeito(user, StatusEffects.SLOW_FALLING, 0);
    }
}
