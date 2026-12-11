package it.bacchetta.client;

import it.bacchetta.BacchettaMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.EmptyEntityRenderer;

public class BacchettaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // L'incantesimo è fatto solo di particelle: nessun modello da disegnare.
        EntityRendererRegistry.register(BacchettaMod.SPELL, EmptyEntityRenderer::new);
    }
}
