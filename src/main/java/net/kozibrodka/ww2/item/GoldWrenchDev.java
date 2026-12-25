package net.kozibrodka.ww2.item;

import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.entity.EntityVehicle;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.item.UseOnEntityFirst;
import net.modificationstation.stationapi.api.template.item.TemplateItem;
import net.modificationstation.stationapi.api.util.Identifier;
import net.modificationstation.stationapi.api.util.Util;

public class GoldWrenchDev extends TemplateItem implements UseOnEntityFirst {
    public GoldWrenchDev(Identifier identifier) {
        super(identifier);
        setMaxCount(1);
    }

    @Override
    public boolean onUseOnEntityFirst(ItemStack itemStack, PlayerEntity playerEntity, World world, Entity entity) {
        if(entity instanceof EntityVehicle vehicle){
            if(playerEntity.isSneaking()){
                if(world.isRemote){
                    return false;
                }
                int engineMax = 3;
                if(vehicle.guiData.vehicleE == VehEnum.PLANE){
                    engineMax = 4;
                }
                vehicle.engineType = (vehicle.engineType % engineMax) + 1;
            }else{
                System.out.println("TYPE: " + vehicle.guiData.longName);
                System.out.println("ENGINE: " + vehicle.engineType);
                System.out.println("HEALTH: " + vehicle.health);
            }
            return true;
        }


        return false;
    }

    @Override
    public boolean preHit(ItemStack stack, Entity otherEntity, PlayerEntity player) {
        if(player.world.isRemote){return false;}
        if(otherEntity instanceof EntityVehicle vehicle){
            if(player.isSneaking()){
                vehicle.dropVehicleItemAndDissapear();
                return true;
            }else{

//                vehicle.damage(null, 500);
                vehicle.damage(null, 100);
//                player.swingHand(); //?
                return true;
            }
        }
        return false;
    }
}
