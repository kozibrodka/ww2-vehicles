package net.kozibrodka.ww2.render.bullet;

import net.kozibrodka.ww2.entity.bullet.SdkEntityAAShell;
import net.kozibrodka.ww2.entity.bullet.SdkVehicleCannonShell;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;


public class RenderAAShell extends EntityRenderer
{

    public RenderAAShell()
    {
    }

    public void renderArrow(SdkVehicleCannonShell entityshell, double d, double d1, double d2,
                            float f, float f1)
    {
        bindTexture("/assets/ww2/stationapi/textures/mob/bullet/bullet.png");
        GL11.glPushMatrix();
        GL11.glTranslatef((float)d, (float)d1, (float)d2);
        GL11.glTranslatef(0.0F, 0.13F, 0.0F);  /// korekta wysokości: środek hitBoxa
        GL11.glRotatef((entityshell.prevYaw + (entityshell.yaw - entityshell.prevYaw) * f1) - 90F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(entityshell.prevPitch + (entityshell.pitch - entityshell.prevPitch) * f1, 0.0F, 0.0F, 1.0F);
        Tessellator tessellator = Tessellator.INSTANCE;
        int i = 0;
        float f2 = 0.0F;
        float f3 = 0.5F;
        float f4 = (float)(0 + i * 10) / 32F;
        float f5 = (float)(5 + i * 10) / 32F;
        float f6 = 0.0F;
        float f7 = 0.15625F;
        float f8 = (float)(5 + i * 10) / 32F;
        float f9 = (float)(10 + i * 10) / 32F;
        float f10 = 0.05625F;
        GL11.glRotatef(45F, 1.0F, 0.0F, 0.0F);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glScalef(f10, f10, f10);
        GL11.glTranslatef(3F, 0.0F, 0.0F); /// -4 old_artefakty_render
        GL11.glNormal3f(f10, 0.0F, 0.0F);
        tessellator.startQuads();
        tessellator.vertex(-4D, -2D, -2D, f6, f8);
        tessellator.vertex(-4D, -2D, 2D, f7, f8);
        tessellator.vertex(-4D, 2D, 2D, f7, f9);
        tessellator.vertex(-4D, 2D, -2D, f6, f9);
        tessellator.draw();
        GL11.glNormal3f(-f10, 0.0F, 0.0F);
        tessellator.startQuads();
        tessellator.vertex(-0D, 2D, -2D, f6, f8);
        tessellator.vertex(-0D, 2D, 2D, f7, f8);
        tessellator.vertex(-0D, -2D, 2D, f7, f9);
        tessellator.vertex(-0D, -2D, -2D, f6, f9);
        tessellator.draw();
        for(int j = 0; j < 4; j++)
        {
            GL11.glRotatef(90F, 1.0F, 0.0F, 0.0F);
            GL11.glNormal3f(0.0F, 0.0F, -f10);
            tessellator.startQuads();
            tessellator.vertex(-0D, -2D, 2D, f2, f4);
            tessellator.vertex(-0D, 2D, 2D, f2, f5);
            tessellator.vertex(-4D, 2D, 2D, f3, f5);
            tessellator.vertex(-4D, -2D, 2D, f3, f4);
            tessellator.draw();
        }

        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }

    @Override
    public void render(Entity entity, double d, double d1, double d2,
                       float f, float f1)
    {
        renderArrow((SdkVehicleCannonShell)entity, d, d1, d2, f, f1);
    }
}
