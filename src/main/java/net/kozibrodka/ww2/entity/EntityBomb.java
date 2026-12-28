package net.kozibrodka.ww2.entity;

import net.kozibrodka.ww2.entity.bullet.BombEnum;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;
import net.modificationstation.stationapi.api.server.entity.EntitySpawnDataProvider;
import net.modificationstation.stationapi.api.util.Identifier;

public class EntityBomb extends Entity implements EntitySpawnDataProvider
{

    public EntityBomb(World world)
    {
        super(world);
        fallTime = 0;
    }

    public EntityBomb(World world, double d, double d1, double d2,
                      int i)
    {
        super(world);
        fallTime = 0;
        bombType = i;
        blocksSameBlockSpawning = true;
        setBoundingBoxSpacing(0.98F, 0.98F);
        standingEyeHeight = height / 2.0F;
        setPosition(d, d1, d2);
        velocityX = 0.0D;
        velocityY = 0.0D;
        velocityZ = 0.0D;
        prevX = d;
        prevY = d1;
        prevZ = d2;
    }

    public EntityBomb(World world, double d, double d1, double d2)
    {
        super(world);
        fallTime = 0;
        blocksSameBlockSpawning = true;
        setBoundingBoxSpacing(0.98F, 0.98F);
        standingEyeHeight = height / 2.0F;
        setPosition(d, d1, d2);
        velocityX = 0.0D;
        velocityY = 0.0D;
        velocityZ = 0.0D;
        prevX = d;
        prevY = d1;
        prevZ = d2;
    }

    public EntityBomb(World world, double spawnX, double spawnY, double spawnZ,
                      double velX, double velY, double velZ, int type, BombEnum bombE)
    {
        super(world);
        fallTime = 0;
        bombType = type;
        blocksSameBlockSpawning = true;
        setBoundingBoxSpacing(0.98F, 0.98F);
        standingEyeHeight = height / 2.0F;
        setPosition(spawnX, spawnY, spawnZ);
        velocityX = velX;
        velocityY = velY;
        velocityZ = velZ;
        prevX = spawnX;
        prevY = spawnY;
        prevZ = spawnZ;
        bombEnum = bombE;
    }

    @Override
    protected void initDataTracker()
    {
    }

    @Override
    public boolean isCollidable()
    {
        return !dead;
    }

    @Override
    public void tick()
    {
        if(fallTime == 0  && mod_Vehicles.ww2Glass.dev_donfig.debugShellFreeze) { /// DEBUG for setting ShellPosParameters for Tanks. ^
            velocityX = 0;
            velocityY = 0;
            velocityZ = 0;
            return;
        }

        //TODO kolizja - np. z lecącym samolotem...

        prevX = x;
        prevY = y;
        prevZ = z;
        fallTime++;
        velocityY -= 0.039999999105930328D;
        move(velocityX, velocityY, velocityZ);
        velocityX *= 0.98000001907348633D;
        velocityY *= 0.98000001907348633D;
        velocityZ *= 0.98000001907348633D;
        int i = MathHelper.floor(x);
        int j = MathHelper.floor(y);
        int k = MathHelper.floor(z);
        if(onGround)
        {
            velocityX *= 0.69999998807907104D;
            velocityZ *= 0.69999998807907104D;
            velocityY *= -0.5D;
            markDead();
            label0:
            switch(bombEnum)
            {
                default:
                    break;

                case SMALL: // '\0'
                    world.createExplosion(null, x, y, z, 3F);
                    break;

                case BIG: // '\001'
                    world.createExplosion(null, x, y, z, 6F);
                    break;
                case AP: // '\001' ///panzer
                    Explosion explosion = new Explosion(world, null, x, (float)y, (float)z, 5F);
                    explosion.explode();
                    world.playSound(x, y, z, "random.explode", 4F, (1.0F + (world.random.nextFloat() - world.random.nextFloat()) * 0.2F) * 0.7F);
                    for(int a = 0; a < 32; a++)
                    {
                        world.addParticle("explode", x, y, z, world.random.nextDouble() - 0.5D, world.random.nextDouble() - 0.5D, world.random.nextDouble() - 0.5D);
                        world.addParticle("smoke", x, y, z, world.random.nextDouble() - 0.5D, world.random.nextDouble() - 0.5D, world.random.nextDouble() - 0.5D);
                    }
                    break;

                case NAPALM: // '\002'
                    int l = i - 3; //TODO - nowe właściwości do SDK_EXPLOSION  - wybuch bez DMG dla Entity. - zrobie eksplozje na sam ogień wtedy.
                    do
                    {
                        if(l >= i + 3)
                        {
                            break label0;
                        }
                        for(int i1 = j - 2; i1 < j + 2; i1++)
                        {
                            for(int j1 = k - 3; j1 < k + 3; j1++)
                            {
                                if(world.getMaterial(l, i1, j1) == Material.AIR)
                                {
                                    world.setBlock(l, i1, j1, Block.FIRE.id);
                                }
                            }

                        }

                        l++;
                    } while(true);
            }
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbttagcompound)
    {
        nbttagcompound.putByte("Tile", (byte)bombType);
    }

    @Override
    protected void readNbt(NbtCompound nbttagcompound)
    {
        bombType = nbttagcompound.getByte("Tile") & 0xff;
    }

    @Override
    public float getShadowRadius()
    {
        return 0.0F;
    }

    public World getWorld()
    {
        return world;
    }

    public int bombType;
    public int fallTime;
    public BombEnum bombEnum = BombEnum.NULL;

    @Override
    public Identifier getHandlerIdentifier() {
        return Identifier.of(mod_Vehicles.MOD_ID, "Bomb");
    }
}
