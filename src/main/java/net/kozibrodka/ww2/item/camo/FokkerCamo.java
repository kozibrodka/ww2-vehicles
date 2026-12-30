package net.kozibrodka.ww2.item.camo;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.events.TextureListener;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.minecraft.block.Block;
import net.minecraft.block.SlabBlock;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.language.TranslationStorage;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.client.item.CustomTooltipProvider;
import net.modificationstation.stationapi.api.util.Identifier;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

public class FokkerCamo extends ItemVehicleCamo implements CustomTooltipProvider {

    public FokkerCamo(Identifier identifier, VehEnum[] vehE, String[] typeN, int... indexes) {
        super(identifier, vehE, typeN, indexes);
    }

    public FokkerCamo(Identifier identifier, VehEnum vehE, String typeN, int... indexes) {
        super(identifier, vehE, typeN, indexes);
    }

    @Override
    public boolean hasSubtypes() {
        return false;
    }

    @Override
    public int getMaxDamage() {
        return 0;
    }


    @Override
    public boolean useOnBlock(ItemStack stack, PlayerEntity user, World world, int x, int y, int z, int side) {
        if(world.getBlockId(x, y, z) == Block.DIAMOND_BLOCK.id && side == 1 && mod_Vehicles.DEV_ENV && Arrays.asList(FokkerCamo.ADMIN_NAMES).contains(user.name)){
            stack.setDamage((stack.getDamage() + 1) % 16); /// Dev Debug Camo change.
            return true;
        }
        return false;
    }


    @Override
    @Environment(EnvType.CLIENT)
    public int getTextureId(int damage) {
        return switch (damage) {
            case 1 -> TextureListener.fokker_camo_black;
            case 2 -> TextureListener.fokker_camo_green;
            case 3 -> TextureListener.fokker_camo_brown;
            case 4 -> TextureListener.fokker_camo_blue;
            case 5 -> TextureListener.fokker_camo_purple;
            case 6 -> TextureListener.fokker_camo_cyan;
            case 7 -> TextureListener.fokker_camo_lightgray;
            case 8 -> TextureListener.fokker_camo_gray;
            case 9 -> TextureListener.fokker_camo_pink;
            case 10 -> TextureListener.fokker_camo_lime;
            case 11 -> TextureListener.fokker_camo_yellow;
            case 12 -> TextureListener.fokker_camo_lightblue;
            case 13 -> TextureListener.fokker_camo_magenta;
            case 14 -> TextureListener.fokker_camo_orange;
            case 15 -> TextureListener.fokker_camo_white;
            default -> TextureListener.fokker_camo_red;
        };
    }

    @Override
    @Environment(EnvType.CLIENT)
    public String getTranslationKey(ItemStack stack) {
        int dmg = stack.getDamage();
        /// AMI widzi unikalny klucz dla meta > 0 i ponieważ brak go w .lang, pomija warianty 1..15
        return dmg == 0 ? super.getTranslationKey() : super.getTranslationKey() + "." + dmg;
    }


    @Override
    @Environment(EnvType.CLIENT)
    public String[] getTooltip(ItemStack stack, String originalTooltip) {
        int dmg = stack.getDamage();

        String baseName = I18n.getTranslation(super.getTranslationKey() + ".name." + COLOR_NAMES[dmg & 15]);
        return new String[]{baseName};

        /// toolTip na przyszłość.
//        String colorKey = (dmg >= 0 && dmg < COLOR_NAMES.length) ? COLOR_NAMES[dmg] : "red";
//        String subLine = "§7" + I18n.getTranslation("ww2.camo.color." + colorKey);
//        return new String[]{ baseName, subLine };
    }

    public static final String[] COLOR_NAMES = new String[]{"red", "black", "green", "brown", "blue", "purple", "cyan", "lightgray", "gray", "pink", "lime", "yellow", "lightblue", "magenta", "orange", "white"};

    public static final String[] ADMIN_NAMES = new String[]{"KOZIBRODKA", "wrocha66", "CTSG", "JjayJoker"};

}
