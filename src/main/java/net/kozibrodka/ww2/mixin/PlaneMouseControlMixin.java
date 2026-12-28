package net.kozibrodka.ww2.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kozibrodka.sdk_api.ingame.mod_SdkGuns;
import net.kozibrodka.sdk_api.utils.PlaneControlGui;
import net.kozibrodka.sdk_api.utils.SdkVehicle;
import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.entity.EntityPlaneNew;
import net.kozibrodka.ww2.gui.GuiPlaneController;
import net.kozibrodka.ww2.properties.PlaneTypeNew;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.player.ClientPlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(value = Minecraft.class)
public class PlaneMouseControlMixin {

    @Shadow
    public ClientPlayerEntity player;
    @Shadow
    public Screen currentScreen;
    @Shadow
    private static Minecraft INSTANCE;
    @Shadow
    public World world;


    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lorg/lwjgl/input/Keyboard;next()Z"))
    private void sdk_api_controls_tick(CallbackInfo ci) {
        if (player == null || player.dead) return;

        /// przenieś? - no jak skoro gui, nie
        if(mod_SdkGuns.usePlaneMouseControl && player.vehicle instanceof SdkVehicle vehicle && vehicle.getTypeE() == VehEnum.PLANE){
            if(currentScreen == null){
                INSTANCE.setScreen(new GuiPlaneController((EntityPlaneNew) vehicle, player));
            }
        }else if(currentScreen instanceof PlaneControlGui){
            INSTANCE.setScreen(null);
        }
    }
}
