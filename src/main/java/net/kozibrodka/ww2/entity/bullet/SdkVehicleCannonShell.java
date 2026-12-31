package net.kozibrodka.ww2.entity.bullet;

import net.kozibrodka.sdk_api.utils.*;
import net.kozibrodka.ww2.entity.EntityCannon;
import net.kozibrodka.ww2.entity.EntityTank;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.properties.CannonType;
import net.kozibrodka.ww2.properties.LandVehicleType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.network.packet.MessagePacket;
import net.modificationstation.stationapi.api.util.math.Vec3d;

import java.util.Arrays;

public abstract class SdkVehicleCannonShell extends SdkEntityShell {

    public SdkVehicleCannonShell(World world)
    {
        super(world);
        setBoundingBoxSpacing(0.25F, 0.25F); /// NA RAZIE HARDCODED
        playSingleplayerSound = true;
    }

    public SdkVehicleCannonShell(World world, double d, double d1, double d2)
    {
        this(world);
        setBoundingBoxSpacing(0.25F, 0.25F); /// NA RAZIE HARDCODED
        setPosition(d, d1, d2);
        serverSpawned = true;
        doFlash(false);
    }

    public SdkVehicleCannonShell(World world, EntityTank tank, LandVehicleType tankType, ShellEnum shellEnum)
    {
        /// założenie Entity = Czołg, nie gracz
        this(world);
        owner = tank;
        damage = tankType.cannonDamage;
        vehicleDamage = tankType.cannonVehicleDamage;
        penetration = tankType.cannonPenetration;
        bulletDrop = tankType.cannonBulletDrop;
        spread = tankType.cannonSpread;
        exploPower = tankType.cannonExploPower;
        exploDeBlocks = true;
        exploFire = false;
        clientShootSound = tankType.cannonShootSound;
        /// enum based
        if(shellEnum == ShellEnum.HE){ //TODO aktualnie czołgi nie posiadają properties odnośnie wielu zmiennych
            penetration = 0.0F;
        }else if(shellEnum == ShellEnum.AP){
            exploPower = 1.0F;
        }else if(shellEnum == ShellEnum.OBS){
            exploPower = 16.0F;
        }else if(shellEnum == ShellEnum.AA){
            clientExploSound = "ww2:flak";
//            maxTimeAir = remoteTankType.cannonRange;
        }
        /// packet data
        mappedVehicleTypeName = tankType.name;
        packetIsTank = 1;
        packetShellOrdinal = (byte) shellEnum.ordinal();

        double pivotX = tank.automobile.barrelPivotXOffset;
        double pivotY = tank.automobile.barrelPivotYOffset;
        double pivotZ = tank.automobile.barrelPivotZOffset;
        double barrelLength = tank.automobile.barrelLength;

        // Lokalny wektor wylotu lufy względem osi obrotu wieży (pivot + długość lufy)
        double localTipX = pivotX + barrelLength * tank.cosGP;
        double localTipY = pivotY + barrelLength * tank.sinGP;

        // 1. Pozycja wylotu lufy w świecie (jedno wywołanie zamiast dwóch)
        Vec3d tipOffset = tank.getModelPointTurret(localTipX, localTipY, pivotZ);

        // 2. Kierunek lotu pocisku (sam wektor lufy bez offsetu pivotu)
        Vec3d dir = tank.getModelDirectionTurret(-tank.cosGP, -tank.sinGP, 0.0);

        double horizontalDistance = Math.sqrt(dir.x * dir.x + dir.z * dir.z);
        float bulletYaw   = (float) Math.toDegrees(Math.atan2(dir.z, dir.x)) - 90.0F;
        float bulletPitch = (float) -Math.toDegrees(Math.atan2(dir.y, horizontalDistance));

        if(!mod_Vehicles.ww2Glass.dev_donfig.debugShellPivot){
            /// Koniec Lufy - standard
            setPositionAndAnglesKeepPrevAngles(
                    tipOffset.x,
                    tipOffset.y,
                    tipOffset.z,
                    bulletYaw,
                    bulletPitch
            );
        }else{
            /// Dev Debug PIVOT point SPAWN
            setPositionAndAnglesKeepPrevAngles(
                    tank.x + pivotX,
                    tank.boundingBox.minY + pivotY,
                    tank.z + pivotZ,
                    bulletYaw,
                    bulletPitch
            );
        }

        ///
        float f7 = spread;
        if (!tank.onGround) {
            f7 *= 2.0F;
        }
        if (tank.passenger instanceof PlayerEntity) {
            owner = tank.passenger;
        }
        setBulletHeading(dir.x, dir.y, dir.z, tankType.cannonMuzzleVelocity, f7 / 2.0F);
        doFlash(true);
    }

