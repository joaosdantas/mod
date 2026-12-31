package com.joaodantas.herois;

import java.util.List;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Base dos tres itens: clique direito = poder 1, agachado + clique = poder 2. */
public abstract class PoderItem extends Item {
    protected PoderItem(Settings settings) {
        super(settings);
    }

    protected abstract void primario(ServerWorld world, PlayerEntity user);
    protected abstract void secundario(ServerWorld world, PlayerEntity user);
    protected abstract void passivo(PlayerEntity user);

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world instanceof ServerWorld server) {
            boolean agachado = user.isSneaking();
            if (agachado) secundario(server, user);
            else primario(server, user);
            user.getItemCooldownManager().set(this, agachado ? 100 : 30);
        }
        return TypedActionResult.success(stack, world.isClient);
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (!world.isClient && entity instanceof PlayerEntity player
                && (player.getMainHandStack() == stack || player.getOffHandStack() == stack)) {
            passivo(player);
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.translatable(getTranslationKey() + ".desc").formatted(Formatting.GRAY));
    }

    protected static void efeito(PlayerEntity user, StatusEffect effect, int nivel) {
        user.addStatusEffect(new StatusEffectInstance(effect, 40, nivel, true, false));
    }

    protected static void som(ServerWorld world, PlayerEntity user, SoundEvent sound) {
        world.playSound(null, user.getBlockPos(), sound, SoundCategory.PLAYERS, 1f, 1f);
    }

    /** Raio reto que para em blocos e fere quem estiver no caminho. */
    protected static void raio(ServerWorld world, PlayerEntity user, ParticleEffect particle, float dano) {
        Vec3d inicio = user.getEyePos();
        Vec3d direcao = user.getRotationVec(1f);
        double alcance = user.raycast(24, 1f, false).getPos().distanceTo(inicio);
        for (double d = 1; d <= alcance; d += 0.5) {
            Vec3d p = inicio.add(direcao.multiply(d));
            world.spawnParticles(particle, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0);
            List<Entity> alvos = world.getOtherEntities(user, new Box(p, p).expand(0.6),
                    e -> e instanceof LivingEntity && e.isAlive());
            if (!alvos.isEmpty()) {
                alvos.get(0).damage(world.getDamageSources().playerAttack(user), dano);
                return;
            }
        }
    }

    /** Onda que fere e empurra tudo ao redor. */
    protected static void onda(ServerWorld world, PlayerEntity user, ParticleEffect particle, float dano) {
        world.spawnParticles(particle, user.getX(), user.getY() + 1, user.getZ(), 150, 3, 0.5, 3, 0.05);
        for (Entity e : world.getOtherEntities(user, user.getBoundingBox().expand(6),
                e -> e instanceof LivingEntity && e.isAlive())) {
            LivingEntity alvo = (LivingEntity) e;
            alvo.damage(world.getDamageSources().playerAttack(user), dano);
            alvo.takeKnockback(1.8, user.getX() - alvo.getX(), user.getZ() - alvo.getZ());
            alvo.velocityModified = true;
        }
    }
}
