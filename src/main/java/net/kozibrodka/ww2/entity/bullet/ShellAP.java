package net.kozibrodka.ww2.entity.bullet;

import net.kozibrodka.ww2.entity.EntityCannon;
import net.kozibrodka.ww2.entity.EntityTank;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.properties.CannonType;
import net.kozibrodka.ww2.properties.LandVehicleType;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.util.Identifier;

public class ShellAP extends SdkVehicleCannonShell {
    /// Klasy (AP, HE, OBS) zostawione pod kątem ewentualnych przyszłych osobny Render. Tak naprawdę mogłoby to zostać usunięte. Ale ShellFactory to "ładna klasa" -
    /// -która podaje AAShell (który ma inny render...) więc na razie zostawiam całą logikę...

    public ShellAP(World world) {
        super(world);
    }

    public ShellAP(World world, double d, double d1, double d2) {
        super(world, d, d1, d2);
    }

    public ShellAP(World world, EntityTank tankEntity, LandVehicleType tankType) {
        super(world, tankEntity, tankType, ShellEnum.AP);
    }

    public ShellAP(World world, EntityCannon cannonEntity, CannonType cannonType) {
        super(world, cannonEntity, cannonType, ShellEnum.AP);
    }

    @Override
    public Identifier getHandlerIdentifier() {
        return Identifier.of(mod_Vehicles.MOD_ID, "TankShellAP");
    }

}
