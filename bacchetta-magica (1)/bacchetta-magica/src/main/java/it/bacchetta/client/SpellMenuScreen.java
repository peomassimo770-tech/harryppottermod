package it.bacchetta.client;

import it.bacchetta.BacchettaMod;
import it.bacchetta.item.WandItem;
import it.bacchetta.spell.Spell;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class SpellMenuScreen extends Screen {
    private static final int COLS = 4;
    private static final int BTN_W = 112;
    private static final int BTN_H = 20;
    private static final int GAP = 4;

    private long shownUnlocked = -1;
    private int shownSelected = -1;

    public SpellMenuScreen() {
        super(Text.literal("Incantesimi"));
    }

    private ItemStack wand() {
        return client != null && client.player != null ? client.player.getMainHandStack() : ItemStack.EMPTY;
    }

    @Override
    protected void init() {
        ItemStack wand = wand();
        long unlocked = WandItem.getUnlocked(wand);
        Spell selected = WandItem.getSpell(wand);
        shownUnlocked = unlocked;
        shownSelected = selected.ordinal();

        Spell[] spells = Spell.values();
        int rows = (spells.length + COLS - 1) / COLS;
        int totalW = COLS * BTN_W + (COLS - 1) * GAP;
        int left = (width - totalW) / 2;
        int top = Math.max(36, (height - rows * (BTN_H + GAP)) / 2 + 12);

        for (int i = 0; i < spells.length; i++) {
            Spell s = spells[i];
            boolean isUnlocked = (unlocked & s.bit()) != 0;

            MutableText label;
            if (!isUnlocked) {
                label = Text.literal("✖ " + s.displayName).formatted(Formatting.DARK_GRAY);
            } else if (s == selected) {
                label = Text.literal("» " + s.displayName + " «").formatted(s.textColor, Formatting.BOLD);
            } else {
                label = Text.literal(s.displayName).formatted(s.textColor);
            }

            MutableText tip = Text.literal(s.displayName).formatted(s.textColor, Formatting.BOLD)
                    .append(Text.literal("\n" + s.description).formatted(Formatting.GRAY))
                    .append(Text.literal(s.projectile ? "\nLanciato" : "\nSu di te").formatted(Formatting.DARK_GRAY))
                    .append(isUnlocked
                            ? Text.literal("\nClicca per selezionare").formatted(Formatting.GREEN)
                            : Text.literal("\nClicca per sbloccare (1 livello)").formatted(Formatting.YELLOW));

            int x = left + (i % COLS) * (BTN_W + GAP);
            int y = top + (i / COLS) * (BTN_H + GAP);
            final int index = i;
            addDrawableChild(ButtonWidget.builder(label, b -> send(index))
                    .dimensions(x, y, BTN_W, BTN_H)
                    .tooltip(Tooltip.of(tip))
                    .build());
        }
    }

    private void send(int index) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(index);
        ClientPlayNetworking.send(BacchettaMod.SPELL_PACKET, buf);
    }

    @Override
    public void tick() {
        ItemStack wand = wand();
        if (!(wand.getItem() instanceof WandItem)) {
            close();
            return;
        }
        // il server ha aggiornato la bacchetta: ridisegno i pulsanti
        if (WandItem.getUnlocked(wand) != shownUnlocked || WandItem.getSpell(wand).ordinal() != shownSelected) {
            clearAndInit();
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (BacchettaClient.MENU_KEY != null && BacchettaClient.MENU_KEY.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("✦ Incantesimi ✦").formatted(Formatting.GOLD, Formatting.BOLD), width / 2, 10, 0xFFFFFF);
        int levels = client != null && client.player != null ? client.player.experienceLevel : 0;
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Livelli: " + levels + "   ·   Sbloccati: " + Long.bitCount(shownUnlocked)
                        + "/" + Spell.values().length), width / 2, 22, 0xA0FFA0);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
