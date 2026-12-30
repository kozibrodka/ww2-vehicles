package net.kozibrodka.ww2.item.camo;

import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.sdk_api.utils.SdkToolsRender;
import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.entity.EntityVehicle;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.item.UseOnEntityFirst;
import net.modificationstation.stationapi.api.template.item.TemplateItem;
import net.modificationstation.stationapi.api.util.Identifier;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

public class ItemVehicleCamo extends TemplateItem implements UseOnEntityFirst {


    public ItemVehicleCamo(Identifier identifier, VehEnum[] vehE, String[] typeN, int... indexes) {
        super(identifier);
        vehiclesE = vehE.clone();
        vehicleTypeNames = typeN.clone();
        camoIndexes = indexes.clone();
        setMaxCount(1);
    }

    public ItemVehicleCamo(Identifier identifier, VehEnum vehE, String typeN, int... indexes) {
        this(identifier, new VehEnum[]{vehE}, new String[]{typeN}, indexes);
        setMaxCount(1);
    }


    @Override
    public boolean preHit(ItemStack stack, Entity otherEntity, PlayerEntity player) {
        if(!(otherEntity instanceof EntityVehicle panzer)){return false;} /// nie jest pojazdem

        if(!Arrays.asList(vehiclesE).contains(panzer.getTypeE())){
            if(SdkEnvTool.isEnvClient()){
                SdkToolsRender.minecraft.inGameHud.addChatMessage("Wrong vehicle. Camo is for: " + Arrays.toString(vehiclesE));
            }
            return false;} /// nie jest typem pojazdu

        if(!Arrays.asList(vehicleTypeNames).contains(panzer.guiData.longName)){
            if(SdkEnvTool.isEnvClient()){
                SdkToolsRender.minecraft.inGameHud.addChatMessage("Wrong model. Camo is for: " + Arrays.toString(vehicleTypeNames));
            }
            return false;} /// nie ten model

        int stackMeta = stack.getDamage();

        if(stackMeta >= camoIndexes.length){return false;} /// outOfBound crash

        if(!panzer.isCamoInsideRange((short) camoIndexes[stackMeta])){return false;} /// nie mieści się w textures[]

        if(panzer.camoIndex == camoIndexes[stackMeta]){
            if(SdkEnvTool.isEnvClient()){
                SdkToolsRender.minecraft.inGameHud.addChatMessage("Camo is already applied");
            }
            return false;} /// aktualny kamuflaż

        if (!player.world.isRemote) {

            panzer.setVehicleCamo((short) camoIndexes[stackMeta]);

            if (--stack.count <= 0) {
                player.inventory.setStack(player.inventory.selectedSlot, null);
            }
        }

        return true;
    }


    protected final String[] vehicleTypeNames;
    protected final VehEnum[] vehiclesE;
    protected final int[] camoIndexes;

    @Override
    public boolean onUseOnEntityFirst(ItemStack itemStack, PlayerEntity playerEntity, World world, Entity entity) {
        if(entity instanceof EntityVehicle){
            if(SdkEnvTool.isEnvClient()){
                SdkToolsRender.minecraft.inGameHud.addChatMessage("Punch vehicle to apply camo");
            }
            return true;
        }
        return false;
    }
}
