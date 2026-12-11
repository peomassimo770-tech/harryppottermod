package it.bacchetta.spell;

import it.bacchetta.entity.SpellProjectileEntity;
import java.util.ArrayList;
import net.minecraft.block.AbstractFireBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DustColorTransitionParticleEffect;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Vector3f;

public final class SpellEffects {
    private SpellEffects() {}

    // ================= utilità =================

    private static void sound(ServerWorld w, Vec3d p, SoundEvent e, float vol, float pitch) {
        w.playSound(null, p.x, p.y, p.z, e, SoundCategory.PLAYERS, vol, pitch);
    }

    private static DustColorTransitionParticleEffect dust(Spell s, float size) {
        return new DustColorTransitionParticleEffect(s.color1, s.color2, size);
    }

    private static void fx(LivingEntity t, StatusEffect effect, int ticks, int amplifier) {
        t.addStatusEffect(new StatusEffectInstance(effect, ticks, amplifier));
    }

    private static void hurt(ServerWorld w, SpellProjectileEntity proj, Entity owner, LivingEntity t, float amount) {
        t.damage(w.getDamageSources().indirectMagic(proj, owner), amount);
    }

    /** Spinge il bersaglio nella direzione in cui viaggiava l'incantesimo. */
    private static void push(LivingEntity t, Vec3d vel, double strength) {
        t.takeKnockback(strength, -vel.x, -vel.z);
    }

    private static void calmMob(LivingEntity t) {
        if (t instanceof MobEntity m) {
            m.setTarget(null);
            m.getNavigation().stop();
        }
        if (t instanceof Angerable a) a.stopAnger();
        t.setAttacker(null);
    }

    // ================= effetti visivi comuni =================

    public static void castFlash(ServerWorld w, Vec3d tip, Spell s) {
        w.spawnParticles(dust(s, 1.4f), tip.x, tip.y, tip.z, 14, 0.07, 0.07, 0.07, 0.02);
        w.spawnParticles(ParticleTypes.END_ROD, tip.x, tip.y, tip.z, 4, 0.04, 0.04, 0.04, 0.04);
        w.spawnParticles(s.spark, tip.x, tip.y, tip.z, 5, 0.05, 0.05, 0.05, 0.05);
    }

