package de.fakeitem;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class FakeItemClient implements ClientModInitializer {
    // Nur ein Bild: liegt nie im echten Inventar.
    private static ItemStack fake = null;
    private static int slot = 0;

    /** Das Fake-Item fuer diesen Hotbar-Platz, sonst null. Nur im Einzelspieler. */
    public static ItemStack at(int index) {
        Minecraft mc = Minecraft.getInstance();
        if (fake == null || mc.player == null || !mc.hasSingleplayerServer()) return null;
        if (index != slot || !mc.player.getInventory().getItem(index).isEmpty()) return null;
        return fake;
    }

    @Override
    public void onInitializeClient() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,
            Identifier.fromNamespaceAndPath("fakeitem", "hotbar"), (graphics, delta) -> {
                ItemStack stack = at(slot);
                if (stack != null) graphics.item(stack,
                    graphics.guiWidth() / 2 - 88 + slot * 20, graphics.guiHeight() - 19);
            });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(
            ClientCommands.literal("fakeitem")
                .executes(c -> off(c.getSource()))
                .then(ClientCommands.literal("off").executes(c -> off(c.getSource())))
                .then(ClientCommands.argument("item", IdentifierArgument.id())
                    .suggests((c, b) -> SharedSuggestionProvider.suggestResource(BuiltInRegistries.ITEM.keySet(), b))
                    .executes(c -> show(c.getSource(), c.getArgument("item", Identifier.class))))));
    }

    private static int off(FabricClientCommandSource source) {
        fake = null;
        source.sendFeedback(Component.literal("Fake-Item aus"));
        return 1;
    }

    private static int show(FabricClientCommandSource source, Identifier id) {
        Minecraft mc = Minecraft.getInstance();
        var item = BuiltInRegistries.ITEM.getOptional(id);
        if (!mc.hasSingleplayerServer()) {
            source.sendError(Component.literal("Geht nur in deiner eigenen Welt."));
            return 0;
        }
        int selected = mc.player.getInventory().getSelectedSlot();
        if (item.isEmpty() || !mc.player.getInventory().getItem(selected).isEmpty()) {
            source.sendError(Component.literal("Item unbekannt oder dein Hotbar-Platz ist nicht leer."));
            return 0;
        }
        fake = new ItemStack(item.get());
        slot = selected;
        source.sendFeedback(Component.literal("Fake-Item an: " + id));
        return 1;
    }
}
