package net.kozibrodka.ww2.render;

import net.kozibrodka.ww2.entity.EntityTruck;
import net.kozibrodka.ww2.model.ModelTruck;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;

public class RenderTruck extends EntityRenderer {

    public RenderTruck() {
        this.shadowRadius = 0.5F;
    }

    public void renderTruck(EntityTruck truck, double d, double d1, double d2, float f, float f1) {
        if(truck.automobile == null){
            return;
        }

        GL11.glPushMatrix();
        float f2 = truck.prevPitch + (truck.pitch - truck.prevPitch) * f1;
        GL11.glTranslatef((float)d, (float)d1, (float)d2);
        GL11.glRotatef(180F - f, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-f2, 0.0F, 0.0F, 1.0F);
        /// przesunięcie samego rendera.
        GL11.glTranslatef(truck.automobile.renderXoffset, truck.automobile.renderYoffset, truck.automobile.renderZoffset);
        ///
        this.bindTexture("/assets/ww2/stationapi/textures/mob/truck/" + truck.automobile.texture);
        ModelTruck modVehicle = truck.automobile.model_car;
//        if(modVehicle != null) {
            modVehicle.render(0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F, truck);
//        }
        GL11.glPopMatrix();
    }

    @Override
    public void render(Entity entity, double d, double d1, double d2, float f, float f1) {
        this.renderTruck((EntityTruck)entity, d, d1, d2, f, f1);
    }
}