    public static void impactBurst(ServerWorld w, Vec3d p, Spell s) {
        w.spawnParticles(ParticleTypes.FLASH, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        w.spawnParticles(dust(s, 2.0f), p.x, p.y, p.z, 45, 0.35, 0.35, 0.35, 0.1);
        w.spawnParticles(s.spark, p.x, p.y, p.z, 24, 0.1, 0.1, 0.1, 0.25);
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI * 2 / 24;
            w.spawnParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 0, Math.cos(a), 0.05, Math.sin(a), 0.18);
        }
        sound(w, p, SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, 0.8f, 1.3f);
        sound(w, p, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.0f, 0.7f);
    }

    public static void fizzle(ServerWorld w, Vec3d p, Spell s) {
        w.spawnParticles(dust(s, 1.0f), p.x, p.y, p.z, 15, 0.2, 0.2, 0.2, 0.02);
        w.spawnParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 6, 0.1, 0.1, 0.1, 0.01);
    }

    // ================= colpito una creatura =================

    public static void hitEntity(ServerWorld w, SpellProjectileEntity proj, Entity target, Spell s) {
        if (!(target instanceof LivingEntity t)) return;
        Entity owner = proj.getOwner();
        Vec3d vel = proj.getVelocity();

        switch (s) {
            case EXPELLIARMUS -> {
                disarm(w, t, owner);
                push(t, vel, 0.6);
                hurt(w, proj, owner, t, 1f);
            }
            case STUPEFY -> {
                hurt(w, proj, owner, t, 3f);
                fx(t, StatusEffects.SLOWNESS, 80, 6);
                fx(t, StatusEffects.WEAKNESS, 80, 2);
                fx(t, StatusEffects.NAUSEA, 80, 0);
                push(t, vel, 1.0);
            }
            case WINGARDIUM_LEVIOSA -> {
                fx(t, StatusEffects.LEVITATION, 60, 0);
                fx(t, StatusEffects.SLOW_FALLING, 200, 0);
            }
            case LEVICORPUS -> {
                fx(t, StatusEffects.LEVITATION, 25, 5);
                fx(t, StatusEffects.SLOW_FALLING, 220, 0);
            }
            case PETRIFICUS_TOTALUS -> {
                fx(t, StatusEffects.SLOWNESS, 100, 10);
                fx(t, StatusEffects.MINING_FATIGUE, 100, 4);
                fx(t, StatusEffects.WEAKNESS, 100, 4);
                calmMob(t);
                w.spawnParticles(ParticleTypes.POOF, t.getX(), t.getBodyY(0.5), t.getZ(), 20, 0.3, 0.6, 0.3, 0.01);
            }
            case IMPEDIMENTA -> {
                fx(t, StatusEffects.SLOWNESS, 120, 3);
                push(t, vel, 0.4);
            }
            case INCARCEROUS -> {
                BlockPos p = t.getBlockPos();
                for (BlockPos q : new BlockPos[]{p, p.up()}) {
                    if (w.getBlockState(q).isAir()) w.setBlockState(q, Blocks.COBWEB.getDefaultState());
                }
                fx(t, StatusEffects.SLOWNESS, 80, 2);
            }
            case FLIPENDO -> {
                push(t, vel, 1.4);
                t.addVelocity(0, 0.5, 0);
                t.velocityModified = true;
            }
            case DEPULSO -> push(t, vel, 2.6);
            case RICTUSEMPRA -> {
                push(t, vel, 0.8);
                fx(t, StatusEffects.NAUSEA, 100, 0);
                hurt(w, proj, owner, t, 1f);
            }
            case SILENCIO -> {
                if (!(t instanceof PlayerEntity)) t.setSilent(true);
            }
            case OBLIVIATE -> {
                calmMob(t);
                fx(t, StatusEffects.BLINDNESS, 100, 0);
                fx(t, StatusEffects.SLOWNESS, 60, 1);
            }
            case INCENDIO -> {
                t.setOnFireFor(6);
                hurt(w, proj, owner, t, 4f);
            }
            case AGUAMENTI -> {
                t.extinguish();
                push(t, vel, 0.5);
                w.spawnParticles(ParticleTypes.SPLASH, t.getX(), t.getBodyY(0.5), t.getZ(), 40, 0.3, 0.5, 0.3, 0.1);
            }
            case GLACIUS -> {
                t.setFrozenTicks(Math.max(t.getFrozenTicks(), 300));
                fx(t, StatusEffects.SLOWNESS, 100, 4);
                hurt(w, proj, owner, t, 2f);
            }
            case REDUCTO -> {
                hurt(w, proj, owner, t, 7f);
                push(t, vel, 1.2);
            }
            case DIFFINDO -> hurt(w, proj, owner, t, 5f);
            case SECTUMSEMPRA -> {
                hurt(w, proj, owner, t, 8f);
                fx(t, StatusEffects.WITHER, 100, 1);
                w.spawnParticles(new DustParticleEffect(new Vector3f(0.6f, 0f, 0f), 1.2f),
                        t.getX(), t.getBodyY(0.5), t.getZ(), 30, 0.3, 0.5, 0.3, 0.05);
            }
            case CRUCIO -> {
                hurt(w, proj, owner, t, 2f);
                fx(t, StatusEffects.WITHER, 100, 1);
                fx(t, StatusEffects.SLOWNESS, 100, 2);
                fx(t, StatusEffects.NAUSEA, 100, 0);
            }
            case AVADA_KEDAVRA -> {
                float amount = t instanceof WitherEntity ? 40f : t.getMaxHealth() * 10f + 1000f;
                hurt(w, proj, owner, t, amount);
                w.spawnParticles(ParticleTypes.SOUL, t.getX(), t.getBodyY(0.5), t.getZ(), 25, 0.3, 0.6, 0.3, 0.05);
            }
            case TABULA_MORTEM -> markForDeath(w, t, owner);
            default -> {}
        }
    }

    private static void disarm(ServerWorld w, LivingEntity t, Entity owner) {
        ItemStack held = t.getMainHandStack();
        if (held.isEmpty()) return;
        t.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        ItemEntity drop = new ItemEntity(w, t.getX(), t.getEyeY(), t.getZ(), held);
        if (owner != null) {
            Vec3d v = owner.getPos().subtract(t.getPos()).normalize().multiply(0.45);
            drop.setVelocity(v.x, 0.35, v.z);
        }
        drop.setPickupDelay(30);
        w.spawnEntity(drop);
    }

    // ================= colpito un blocco =================

    public static void hitBlock(ServerWorld w, SpellProjectileEntity proj, BlockHitResult hit, Spell s) {
        BlockPos pos = hit.getBlockPos();
        BlockPos side = pos.offset(hit.getSide());
        BlockState state = w.getBlockState(pos);
        Entity owner = proj.getOwner();

        switch (s) {
            case INCENDIO -> {
                if (w.isAir(side) && AbstractFireBlock.canPlaceAt(w, side, proj.getHorizontalFacing())) {
                    w.setBlockState(side, AbstractFireBlock.getState(w, side));
                }
            }
            case AGUAMENTI -> {
                if (w.getDimension().ultrawarm()) {
                    Vec3d c = Vec3d.ofCenter(side);
                    w.spawnParticles(ParticleTypes.CLOUD, c.x, c.y, c.z, 20, 0.3, 0.3, 0.3, 0.02);
                    sound(w, c, SoundEvents.BLOCK_FIRE_EXTINGUISH, 1f, 1f);
                } else {
                    BlockState there = w.getBlockState(side);
                    if (there.isAir() || there.isReplaceable()) w.setBlockState(side, Blocks.WATER.getDefaultState());
                }
            }
            case GLACIUS -> freezeArea(w, side, 3);
            case REDUCTO -> breakIfSoft(w, pos, state, owner, 5f);
            case DIFFINDO -> breakIfSoft(w, pos, state, owner, 1f);
            case ALOHOMORA -> setOpen(w, pos, state, owner, true);
            case COLLOPORTUS -> setOpen(w, pos, state, owner, false);
            default -> {}
        }
    }

    private static void breakIfSoft(ServerWorld w, BlockPos pos, BlockState state, Entity owner, float maxHardness) {
        float hardness = state.getHardness(w, pos);
        if (!state.isAir() && hardness >= 0 && hardness <= maxHardness) {
            w.breakBlock(pos, true, owner);
        }
    }

    private static void setOpen(ServerWorld w, BlockPos pos, BlockState state, Entity owner, boolean open) {
        if (state.getBlock() instanceof DoorBlock door) {
            door.setOpen(owner, w, state, pos, open);
        } else if (state.contains(Properties.OPEN) && state.get(Properties.OPEN) != open) {
            w.setBlockState(pos, state.with(Properties.OPEN, open), Block.NOTIFY_LISTENERS | Block.REDRAW_ON_MAIN_THREAD);
            w.playSound(null, pos, open ? SoundEvents.BLOCK_WOODEN_TRAPDOOR_OPEN : SoundEvents.BLOCK_WOODEN_TRAPDOOR_CLOSE,
                    SoundCategory.BLOCKS, 1f, 1f);
        }
    }

    private static void freezeArea(ServerWorld w, BlockPos center, int r) {
        for (BlockPos q : BlockPos.iterate(center.add(-r, -r, -r), center.add(r, r, r))) {
            FluidState fluid = w.getFluidState(q);
            if (!fluid.isStill()) continue;
            if (fluid.isIn(FluidTags.WATER) && w.getBlockState(q).isOf(Blocks.WATER)) {
                w.setBlockState(q, Blocks.ICE.getDefaultState());
            } else if (fluid.isIn(FluidTags.LAVA) && w.getBlockState(q).isOf(Blocks.LAVA)) {
                w.setBlockState(q, Blocks.OBSIDIAN.getDefaultState());
            }
        }
        Vec3d c = Vec3d.ofCenter(center);
        w.spawnParticles(ParticleTypes.SNOWFLAKE, c.x, c.y, c.z, 60, r * 0.5, 0.5, r * 0.5, 0.02);
        sound(w, c, SoundEvents.BLOCK_GLASS_PLACE, 1f, 0.6f);
    }

    // ================= effetti nel punto d'impatto =================

    public static void hitAny(ServerWorld w, SpellProjectileEntity proj, Vec3d p, Spell s) {
        switch (s) {
            case CONFRINGO -> w.createExplosion(proj, p.x, p.y, p.z, 2.5f, true, World.ExplosionSourceType.MOB);
            case BOMBARDA -> w.createExplosion(proj, p.x, p.y, p.z, 3.5f, World.ExplosionSourceType.MOB);
            case TABULA_MORTEM -> {
                Entity owner = proj.getOwner();
                for (LivingEntity victim : w.getEntitiesByClass(LivingEntity.class, new Box(p, p).expand(12),
                        x -> x instanceof Monster && x.isAlive())) {
                    markForDeath(w, victim, owner);
                }
                w.spawnParticles(ParticleTypes.SCULK_SOUL, p.x, p.y, p.z, 40, 1.5, 1.0, 1.5, 0.03);
                sound(w, p, SoundEvents.BLOCK_BELL_USE, 1.5f, 0.5f);
                sound(w, p, SoundEvents.PARTICLE_SOUL_ESCAPE, 1.5f, 0.7f);
            }
            default -> {}
        }
    }

    /**
     * TABULA MORTEM — "la Tavola della Morte".
     * Il nome della vittima viene "scritto" su una lavagna di pietra nera che compare sopra la sua testa:
     * resta segnata (si illumina attraverso i muri) e la vita le scivola via. Chi lancia l'incantesimo
     * assorbe un po' di quella vita.
     */
    private static void markForDeath(ServerWorld w, LivingEntity t, Entity owner) {
        if (t == owner) return;
        fx(t, StatusEffects.GLOWING, 200, 0);
        fx(t, StatusEffects.WITHER, 200, 1);
        fx(t, StatusEffects.WEAKNESS, 200, 1);

        // la lavagna di pietra sopra la testa
        double y = t.getY() + t.getHeight() + 0.5;
        DustParticleEffect slate = new DustParticleEffect(new Vector3f(0.12f, 0.10f, 0.14f), 1.0f);
        for (double dx = -0.4; dx <= 0.401; dx += 0.1) {
            for (double dy = 0; dy <= 0.601; dy += 0.1) {
                w.spawnParticles(slate, t.getX() + dx, y + dy, t.getZ(), 1, 0, 0, 0, 0);
            }
        }
        // le lettere del nome, viola
        w.spawnParticles(new DustParticleEffect(new Vector3f(0.65f, 0.25f, 0.95f), 0.6f),
                t.getX(), y + 0.3, t.getZ(), 10, 0.25, 0.18, 0.0, 0);
        w.spawnParticles(ParticleTypes.SOUL, t.getX(), y, t.getZ(), 4, 0.2, 0.2, 0.2, 0.02);

        if (owner instanceof LivingEntity caster) {
            caster.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 60, 0));
        }
    }

    // ================= incantesimi su se stessi =================

    public static void castSelf(ServerWorld w, PlayerEntity user, Spell s) {
        Vec3d c = user.getPos().add(0, 1.0, 0);
        switch (s) {
            case LUMOS -> {
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 20 * 120, 0, false, false, true));
                ring(w, c, ParticleTypes.END_ROD, 48, 0.35);
                w.spawnParticles(dust(s, 1.5f), c.x, c.y + 0.6, c.z, 30, 0.4, 0.4, 0.4, 0.05);
                sound(w, c, SoundEvents.BLOCK_BEACON_ACTIVATE, 1f, 1.6f);
            }
            case NOX -> {
                user.removeStatusEffect(StatusEffects.NIGHT_VISION);
                w.spawnParticles(ParticleTypes.SMOKE, c.x, c.y + 0.5, c.z, 20, 0.3, 0.3, 0.3, 0.01);
                sound(w, c, SoundEvents.BLOCK_CANDLE_EXTINGUISH, 1f, 1f);
            }
            case PROTEGO -> {
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 200, 2));
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 200, 2));
                sphere(w, c, s, 1.6, 140);
                w.spawnParticles(ParticleTypes.GLOW, c.x, c.y, c.z, 20, 0.8, 0.8, 0.8, 0.02);
                sound(w, c, SoundEvents.BLOCK_BEACON_POWER_SELECT, 1f, 1.4f);
            }
            case EPISKEY -> {
                user.heal(6f);
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 1));
                w.spawnParticles(ParticleTypes.HEART, c.x, c.y + 0.5, c.z, 8, 0.5, 0.5, 0.5, 0.05);
                sound(w, c, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1f, 1.8f);
            }
            case ACCIO -> accio(w, user);
            case ASCENDIO -> {
                user.addVelocity(0, 1.4, 0);
                user.velocityModified = true;
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 160, 0));
                ring(w, user.getPos(), ParticleTypes.CLOUD, 32, 0.25);
                sound(w, c, SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH, 1f, 0.8f);
            }
            case REPARO -> reparo(w, user);
            case FINITE_INCANTATEM -> {
                for (StatusEffectInstance inst : new ArrayList<>(user.getStatusEffects())) {
                    if (inst.getEffectType().getCategory() == StatusEffectCategory.HARMFUL) {
                        user.removeStatusEffect(inst.getEffectType());
                    }
                }
                user.extinguish();
                user.setFrozenTicks(0);
                sphere(w, c, s, 1.2, 80);
                sound(w, c, SoundEvents.BLOCK_BEACON_DEACTIVATE, 1f, 1.5f);
            }
            case EXPECTO_PATRONUM -> {
                for (LivingEntity m : w.getEntitiesByClass(LivingEntity.class, user.getBoundingBox().expand(14),
                        x -> x instanceof Monster && x.isAlive())) {
                    Vec3d away = m.getPos().subtract(user.getPos()).normalize();
                    m.takeKnockback(2.0, -away.x, -away.z);
                    fx(m, StatusEffects.WEAKNESS, 200, 1);
                    fx(m, StatusEffects.SLOWNESS, 100, 1);
                    calmMob(m);
                }
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 0));
                ring(w, c, ParticleTypes.END_ROD, 72, 0.6);
                ring(w, c.add(0, 0.5, 0), ParticleTypes.END_ROD, 72, 0.45);
                w.spawnParticles(dust(s, 1.8f), c.x, c.y, c.z, 80, 1.5, 1.0, 1.5, 0.05);
                sound(w, c, SoundEvents.BLOCK_BEACON_ACTIVATE, 1.2f, 0.8f);
                sound(w, c, SoundEvents.ENTITY_EVOKER_CAST_SPELL, 1f, 1.5f);
            }
            default -> {}
        }
    }

    private static void ring(ServerWorld w, Vec3d c, net.minecraft.particle.ParticleEffect type, int count, double speed) {
        for (int i = 0; i < count; i++) {
            double a = i * Math.PI * 2 / count;
            w.spawnParticles(type, c.x, c.y, c.z, 0, Math.cos(a), 0.04, Math.sin(a), speed);
        }
    }

    private static void sphere(ServerWorld w, Vec3d c, Spell s, double r, int n) {
        for (int i = 0; i < n; i++) {
            double y = 1 - (i / (double) (n - 1)) * 2;
            double rad = Math.sqrt(1 - y * y);
            double th = i * 2.399963;
            w.spawnParticles(dust(s, 1.0f), c.x + Math.cos(th) * rad * r, c.y + y * r,
                    c.z + Math.sin(th) * rad * r, 1, 0, 0, 0, 0);
        }
    }

    private static void accio(ServerWorld w, PlayerEntity user) {
        Vec3d dest = user.getPos().add(0, 0.5, 0);
        int count = 0;
        for (Entity e : w.getEntitiesByClass(Entity.class, user.getBoundingBox().expand(24),
                x -> x instanceof ItemEntity || x instanceof ExperienceOrbEntity)) {
            Vec3d from = e.getPos();
            for (int i = 0; i <= 12; i++) {
                Vec3d q = from.lerp(dest, i / 12.0);
                w.spawnParticles(ParticleTypes.PORTAL, q.x, q.y, q.z, 1, 0, 0, 0, 0);
            }
            e.refreshPositionAfterTeleport(dest);
            e.setVelocity(Vec3d.ZERO);
            if (e instanceof ItemEntity item) item.resetPickupDelay();
            count++;
        }
        if (count == 0) user.sendMessage(Text.literal("Niente da richiamare qui vicino").formatted(Formatting.GRAY), true);
        sound(w, dest, SoundEvents.ENTITY_ENDERMAN_TELEPORT, 0.6f, 1.6f);
    }

    private static void reparo(ServerWorld w, PlayerEntity user) {
        int fixed = 0;
        ItemStack off = user.getOffHandStack();
        if (off.isDamageable() && off.isDamaged()) {
            off.setDamage(Math.max(0, off.getDamage() - 250));
            fixed++;
        } else {
            for (ItemStack armor : user.getArmorItems()) {
                if (armor.isDamageable() && armor.isDamaged()) {
                    armor.setDamage(Math.max(0, armor.getDamage() - 120));
                    fixed++;
                }
            }
        }
        Vec3d c = user.getPos().add(0, 1, 0);
        if (fixed == 0) {
            user.sendMessage(Text.literal("Niente da riparare: metti un oggetto rovinato nell'altra mano")
                    .formatted(Formatting.GRAY), true);
        } else {
            w.spawnParticles(ParticleTypes.WAX_OFF, c.x, c.y, c.z, 25, 0.5, 0.5, 0.5, 0.1);
            sound(w, c, SoundEvents.BLOCK_ANVIL_USE, 0.6f, 1.6f);
        }
    }
}
