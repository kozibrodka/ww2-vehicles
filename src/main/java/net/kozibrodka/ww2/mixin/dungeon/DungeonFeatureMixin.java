package net.kozibrodka.ww2.mixin.dungeon;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.DungeonFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Random;

@Mixin(DungeonFeature.class)
public abstract class DungeonFeatureMixin {

    @ModifyExpressionValue(
            method = "generate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;getBlockEntity(III)Lnet/minecraft/block/entity/BlockEntity;",
                    ordinal = 0
            )
    )
    private BlockEntity sdk_injectDungeonLoot(BlockEntity original, World world, Random random, int x, int y, int z) {
        if (original instanceof ChestBlockEntity chest) {

            /// Przed Lootem Vanilla wrzucam boxa - 24% na nadpisanie przez Vanilla.
            ItemStack camoItem = rollSkinCrateWW2(random);
            if (camoItem != null) {
                chest.setStack(random.nextInt(chest.size()), camoItem);
            }

        }
        return original;
    }

    @Unique
    private ItemStack rollSkinCrateWW2(Random random) {
       if (random.nextFloat() <= 0.70F) { /// Realna szansa 53%, tak samo jak siodło
           return new ItemStack(mod_Vehicles.skinBox_FokkerColors, 1, 15);
        }
        return null;
    }
}
