package de.fakeitem.mixin;

import de.fakeitem.FakeItemClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbstractContainerScreen.class)
public class SlotMixin {
    // Aendert nur, was gezeichnet wird.
    @Redirect(method = "extractSlot", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/inventory/Slot;getItem()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack fakeitem$draw(Slot slot) {
        var player = Minecraft.getInstance().player;
        if (player != null && slot.container == player.getInventory() && slot.getContainerSlot() < 9) {
            ItemStack fake = FakeItemClient.at(slot.getContainerSlot());
            if (fake != null) return fake;
        }
        return slot.getItem();
    }
}
