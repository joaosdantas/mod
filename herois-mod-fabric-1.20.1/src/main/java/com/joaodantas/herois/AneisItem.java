package com.joaodantas.herois;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

public class AneisItem extends PoderItem {
    public AneisItem(Settings settings) {
        super(settings);
    }

    @Override
    protected void primario(ServerWorld world, PlayerEntity user) {
        raio(world, user, ParticleTypes.SOUL_FIRE_FLAME, 10f);
        som(world, user, SoundEvents.ENTITY_BLAZE_SHOOT);
    }

    @Override
    protected void secundario(ServerWorld world, PlayerEntity user) {
        onda(world, user, ParticleTypes.END_ROD, 8f);
        som(world, user, SoundEvents.BLOCK_BEACON_ACTIVATE);
    }

    @Override
    protected void passivo(PlayerEntity user) {
        efeito(user, StatusEffects.STRENGTH, 1);
        efeito(user, StatusEffects.SPEED, 1);
        efeito(user, StatusEffects.JUMP_BOOST, 1);
    }
}
