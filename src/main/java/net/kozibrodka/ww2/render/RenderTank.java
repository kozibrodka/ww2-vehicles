package net.kozibrodka.ww2.render;

import net.kozibrodka.ww2.entity.EntityTank;
import net.kozibrodka.ww2.model.ModelTank;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

public class RenderTank extends EntityRenderer {

    public RenderTank() {
        this.shadowRadius = 0.5F; //TODO zagadka CIENIA!!!
    }

    public void doRenderTank(EntityTank tank, double d, double d1, double d2, float f, float f1) {
        if(tank.automobile == null){return;}
        GL11.glPushMatrix();
        float f2 = tank.prevPitch + (tank.pitch - tank.prevPitch) * f1;

        GL11.glTranslatef((float)d, (float)d1 - tank.standingEyeHeight + tank.renderPivotY, (float)d2); /// Pivot Rotacji Modelu
        GL11.glRotatef(180F - f, 0.0F, 1.0F, 0.0F); /// Rotacja Yaw
        GL11.glRotatef(-f2, 0.0F, 0.0F, 1.0F);  /// Rotacja Pitch

        GL11.glTranslatef(tank.automobile.renderXoffset, -tank.renderPivotY + tank.automobile.renderYoffset, tank.automobile.renderZoffset); /// Koreka X/Z oraz Cofnięcie PivotY po rotacji

        bindTexture("/assets/ww2/stationapi/textures/mob/tank/" + tank.automobile.textures[tank.camoIndex] + ".png");

        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glScalef(tank.automobile.renderXScale, tank.automobile.renderYScale, tank.automobile.renderZScale); /// SKALA (default=1.0F)
        
        ModelTank modVehicle = tank.automobile.model_tank;
        modVehicle.render(0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F, tank); //TODO co to jest to .0625 skala?

        /// MARTWY KOD DLA machine-gun obsługiwanego przez pasażera... START
//        float gunYaw = 90.0F;
//        float gunPitch = 0.0F;
//        GL11.glPushMatrix();
//        if(modVehicle.gunModel.length > 0) { // && tank.data.guns[1] != null
//            EntityPassengerSeat[] arr$ = tank.seats; ///To jest dodatkowy render KMa ...
//            int len$ = arr$.length;
//
//            for(int i$ = 0; i$ < len$; ++i$) {
//                EntityPassengerSeat seat = arr$[i$];
//                if(seat.gunnerID == 1 && seat.passenger != null) {
//                    gunYaw = -seat.passenger.yaw - f + 90.0F;
//                    gunPitch = seat.passenger.pitch - tank.axes.getPitch();
//                }
//            }
//
//            while(gunYaw > 90.0F) { /// co tu sie odjebało? jakies outdated wartości moje są inne [-180, 180]
//                gunYaw -= 360.0F;       /// GDybym aplikował w przyszłości wartości do zmiany na pewno.
//            }
//
//            while(gunYaw <= -270.0F) {
//                gunYaw += 360.0F;
//            }
//
//            if(gunYaw > tank.automobile.gunYawMax - 90.0F) {
//                gunYaw = tank.automobile.gunYawMax - 90.0F;
//            }
//
//            if(gunYaw < tank.automobile.gunYawMin - 90.0F) {
//                gunYaw = tank.automobile.gunYawMin - 90.0F;
//            }
//
//            if(gunPitch < tank.automobile.bottomViewLimit) {
//                gunPitch = tank.automobile.bottomViewLimit;
//            }
//
//            if(gunPitch > tank.automobile.topViewLimit) {
//                gunPitch = tank.automobile.topViewLimit;
//            }
//
//            GL11.glTranslatef(modVehicle.gunModel[0].rotationPointX / 16.0F, modVehicle.gunModel[0].rotationPointY / 16.0F, modVehicle.gunModel[0].rotationPointZ / 16.0F);
//            GL11.glRotatef(180.0F + gunYaw, 0.0F, 1.0F, 0.0F);
//            GL11.glTranslatef(-modVehicle.gunModel[0].rotationPointX / 16.0F, -modVehicle.gunModel[0].rotationPointY / 16.0F, -modVehicle.gunModel[0].rotationPointZ / 16.0F);
//
//        }
//        GL11.glPopMatrix();
        /// MARTWY KOD DLA machine-gun obsługiwanego przez pasażera... STOP

        if(modVehicle.barrelModel.length > 0 && tank.automobile.hasTurret) {
            float cannonYaw = tank.gunYaw;
            float cannonPitch = tank.gunPitch;
            float pivotX = modVehicle.turretModel[0].rotationPointX / 16.0F; /// bez zabezpieczenia gdyby turretModel[0] był pusty
            float pivotY = modVehicle.turretModel[0].rotationPointY / 16.0F;
            float pivotZ = modVehicle.turretModel[0].rotationPointZ / 16.0F;

            GL11.glTranslatef(pivotX, pivotY, pivotZ);
            GL11.glRotatef(180.0F - cannonYaw, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(-pivotX, -pivotY, -pivotZ);
            modVehicle.renderTurret(0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F, tank, cannonYaw, cannonPitch);
        }

        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }

    @Override
    public void render(Entity entity, double d, double d1, double d2, float f, float f1) {
        this.doRenderTank((EntityTank)entity, d, d1, d2, f, f1);
    }
}
