package net.kozibrodka.ww2.mixin;

import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PlayerEntityRenderer.class, priority = 1500)
public  class PlayerEntityRendererMixin extends LivingEntityRenderer {
    @Shadow
    private BipedEntityModel armor2;

    public PlayerEntityRendererMixin(EntityModel model, float shadowRadius) {
        super(model, shadowRadius);
    }

    //TODO kamera roll z Planes...

//    @Inject(method = "render(Lnet/minecraft/entity/player/PlayerEntity;DDDFF)V", at = @At("HEAD"))
//    private void ww2$overrideLeggingsRiding(PlayerEntity player, double x, double y, double z, float yaw, float tickDelta, CallbackInfo ci) {
//        this.armor2.riding = player.hasVehicle();
//    }

//    @Inject(method = "render(Lnet/minecraft/entity/player/PlayerEntity;DDDFF)V", at = @At("HEAD"))
//    public void fixLeggings(PlayerEntity player, double e, double f, double g, float h, float par6, CallbackInfo ci) {
//            ItemStack stack = player.inventory.armor[1];
//            if (stack != null) {
//                if (stack.getItem() instanceof ArmorItem) {
//                    this.armor2.riding = this.model.riding;
//                }
//            }
//
//    }
}
