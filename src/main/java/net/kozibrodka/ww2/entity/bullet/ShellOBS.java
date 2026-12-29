package net.kozibrodka.ww2.entity.bullet;

import net.kozibrodka.ww2.entity.EntityCannon;
import net.kozibrodka.ww2.entity.EntityTank;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.properties.CannonType;
import net.kozibrodka.ww2.properties.LandVehicleType;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.server.entity.EntitySpawnDataProvider;
import net.modificationstation.stationapi.api.util.Identifier;

public class ShellOBS extends SdkVehicleCannonShell implements EntitySpawnDataProvider {

    public ShellOBS(World world) {
        super(world);
    }

    public ShellOBS(World world, double d, double d1, double d2) {
        super(world, d, d1, d2);
    }

    public ShellOBS(World world, EntityTank tankEntity, LandVehicleType tankType) {
        super(world, tankEntity, tankType, ShellEnum.OBS);
    }

    public ShellOBS(World world, EntityCannon cannonEntity, CannonType cannonType) {
        super(world, cannonEntity, cannonType, ShellEnum.OBS);
    }

    /// BRZYDKIE NADPISYWANIE - pomijające logike spawn-packet-data
    @Override
    public void playServerSound(World world) {
        world.playSound(this, "random.pop", 4.0F, 1.0F / (random.nextFloat() * 0.1F + 0.95F));
    }

    @Override
    public String getServerExploSound(){
        return "sdk_api:explowater";
    }
    /// -----------------------------------------------------------------

    @Override
    public Identifier getHandlerIdentifier() {
        return Identifier.of(mod_Vehicles.MOD_ID, "TankShellOBS");
    }
}
