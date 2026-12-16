package net.kozibrodka.ww2.compat.whatsthis;

import net.danygames2014.whatsthis.api.*;
import net.kozibrodka.ww2.entity.EntityVehicle;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

public class WW2ProbeInfoEntityProvider implements IProbeInfoEntityProvider {
    @Override
    public String getID() {
        return mod_Vehicles.MOD_ID.id("ww2_entity").toString();
    }

    @Override
    public void addProbeEntityInfo(ProbeMode probeMode, IProbeInfo iProbeInfo, PlayerEntity playerEntity, World world, Entity entity, IProbeHitEntityData iProbeHitEntityData) {
        if(entity instanceof EntityVehicle vehicle){
            iProbeInfo.text(TextStyleClass.ERROR + "EngineType: " + vehicle.engineType);
            iProbeInfo.text(TextStyleClass.NAME + " " + vehicle.getName());
            iProbeInfo.progress(vehicle.getPercentHealth(), 100,
                    iProbeInfo.defaultProgressStyle().backgroundColor(100).filledColor(20)
                    .suffix(" %")
                    .prefix("Cooking "));
        }
    }
}
