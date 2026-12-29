package net.kozibrodka.ww2.mixin.plane_control;

import net.kozibrodka.ww2.entity.EntityPlaneNew;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererCameraMixin {

    @Shadow
    private Minecraft client;

    @Inject(
            method = "applyCameraTransform", /// Zaczynam liczyć dopiero od trzeciego wywołania "debugCamera"
            slice = @Slice(
                    from = @At(
                            value = "FIELD",
                            target = "Lnet/minecraft/client/option/GameOptions;debugCamera:Z",
                            ordinal = 2
                    )
            ),
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V",
                    ordinal = 0
            )
    )
    private void addRotateCameraRoll(float tickDelta, CallbackInfo ci) {
        if (client.player != null && client.player.vehicle instanceof EntityPlaneNew plane) {
//            GL11.glRotatef(plane.rotationRoll, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(plane.prevRotationRoll + (plane.rotationRoll - plane.prevRotationRoll) * tickDelta, 0.0F, 0.0F, 1.0F);
        }
    }

}
