package net.kozibrodka.ww2.item;

import net.fabricmc.loader.api.FabricLoader;
import net.kozibrodka.ww2.entity.EntityTank;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.properties.LandVehicleType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.util.Identifier;
import net.modificationstation.stationapi.api.template.item.TemplateItem;

public class ItemTank extends TemplateItem {

    public ItemTank(Identifier i, String s)
    {
        super(i);
        maxCount = 1;
        vehicleType = s;
    }

    @Override
    public ItemStack use(ItemStack itemstack, World world, PlayerEntity entityplayer)
    {
        float f = 1.0F;
        float f1 = entityplayer.prevPitch + (entityplayer.pitch - entityplayer.prevPitch) * f;
        float f2 = entityplayer.prevYaw + (entityplayer.yaw - entityplayer.prevYaw) * f;
        double d = entityplayer.prevX + (entityplayer.x - entityplayer.prevX) * (double)f;
        double d1 = (entityplayer.prevY + (entityplayer.y - entityplayer.prevY) * (double)f + 1.6200000000000001D) - (double)entityplayer.standingEyeHeight;
        double d2 = entityplayer.prevZ + (entityplayer.z - entityplayer.prevZ) * (double)f;
        Vec3d vec3d = Vec3d.createCached(d, d1, d2);
        float f3 = MathHelper.cos(-f2 * 0.01745329F - 3.141593F);
        float f4 = MathHelper.sin(-f2 * 0.01745329F - 3.141593F);
        float f5 = -MathHelper.cos(-f1 * 0.01745329F);
        float f6 = MathHelper.sin(-f1 * 0.01745329F);
        float f7 = f4 * f5;
        float f8 = f6;
        float f9 = f3 * f5;
        double d3 = 5D;
        Vec3d vec3d1 = vec3d.add((double)f7 * d3, (double)f8 * d3, (double)f9 * d3);
        HitResult movingobjectposition = world.raycast(vec3d, vec3d1, true); //rayTraceBlocks_do
        if(movingobjectposition == null)
        {
            return itemstack;
        }
        if(movingobjectposition.type == HitResultType.BLOCK)
        {
            int i = movingobjectposition.blockX;
            int j = movingobjectposition.blockY;
            int k = movingobjectposition.blockZ;
            LandVehicleType tankType = mod_Vehicles.getTankType(vehicleType);
            if(!world.isRemote)
            {
                int engineTier = itemstack.getDamage();
                EntityTank newTank = new EntityTank(world, (double)i + 0.5D, (double)j + 1.5D, (double)k + 0.5D, entityplayer, engineTier, tankType);
                world.spawnEntity(newTank);
                if(FabricLoader.getInstance().isDevelopmentEnvironment()){
                    ItemStack devFuel = new ItemStack(ww2Parts.vehicleFuel,64,0);
                    newTank.cargoItems[0] = devFuel;

                    for (int c = 0; c < newTank.guiData.numBulletSlots; c++) {
                        newTank.cargoItems[newTank.slots_FirstBullet + c] = new ItemStack(ww2Parts.tankBullet, 64, 0);
                    }
                    for (int b = 0; b < newTank.guiData.numShellSlots; b++) {
                        switch (b){
                            case 0, 3, 4: newTank.cargoItems[newTank.slots_FirstShell+ b] = new ItemStack(ww2Parts.tankShell, 64, 0); break;
                            case 1: newTank.cargoItems[newTank.slots_FirstShell+ b] = new ItemStack(ww2Parts.tankShellHE, 64, 0); break;
                            case 2: newTank.cargoItems[newTank.slots_FirstShell+ b] = new ItemStack(ww2Parts.aaShellTank, 64, 0); break;
                        }
                    }
                }

            }
            itemstack.count--;
        }
        return itemstack;
    }
    private String vehicleType;
}
