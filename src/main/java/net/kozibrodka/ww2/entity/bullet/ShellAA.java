package net.kozibrodka.ww2.entity.bullet;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kozibrodka.sdk_api.particle.custom.WW2EntitySmokeFX;
import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.sdk_api.utils.SdkToolsRender;
import net.kozibrodka.ww2.entity.EntityCannon;
import net.kozibrodka.ww2.entity.EntityTank;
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
        /// Anti-Aircraft Behaviour
        List list1 = world.collectEntitiesByClass(PlaneTypeNew.class, Box.createCached(x - 4D, y - 4D, z - 4D, x + 4D, y + 4D, z + 4D));
        if(!list1.isEmpty()) //20
        {
            if(!world.isRemote){
                for (Object o : list1) {
                    Entity entityplane = (Entity) o;
                    entityplane.damage(this, vehicleDamage);  //50
                }
            }
            explode();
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
