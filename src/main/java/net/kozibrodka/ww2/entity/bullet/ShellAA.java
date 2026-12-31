package net.kozibrodka.ww2.entity.bullet;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kozibrodka.sdk_api.particle.custom.WW2EntitySmokeFX;
import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.sdk_api.utils.SdkToolsRender;
import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.entity.EntityCannon;
import net.kozibrodka.ww2.entity.EntityTank;
import net.kozibrodka.ww2.entity.EntityVehicle;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.properties.CannonType;
import net.kozibrodka.ww2.properties.LandVehicleType;
import net.kozibrodka.ww2.properties.PlaneTypeNew;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.server.entity.EntitySpawnDataProvider;
import net.modificationstation.stationapi.api.util.Identifier;

import java.util.List;

public class ShellAA extends SdkVehicleCannonShell implements EntitySpawnDataProvider {

    public ShellAA(World world) {
        super(world);
    }

    public ShellAA(World world, double d, double d1, double d2) {
        super(world, d, d1, d2);
    }

    public ShellAA(World world, EntityTank tankEntity, LandVehicleType tankType) {
        super(world, tankEntity, tankType, ShellEnum.AA);
        clientExploSound = "ww2:flak";
    }

    public ShellAA(World world, EntityCannon cannonEntity, CannonType cannonType) {
        super(world, cannonEntity, cannonType, ShellEnum.AA);
        clientExploSound = "ww2:flak";
    }

    @Override
    public void tick(){
        super.tick();
        if (timeInAir == 0 && mod_Vehicles.ww2Glass.dev_donfig.debugShellFreeze) { /// DEBUG for setting ShellPosParameters for Tanks. ^
            velocityX = 0;
            velocityY = 0;
            velocityZ = 0;
            return;
        }
        /// Anti-Aircraft Behaviour
        double searchSize = 2.0D; /// OG = 4.0D : co tworzy bryłe 8x8x8 bloków, za dużo IMO
        List list1 = world.collectEntitiesByClass(EntityVehicle.class, Box.createCached(x - searchSize, y - searchSize, z - searchSize, x + searchSize, y + searchSize, z + searchSize));
        if(!list1.isEmpty()) //20
        {
            if(!world.isRemote){
                for (Object o : list1) {
                    EntityVehicle entityVehicle = (EntityVehicle) o;

                    if(owner != null && (entityVehicle == owner.vehicle || entityVehicle == owner)){continue;}

                    if(entityVehicle.getTypeE() == VehEnum.PLANE){
                        entityVehicle.damage(this, vehicleDamage);
                    }else if(entityVehicle.getTypeE() == VehEnum.TRUCK){
                        entityVehicle.damage(this, vehicleDamage/2);
                    }else if(entityVehicle.getTypeE() != VehEnum.PASS_SEAT){
                        entityVehicle.damage(this, vehicleDamage/4);
                    }

                    explode();
                }
            }
        }
        ///
    }

    @Override
    public void explode()
    {
        if(SdkEnvTool.isEnvServ()){
            this.markDead();
            return;
        }
        createFlakParticles();
        markDead();
    }

    @Environment(EnvType.CLIENT)
    public void createFlakParticles(){
        for(int j = 0; j < 1000; j++)
        {
            WW2EntitySmokeFX entitysmokefx = new WW2EntitySmokeFX(world, x + random.nextGaussian(), y + random.nextGaussian(), z + random.nextGaussian(), 0.01D, 0.01D, 0.01D);
            entitysmokefx.velocityX = random.nextGaussian() / 20D;
            entitysmokefx.velocityY = random.nextGaussian() / 20D;
            entitysmokefx.velocityZ = random.nextGaussian() / 20D;
            entitysmokefx.renderDistanceMultiplier = 200D;
            SdkToolsRender.minecraft.particleManager.addParticle(entitysmokefx);
        }
        world.playSound(this, getServerExploSound(), 4.0F, 1.2F / (random.nextFloat() * 0.2F + 0.9F));
    }

    @Override
    public Identifier getHandlerIdentifier() {
        return Identifier.of(mod_Vehicles.MOD_ID, "ShellAA_NEW");
    }

}
