package it.bacchetta;

import it.bacchetta.entity.SpellProjectileEntity;
import it.bacchetta.item.WandItem;
import it.bacchetta.spell.Spell;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public class BacchettaMod implements ModInitializer {
    public static final String MOD_ID = "bacchetta";
    public static final Identifier SPELL_PACKET = id("spell_action");

    public static final Item WAND = Registry.register(Registries.ITEM, id("wand"),
            new WandItem(new Item.Settings().maxCount(1).rarity(Rarity.EPIC)));

    public static final EntityType<SpellProjectileEntity> SPELL = Registry.register(Registries.ENTITY_TYPE, id("spell"),
            EntityType.Builder.<SpellProjectileEntity>create(SpellProjectileEntity::new, SpawnGroup.MISC)
                    .setDimensions(0.25f, 0.25f)
                    .maxTrackingRange(8)
                    .trackingTickInterval(2)
                    .build("spell"));

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> entries.add(WAND));

        // Il menu manda al server l'incantesimo cliccato: se è bloccato lo sblocca, poi lo seleziona
        ServerPlayNetworking.registerGlobalReceiver(SPELL_PACKET, (server, player, handler, buf, sender) -> {
            int index = buf.readVarInt();
            server.execute(() -> handleSpellAction(player, index));
        });
    }

    private static void handleSpellAction(ServerPlayerEntity player, int index) {
        if (index < 0 || index >= Spell.values().length) return;
        ItemStack stack = player.getMainHandStack();
        if (!(stack.getItem() instanceof WandItem)) return;
        Spell spell = Spell.values()[index];

        if (!WandItem.isUnlocked(stack, spell)) {
            if (!player.isCreative()) {
                if (player.experienceLevel < 1) {
                    player.sendMessage(Text.literal("Ti serve almeno 1 livello di esperienza").formatted(Formatting.RED), true);
                    return;
                }
                player.addExperienceLevels(-1);
            }
            WandItem.unlock(stack, spell);
            player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.8f, 1.5f);
            player.sendMessage(Text.literal("Sbloccato: ")
                    .append(Text.literal(spell.displayName).formatted(spell.textColor, Formatting.BOLD)), true);
        }
        WandItem.setSpell(stack, spell);
    }
}
