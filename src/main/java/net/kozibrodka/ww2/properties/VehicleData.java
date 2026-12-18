package net.kozibrodka.ww2.properties;

import net.kozibrodka.sdk_api.utils.VehEnum;

public class VehicleData {

    public VehicleData(String longname, int cargo, int bullet, int shell, int fueladd){
        longName = longname;
        numCargoSlots = cargo;
        numBulletSlots = bullet;
        numShellSlots = shell;
        vehicleFuelAdd = fueladd;
    }

    public VehicleData(String longname, int cargo, int bullet, int shell){
        longName = longname;
        numCargoSlots = cargo;
        numBulletSlots = bullet;
        numShellSlots = shell;
        vehicleFuelAdd = 100;
    }

    public VehicleData(String longname, int cargo, int bullet, int shell, int fueladd, VehEnum vehEnum){
        longName = longname;
        numCargoSlots = cargo;
        numBulletSlots = bullet;
        numShellSlots = shell;
        vehicleFuelAdd = fueladd;
        vehicleE = vehEnum;
    }

    public VehicleData(String longname, int cargo, int bullet, int shell, int fueladd, VehEnum vehEnum, boolean rocketB){
        longName = longname;
        numCargoSlots = cargo;
        numBulletSlots = bullet;
        numShellSlots = shell;
        vehicleFuelAdd = fueladd;
        vehicleE = vehEnum;
        hasRockets = rocketB;
    }


    public String longName;
    public int numCargoSlots; /// cargo lub rockets - funkcjonalność
    public int numBulletSlots;
    public int numShellSlots;
    public int vehicleFuelAdd;
    public VehEnum vehicleE;
    public boolean hasRockets;
}
