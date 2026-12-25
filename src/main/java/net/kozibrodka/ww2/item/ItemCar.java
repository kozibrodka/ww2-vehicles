package net.kozibrodka.ww2.item;

import net.fabricmc.loader.api.FabricLoader;
import net.kozibrodka.ww2.entity.EntityTank;
import net.kozibrodka.ww2.entity.EntityTruck;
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

public class ItemCar extends TemplateItem {

    public ItemCar(Identifier i, String s)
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
            LandVehicleType carType = mod_Vehicles.getTruckType(vehicleType);
            if(!world.isRemote)
            {
                int engineTier = itemstack.getDamage();

                EntityTruck newTruck = new EntityTruck(world, (double)i + 0.5D, (double)j + 1.5D, (double)k + 0.5D, entityplayer, engineTier, carType);
                world.spawnEntity(newTruck);
                if(FabricLoader.getInstance().isDevelopmentEnvironment()){
                    ItemStack devFuel = new ItemStack(ww2Parts.vehicleFuel,64,0);
                    newTruck.cargoItems[0] = devFuel;
                }


//                                Class class1 = mod_Vehicles.getVehicleClass(vehicleType);
//                Constructor constructor = null;
//                try {
//                    constructor = class1.getConstructor(Level.class, Double.TYPE, Double.TYPE, Double.TYPE, Integer.TYPE);
//                } catch (NoSuchMethodException e) {
//                    e.printStackTrace();
//                }
//                try {
//                    world.spawnEntity((EntityBase)constructor.newInstance(new Object[] {
//                            world, (float) i + 0.5D, (float) j + 1.5D, (float) k + 0.5D, 1
//                    }));
//                } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
//                    e.printStackTrace();
//                }
                /// zostawiam tylko, żeby sobie spojrzeć jak konsktruktor się tworzy w ten sposób
            }
            itemstack.count--;
        }
        return itemstack;
    }
    private String vehicleType;
}
