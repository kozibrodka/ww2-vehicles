package net.kozibrodka.ww2.render;

import net.kozibrodka.ww2.entity.EntityPassengerSeat;
import net.kozibrodka.ww2.entity.EntityTank;
import net.kozibrodka.ww2.model.ModelTank;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;

public class RenderTank extends EntityRenderer {

    public RenderTank() {
        this.shadowRadius = 0.5F; //TODO zagadka CIENIA!!!
    }

    public void doRenderTank(EntityTank tank, double d, double d1, double d2, float f, float f1) {
        if(tank.automobile == null){return;}
        GL11.glPushMatrix();
        float f2 = tank.prevPitch + (tank.pitch - tank.prevPitch) * f1;
        GL11.glTranslatef((float)d, (float)d1, (float)d2);
        GL11.glRotatef(180F - f, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-f2, 0.0F, 0.0F, 1.0F);

        /// przesunięcie samego rendera.
        GL11.glTranslatef(tank.automobile.renderXoffset, tank.automobile.renderYoffset, tank.automobile.renderZoffset);

        bindTexture("/assets/ww2/stationapi/textures/mob/tank/" + tank.automobile.texture);
        ModelTank modVehicle = tank.automobile.model_tank;
//        if(modVehicle != null) {
            modVehicle.render(0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F, tank); //TODO co to jest to .0625 skala?
//        }

        float gunYaw = 90.0F;
        float gunPitch = 0.0F;
        GL11.glPushMatrix();
        if(modVehicle.gunModel.length > 0) { // && tank.data.guns[1] != null
            EntityPassengerSeat[] arr$ = tank.seats; ///To jest dodatkowy render KMa ...
            int len$ = arr$.length;

            for(int i$ = 0; i$ < len$; ++i$) {
//                EntityPassengerSeat seat = arr$[i$];
//                if(seat.gunnerID == 1 && seat.passenger != null) {
//                    gunYaw = -seat.passenger.yaw - f + 90.0F;
//                    gunPitch = seat.passenger.pitch - tank.axes.getPitch();
//                }
            }

            while(gunYaw > 90.0F) {
                gunYaw -= 360.0F;
            }

            while(gunYaw <= -270.0F) {
                gunYaw += 360.0F;
            }

            if(gunYaw > tank.automobile.gunYawMax - 90.0F) {
                gunYaw = tank.automobile.gunYawMax - 90.0F;
            }

            if(gunYaw < tank.automobile.gunYawMin - 90.0F) {
                gunYaw = tank.automobile.gunYawMin - 90.0F;
            }

            if(gunPitch < tank.automobile.bottomViewLimit) {
                gunPitch = tank.automobile.bottomViewLimit;
            }

            if(gunPitch > tank.automobile.topViewLimit) {
                gunPitch = tank.automobile.topViewLimit;
            }

            GL11.glTranslatef(modVehicle.gunModel[0].rotationPointX / 16.0F, modVehicle.gunModel[0].rotationPointY / 16.0F, modVehicle.gunModel[0].rotationPointZ / 16.0F);
            GL11.glRotatef(180.0F + gunYaw, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(-modVehicle.gunModel[0].rotationPointX / 16.0F, -modVehicle.gunModel[0].rotationPointY / 16.0F, -modVehicle.gunModel[0].rotationPointZ / 16.0F);

        }

        GL11.glPopMatrix();
        if(modVehicle.barrelModel.length > 0 && tank.automobile.hasTurret) {
            gunYaw = tank.gunYaw;
            gunPitch = tank.gunPitch;
            GL11.glTranslatef(modVehicle.turretModel[0].rotationPointX / 16.0F, modVehicle.turretModel[0].rotationPointY / 16.0F, modVehicle.turretModel[0].rotationPointZ / 16.0F);
            GL11.glRotatef(180.0F - gunYaw, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(-modVehicle.turretModel[0].rotationPointX / 16.0F, -modVehicle.turretModel[0].rotationPointY / 16.0F, -modVehicle.turretModel[0].rotationPointZ / 16.0F);
            modVehicle.renderTurret(0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F, tank, gunYaw, gunPitch);
        }

        GL11.glPopMatrix();
    }

    @Override
    public void render(Entity entity, double d, double d1, double d2, float f, float f1) {
        this.doRenderTank((EntityTank)entity, d, d1, d2, f, f1);
    }
}
