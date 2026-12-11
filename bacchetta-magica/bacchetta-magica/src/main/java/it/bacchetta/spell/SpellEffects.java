package it.bacchetta.spell;

import it.bacchetta.entity.SpellProjectileEntity;
import net.minecraft.block.AbstractFireBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DustColorTransitionParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class SpellEffects {
    private SpellEffects() {}

    private static void sound(ServerWorld w, Vec3d p, SoundEvent e, float vol, float pitch) {
        w.playSound(null, p.x, p.y, p.z, e, SoundCategory.PLAYERS, vol, pitch);
    }

    private static DustColorTransitionParticleEffect dust(Spell s, float size) {
        return new DustColorTransitionParticleEffect(s.color1, s.color2, size);
    }

    /** Lampo sulla punta della bacchetta al momento del lancio. */
    public static void castFlash(ServerWorld w, Vec3d tip, Spell s) {
        w.spawnParticles(dust(s, 1.4f), tip.x, tip.y, tip.z, 14, 0.07, 0.07, 0.07, 0.02);
        w.spawnParticles(ParticleTypes.END_ROD, tip.x, tip.y, tip.z, 4, 0.04, 0.04, 0.04, 0.04);
        w.spawnParticles(s.spark, tip.x, tip.y, tip.z, 5, 0.05, 0.05, 0.05, 0.05);
    }

    /** Esplosione di luce quando l'incantesimo colpisce qualcosa. */
    public static void impactBurst(ServerWorld w, Vec3d p, Spell s) {
        w.spawnParticles(ParticleTypes.FLASH, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        w.spawnParticles(dust(s, 2.0f), p.x, p.y, p.z, 45, 0.35, 0.35, 0.35, 0.1);
        w.spawnParticles(s.spark, p.x, p.y, p.z, 24, 0.1, 0.1, 0.1, 0.25);
        // anello che si espande
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI * 2 / 24;
            w.spawnParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 0, Math.cos(a), 0.05, Math.sin(a), 0.18);
        }
        sound(w, p, SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, 0.8f, 1.3f);
        sound(w, p, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.0f, 0.7f);
    }

    /** L'incantesimo si dissolve se non colpisce nulla. */
    public static void fizzle(ServerWorld w, Vec3d p, Spell s) {
        w.spawnParticles(dust(s, 1.0f), p.x, p.y, p.z, 15, 0.2, 0.2, 0.2, 0.02);
        w.spawnParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 6, 0.1, 0.1, 0.1, 0.01);
    }

    public static void hitEntity(ServerWorld w, SpellProjectileEntity proj, Entity target, Spell s) {
        if (!(target instanceof LivingEntity living)) return;
        Entity owner = proj.getOwner();
        Vec3d vel = proj.getVelocity();

        switch (s) {
            case EXARMO -> {
                ItemStack held = living.getMainHandStack();
                if (!held.isEmpty()) {
                    living.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                    ItemEntity drop = new ItemEntity(w, living.getX(), living.getEyeY(), living.getZ(), held);
                    if (owner != null) {
                        Vec3d v = owner.getPos().subtract(living.getPos()).normalize().multiply(0.45);
                        drop.setVelocity(v.x, 0.35, v.z);
                    }
                    drop.setPickupDelay(30);
                    w.spawnEntity(drop);
                }
                living.takeKnockback(0.6, -vel.x, -vel.z);
                living.damage(w.getDamageSources().indirectMagic(proj, owner), 1f);
            }
            case TORPOR -> {
                living.damage(w.getDamageSources().indirectMagic(proj, owner), 3f);
                living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 6));
                living.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 80, 2));
                living.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 80, 0));
                living.takeKnockback(1.0, -vel.x, -vel.z);
            }
            case ASCENDO -> {
                living.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION, 50, 1));
                living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 160, 0));
            }
            case IGNIVO -> {
                living.setOnFireFor(6);
                living.damage(w.getDamageSources().indirectMagic(proj, owner), 4f);
            }
            case FULMEN -> strikeLightning(w, living.getPos(), owner);
            default -> {}
        }
    }

    public static void hitBlock(ServerWorld w, SpellProjectileEntity proj, BlockHitResult hit, Spell s) {
        BlockPos side = hit.getBlockPos().offset(hit.getSide());
        switch (s) {
            case IGNIVO -> {
                if (w.isAir(side) && AbstractFireBlock.canPlaceAt(w, side, proj.getHorizontalFacing())) {
                    w.setBlockState(side, AbstractFireBlock.getState(w, side));
                }
            }
            case FULMEN -> strikeLightning(w, Vec3d.ofBottomCenter(side), proj.getOwner());
            default -> {}
        }
    }

    private static void strikeLightning(ServerWorld w, Vec3d pos, Entity owner) {
        LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(w);
        if (bolt == null) return;
        bolt.refreshPositionAfterTeleport(pos);
        if (owner instanceof ServerPlayerEntity sp) bolt.setChanneler(sp);
        w.spawnEntity(bolt);
    }

    /** Incantesimi lanciati su se stessi. */
    public static void castSelf(ServerWorld w, PlayerEntity user, Spell s) {
        Vec3d c = user.getPos().add(0, 1.0, 0);
        switch (s) {
            case LUMEN -> {
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 20 * 60, 0, false, false, true));
                for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, user.getBoundingBox().expand(20), e -> e != user)) {
                    e.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 100, 0));
                }
                for (int i = 0; i < 48; i++) {
                    double a = i * Math.PI * 2 / 48;
                    w.spawnParticles(ParticleTypes.END_ROD, c.x, c.y, c.z, 0, Math.cos(a), 0.04, Math.sin(a), 0.35);
                }
                w.spawnParticles(dust(s, 1.5f), c.x, c.y + 0.6, c.z, 30, 0.4, 0.4, 0.4, 0.05);
                sound(w, c, SoundEvents.BLOCK_BEACON_ACTIVATE, 1f, 1.6f);
            }
            case EGIDA -> {
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 200, 2));
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 200, 2));
                // sfera di energia intorno al giocatore
                int n = 140;
                double r = 1.6;
                for (int i = 0; i < n; i++) {
                    double y = 1 - (i / (double) (n - 1)) * 2;
                    double rad = Math.sqrt(1 - y * y);
                    double th = i * 2.399963;
                    w.spawnParticles(dust(s, 1.0f), c.x + Math.cos(th) * rad * r, c.y + y * r,
                            c.z + Math.sin(th) * rad * r, 1, 0, 0, 0, 0);
                }
                w.spawnParticles(ParticleTypes.GLOW, c.x, c.y, c.z, 20, 0.8, 0.8, 0.8, 0.02);
                sound(w, c, SoundEvents.BLOCK_BEACON_POWER_SELECT, 1f, 1.4f);
            }
            default -> {}
        }
    }
}