    public SdkVehicleCannonShell(World world, EntityCannon cannon, CannonType cannonType, ShellEnum shellEnum)
    {
        this(world);
        owner = cannon;
        damage = cannonType.cannonDamage;
        vehicleDamage = cannonType.cannonVehicleDamage;
        penetration = cannonType.cannonPenetration;
        bulletDrop = cannonType.cannonBulletDrop;
        spread = cannonType.cannonSpread;
        exploPower = cannonType.cannonExploPower;
        exploDeBlocks = true;
        exploFire = false;
        clientShootSound = cannonType.cannonShootSound;
        /// enum based
        if(shellEnum == ShellEnum.HE){ //TODO aktualnie czołgi nie posiadają properties odnośnie wielu zmiennych
            penetration = 0.0F;
        }else if(shellEnum == ShellEnum.AP){
            exploPower = 1.0F;
        }else if(shellEnum == ShellEnum.OBS){
            exploPower = 16.0F;
        }else if(shellEnum == ShellEnum.AA){
            clientExploSound = "ww2:flak";
            maxTimeAir = cannonType.cannonRange; ///tylko dla Cannon aktualnie.
        }
        /// packet data
        mappedVehicleTypeName = cannonType.name;
        packetIsTank = 0;
        packetShellOrdinal = (byte) shellEnum.ordinal();

        double pivotX = cannon.cannonType.barrelPivotXOffset;
        double pivotY = cannon.cannonType.barrelPivotYOffset;
        double pivotZ = cannon.cannonType.barrelPivotZOffset;
        double barrelLength = cannon.cannonType.barrelLength;

        // Offset konkretnej lufy (np. działko wielolufowe / Flak / podwójna armata)
        double shellOffsetY = cannon.cannonType.shellYOffset[cannon.currentBarrel];
        double shellOffsetZ = cannon.cannonType.shellZOffset[cannon.currentBarrel];

        // Lokalny punkt wylotu lufy w układzie wieżyczki:
        // pivot + długość lufy (po cosGP/sinGP) + pionowy offset lufy obrócony na kołysce (-sinGP/cosGP)
        double localTipX = pivotX + (barrelLength * cannon.cosGP) - (shellOffsetY * cannon.sinGP);
        double localTipY = pivotY + (barrelLength * cannon.sinGP) + (shellOffsetY * cannon.cosGP);
        double localTipZ = pivotZ + shellOffsetZ;

        // 1. Pozycja wylotu konkretnej lufy w świecie (jedno wywołanie zamiast trzech)
        Vec3d tipOffset = cannon.getModelPointTurret(localTipX, localTipY, localTipZ);

        // 2. Czysty kierunek lotu pocisku (bez offsetu lufy i bez pivotu)
        Vec3d dir = cannon.getModelDirectionTurret(-cannon.cosGP, -cannon.sinGP, 0.0);

        double horizontalDistance = Math.sqrt(dir.x * dir.x + dir.z * dir.z);
        float bulletYaw   = (float) Math.toDegrees(Math.atan2(dir.z, dir.x)) - 90.0F;
        float bulletPitch = (float) -Math.toDegrees(Math.atan2(dir.y, horizontalDistance));

        if(!mod_Vehicles.ww2Glass.dev_donfig.debugShellPivot){
            /// Koniec Lufy - standard
            setPositionAndAnglesKeepPrevAngles(
                    tipOffset.x,
                    tipOffset.y,
                    tipOffset.z,
                    bulletYaw,
                    bulletPitch
            );
        }else{
            /// Dev Debug PIVOT point SPAWN
            setPositionAndAnglesKeepPrevAngles(
                    cannon.x + pivotX,
                    cannon.boundingBox.minY + pivotY,
                    cannon.z + pivotZ,
                    bulletYaw,
                    bulletPitch
            );
        }

        ///
        float f7 = spread;
        if (!cannon.onGround) {
            f7 *= 2.0F;
        }
        if (cannon.passenger instanceof PlayerEntity) {
            owner = cannon.passenger;
        }
        setBulletHeading(dir.x, dir.y, dir.z, cannonType.cannonMuzzleVelocity, f7 / 2.0F);
        doFlash(true);
    }

    @Override
    public void addMoveParticle(int tick){
        double d = 0.625D;
        double d1 = Math.sqrt(velocityX * velocityX + velocityZ * velocityZ + velocityY * velocityY);
        world.addParticle("smoke", x - (velocityX / d1) * d, y - (velocityY / d1) * d, z - (velocityZ / d1) * d, 0.0D, 0.0D, 0.0D);
    }

    @Override
    public void explode()
    {
        boolean flagW = false;
        if(checkWaterCollisions()){
            flagW = true;
            for (int i = 0; i < 32; i++) {
                world.addParticle("splash", x + world.random.nextDouble() - 0.5D, y + (world.random.nextDouble()*3.0D), z + world.random.nextDouble() - 0.5D, 1, 1, 1);
                world.addParticle("bubble", x, y, z, (world.random.nextDouble() - 0.5D) * 3.0D, (world.random.nextDouble() - 0.5D) * 10.0D, (world.random.nextDouble() - 0.5D) * 3.0D);
            }
        }else {
            for (int i = 0; i < 32; i++) {
                world.addParticle("explode", x, y, z, world.random.nextDouble() - 0.5D, world.random.nextDouble() - 0.5D, world.random.nextDouble() - 0.5D);
                world.addParticle("smoke", x, y, z, world.random.nextDouble() - 0.5D, world.random.nextDouble() - 0.5D, world.random.nextDouble() - 0.5D);
            }
        }
        SdkExplosion explosion = new SdkExplosion(world, null, x, y, z, exploPower, exploFire, exploDeBlocks, getServerExploSound(), flagW);
        explosion.setVolume(4.0F);
        explosion.explodeA();
        explosion.explodeB(true);
        markDead();
    }

