package it.bacchetta;

import it.bacchetta.entity.SpellProjectileEntity;
import it.bacchetta.item.WandItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public class BacchettaMod implements ModInitializer {
    public static final String MOD_ID = "bacchetta";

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
    }
}
