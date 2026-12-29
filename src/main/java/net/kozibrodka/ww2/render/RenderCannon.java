package net.kozibrodka.ww2.render;

import net.kozibrodka.ww2.entity.EntityCannon;
import net.kozibrodka.ww2.model.ModelCannon;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

public class RenderCannon extends EntityRenderer {
    public RenderCannon() {
        this.shadowRadius = 0.5F;
    }

    public void doRenderAA(EntityCannon cannon, double d, double d1, double d2, float f, float f1) {
        if(cannon.cannonType == null){return;}
        GL11.glPushMatrix();
        float f2 = cannon.prevPitch + (cannon.pitch - cannon.prevPitch) * f1;

        GL11.glTranslatef((float)d, (float)d1 - cannon.standingEyeHeight + cannon.renderPivotY, (float)d2); /// Pivot Rotacji Modelu
        GL11.glRotatef(180F - f, 0.0F, 1.0F, 0.0F); /// Rotacja Yaw
        GL11.glRotatef(-f2, 0.0F, 0.0F, 1.0F);  /// Rotacja Pitch

        GL11.glTranslatef(cannon.cannonType.renderXoffset, -cannon.renderPivotY + cannon.cannonType.renderYoffset, cannon.cannonType.renderZoffset); /// Koreka X/Z oraz Cofnięcie PivotY po rotacji

        bindTexture("/assets/ww2/stationapi/textures/mob/cannon/" + cannon.cannonType.textures[cannon.camoIndex] + ".png");

        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glScalef(cannon.cannonType.renderXScale, cannon.cannonType.renderYScale, cannon.cannonType.renderZScale); /// SKALA (default=1.0F)
        ModelCannon modelCannon = cannon.cannonType.model;
        modelCannon.renderBase(0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F, cannon);

        GL11.glRotatef(180.0F - cannon.gunYaw, 0.0F, 1.0F, 0.0F);
        modelCannon.renderGun(0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F, cannon);

        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }

    @Override
    public void render(Entity entity, double d, double d1, double d2, float f, float f1) {
        this.doRenderAA((EntityCannon)entity, d, d1, d2, f, f1);
    }
}