    @Override
    public String getServerExploSound() {
        return clientExploSound;
    }

    @Override
    public void playServerSound(World world) {  /// sound range factor propsa nie ma więc 4.0F - może dodać?
        world.playSound(this, clientShootSound, 4.0F, 1.0F / (random.nextFloat() * 0.1F + 0.95F));
    }

    @Override
    public void writeToMessage(MessagePacket message) {
        /// String []
        int strOffset = message.strings.length; // zawsze 1 - vanilla
        message.strings = Arrays.copyOf(message.strings, strOffset + 2); /// + ile dodatkowych danych potrzebuje
        String oName = "";
        if(owner instanceof PlayerEntity playerOwner){
            oName = playerOwner.name;
        }
        message.strings[strOffset] = oName;  /// [1] : Owner Name (player)
        message.strings[strOffset + 1] = mappedVehicleTypeName;  /// [2] : VehicleTypeName

        /// Int []
        int intOffset = message.ints.length;  // (indeksy 0-4 zajmuje StationAPI) lenght = 5
        message.ints = Arrays.copyOf(message.ints, intOffset + 1);  /// + ile dodatkowych danych potrzebuje
        message.ints[intOffset] = (owner != null) ? owner.id : -1; /// [5] : Owner ID (entity)

        /// Short []
        message.shorts = new short[2];
        message.shorts[0] = packetIsTank; /// [0] Tank:1, Cannon:0
        message.shorts[1] = packetShellOrdinal; /// [1] ShellEnum ordinal

    }

    @Override
    public void readFromMessage(MessagePacket message) {

        /// Int []
        if (message.ints != null && message.ints.length > 5) {
            remoteOwnerID = message.ints[5];
        }

        /// Short []
        if (message.shorts != null && message.shorts.length > 0) {
            remoteIsTank = message.shorts[0] == 1;
            remoteShellEnum = ShellEnum.values()[message.shorts[1]];
        }

        /// String []
        if (message.strings != null && message.strings.length > 1) {
            remoteOwnerName = message.strings[1];
            /// shell logic data:
            mappedVehicleTypeName = message.strings[2];
            if(remoteIsTank){
            /// data from tank
                LandVehicleType remoteTankType = mod_Vehicles.getTankType(mappedVehicleTypeName);
                if(remoteTankType == null){return;}
                bulletDrop = remoteTankType.cannonBulletDrop;
                exploPower = remoteTankType.cannonExploPower;
                penetration = remoteTankType.cannonPenetration;
                clientShootSound = remoteTankType.cannonShootSound;
                if(remoteShellEnum == ShellEnum.HE){
                    penetration = 0.0F;
                }else if(remoteShellEnum == ShellEnum.AP){
                    exploPower = 1.0F;
                }else if(remoteShellEnum == ShellEnum.OBS){
                    exploPower = 16.0F;
                }else if(remoteShellEnum == ShellEnum.AA){
                    clientExploSound = "ww2:flak";
//                        maxTimeAir = remoteTankType.cannonRange;
                }
            }else{
            /// data from cannon
                CannonType remoteCannonType = mod_Vehicles.getCannonType(mappedVehicleTypeName);
                if(remoteCannonType == null){return;}
                bulletDrop = remoteCannonType.cannonBulletDrop;
                exploPower = remoteCannonType.cannonExploPower;
                penetration = remoteCannonType.cannonPenetration;
                clientShootSound = remoteCannonType.cannonShootSound;
                if(remoteShellEnum == ShellEnum.HE){
                    penetration = 0.0F;
                }else if(remoteShellEnum == ShellEnum.AP){
                    exploPower = 1.0F;
                }else if(remoteShellEnum == ShellEnum.OBS){
                    exploPower = 16.0F;
                }else if(remoteShellEnum == ShellEnum.AA){
                    clientExploSound = "ww2:flak";
                    maxTimeAir = remoteCannonType.cannonRange; ///tylko dla Cannon aktualnie.
                }
            }
        }
    }

    protected ShellEnum remoteShellEnum = ShellEnum.NULL;
    protected boolean remoteIsTank;
    protected boolean remoteVehicleTypeNAme;

    public String mappedVehicleTypeName = "";
    public String clientExploSound = "random.explode";
    public String clientShootSound = "";

    /// jednorazowe dla serwera
    protected short packetIsTank;
    protected byte packetShellOrdinal;


    @Override
    public void tick() {
        if (timeInAir == 0 && mod_Vehicles.ww2Glass.dev_donfig.debugShellFreeze) { /// DEBUG for setting ShellPosParameters for Tanks. ^
            velocityX = 0;
            velocityY = 0;
            velocityZ = 0;
            return;
        }
        super.tick();
    }


}
