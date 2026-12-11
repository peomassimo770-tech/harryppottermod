package it.bacchetta.entity;

import it.bacchetta.BacchettaMod;
import it.bacchetta.spell.Spell;
import it.bacchetta.spell.SpellEffects;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.DustColorTransitionParticleEffect;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Vector3f;

public class SpellProjectileEntity extends ThrownEntity {
    private static final TrackedData<Integer> SPELL =
            DataTracker.registerData(SpellProjectileEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final int MAX_AGE = 80;
    private static final DustParticleEffect CORE = new DustParticleEffect(new Vector3f(1f, 1f, 1f), 0.9f);

    public SpellProjectileEntity(EntityType<? extends SpellProjectileEntity> type, World world) {
        super(type, world);
    }

    public SpellProjectileEntity(World world, LivingEntity owner, Spell spell) {
        super(BacchettaMod.SPELL, owner, world);
        setSpell(spell);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(SPELL, 0);
    }

    public Spell getSpell() {
        return Spell.byIndex(this.dataTracker.get(SPELL));
    }

    public void setSpell(Spell spell) {
        this.dataTracker.set(SPELL, spell.ordinal());
    }

    @Override
    protected float getGravity() {
        return 0f; // gli incantesimi volano dritti
    }

    @Override
    public void tick() {
        super.tick();
        World world = getWorld();
        if (world.isClient) {
            spawnTrail(world);
        } else if (this.age > MAX_AGE) {
            SpellEffects.fizzle((ServerWorld) world, getPos(), getSpell());
            discard();
        }
    }

    /** Scia: nucleo bianco luminoso + doppia elica colorata + scintille. */
    private void spawnTrail(World world) {
        Spell spell = getSpell();
        double hy = getHeight() / 2.0;
        double dx = getX() - prevX, dy = getY() - prevY, dz = getZ() - prevZ;

        Vec3d dir = new Vec3d(dx, dy, dz);
        if (dir.lengthSquared() < 1.0E-6) dir = getVelocity();
        dir = dir.normalize();
        Vec3d p1 = dir.crossProduct(new Vec3d(0, 1, 0));
        if (p1.lengthSquared() < 1.0E-4) p1 = dir.crossProduct(new Vec3d(1, 0, 0));
        p1 = p1.normalize();
        Vec3d p2 = dir.crossProduct(p1).normalize();

        DustColorTransitionParticleEffect trail =
                new DustColorTransitionParticleEffect(spell.color1, spell.color2, 1.1f);
        DustParticleEffect glow = new DustParticleEffect(spell.color1, 1.6f);

        int steps = 10;
        for (int i = 0; i < steps; i++) {
            double t = i / (double) steps;
            double x = prevX + dx * t;
            double y = prevY + dy * t + hy;
            double z = prevZ + dz * t;

            world.addParticle(CORE, x, y, z, 0, 0, 0);
            if (i % 2 == 0) world.addParticle(glow, x, y, z, 0, 0, 0);

            double a = (this.age + t) * 1.7;
            Vec3d off = p1.multiply(Math.cos(a) * 0.16).add(p2.multiply(Math.sin(a) * 0.16));
            world.addParticle(trail, x + off.x, y + off.y, z + off.z, 0, 0, 0);
            world.addParticle(trail, x - off.x, y - off.y, z - off.z, 0, 0, 0);
        }

        if (this.random.nextInt(2) == 0) {
            world.addParticle(spell.spark, getX(), getY() + hy, getZ(),
                    (this.random.nextDouble() - 0.5) * 0.08,
                    (this.random.nextDouble() - 0.5) * 0.08,
                    (this.random.nextDouble() - 0.5) * 0.08);
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult hit) {
        super.onEntityHit(hit);
        if (getWorld() instanceof ServerWorld sw) {
            SpellEffects.hitEntity(sw, this, hit.getEntity(), getSpell());
        }
    }

    @Override
    protected void onBlockHit(BlockHitResult hit) {
        super.onBlockHit(hit);
        if (getWorld() instanceof ServerWorld sw) {
            SpellEffects.hitBlock(sw, this, hit, getSpell());
        }
    }

    @Override
    protected void onCollision(HitResult hit) {
        super.onCollision(hit);
        if (getWorld() instanceof ServerWorld sw) {
            SpellEffects.hitAny(sw, this, hit.getPos(), getSpell());
            SpellEffects.impactBurst(sw, hit.getPos(), getSpell());
            discard();
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("Spell", getSpell().ordinal());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        setSpell(Spell.byIndex(nbt.getInt("Spell")));
    }
}
