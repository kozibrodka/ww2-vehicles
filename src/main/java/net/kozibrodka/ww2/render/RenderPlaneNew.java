package net.kozibrodka.ww2.render;

import net.kozibrodka.ww2.entity.EntityPlaneNew;
import net.kozibrodka.ww2.model.ModelPlaneNew;
import net.kozibrodka.ww2.properties.ContentEnum;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

public class RenderPlaneNew extends EntityRenderer {
    public RenderPlaneNew() {
        this.shadowRadius = 0.5F;
    }

//    public void func_157_a(EntityPlaneNew entityPlane, double d, double d1, double d2, float f, float f1) {
//        GL11.glPushMatrix();
//        GL11.glTranslatef((float)d, (float)d1, (float)d2);
//        GL11.glRotatef(f + 90.0F, 0.0F, 1.0F, 0.0F);
//        bindTexture((new StringBuilder()).append("/assets/planes/stationapi/textures/mob/").append(entityPlane.plane.texture).append(".png").toString());
//        ModelPlaneNew modelplanenew = entityPlane.plane.modelNew;
//        if(modelplanenew != null) {
//            modelplanenew.render(0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F, entityPlane);
//        }
//        GL11.glPopMatrix();
//    }

    public void doRenderPlane(EntityPlaneNew plane, double d, double d1, double d2, float f, float f1) {
        if(plane.planeType == null){return;}

        GL11.glPushMatrix();
        float fV = plane.prevPitch + (plane.pitch - plane.prevPitch) * f1;
        GL11.glTranslatef((float)d, (float)d1, (float)d2);
        GL11.glRotatef(180F - f, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-fV, 0.0F, 0.0F, 1.0F);

        System.out.println("info " + plane.boatTimeSinceHit + "  " + plane.boatCurrentDamage);

        float f2 = (float)plane.boatTimeSinceHit - f1;
        float f3 = (float)plane.boatCurrentDamage - f1;
        if(f3 < 0.0F)
        {
            f3 = 0.0F;
        }
        if(f2 > 0.0F)
        {
            GL11.glRotatef(((MathHelper.sin(f2) * f2 * f3) / 10F) * (float)plane.boatRockDirection, 1.0F, 0.0F, 0.0F);
        }
        GL11.glRotatef(plane.rotationRoll, 1.0F, 0.0F, 0.0F);
        /// przesunięcie samego rendera.
        GL11.glTranslatef(plane.planeType.renderXoffset, plane.planeType.renderYoffset, plane.planeType.renderZoffset);

        bindTexture("/assets/ww2/stationapi/textures/mob/plane/" + plane.planeType.texture + ".png");
        if(plane.planeType.contentE == ContentEnum.CLASSIC){
            GL11.glScalef(-1F, -1F, 1.0F);
        }else{
            GL11.glScalef(-1F, 1F, -1F);
        }
        ModelPlaneNew modelplanenew = plane.planeType.modelNew;
        modelplanenew.render(0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F, plane);
        GL11.glPopMatrix();
        //KWESTIA RENDERPLANE z 1.6.4, wiecej rzeczy cos tam rotuje itd
    }

    @Override
    public void render(Entity entity, double d, double d1, double d2, float f, float f1) {
        this.doRenderPlane((EntityPlaneNew)entity, d, d1, d2, f, f1);
    }
}
