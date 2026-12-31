package com.joaodantas.herois;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

public class MascaraItem extends PoderItem {
    public MascaraItem(Settings settings) {
        super(settings);
    }

    @Override
    protected void primario(ServerWorld world, PlayerEntity user) {
        Vec3d alvo = user.raycast(40, 1f, false).getPos();
        LightningEntity relampago = EntityType.LIGHTNING_BOLT.create(world);
        if (relampago != null) {
            relampago.refreshPositionAfterTeleport(alvo);
            world.spawnEntity(relampago);
        }
        som(world, user, SoundEvents.ENTITY_EVOKER_CAST_SPELL);
    }

    @Override
    protected void secundario(ServerWorld world, PlayerEntity user) {
        onda(world, user, ParticleTypes.SOUL_FIRE_FLAME, 6f);
        user.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(StatusEffects.ABSORPTION, 200, 3));
        som(world, user, SoundEvents.ENTITY_EVOKER_CAST_SPELL);
    }

    @Override
    protected void passivo(PlayerEntity user) {
        efeito(user, StatusEffects.RESISTANCE, 0);
        efeito(user, StatusEffects.FIRE_RESISTANCE, 0);
        user.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(StatusEffects.NIGHT_VISION, 300, 0, true, false));
    }
}
