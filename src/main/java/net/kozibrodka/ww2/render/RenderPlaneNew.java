package net.kozibrodka.ww2.render;

import net.kozibrodka.ww2.entity.EntityPlaneNew;
import net.kozibrodka.ww2.model.ModelPlaneNew;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

public class RenderPlaneNew extends EntityRenderer {
    public RenderPlaneNew() {
        this.shadowRadius = 0.5F;
    }

    public void doRenderPlane(EntityPlaneNew plane, double d, double d1, double d2, float f, float f1) {
        if(plane.planeType == null){return;}
        GL11.glPushMatrix();
        float deltaPitch = plane.prevPitch + (plane.pitch - plane.prevPitch) * f1;
        float deltaRoll = plane.prevRotationRoll + (plane.rotationRoll - plane.prevRotationRoll) * f1;


        GL11.glTranslatef((float)d, (float)d1 - plane.standingEyeHeight + plane.renderPivotY, (float)d2); /// Pivot Rotacji Modelu
        GL11.glRotatef(180F - f, 0.0F, 1.0F, 0.0F); /// Rotacja Yaw
        GL11.glRotatef(-deltaPitch, 0.0F, 0.0F, 1.0F);  /// Rotacja Pitch

        float f2 = (float)plane.boatTimeSinceHit - f1;
        float f3 = (float)plane.boatCurrentDamage - f1;
        if(f3 < 0.0F)
        {
            f3 = 0.0F;
        }
        if(f2 > 0.0F)
        {
            GL11.glRotatef(((MathHelper.sin(f2) * f2 * f3) / 10F) * (float)plane.boatRockDirection, 1.0F, 0.0F, 0.0F); /// Animacja Roll
        }
        GL11.glRotatef(deltaRoll, 1.0F, 0.0F, 0.0F); /// Rotacja Roll
        GL11.glTranslatef(plane.planeType.renderXoffset, -plane.renderPivotY + plane.planeType.renderYoffset, plane.planeType.renderZoffset); /// Koreka X/Z oraz Cofnięcie PivotY po rotacji

        bindTexture("/assets/ww2/stationapi/textures/mob/plane/" + plane.planeType.textures[plane.camoIndex] + ".png");

        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glScalef(plane.planeType.renderXScale, plane.planeType.renderYScale, plane.planeType.renderZScale); /// SKALA (default=1.0F)
//        if(plane.planeType.contentE == ContentEnum.CLASSIC){ /// OLD CODE REMEMBER
//            GL11.glScalef(-1F, -1F, 1.0F);
//        }else{
//            GL11.glScalef(-1F, 1F, -1F);
//        }
        ModelPlaneNew modelplanenew = plane.planeType.modelNew;
        modelplanenew.render(0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F, plane);


        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
        //KWESTIA RENDERPLANE z 1.6.4, wiecej rzeczy cos tam rotuje itd
    }

    @Override
    public void render(Entity entity, double d, double d1, double d2, float f, float f1) {
        this.doRenderPlane((EntityPlaneNew)entity, d, d1, d2, f, f1);
    }
}
