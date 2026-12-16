package net.kozibrodka.ww2.entity;

import net.fabricmc.loader.api.FabricLoader;
import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.sdk_api.utils.SdkItemGun;
import net.kozibrodka.sdk_api.utils.SdkToolsRender;
import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.properties.PlaneTypeNew;
import net.kozibrodka.ww2.utils.WW2Utils;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Monster;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.util.math.MathHelper;
import org.lwjgl.input.Keyboard;

import java.util.Iterator;
import java.util.List;


public class EntityPlaneNew extends Entity
        implements Inventory
//        WW2Plane
{

    public EntityPlaneNew(World world)
    {
        super(world);
        boatCurrentDamage = 0;
        boatTimeSinceHit = 0;
        boatRockDirection = 1;
        blocksSameBlockSpawning = true;  //prevententityfromspawn
//        setSize(6F, 2.8F);
//        standingEyeHeight = height / 2.0F - 0.17F;
//        standingEyeHeight = 0.625F;;
//        setPosition(0.0D, standingEyeHeight, 0.0D);
        velocityX = 0.0D;
        velocityY = 0.0D;
        motionG = 0.0D;
        velocityZ = 0.0D;
        propellerSpeed = 0.0D;
        shootDelay = 0;
        bombDelay = 0;
        planeFuel = 0;
        rotationRoll = 0.0F;
        soundPosition = 0;
        flapsYaw = 0.0F;
        flapsPitchLeft = 0.0F;
        flapsPitchRight = 0.0F;
        velocityYaw = 0.0F;
        velocityPitch = 0.0F;
        velocityRoll = 0.0F;
        EXPLOSION_MIN = 0.40000000000000001D;
        COLLISION_MIN = 0.20000000000000001D;
        ignoreFrustumCull = true; //ignoreFrustumCheck
        gunAircraft = new ItemStack(ww2Parts.itemGunAircraft);
        gunRocketAircraft = new ItemStack(ww2Parts.itemGunAircraftRocket);
        gunRocketAircraftPanzer = new ItemStack(ww2Parts.itemGunAircraftRocketPanzer);
//        axes = new RotatedAxes();
        lastCollidedEntity = null;
        prevMotionX = 0.0D;
        prevMotionY = 0.0D;
        prevMotionZ = 0.0D;
    }

    public EntityPlaneNew(World world, double d, double d1, double d2)
    {
        this(world);
//        standingEyeHeight = height / 2.0F - 0.17F;
        setPosition(d, d1 + (double)standingEyeHeight, d2);
        velocityX = 0.0D;
        velocityY = 0.0D;
        velocityZ = 0.0D;
        prevX = d;
        prevY = d1;
        prevZ = d2;
    }

    public EntityPlaneNew(World world, double d, double d1, double d2,
                          PlayerEntity entityplayer, int engineTier, PlaneTypeNew planetype)
    {
        this(world);
        planeType = planetype;
        setBoundingBoxSpacing(planeType.planeWidth, planeType.planeHeight);
        standingEyeHeight = height/2.0F;
        setPosition(d, d1 + (double)standingEyeHeight, d2);
        velocityX = 0.0D;
        velocityY = 0.0D;
        velocityZ = 0.0D;
        yaw = entityplayer.yaw - 90F;
        prevX = d;
        prevY = d1;
        prevZ = d2;
        engineType = WW2Utils.verifyEngineTier(engineTier, VehEnum.PLANE);
        passengerSeats = new EntityPassengerSeat[planeType.numPassengers]; //todo add passSeats logic, void.
        for(int j = 0; j < planeType.numPassengers; j++)
        {
            if(world != null)
            {
                passengerSeats[j] = new EntityPassengerSeat(world, j, planeType.seatsX[j], planeType.seatsY[j], planeType.seatsZ[j], this);
                world.spawnEntity(passengerSeats[j]);
            }
        }

        inventorySize = planeType.numCargoSlots + planeType.numBulletSlots + planeType.numBombSlots + planeType.numRocketSlots + 1;
        cargoItems = new ItemStack[inventorySize];
        cargoItems[0] = new ItemStack(ww2Parts.planeFuel, 64, 0); ///DEBUG
        health = planeType.MAX_HEALTH;
    }

    @Override
    protected void initDataTracker()
    {
    }

    @Override
    protected boolean bypassesSteppingEffects()
    {
        return false;
    }

    public void setEngineSpeed(int i)
    {
        engineType = i;
    }

    public void setRotationRoll(float f)
    {
        velocityRoll = (f - rotationRoll) / 3F;
    }

    @Override
    public Box getCollisionAgainstShape(Entity entity)
    {
        return entity.boundingBox;
    }

    @Override
    public Box getBoundingBox()
    {
        return boundingBox;
    }

    @Override
    public boolean isPushable()
    {
        return true;
    }

    @Override
    public double getPassengerRidingHeight()
    {
        return (planeType.playerYOffset / 16.0D) - 0.2D;
    }

    public void spawnParticles(String s, int i, boolean flag)
    {
        for(int j = 0; j < i; j++)
        {
            double d = (x + random.nextDouble() * 1.5D) - 0.75D;
            double d1 = ((y + random.nextDouble() - 0.5D)) + 0.25D;
            double d2 = (z + random.nextDouble() - 0.5D);
            double d3 = flag ? random.nextDouble() - 0.5D : 0.0D;
            double d4 = flag ? random.nextDouble() - 0.5D : 0.0D;
            double d5 = flag ? random.nextDouble() - 0.5D : 0.0D;
            if(Math.random() < 0.75D)
            {
                world.addParticle(s, d, d1, d2, d3, d4, d5);
            } else
            {
                world.addParticle(s, d, d1, d2, d3, d4, d5);
            }
        }

    }

    public void hurtAnimation(int damage)
    {
        boatRockDirection = -boatRockDirection;
        boatTimeSinceHit = 10;
        boatCurrentDamage += damage * 10;
        if(boatCurrentDamage > 40)
        {
            boatCurrentDamage = 40;
        }
    }

    public void performHurtAnimation(int damage){
        /// broadCastEvent for hurt ....
        hurtAnimation(damage);
    }

    @Override
    public boolean damage(Entity entity, int amount)
    {
        if(health > 0) {
            if (entity instanceof LivingEntity) {
                if (entity instanceof Monster) {
                    performHurtAnimation(amount);
                    scheduleVelocityUpdate();
                    health -= amount / 5;
                    world.playSound(this, "ww2:mechhurt", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
                    System.out.println("PLANE DAMAGED from: " + entity + " DMG: " + (int) amount / 5);
                }
            } else {
                performHurtAnimation(amount);
                scheduleVelocityUpdate();
                health -= amount;
                world.playSound(this, "ww2:mechhurt", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
                System.out.println("PLANE DAMAGED from: " + entity + " DMG: " + amount);
            }
            if (health <= 0) {
                destroyVehicle();
                broadcastEventExplode();
            }
        }
        return true;
    }

    public void destroyVehicle(){ //todo
        if(!world.isRemote) //oryg >600
        {
            if(mod_Vehicles.ww2Glass.gameplay.planes_explode)
            {
                world.createExplosion(null, x, y, z, 5F * (float)Math.sqrt(velocityX * velocityX + velocityY * velocityY + velocityZ * velocityZ));
                spawnParticles("explode", 64, true);
                for(int l = (int)x - 3; l < (int)x + 3; l++)
                {
                    for(int i1 = (int)y - 2; i1 < (int)y + 2; i1++)
                    {
                        for(int k1 = (int)z - 3; k1 < (int)z + 3; k1++)
                        {
                            if(world.getBlockId(l, i1, k1) == 0 && random.nextInt(4) == 0)
                            {
                                world.setBlock(l, i1, k1, Block.FIRE.id);
                            }
                        }

                    }

                }

            }
        }
        if(!world.isRemote){
            dropParts();
            markDead();
        }
    }

    public void dropParts(){
        int r8 = 2;
        float f8 = 1.5F;

        int index = 0;
        for(String znak : WW2Utils.recipeCharList_plane){
            int ilosc = WW2Utils.countCharInRecipeList(planeType.recipelist, znak.charAt(0));
            for (int i = 0; i < ilosc; i++) {
                if(String.valueOf(znak.charAt(0)).equals("E")){ /// ENGINE
                    dropItem(new ItemStack(WW2Utils.engines[engineType-1].getItem().id,1,0), 1.5F);
                }else{
                    dropItem(new ItemStack(planeType.recipeItem[index].getItem().id, 1 ,planeType.recipeItem[index].getDamage()), 1.5F);
                }
            }
            index++;
        }
    }

    @Override
    public void markDead()
    {
        if(!world.isRemote)
        {
            label0:
            for(int i = 0; i < size(); i++)
            {
                ItemStack itemstack = getStack(i);
                if(itemstack == null)
                {
                    continue;
                }
                float f = random.nextFloat() * 0.8F + 0.1F;
                float f1 = random.nextFloat() * 0.8F + 0.1F;
                float f2 = random.nextFloat() * 0.8F + 0.1F;
                do
                {
                    if(itemstack.count <= 0)
                    {
                        continue label0;
                    }
                    int k = random.nextInt(21) + 10;
                    if(k > itemstack.count)
                    {
                        k = itemstack.count;
                    }
                    itemstack.count -= k;
                    ItemEntity entityitem = new ItemEntity(world, x + (double)f, y + (double)f1, z + (double)f2, new ItemStack(itemstack.itemId, k, itemstack.getDamage()));
                    float f3 = 0.05F;
                    entityitem.velocityX = (float)random.nextGaussian() * f3;
                    entityitem.velocityY = (float)random.nextGaussian() * f3 + 0.2F;
                    entityitem.velocityZ = (float)random.nextGaussian() * f3;
                    world.spawnEntity(entityitem);
                } while(true);
            }

        }
        for(int j = 0; j < planeType.numPassengers; j++)
        {
            passengerSeats[j].markDead();
        }

        super.markDead();
    }

    @Override
    public boolean isCollidable() //canBeCollidedWith
    {
        return !dead;
    }


    public double getSpeed()
    {
        return Math.sqrt(velocityX * velocityX + velocityZ * velocityZ);
    }

    public double getPrevSpeed()
    {
        return Math.sqrt(prevMotionX * prevMotionX + prevMotionZ * prevMotionZ);
    }

    public void pressKey(int i)
    {
//        mod_Planes.pressKey(i); //modloade packet
        double d = propellerSpeed - (double) planeType.takeOffSpeed;
        if(d < 0.0D)
        {
            d = 0.0D;
        }
        if(health > 0)
        {
                switch(i)
                {
                    case 0: ///// jumpKey
                        velocityPitch -= ((d * planeType.lookUpModifier) / 30D) * Math.cos((rotationRoll * 3.141593F) / 180F);
                        velocityYaw += ((d * planeType.lookUpModifier) / 30D) * Math.sin((rotationRoll * 3.141593F) / 180F);
                        flapsPitchLeft -= 3F;
                        flapsPitchRight -= 3F;
                        break;

                    case 10: /// '\n'
                        velocityRoll -= (((double)(((planeType.maxPropSpeed + (float)engineType) - planeType.takeOffSpeed) * 2.0F) - d) / 30D) * planeType.turnLeftModifier;
                        flapsPitchLeft -= 3F;
                        flapsPitchRight += 3F;
                        break;

                    case 2: /// sneakKey
                        velocityPitch += ((d * planeType.lookDownModifier) / 30D) * Math.cos((rotationRoll * 3.141593F) / 180F);
                        velocityYaw -= ((d * planeType.lookDownModifier) / 30D) * Math.sin((rotationRoll * 3.141593F) / 180F);
                        flapsPitchLeft += 3F;
                        flapsPitchRight += 3F;
                        break;

                    case 11: /// '\013'
                        velocityRoll += (((double)(((planeType.maxPropSpeed + (float)engineType) - planeType.takeOffSpeed) * 2.0F) - d) / 30D) * planeType.turnRightModifier;
                        flapsPitchLeft += 3F;
                        flapsPitchRight -= 3F;
                        break;

                    case 4: /// '\004'
                        if(planeFuel > 0 || world.isRemote)
                        {
                            propellerSpeed += 0.01D * (planeType.acceleration + (double)(engineType / 2));
                            planeFuel--;
                        }
                        break;

                    case 5: /// '\005'
                        propellerSpeed -= 0.02D * (planeType.decceleration + (double)(engineType / 4));
                        break;

                    case 1: /// leftKey
                        if(planeFuel > 0) {
                            velocityYaw -= ((((double) (((planeType.maxPropSpeed + (float) engineType) - planeType.takeOffSpeed) * 2.0F) - d) * planeType.turnLeftModifier) / 20D) * Math.cos((rotationRoll * 3.141593F) / 180F);
                            velocityPitch -= ((((double) (((planeType.maxPropSpeed + (float) engineType) - planeType.takeOffSpeed) * 2.0F) - d) * planeType.turnLeftModifier) / 20D) * Math.sin((rotationRoll * 3.141593F) / 180F);
                            flapsYaw += 3F;
                        }
                        break;

                    case 3: /// rightKey
                        if(planeFuel > 0) {
                            velocityYaw += ((((double) (((planeType.maxPropSpeed + (float) engineType) - planeType.takeOffSpeed) * 2.0F) - d) * planeType.turnRightModifier) / 20D) * Math.cos((rotationRoll * 3.141593F) / 180F);
                            velocityPitch += ((((double) (((planeType.maxPropSpeed + (float) engineType) - planeType.takeOffSpeed) * 2.0F) - d) * planeType.turnRightModifier) / 20D) * Math.sin((rotationRoll * 3.141593F) / 180F);
                            flapsYaw -= 3F;
                        }
                        break;
                }
        }
        if(i == 8)
        {
            for(int l = 0; l < planeType.numPassengers; l++)
            {
                if(!(passengerSeats[l].passenger instanceof WolfEntity))
                {
                    continue;
                }
                WolfEntity entitywolf = (WolfEntity)passengerSeats[l].passenger;
                if(entitywolf.isTamed() && ((PlayerEntity)passenger).name != null && entitywolf.getOwnerName() != null && ((PlayerEntity)passenger).name == entitywolf.getOwnerName())
                {
                    entitywolf.setVehicle(passengerSeats[l]);
                }
            }

            passenger.setVehicle(this);
        }
    }

    public void handleControls(){
//        if(XXX){
//
//        }
    }

    @Override
    public void tick()
    {
        super.tick();
        fallDistance = 0.0F;
        if(boatTimeSinceHit > 0)
        {
            boatTimeSinceHit--;
        }
        if(boatCurrentDamage > 0)
        {
            boatCurrentDamage--;
        }
        prevX = x;
        prevY = y;
        prevZ = z;
        if(SdkToolsRender.minecraft.currentScreen == null && passenger != null && (passenger instanceof PlayerEntity)) //ModLoader.isGUIOpen(null)
        {
            if(false && !world.isRemote) //if(mod_Planes.useMouseControl && !world.isRemote)
            {
//                ModLoader.OpenGUI((EntityPlayer)passenger, new GuiPlaneController(this));
            } else
            {
                if(Keyboard.isKeyDown(SdkToolsRender.minecraft.options.jumpKey.code))
                {
                    pressKey(0);
                }
                if(Keyboard.isKeyDown(SdkToolsRender.minecraft.options.leftKey.code))
                {
                    pressKey(1);
                }
                if(Keyboard.isKeyDown(SdkToolsRender.minecraft.options.sneakKey.code))
                {
                    pressKey(2);
                }
                if(Keyboard.isKeyDown(SdkToolsRender.minecraft.options.rightKey.code))
                {
                    pressKey(3);
                }
                if(Keyboard.isKeyDown(SdkToolsRender.minecraft.options.forwardKey.code))
                {
                    pressKey(4);
                }
                if(Keyboard.isKeyDown(SdkToolsRender.minecraft.options.backKey.code))
                {
                    pressKey(5);
                }
            }
        }

        if(shootDelay > 0) {shootDelay--;}
        if(bombDelay > 0) {bombDelay--;}
        if(flapsPitchLeft < -15F) {flapsPitchLeft = -15F;}
        if(flapsPitchLeft > 15F) {flapsPitchLeft = 15F;}
        if(flapsPitchRight < -15F) {flapsPitchRight = -15F;}
        if(flapsPitchRight > 15F) {flapsPitchRight = 15F;}
        if(flapsYaw < -15F) {flapsYaw = -15F;}
        if(flapsYaw > 15F) {flapsYaw = 15F;}

        flapsYaw *= 0.8F;
        flapsPitchLeft *= 0.8F;
        flapsPitchRight *= 0.8F;
        if(propellerSpeed < 0.0D)
        {
            propellerSpeed = 0.0D;
        }
        if(propellerSpeed > (double)(planeType.maxPropSpeed + (float)engineType))
        {
            propellerSpeed = planeType.maxPropSpeed + (float)engineType;
        }
        if(propellerSpeed > 0.0D && propellerSpeed < 1.0D && soundPosition == 0 && planeFuel > 0)
        {
            world.playSound(this, planeType.startSound, 0.5F, 1.0F); //oryg 1.0F
            soundPosition = planeType.startSoundLength;
        }
        if(propellerSpeed > 1.0D && soundPosition == 0 && planeFuel > 0)
        {
            world.playSound(this, planeType.propSound, 0.5F, 1.0F); //oryg 1.0F
            soundPosition = planeType.propSoundLength;
        }
        if(soundPosition > 0)
        {
            soundPosition--;
        }
        int j = 0;
        if(propellerSpeed > 0.0D && propellerSpeed < 0.20000000000000001D)
        {
            j = 1;
        }
        if(health < planeType.MAX_HEALTH / 2)
        {
            j = (10 * (planeType.MAX_HEALTH - health)) / planeType.MAX_HEALTH; // od 0-10 cyfra na podstawie stopnia uszkodzenia.
        }
        /// P38a - zmieniłem propellerY (*-1), czyli zmieniłem znak. Chyba dla wszystkich "New" należby będzie zmienić, Nie rozumiem jak to naprawiłem ale naprawiłem.
        float mathRolRoll = -rotationRoll;
        double d = (double) planeType.propellerX / 16D; //TODO to może być kod dla Boxa + Pass + Bullets .... uwzględnia wszystkie 3 płaszczyzny
//        double d1 = ((double)plane.propellerY / 16D) * Math.cos((rotationRoll * 3.141593F) / 180F) + ((double)plane.propellerZ / 16D) * -Math.sin((rotationRoll * 3.141593F) / 180F);
//        double d2 = ((double)plane.propellerY / 16D) * -Math.sin((rotationRoll * 3.141593F) / 180F) + ((double)plane.propellerZ / 16D) * Math.cos((rotationRoll * 3.141593F) / 180F);
        double d1 = -((double) planeType.propellerY / 16D) * Math.cos((-rotationRoll * 3.141593F) / 180F) + ((double) planeType.propellerZ / 16D) * -Math.sin((-rotationRoll * 3.141593F) / 180F);
        double d2 = ((double) planeType.propellerY / 16D) * -Math.sin((-rotationRoll * 3.141593F) / 180F) + ((double) planeType.propellerZ / 16D) * Math.cos((-rotationRoll * 3.141593F) / 180F);
        double d3 = Math.cos(((double)(-yaw) / 180D) * Math.PI);
        double d4 = Math.sin(((double)(-yaw) / 180D) * Math.PI);
        double d5 = Math.cos(((double)pitch / 180D) * Math.PI);
        double d6 = Math.sin(((double)pitch / 180D) * Math.PI);
        double d7 = (d * d5 - d1 * d6) * d3 + d2 * d4;
        double d8 = d * d6 + d1 * d5;
        double d9 = (d1 * d6 - d * d5) * d4 + d2 * d3;
        planeType.propellerZ = -planeType.propellerZ;
        for(int k = 0; k < j; k++)
        {
            double ad = (x + random.nextDouble() * 1.5D) - 0.75D;
            double ad1 = ((y + random.nextDouble() - 0.5D)) + 0.25D;
            double ad2 = (z + random.nextDouble() - 0.5D);
            if(health < planeType.MAX_HEALTH / 5)
            {
                world.addParticle("largesmoke", x + d7, y + d8, z + d9, velocityX, velocityY, velocityZ);
            } else
            {
                world.addParticle("smoke", x + d7, y + d8, z + d9, velocityX, velocityY, velocityZ);
            }
            if(health < (0.5 * planeType.MAX_HEALTH) / 5)
            {
                if(Math.random() < 0.2D) {
                    world.addParticle("flame", ad, ad1, ad2, velocityX, velocityY, velocityZ);
                }
            }
        }

        if(world.isRemote)
        {
            if(field_9394_d > 0)
            {
                double d10 = x + (field_9393_e - x) / (double)field_9394_d;
                double d14 = y + (field_9392_f - y) / (double)field_9394_d;
                double d17 = z + (field_9391_g - z) / (double)field_9394_d;
                double d20;
                for(d20 = field_9390_h - (double)yaw; d20 < -180D; d20 += 360D) { }
                for(; d20 >= 180D; d20 -= 360D) { }
                yaw += d20 / (double)field_9394_d;
                pitch += (field_9389_i - (double)pitch) / (double)field_9394_d;
                field_9394_d--;
                setPosition(d10, d14, d17);
                setRotation(yaw, pitch);
            } else
            {
                double d11 = x + velocityX;
                double d15 = y + velocityY;
                double d18 = z + velocityZ;
                setPosition(d11, d15, d18);
                if(onGround)
                {
                    velocityX *= 0.5D;
                    velocityY *= 0.5D;
                    velocityZ *= 0.5D;
                }
                velocityX *= 0.99000000953674316D;
                velocityY *= 0.94999998807907104D;
                velocityZ *= 0.99000000953674316D;
            }
            return;
        }
        if(planeFuel <= 0 && passenger != null && !world.isRemote)
        {
            if(cargoItems[0] != null && cargoItems[0].itemId == ww2Parts.planeFuel.id)  //PALIWO
            {
                planeFuel = planeType.planeFuelAdd;
                removeStack(0, 1);
            } else
            {
                propellerSpeed -= 0.01D * planeType.decceleration;
            }
        }
        if(planeFuel > 0 && passenger != null)
        {
            planeFuel--;
        }
        if((planeType.MAX_HEALTH-health) > (4.5 * planeType.MAX_HEALTH) / 5 && random.nextInt(30) == 0) //samoniszczenie
        {
            damage(this, 1);
        }
        if(passenger != null && (passenger instanceof LivingEntity) && !(passenger instanceof PlayerEntity))
        {
            double d12 = (propellerSpeed + (double)engineType) - (double) planeType.takeOffSpeed;
            if(d12 < 0.0D)
            {
                d12 = 0.0D;
            }
            double d16 = passenger.velocityX;
            double d19 = passenger.velocityY;
            double d21 = passenger.velocityZ;
            double d22 = Math.sqrt(d16 * d16 + d19 * d19 + d21 * d21);
            propellerSpeed += d22;
            double d23 = passenger.yaw;
            double d24 = passenger.pitch;
            if(d23 - (double)yaw > 1.0D)
            {
                yaw += (float) (d12 / 3D);
            }
            if(d23 - (double)yaw < 1.0D)
            {
                yaw -= (float) (d12 / 3D);
            }
            if(d24 - (double)pitch > 1.0D)
            {
                pitch += (float) (d12 / 3D);
            }
            if(d24 - (double)pitch < 1.0D)
            {
                pitch -= (float) (d12 / 3D);
            }
        }
        if(velocityYaw < -5F) {velocityYaw = -5F;}
        if(velocityYaw > 5F) {velocityYaw = 5F;}
        if(velocityPitch < -5F) {velocityPitch = -5F;}
        if(velocityPitch > 5F) {velocityPitch = 5F;}
        if(velocityRoll < -5F) {velocityRoll = -5F;}
        if(velocityRoll > 5F) {velocityRoll = 5F;}
        velocityYaw *= 0.8F;
        velocityPitch *= 0.8F;
        velocityRoll *= 0.8F;
        if(yaw > 180F) {yaw -= 360F;}
        if(yaw < -180F) {yaw += 360F;}
        if(pitch > 180F) {pitch -= 360F;}
        if(pitch < -180F) {pitch += 360F;}
        if(rotationRoll > 180F) {rotationRoll -= 360F;}
        if(rotationRoll < -180F) {rotationRoll += 360F;}
        if(propellerSpeed >= (double)(planeType.maxPropSpeed + 4F) && passenger != null && (passenger instanceof PlayerEntity))
        {
            ((PlayerEntity)passenger).increaseStat(mod_Vehicles.maxSpeed, 1);
        }
        if(y > (double) planeType.maxHeight && pitch < 0.0F)
        {
            pitch *= 0.8F;
        }
        if(y > (double) planeType.maxHeight)
        {
            setPosition(x, planeType.maxHeight, z);
        }
        if ((double)health <= (double)planeType.MAX_HEALTH * 0.2D)
        {
            propellerSpeed -= 0.01D;
        }
        if(propellerSpeed > 0.0D && passenger == null)
        {
            propellerSpeed -= 0.005D * planeType.decceleration;
        }
        double d13 = getSpeed() * 0.9D + propellerSpeed;
        if(d13 < 0.0D)
        {
            d13 = 0.0D;
        }
        velocityX = -((d13 / 10D) * Math.cos(((double)yaw / 180D) * Math.PI) * Math.cos(((double)pitch / 180D) * Math.PI));
        velocityY = motionG - (d13 / 10D) * Math.sin(((double)pitch / 180D) * Math.PI);
        velocityZ = -((d13 / 10D) * Math.sin(((double)yaw / 180D) * Math.PI) * Math.cos(((double)pitch / 180D) * Math.PI));
        if(onGround && passenger == null)
        {
            velocityX = 0.0D;
            velocityY = 0.0D;
            velocityZ = 0.0D;
            if (!planeType.sloped) {
                pitch *= 0.8F;
            }
            propellerSpeed *= 0.8D;
        }
        if(onGround)
        {
            motionG = 0.0D;
            rotationRoll *= 0.8F;
        }
        if((onGround || hasCollided) && Math.sqrt(velocityX * velocityX + velocityY * velocityY + velocityZ * velocityZ) > EXPLOSION_MIN && (pitch > 30F || rotationRoll > 30F || rotationRoll < -30F || horizontalCollision))
        {
            damage(null, planeType.MAX_HEALTH);
        }
        if(!world.isRemote)
        {
            motionG += propellerSpeed / 100D - 0.0245D;
        }
        if(motionG > 0.0D)
        {
            motionG = 0.0D;
        }
        angle += (float)propellerSpeed * 0.07F;
        move(velocityX, velocityY, velocityZ);
        yaw += velocityYaw;
        pitch += velocityPitch;
        rotationRoll += velocityRoll;
        setRotation(yaw, pitch);
        List list = world.getEntities(this, boundingBox.expand(0.2D, 0.0D, 0.2D));
        if(list != null && list.size() > 0)
        {
            for(int j1 = 0; j1 < list.size(); j1++)
            {
                Entity entity = (Entity)list.get(j1);
                boolean flag = true;
                for(int l1 = 0; l1 < planeType.numPassengers; l1++)
                {
                    if(entity == passengerSeats[l1] || passengerSeats[l1].passenger != null && entity == passengerSeats[l1].passenger)
                    {
                        flag = false;
                    }
                }

                if(flag && entity != passenger && entity.isPushable() && (entity instanceof EntityPlaneNew))
                {
                    entity.onCollision(this);
                }
                if(entity != passenger && entity.isPushable())
                {
                    handleCollision(entity);
                }
            }
        }
        if(passenger != null && getPrevSpeed() - getSpeed() > COLLISION_MIN)
        {
            if(lastCollidedEntity != null && !(lastCollidedEntity instanceof ItemEntity))
            {
                lastCollidedEntity.addVelocity(prevMotionX, prevMotionY + 1.0D, prevMotionZ);
                lastCollidedEntity.damage(this, 50); //zderzenie z samolotem
            }
            damage(lastCollidedEntity, 50);
        }
        lastCollidedEntity = null;
        if(passenger != null && passenger.dead)
        {
            passenger = null;
        }
        if(passenger == null && propellerSpeed == 0 && planeType.sloped)
        {
            if(pitch > planeType.slopedPitch)
                pitch = pitch - 1F;
        }
        prevMotionX = velocityX;
        prevMotionY = velocityY;
        prevMotionZ = velocityZ;
    }

    public void handleCollision(Entity entity)
    {
        if(entity.passenger != this && entity.vehicle != this)
        {
            lastCollidedEntity = entity;
        }
    }

    @Override
    public void onCollision(Entity entity)
    {
        if(entity.passenger == this || entity.vehicle == this)
        {
            return;
        }
        for(int i = 0; i < planeType.numPassengers; i++)
        {
            if(entity == passengerSeats[i] || passengerSeats[i].passenger != null && entity == passengerSeats[i].passenger)
            {
                return;
            }
        }

        super.onCollision(entity);
    }

    @Override
    public void updatePassengerPosition()
    {
        if(passenger == null)
        {
            return;
        }
        if(passenger == SdkToolsRender.minecraft.player || (passenger instanceof WolfEntity))
        {
            double d = planeType.playerXOffset/16.0D; //0.0D
            double d1 = (getPassengerRidingHeight() + passenger.getStandingEyeHeight()) * Math.cos((rotationRoll * 3.141593F) / 180F);
            double d2 = -(getPassengerRidingHeight() + passenger.getStandingEyeHeight()) * Math.sin((rotationRoll * 3.141593F) / 180F);
            double d3 = Math.cos(((double)(-yaw) / 180D) * Math.PI);
            double d4 = Math.sin(((double)(-yaw) / 180D) * Math.PI);
            double d5 = Math.cos(((double)pitch / 180D) * Math.PI);
            double d6 = Math.sin(((double)pitch / 180D) * Math.PI);
            double d7 = Math.cos(((double)yaw * Math.PI) / 180D) * 0.4D * d5;
            double d8 = Math.sin(((double)yaw * Math.PI) / 180D) * 0.4D * d5;
            double d9 = (d * d5 - d1 * d6) * d3 + d2 * d4;
            double d10 = d * d6 + d1 * d5;
            double d11 = (d1 * d6 - d * d5) * d4 + d2 * d3;
            passenger.setPosition(x + d9 + d7, y + d10, z + d11 + d8);
//            if(mod_Planes.useMouseControl && !world.isRemote)
//            {
//                passenger.prevYaw = passenger.yaw;
//                passenger.prevPitch = passenger.pitch;
//                passenger.setRotation(yaw + 90F, pitch);
//
////                ((LivingEntity)passenger).bodyYaw = yaw + 90F; ///eskperymentuje z krokodylem
////                ((LivingEntity)passenger).lastBodyYaw = yaw + 90F;
//            }
            return;
        } else
        {
            return;
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbttagcompound)
    {
        NbtList nbttaglist = new NbtList();
        for(int i = 0; i < cargoItems.length; i++)
        {
            if(cargoItems[i] != null)
            {
                NbtCompound nbttagcompound1 = new NbtCompound();
                nbttagcompound1.putByte("Slot", (byte)i);
                cargoItems[i].writeNbt(nbttagcompound1);
                nbttaglist.add(nbttagcompound1);
            }
        }

        nbttagcompound.putFloat("RotationYaw", yaw);
        nbttagcompound.putInt("EngineType", engineType);
        nbttagcompound.put("Items", nbttaglist);
        nbttagcompound.putString("Type", planeType.name);
        nbttagcompound.putInt("Health", health);
    }

    @Override
    protected void readNbt(NbtCompound nbttagcompound)
    {
        planeType = mod_Vehicles.getPlaneTypeNew(nbttagcompound.getString("Type"));
        setBoundingBoxSpacing(planeType.planeWidth, planeType.planeHeight);
        standingEyeHeight = height/2.0F;
        setPosition(x, y, z);
        inventorySize = planeType.numCargoSlots + planeType.numBulletSlots + planeType.numBombSlots + planeType.numRocketSlots + 1;
        NbtList nbttaglist = nbttagcompound.getList("Items");
        cargoItems = new ItemStack[size()];
        for(int i = 0; i < nbttaglist.size(); i++)
        {
            NbtCompound nbttagcompound1 = (NbtCompound)nbttaglist.get(i);
            int k = nbttagcompound1.getByte("Slot") & 0xff;
            if(k >= 0 && k < cargoItems.length)
            {
                cargoItems[k] = new ItemStack(nbttagcompound1);
            }
        }
        health = nbttagcompound.getInt("Health");
        yaw = nbttagcompound.getFloat("RotationYaw");
        engineType = nbttagcompound.getInt("EngineType");
        if(engineType < 1)
        {
            engineType = 1;
        }
        if(engineType > 4)
        {
            engineType = 4;
        }
        passengerSeats = new EntityPassengerSeat[planeType.numPassengers];
        for(int j = 0; j < planeType.numPassengers; j++)
        {
            passengerSeats[j] = new EntityPassengerSeat(world, j, planeType.seatsX[j], planeType.seatsY[j], planeType.seatsZ[j], this);
            world.spawnEntity(passengerSeats[j]);
        }

    }

    @Override
    public float getShadowRadius()
    {
        return 0.0F;
    }

    @Override
    public int size()
    {
        return inventorySize;
    }

    @Override
    public ItemStack getStack(int i)
    {
        return cargoItems[i];
    }

    @Override
    public ItemStack removeStack(int i, int j)
    {
        if(cargoItems[i] != null)
        {
            if(cargoItems[i].count <= j)
            {
                ItemStack itemstack = cargoItems[i];
                cargoItems[i] = null;
                return itemstack;
            }
            ItemStack itemstack1 = cargoItems[i].split(j);
            if(cargoItems[i].count == 0)
            {
                cargoItems[i] = null;
            }
            return itemstack1;
        } else
        {
            return null;
        }
    }

    @Override
    public String getName()
    {
        return planeType.longName;
    }

    @Override
    public int getMaxCountPerStack()
    {
        return 64;
    }

    @Override
    public void markDirty()
    {
    }

    @Override
    public void setStack(int i, ItemStack itemstack)
    {
        cargoItems[i] = itemstack;
        if(itemstack != null && itemstack.count > getMaxCountPerStack())
        {
            itemstack.count = getMaxCountPerStack();
        }
        if(itemstack != null && itemstack.itemId == 263 && i == 0 && passenger != null && (passenger instanceof PlayerEntity))
        {
            ((PlayerEntity)passenger).increaseStat(mod_Vehicles.startPlane, 1);
        }
    }

    @Override
    public boolean interact(PlayerEntity entityplayer)
    {
        if(entityplayer.getHand() != null && entityplayer.getHand().itemId == ww2Parts.planeBlowTorch.id)
        {
            if(health > 0 && health < planeType.MAX_HEALTH)
            {
                world.playSound(this, "ww2:blowtorch", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
                health = Math.min(health + 10, planeType.MAX_HEALTH);
                entityplayer.swingHand();
                entityplayer.getHand().damage(1, entityplayer);
                if(entityplayer.getHand().getDamage() <= 0)
                {
                    entityplayer.inventory.main[entityplayer.inventory.selectedSlot] = null;
                }
            }
            return true;
        }
        if(passenger != null && (passenger instanceof PlayerEntity) && passenger != entityplayer)
        {
            return true;
        }
        if(!world.isRemote && passenger != entityplayer)
        {
            if(passenger != null)
            {
                int i = 0;
                do
                {
                    if(i >= planeType.numPassengers)
                    {
                        break;
                    }
                    if(passengerSeats[i].passenger == null)
                    {
                        entityplayer.setVehicle(passengerSeats[i]);
//                        if(mod_Planes.useMouseControl && !world.isRemote)
//                        {
////                            ModLoader.OpenGUI((EntityPlayer)passenger, new GuiPlaneController(this));
//                        }
                        List list1 = world.collectEntitiesByClass(WolfEntity.class, Box.createCached(x, y, z, x + 1.0D, y + 1.0D, z + 1.0D).expand(16D, 4D, 16D));
                        Iterator iterator1 = list1.iterator();
                        do
                        {
                            if(!iterator1.hasNext())
                            {
                                break;
                            }
                            Entity entity1 = (Entity)iterator1.next();
                            WolfEntity entitywolf1 = (WolfEntity)entity1;
                            if(entitywolf1.isTamed() && entityplayer.name.equals(entitywolf1.getOwnerName()))
                            {
                                int k = 0;
                                while(k < planeType.numPassengers)
                                {
                                    if(passengerSeats[k].passenger == null)
                                    {
                                        entitywolf1.setVehicle(passengerSeats[k]);
                                    }
                                    k++;
                                }
                            }
                        } while(true);
                        break;
                    }
                    i++;
                } while(true);
            } else
            {
                entityplayer.setVehicle(this);
//                if(mod_Planes.useMouseControl && !world.isRemote)
//                {
////                    ModLoader.OpenGUI((EntityPlayer)passenger, new GuiPlaneController(this));
//                }
                List list = world.collectEntitiesByClass(WolfEntity.class, Box.createCached(x, y, z, x + 1.0D, y + 1.0D, z + 1.0D).expand(16D, 4D, 16D));
                Iterator iterator = list.iterator();
                do
                {
                    if(!iterator.hasNext())
                    {
                        break;
                    }
                    Entity entity = (Entity)iterator.next();
                    WolfEntity entitywolf = (WolfEntity)entity;
                    if(entitywolf.isTamed() && entityplayer.name.equals(entitywolf.getOwnerName()))
                    {
                        int j = 0;
                        while(j < planeType.numPassengers)
                        {
                            if(passengerSeats[j].passenger == null)
                            {
                                entitywolf.setVehicle(passengerSeats[j]);
                            }
                            j++;
                        }
                    }
                } while(true);
            }
        }
        return true;
    }

    @Override
    public boolean canPlayerUse(PlayerEntity entityplayer)
    {
        if(dead)
        {
            return false;
        } else
        {
            return entityplayer.getSquaredDistance(this) <= 64D;
        }
    }

//    public boolean shouldRenderAtDistance(double d) {
//        return true;
//    }

    public boolean isFuelled()
    {
        return planeFuel > 0;
    }

    public int getBurnTimeRemainingScaled(int i)
    {
        return (planeFuel * i) / planeType.planeFuelAdd;
    }



//    @Override
    public void fireKey(PlayerEntity entityplayer) {
        if(!world.isRemote && shootDelay <= 0 && planeType.hasGuns && mod_Vehicles.ww2Glass.gameplay.bullets_enabled)
        {
            int j = 0;
            for(int i1 = planeType.numCargoSlots + planeType.numRocketSlots + 1; i1 < planeType.numCargoSlots + planeType.numRocketSlots + planeType.numBulletSlots + 1; i1++)
            {
                if(cargoItems[i1] != null && cargoItems[i1].itemId == ww2Parts.bullet.id)  //AMMO CHANGE
                {
                    j = i1;
                }
            }

            if(j != 0)
            { //TODO spojrz tu
                double d1 = (double) planeType.barrelX / 16D;
                double d3 = -((double) planeType.barrelY / 16D) * Math.cos((rotationRoll * 3.141593F) / 180F) + ((double) planeType.barrelZ / 16D) * -Math.sin((rotationRoll * 3.141593F) / 180F);
                double d5 = ((double) planeType.barrelY / 16D) * Math.sin((rotationRoll * 3.141593F) / 180F) + ((double) planeType.barrelZ / 16D) * Math.cos((rotationRoll * 3.141593F) / 180F);
                double d7 = Math.cos(((double)(-yaw) / 180D) * Math.PI);
                double d9 = Math.sin(((double)(-yaw) / 180D) * Math.PI);
                double d11 = Math.cos(((double)pitch / 180D) * Math.PI);
                double d13 = Math.sin(((double)pitch / 180D) * Math.PI);
                double d15 = (d1 * d11 - d3 * d13) * d7 + d5 * d9;
                double d17 = d1 * d13 + d3 * d11;
                double d19 = (d3 * d13 - d1 * d11) * d9 + d5 * d7;
                d1 -= 3D;
                double d21 = (d1 * d11 - d3 * d13) * d7 + d5 * d9 + random.nextGaussian() / 100D;
                double d22 = d1 * d13 + d3 * d11 + random.nextGaussian() / 100D;
                double d23 = (d3 * d13 - d1 * d11) * d9 + d5 * d7 + random.nextGaussian() / 100D;

                int a;
                if(planeType.barrelZ < 0){
                    a = 0;
                }else{
                    a = 1;
                }

                ((SdkItemGun)gunAircraft.getItem()).onItemRightClickEntity(gunAircraft, world, this, planeType.barrelX / 16F, (float)d17, planeType.barrelZ / 16F, 90F, 0.0F, a);

                shootDelay = planeType.planeShootDelay;
                planeType.barrelZ = -planeType.barrelZ;
                removeStack(j, 1);
            }
        }
    }

//    @Override
    public void bombKey(PlayerEntity entityplayer) {
        if(world.isRemote || bombDelay > 0 || !planeType.hasBombs || !mod_Vehicles.ww2Glass.gameplay.bombs_enabled)
        {
            return;
        }
        int k = 0;
        byte byte0 = 0;
        for(int j1 = planeType.numCargoSlots + planeType.numRocketSlots + planeType.numBulletSlots + 1; j1 < planeType.numCargoSlots + planeType.numRocketSlots + planeType.numBulletSlots + planeType.numBombSlots + 1; j1++)
        {
            if(cargoItems[j1] != null && cargoItems[j1].itemId == ww2Parts.smallBomb.id)
            {
                k = j1;
            }
            if(cargoItems[j1] != null && cargoItems[j1].itemId == ww2Parts.largeBomb.id)
            {
                k = j1;
                byte0 = 1;
            }
            if(cargoItems[j1] != null && cargoItems[j1].itemId == ww2Parts.napalm.id)
            {
                k = j1;
                byte0 = 2;
            }
            if(cargoItems[j1] != null && cargoItems[j1].itemId == ww2Parts.panzerBomb.id)
            {
                k = j1;
                byte0 = 3;
            }
        }

        if(k == 0)
        {
            return;
        }
        double d2 = (double) planeType.bombXOffset / 16D;
        double d4 = -((double) planeType.bombYOffset / 16D) * Math.cos((rotationRoll * 3.141593F) / 180F) + ((double) planeType.bombZOffset / 16D) * -Math.sin((rotationRoll * 3.141593F) / 180F);
        double d6 = ((double) planeType.bombYOffset / 16D) * Math.sin((rotationRoll * 3.141593F) / 180F) + ((double) planeType.bombZOffset / 16D) * Math.cos((rotationRoll * 3.141593F) / 180F);
        double d8 = Math.cos(((double)(-yaw) / 180D) * Math.PI);
        double d10 = Math.sin(((double)(-yaw) / 180D) * Math.PI);
        double d12 = Math.cos(((double)pitch / 180D) * Math.PI);
        double d14 = Math.sin(((double)(-pitch) / 180D) * Math.PI);
        double d16 = (d2 * d12 - d4 * d14) * d8 + d6 * d10;
        double d18 = d2 * d14 + d4 * d12;
        double d20 = (d4 * d14 - d2 * d12) * d10 + d6 * d8;
        if(byte0 == 2 && (passenger instanceof PlayerEntity))
        {
            ((PlayerEntity)passenger).increaseStat(mod_Vehicles.dropNapalm, 1);
        }
        world.spawnEntity(new EntityBomb(world, x + d16, y + d18, z + d20, velocityX, velocityY, velocityZ, byte0)); //bomba
        world.playSound(this, planeType.bombSound, 1.0F, 1.0F);
        removeStack(k, 1);
        bombDelay = planeType.planeBombDelay;
    }

//    @Override
    public void inventoryKey(Minecraft minecraft, PlayerEntity entityplayer) {
//        if(!world.isRemote) {
//            if (SdkTools.minecraft.currentScreen instanceof GuiPlane) {
//                SdkTools.minecraft.setScreen(null);
//            } else if (passenger.vehicle instanceof EntityPlaneNew) {
//                SdkTools.minecraft.setScreen(new GuiPlaneNew(((PlayerEntity)passenger).inventory, (EntityPlaneNew)passenger.vehicle));
//            }
//        }
    }
//
//    @Override
    public void exitKey(PlayerEntity entityplayer) {
        for(int l = 0; l < planeType.numPassengers; l++)
        {
            if(!(passengerSeats[l].passenger instanceof WolfEntity))
            {
                continue;
            }
            WolfEntity entitywolf = (WolfEntity)passengerSeats[l].passenger;
            if(entitywolf.isTamed() && ((PlayerEntity)passenger).name != null && entitywolf.getOwnerName() != null && ((PlayerEntity)passenger).name == entitywolf.getOwnerName())
            {
                entitywolf.setVehicle(passengerSeats[l]);
            }
        }

        passenger.setVehicle(this);
    }

//    @Override
    public void rocketKey(PlayerEntity entityplayer) {
        if(!world.isRemote && shootDelay <= 0 && planeType.hasGuns && mod_Vehicles.ww2Glass.gameplay.bullets_enabled)
        {
            int c = 0;
            byte byte1 = 0;
            for(int p1 = 1; p1 < planeType.numRocketSlots + 1; p1++)
            {
                if(cargoItems[p1] != null && cargoItems[p1].itemId == ww2Parts.rocketAircraft.id)
                {
                    c = p1;
                }
                if(cargoItems[p1] != null && cargoItems[p1].itemId == ww2Parts.rocketAircraftPanzer.id)
                {
                    c = p1;
                    byte1 = 1;
                }
            }

            if(c != 0)
            {
                double e1 = (double) planeType.barrelX / 16D;
                double e3 = -((double) planeType.barrelY / 16D) * Math.cos((rotationRoll * 3.141593F) / 180F) + ((double) planeType.barrelZ / 16D) * -Math.sin((rotationRoll * 3.141593F) / 180F);
                double e11 = Math.cos(((double)pitch / 180D) * Math.PI);
                double e13 = Math.sin(((double)pitch / 180D) * Math.PI);
                double e17 = e1 * e13 + e3 * e11;

                int a;
                if(planeType.barrelZ < 0){
                    a = 0;
                }else{
                    a = 1;
                }

                if(byte1 == 0)
                {
                    ((SdkItemGun)gunRocketAircraft.getItem()).onItemRightClickEntity(gunRocketAircraft, world, this, planeType.barrelX / 16F, (float)e17, planeType.barrelZ / 16F, 90F, 0.0F, a);
                }
                if(byte1 == 1)
                {
                    ((SdkItemGun)gunRocketAircraftPanzer.getItem()).onItemRightClickEntity(gunRocketAircraft, world, this, planeType.barrelX / 16F, (float)e17, planeType.barrelZ / 16F, 90F, 0.0F, a);
                }
                shootDelay = 10; //itemek ma za duzy
                planeType.barrelZ = -planeType.barrelZ;
                removeStack(c, 1);
            }
        }
    }

//    @Override
    public void reloadKey(PlayerEntity entityplayer) {

    }

//    @Override
    public int getPercentHealth() {
        return 0;
    }
//    public RotatedAxes axes;

    Minecraft minecraft = Minecraft.class.cast(FabricLoader.getInstance().getGameInstance());
    public int boatCurrentDamage;
    public int boatTimeSinceHit;
    public int boatRockDirection;
    private int field_9394_d;
    private double field_9393_e;
    private double field_9392_f;
    private double field_9391_g;
    private double field_9390_h;
    private double field_9389_i;
    private double field_9388_j;
    private double field_9387_k;
    private double field_9386_l;
    public double propellerSpeed;
    private double EXPLOSION_MIN;
    private double COLLISION_MIN;
    public static double speed;
    private float length;
    public int health;
    public float flapsYaw;
    public float flapsPitchLeft;
    public float flapsPitchRight;
    private int shootDelay;
    private int planeFuel;
    public float rotationRoll;
    private int soundPosition;
    private int bombDelay;
    private int engineType;
    public float angle;
    public ItemStack cargoItems[];
    public ItemStack gunAircraft;
    public ItemStack gunRocketAircraft;
    public ItemStack gunRocketAircraftPanzer;
    public int inventorySize;
    public EntityPassengerSeat passengerSeats[];
    private double motionG;
    public float velocityYaw;
    public float velocityPitch;
    public float velocityRoll;
    public PlaneTypeNew planeType;
    public Entity lastCollidedEntity;
    public double prevMotionX;
    public double prevMotionY;
    public double prevMotionZ;


    /// BroadCastedEvents
    public void broadcastEventExplode(){

    }



}

