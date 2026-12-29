package net.kozibrodka.ww2.item.camo;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kozibrodka.sdk_api.utils.VehEnum;
import net.minecraft.block.Block;
import net.minecraft.block.SlabBlock;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.modificationstation.stationapi.api.util.Identifier;

public class FokkerCamo extends ItemVehicleCamo {

    public FokkerCamo(Identifier identifier, VehEnum[] vehE, String[] typeN, int... indexes) {
        super(identifier, vehE, typeN, indexes);
        this.setMaxDamage(0);
    }

    public FokkerCamo(Identifier identifier, VehEnum vehE, String typeN, int... indexes) {
        super(identifier, vehE, typeN, indexes);
        this.setMaxDamage(0);
    }

    //todo debug -- zmiana mety na kliknięcie żeby zobaczyć czy "ukrycie" działa dobrze.
    // jakieś wiadomości ale punch nie interact? - to tak na pewno 100%.
    // pudełko do losowania z tablicą z % na daną metę.

    @Override
    @Environment(EnvType.CLIENT)
    public int getTextureId(int damage) {
        return Block.SLAB.getTexture(2, damage);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public String getTranslationKey(ItemStack stack) {
        return super.getTranslationKey() + "." + names[stack.getDamage()];
    }

    public static final String[] names = new String[]{"black", "red", "green", "brown", "blue", "purple", "cyan", "lightgray", "gray", "pink", "lime", "yellow", "lightblue", "magenta", "orange", "white"};
}
