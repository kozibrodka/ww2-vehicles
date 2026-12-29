package net.kozibrodka.ww2.entity.bullet;

import net.kozibrodka.ww2.entity.EntityCannon;
import net.kozibrodka.ww2.entity.EntityTank;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.properties.CannonType;
import net.kozibrodka.ww2.properties.LandVehicleType;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.server.entity.EntitySpawnDataProvider;
import net.modificationstation.stationapi.api.util.Identifier;

public class ShellHE extends SdkVehicleCannonShell implements EntitySpawnDataProvider {

    public ShellHE(World world) {
        super(world);
    }

    public ShellHE(World world, double d, double d1, double d2) {
        super(world, d, d1, d2);
    }

    public ShellHE(World world, EntityTank tankEntity, LandVehicleType tankType) {
        super(world, tankEntity, tankType, ShellEnum.HE);
    }

    public ShellHE(World world, EntityCannon cannonEntity, CannonType cannonType) {
        super(world, cannonEntity, cannonType, ShellEnum.HE);
    }

    @Override
    public Identifier getHandlerIdentifier() {
        return Identifier.of(mod_Vehicles.MOD_ID, "TankShellHE");
    }

}
