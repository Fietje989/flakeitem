package de.fakeitem.mixin;

import de.fakeitem.FakeItemClient;
import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FirstPersonHandsAndItems.class)
public class HandItemMixin {
    @Redirect(method = "tick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/player/LocalPlayer;getMainHandItem()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack fakeitem$swap(LocalPlayer player) {
        ItemStack fake = FakeItemClient.at(player.getInventory().getSelectedSlot());
        return fake != null ? fake : player.getMainHandItem();
    }
}
