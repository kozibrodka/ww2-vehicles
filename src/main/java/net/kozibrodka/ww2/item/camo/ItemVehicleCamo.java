package net.kozibrodka.ww2.item.camo;

import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.entity.EntityVehicle;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.modificationstation.stationapi.api.template.item.TemplateItem;
import net.modificationstation.stationapi.api.util.Identifier;

import java.util.Arrays;

public class ItemVehicleCamo extends TemplateItem {


    public ItemVehicleCamo(Identifier identifier, VehEnum[] vehE, String[] typeN, int... indexes) {
        super(identifier);
        vehiclesE = vehE.clone();
        vehicleTypeNames = typeN.clone();
        camoIndexes = indexes.clone();
    }

    public ItemVehicleCamo(Identifier identifier, VehEnum vehE, String typeN, int... indexes) {
        this(identifier, new VehEnum[]{vehE}, new String[]{typeN}, indexes);
    }

    @Override
    public boolean preHit(ItemStack stack, Entity otherEntity, PlayerEntity player) {
        if(!(otherEntity instanceof EntityVehicle panzer)){return false;} /// nie jest pojazdem

        if(!Arrays.asList(vehiclesE).contains(panzer.getTypeE())){return false;} /// nie jest typem pojazdu

        if(!Arrays.asList(vehicleTypeNames).contains(panzer.remoteTypeName)){return false;} /// nie ten model

        if(!panzer.isCamoInsideRange((short) camoIndexes[stack.getDamage()])){return false;} /// nie mieści się w textures[]

        if(panzer.camoIndex == camoIndexes[stack.getDamage()]){return false;} /// aktualny kamuflaż

        if (!player.world.isRemote) {

            panzer.setVehicleCamo((short) camoIndexes[stack.getDamage()]);

            if (--stack.count <= 0) {
                player.inventory.setStack(player.inventory.selectedSlot, null);
            }
        }

        return true;
    }



    protected final String[] vehicleTypeNames;
    protected final VehEnum[] vehiclesE;
    protected final int[] camoIndexes;
}
