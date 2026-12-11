package it.bacchetta.item;

import it.bacchetta.entity.SpellProjectileEntity;
import it.bacchetta.spell.Spell;
import it.bacchetta.spell.SpellEffects;
import java.util.List;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Arm;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class WandItem extends Item {
    private static final String NBT_SPELL = "Spell";
    private static final String NBT_UNLOCKED = "Unlocked";

    public WandItem(Settings settings) {
        super(settings);
    }

    // ---------- dati salvati sulla bacchetta ----------
    public static Spell getSpell(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        return Spell.byIndex(nbt == null ? 0 : nbt.getInt(NBT_SPELL));
    }

    public static void setSpell(ItemStack stack, Spell spell) {
        stack.getOrCreateNbt().putInt(NBT_SPELL, spell.ordinal());
    }

    public static long getUnlocked(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        return nbt == null ? 0L : nbt.getLong(NBT_UNLOCKED);
    }

    public static boolean isUnlocked(ItemStack stack, Spell spell) {
        return (getUnlocked(stack) & spell.bit()) != 0;
    }

    public static void unlock(ItemStack stack, Spell spell) {
        stack.getOrCreateNbt().putLong(NBT_UNLOCKED, getUnlocked(stack) | spell.bit());
    }

    private static Spell nextUnlocked(ItemStack stack, Spell from) {
        for (int i = 1; i <= Spell.values().length; i++) {
            Spell s = Spell.byIndex(from.ordinal() + i);
            if (isUnlocked(stack, s)) return s;
        }
        return null;
    }

    private static Text openMenuHint() {
        return Text.literal("Nessun incantesimo pronto: premi ")
                .append(Text.keybind("key.bacchetta.menu").formatted(Formatting.YELLOW))
                .append(" per aprire il menu").formatted(Formatting.GRAY);
    }

    /** Posizione approssimativa della punta della bacchetta. */
    public static Vec3d tipPos(PlayerEntity user, Hand hand) {
        Vec3d look = user.getRotationVec(1f);
        Vec3d right = look.crossProduct(new Vec3d(0, 1, 0)).normalize();
        boolean rightHand = (hand == Hand.MAIN_HAND) == (user.getMainArm() == Arm.RIGHT);
        double side = rightHand ? 0.35 : -0.35;
        return user.getEyePos().add(look.multiply(0.9)).add(right.multiply(side)).add(0, -0.25, 0);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        // Shift + click destro: passa al prossimo incantesimo sbloccato
        if (user.isSneaking()) {
            if (!world.isClient) {
                Spell next = nextUnlocked(stack, getSpell(stack));
                if (next == null) {
                    user.sendMessage(openMenuHint(), true);
                } else {
                    setSpell(stack, next);
                    user.sendMessage(Text.literal("Incantesimo: ")
                            .append(Text.literal(next.displayName).formatted(next.textColor, Formatting.BOLD)), true);
                    world.playSound(null, user.getX(), user.getY(), user.getZ(),
                            SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 0.8f, 1.4f);
                }
            }
            return TypedActionResult.success(stack, world.isClient());
        }

        Spell spell = getSpell(stack);
        if (!isUnlocked(stack, spell)) {
            if (!world.isClient) user.sendMessage(openMenuHint(), true);
            return TypedActionResult.fail(stack);
        }

        if (world instanceof ServerWorld sw) {
            Vec3d tip = tipPos(user, hand);
            if (spell.projectile) {
                SpellProjectileEntity p = new SpellProjectileEntity(sw, user, spell);
                p.setPosition(tip.x, tip.y, tip.z);
                p.setVelocity(user, user.getPitch(), user.getYaw(), 0f, 2.2f, 0.2f);
                sw.spawnEntity(p);
                sw.playSound(null, user.getX(), user.getEyeY(), user.getZ(),
                        SoundEvents.ENTITY_ILLUSIONER_CAST_SPELL, SoundCategory.PLAYERS,
                        1f, 1.2f + sw.random.nextFloat() * 0.3f);
            } else {
                SpellEffects.castSelf(sw, user, spell);
            }
            SpellEffects.castFlash(sw, tip, spell);
            user.getItemCooldownManager().set(this, spell.cooldown);
        }
        return TypedActionResult.success(stack, world.isClient());
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (world.isClient && selected && entity instanceof PlayerEntity p && world.random.nextInt(3) == 0) {
            Spell s = getSpell(stack);
            if (!isUnlocked(stack, s)) return;
            Vec3d tip = tipPos(p, Hand.MAIN_HAND);
            world.addParticle(new DustParticleEffect(s.color1, 0.45f), tip.x, tip.y, tip.z, 0, 0.01, 0);
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
        Spell s = getSpell(stack);
        if (isUnlocked(stack, s)) {
            tooltip.add(Text.literal("Incantesimo: ").formatted(Formatting.GRAY)
                    .append(Text.literal(s.displayName).formatted(s.textColor)));
        }
        tooltip.add(Text.literal("Sbloccati: " + Long.bitCount(getUnlocked(stack)) + "/" + Spell.values().length)
                .formatted(Formatting.GRAY));
        tooltip.add(Text.literal("Menu: ").append(Text.keybind("key.bacchetta.menu"))
                .append("  ·  Shift + click destro: cambia").formatted(Formatting.DARK_GRAY, Formatting.ITALIC));
    }
}
