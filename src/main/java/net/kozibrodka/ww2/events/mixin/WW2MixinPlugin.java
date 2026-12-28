package net.kozibrodka.ww2.events.mixin;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public class WW2MixinPlugin implements IMixinConfigPlugin {

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
//        System.out.println("MIXIN STUFF");
//        if (mixinClassName.equals("net.danygames2014.unitweaks.mixin.bugfixes.leggingsridingfix.PlayerEntityRendererMixin")){
//            System.out.println("mod_WW2: disabling Unitweak's 'Leggins Riding Fix' mixin");
//            return false;
//        }

//        if (mixinClassName.equals("net.kozibrodka.mocreatures.mixin.SpongeMixin")) {
//            return !FabricLoader.getInstance().isModLoaded("goldentweaks") || !FabricLoader.getInstance().isModLoaded("nowobtainablerecipes");
//        } else if(mixinClassName.equals("net.kozibrodka.mocreatures.mixin.RecipeManagerMixin")){
//            return FabricLoader.getInstance().isModLoaded("aether");
//        } else
//        {
//            return true;
//        }
        return true;
    }

    @Override
    public void onLoad(String mixinPackage) {

    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {

    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

    }
}
