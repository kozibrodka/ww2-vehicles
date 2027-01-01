package net.kozibrodka.ww2.item;

import net.fabricmc.loader.api.FabricLoader;
import net.kozibrodka.ww2.entity.EntityPlane;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.properties.PlaneType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.template.item.TemplateItem;
import net.modificationstation.stationapi.api.util.Identifier;

public class ItemPlaneNew extends TemplateItem
{

    public ItemPlaneNew(Identifier i, String s)
    {
        super(i);
        maxCount = 1;
        planeType = s;
    }

    @Override
    public ItemStack use(ItemStack itemstack, World world, PlayerEntity player)
    {
        double eyeY = player.y + 1.62D - player.standingEyeHeight;
        Vec3d start = Vec3d.createCached(player.x, eyeY, player.z);

        float yawRad = (float) Math.toRadians(-player.yaw) - (float) Math.PI;
        float pitchRad = (float) Math.toRadians(-player.pitch);
        float cosYaw = MathHelper.cos(yawRad);
        float sinYaw = MathHelper.sin(yawRad);
        float cosPitch = -MathHelper.cos(pitchRad);

        double reach = 5.0D;
        Vec3d end = start.add(
                sinYaw * cosPitch * reach,
                MathHelper.sin(pitchRad) * reach,
                cosYaw * cosPitch * reach
        );

        HitResult hit = world.raycast(start, end, true);
        if (hit == null || hit.type != HitResultType.BLOCK) {
            return itemstack;
        }

        PlaneType planeTypeData = mod_Vehicles.getPlaneTypeNew(planeType);
        if (!world.isRemote) {
            int engineTier = itemstack.getDamage();
            EntityPlane plane = new EntityPlane(
                    world,
                    hit.blockX + 0.5D,
                    hit.blockY + 1.5D,
                    hit.blockZ + 0.5D,
                    player,
                    engineTier,
                    planeTypeData
            );
            world.spawnEntity(plane);

            if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
                plane.cargoItems[0] = new ItemStack(ww2Parts.planeFuel, 64, 0);
                for (int i = 0; i < plane.guiData.numBulletSlots; i++) {
                    plane.cargoItems[plane.slots_FirstBullet + i] = new ItemStack(ww2Parts.bulletAircraft, 64, 0);
                }
                for (int a = 0; a < plane.guiData.numCargoSlots; a++) {
                    if(plane.guiData.hasRockets){
                    switch (a){
                        case 0,2,4: plane.cargoItems[plane.slots_FirstCargo+ a] = new ItemStack(ww2Parts.rocketAircraft, 64, 0); break;
                        case 1,3: plane.cargoItems[plane.slots_FirstCargo+ a] = new ItemStack(ww2Parts.rocketAircraftPanzer, 64, 0); break;
                        }
                    }
                }
                for (int b = 0; b < plane.guiData.numShellSlots; b++) {
                    switch (b){
                        case 0, 4: plane.cargoItems[plane.slots_FirstShell+ b] = new ItemStack(ww2Parts.smallBomb, 64, 0); break;
                        case 1: plane.cargoItems[plane.slots_FirstShell+ b] = new ItemStack(ww2Parts.largeBomb, 64, 0); break;
                        case 2: plane.cargoItems[plane.slots_FirstShell+ b] = new ItemStack(ww2Parts.napalm, 64, 0); break;
                        case 3: plane.cargoItems[plane.slots_FirstShell+ b] = new ItemStack(ww2Parts.panzerBomb, 64, 0); break;
                    }
                }
            }
        }

        itemstack.count--;
        return itemstack;


        ///
//        float f = 1.0F;
//        float f1 = player.prevPitch + (player.pitch - player.prevPitch) * f;
//        float f2 = player.prevYaw + (player.yaw - player.prevYaw) * f;
//        double d = player.prevX + (player.x - player.prevX) * (double)f;
//        double d1 = (player.prevY + (player.y - player.prevY) * (double)f + 1.62D) - (double)player.standingEyeHeight;
//        double d2 = player.prevZ + (player.z - player.prevZ) * (double)f;
//        Vec3d vec3d = Vec3d.createCached(d, d1, d2);
//        float f3 = MathHelper.cos(-f2 * 0.01745329F - 3.141593F);
//        float f4 = MathHelper.sin(-f2 * 0.01745329F - 3.141593F);
//        float f5 = -MathHelper.cos(-f1 * 0.01745329F);
//        float f6 = MathHelper.sin(-f1 * 0.01745329F);
//        float f7 = f4 * f5;
//        float f8 = f6;
//        float f9 = f3 * f5;
//        double d3 = 5D;
//        Vec3d vec3d1 = vec3d.add((double)f7 * d3, (double)f8 * d3, (double)f9 * d3);
//        HitResult movingobjectposition = world.raycast(vec3d, vec3d1, true);
//        if(movingobjectposition == null)
//        {
//            return itemstack;
//        }
//        if(movingobjectposition.type == HitResultType.BLOCK)
//        {
//            int i = movingobjectposition.blockX;
//            int j = movingobjectposition.blockY;
//            int k = movingobjectposition.blockZ;
//            PlaneTypeNew planetype = mod_Vehicles.getPlaneTypeNew(planeType);
//            if(!world.isRemote)
//            {
//                int engineTier = itemstack.getDamage();
//                EntityPlaneNew newPlane = new EntityPlaneNew(world, (double)i + 0.5D, (double)j + 1.5D, (double)k + 0.5D, player, engineTier, planetype);
//                world.spawnEntity(newPlane);
//                if(FabricLoader.getInstance().isDevelopmentEnvironment()){
//                    ItemStack devFuel = new ItemStack(ww2Parts.planeFuel,64,0);
//                    newPlane.cargoItems[0] = devFuel;
//                    for(int a = 0; a < newPlane.guiData.numBulletSlots; a++){
//                        newPlane.cargoItems[newPlane.slots_FirstBullet + a] = new ItemStack(ww2Parts.bullet,64,0);
//                    }
//                }
//            }
//            itemstack.count--;
//        }
//        return itemstack;
    }

    private String planeType;
}
