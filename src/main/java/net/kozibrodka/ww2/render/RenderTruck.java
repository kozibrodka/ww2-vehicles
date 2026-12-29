package net.kozibrodka.ww2.render;

import net.kozibrodka.ww2.entity.EntityTruck;
import net.kozibrodka.ww2.model.ModelTruck;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

public class RenderTruck extends EntityRenderer {

    public RenderTruck() {
        this.shadowRadius = 0.5F;
    }

    public void doRenderTruck(EntityTruck truck, double d, double d1, double d2, float f, float f1) {
        if(truck.automobile == null){return;}
        GL11.glPushMatrix();
        float f2 = truck.prevPitch + (truck.pitch - truck.prevPitch) * f1;

        GL11.glTranslatef((float)d, (float)d1 - truck.standingEyeHeight + truck.renderPivotY, (float)d2); /// Pivot Rotacji Modelu
        GL11.glRotatef(180F - f, 0.0F, 1.0F, 0.0F); /// Rotacja Yaw
        GL11.glRotatef(-f2, 0.0F, 0.0F, 1.0F);  /// Rotacja Pitch

        GL11.glTranslatef(truck.automobile.renderXoffset, -truck.renderPivotY + truck.automobile.renderYoffset, truck.automobile.renderZoffset); /// Koreka X/Z oraz Cofnięcie PivotY po rotacji
        
        this.bindTexture("/assets/ww2/stationapi/textures/mob/truck/" + truck.automobile.textures[truck.camoIndex] + ".png");
        
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glScalef(truck.automobile.renderXScale, truck.automobile.renderYScale, truck.automobile.renderZScale); /// SKALA (default=1.0F)
        ModelTruck modVehicle = truck.automobile.model_car;
        modVehicle.render(0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F, truck);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }

    @Override
    public void render(Entity entity, double d, double d1, double d2, float f, float f1) {
        this.doRenderTruck((EntityTruck)entity, d, d1, d2, f, f1);
    }
}
