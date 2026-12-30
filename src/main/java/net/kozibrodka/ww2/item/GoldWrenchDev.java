package net.kozibrodka.ww2.item;

import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.entity.EntityVehicle;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.DungeonFeature;
import net.modificationstation.stationapi.api.item.UseOnEntityFirst;
import net.modificationstation.stationapi.api.template.item.TemplateItem;
import net.modificationstation.stationapi.api.util.Identifier;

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

    @Override
    public boolean useOnBlock(ItemStack stack, PlayerEntity user, World world, int x, int y, int z, int side) {
//        System.out.println(side);

        if(world.getBlockId(x, y, z) == Block.MOSSY_COBBLESTONE.id && side == 1){

            int underGroundY = y - 10;
            world.setBlock(x + 3, underGroundY, z, 0);
            world.setBlock(x + 3, underGroundY + 1, z, 0);

            System.out.println("MOSSY TOP");
            DungeonFeature genVanillaDungeon = new DungeonFeature();

            if(genVanillaDungeon.generate(world, world.random, x, underGroundY, z)){
                System.out.println("GENERATED");
                world.setBlock(x, underGroundY - 1, z, Block.GLOWSTONE.id);
                world.setBlock(x, underGroundY + 3, z, Block.GLOWSTONE.id);
                user.setPosition(x, underGroundY + 1.8D, z);
                return true;
            }else{
                System.out.println("NOT GENERATED");
                return false;
            }

        }

        if(world.getBlockId(x, y, z) == Block.JACK_O_LANTERN.id){
            if (!world.isRemote) {
                for (int meta = 0; meta < 16; meta++) {
                    user.inventory.addStack(new ItemStack(mod_Vehicles.camo_Fokker_colors, 1, meta));
                }
                user.playerScreenHandler.sendContentUpdates();
            }
            return true;
        }

        return false;
    }
}
