package net.kozibrodka.ww2.render.bullet;

import net.kozibrodka.ww2.entity.bullet.EntityBomb;
import net.kozibrodka.ww2.model.bullet.ModelBomb;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

public class RenderBomb extends EntityRenderer
{

    public RenderBomb()
    {
        shadowRadius = 0.5F;
        modelBomb = new ModelBomb();
    }

    public void doRenderBomb(EntityBomb entitybomb, double d, double d1, double d2,
                             float f, float f1)
    {
        GL11.glPushMatrix();
        GL11.glTranslatef((float)d, (float)d1 + 0.3F, (float)d2);  /// korekta wysokości: środek hitBoxa
        GL11.glRotatef(180F - f, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-entitybomb.pitch, 0.0F, 0.0F, 1.0F);
//        bindTexture("/terrain.png");
        float f2 = 0.75F;
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glScalef(f2, f2, f2);
        GL11.glScalef(1.0F / f2, 1.0F / f2, 1.0F / f2);
        bindTexture("/assets/ww2/stationapi/textures/mob/bullet/bullet.png");
        GL11.glScalef(-1F, -1F, 1.0F);
        ModelBomb modelbomb = (ModelBomb)modelBomb;
        modelbomb.render(0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F, entitybomb);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }

    @Override
    public void render(Entity entity, double d, double d1, double d2,
                       float f, float f1)
    {
        doRenderBomb((EntityBomb)entity, d, d1, d2, f, f1);
    }

    protected EntityModel modelBomb;
}
