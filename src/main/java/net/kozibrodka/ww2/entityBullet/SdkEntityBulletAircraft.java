package net.kozibrodka.ww2.entityBullet;


import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.item.SdkItemGunAircraft;
import net.kozibrodka.sdk_api.utils.SdkEntityBullet;
import net.kozibrodka.sdk_api.utils.SdkItemGun;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.util.Identifier;

public class SdkEntityBulletAircraft extends SdkEntityBullet {

    public SdkEntityBulletAircraft(World world)
    {
        super(world);
        setBoundingBoxSpacing(0.35F, 0.35F);
    }

    public SdkEntityBulletAircraft(World world, double d, double d1, double d2)
    {
        super(world, d, d1, d2);
        setBoundingBoxSpacing(0.35F, 0.35F);
    }

    public SdkEntityBulletAircraft(World world, Entity entity, SdkItemGunAircraft sdkitemgun, float f, float f1, float f2, float f3,
                                   float f4)
    {
        super(world, entity, sdkitemgun, f, f1, f2, f3, f4);
        setBoundingBoxSpacing(0.35F, 0.35F);
    }

    @Override
    public void playServerSound(World world)
    {
        world.playSound(this, ((SdkItemGunAircraft) ww2Parts.itemGunAircraft).firingSound, ((SdkItemGunAircraft)ww2Parts.itemGunAircraft).soundRangeFactor, 1.0F / (random.nextFloat() * 0.1F + 0.95F));
    }

    public void playImpactSound(World world){
        world.playSound(this, "planes:bullethit", 1.0F, 1.2F / (random.nextFloat() * 0.1F + 0.9F)); //oryginalna glosnosc 1.0
    }

    @Override
    public Identifier getHandlerIdentifier() {
        return Identifier.of(mod_Vehicles.MOD_ID, "SdkEntityBulletAircraft");
    }
}
