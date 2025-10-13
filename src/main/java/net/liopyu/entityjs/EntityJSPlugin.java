package net.liopyu.entityjs;

import com.mojang.logging.LogUtils;
import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.registry.BuilderBase;
import dev.latvian.mods.kubejs.registry.BuilderFactory;
import dev.latvian.mods.kubejs.registry.BuilderTypeRegistry;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import net.liopyu.entityjs.builders.living.entityjs.*;
import net.liopyu.entityjs.builders.living.vanilla.*;
import net.liopyu.entityjs.builders.nonliving.entityjs.ArrowEntityJSBuilder;
import net.liopyu.entityjs.builders.nonliving.entityjs.BaseEntityJSBuilder;
import net.liopyu.entityjs.builders.nonliving.entityjs.ProjectileAnimatableJSBuilder;
import net.liopyu.entityjs.builders.nonliving.entityjs.ProjectileEntityJSBuilder;
import net.liopyu.entityjs.builders.nonliving.vanilla.BoatJSBuilder;
import net.liopyu.entityjs.builders.nonliving.vanilla.EyeOfEnderJSBuilder;
import net.liopyu.entityjs.builders.nonliving.vanilla.TridentJSBuilder;
import net.liopyu.entityjs.util.EntityJSHelperClass;
import net.liopyu.entityjs.util.EntityJSUtils;
import net.liopyu.entityjs.util.EventHandlers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.util.function.Supplier;

public class EntityJSPlugin implements KubeJSPlugin {
    public static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void registerBuilderTypes(BuilderTypeRegistry registry) {
        //  boolean useRL = isKubeJSAtLeast("7.2.0");
        registry.of(Registries.ENTITY_TYPE, reg -> {
            reg.add(/** reg, useRL,  */ResourceLocation.parse("entityjs:nonliving"), BaseEntityJSBuilder.class, BaseEntityJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("entityjs:living"), BaseLivingEntityJSBuilder.class, BaseLivingEntityJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("entityjs:mob"), MobEntityJSBuilder.class, MobEntityJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("entityjs:animal"), AnimalEntityJSBuilder.class, AnimalEntityJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("entityjs:watercreature"), WaterEntityJSBuilder.class, WaterEntityJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("entityjs:tamable"), TameableMobJSBuilder.class, TameableMobJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("entityjs:arrow"), ArrowEntityJSBuilder.class, ArrowEntityJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("entityjs:projectile"), ProjectileEntityJSBuilder.class, ProjectileEntityJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("entityjs:geckolib_projectile"), ProjectileAnimatableJSBuilder.class, ProjectileAnimatableJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:zombie"), ZombieJSBuilder.class, ZombieJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:allay"), AllayJSBuilder.class, AllayJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:axolotl"), AxolotlJSBuilder.class, AxolotlJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:bat"), BatJSBuilder.class, BatJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:bee"), BeeJSBuilder.class, BeeJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:blaze"), BlazeJSBuilder.class, BlazeJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:boat"), BoatJSBuilder.class, BoatJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:camel"), CamelJSBuilder.class, CamelJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:cat"), CatJSBuilder.class, CatJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:chicken"), ChickenJSBuilder.class, ChickenJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:cow"), CowJSBuilder.class, CowJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:creeper"), CreeperJSBuilder.class, CreeperJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:dolphin"), DolphinJSBuilder.class, DolphinJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:donkey"), DonkeyJSBuilder.class, DonkeyJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:enderman"), EnderManJSBuilder.class, EnderManJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:evoker"), EvokerJSBuilder.class, EvokerJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:ghast"), GhastJSBuilder.class, GhastJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:goat"), GoatJSBuilder.class, GoatJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:guardian"), GuardianJSBuilder.class, GuardianJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:horse"), HorseJSBuilder.class, HorseJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:illusioner"), IllusionerJSBuilder.class, IllusionerJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:iron_golem"), IronGolemJSBuilder.class, IronGolemJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:panda"), PandaJSBuilder.class, PandaJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:parrot"), ParrotJSBuilder.class, ParrotJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:eye_of_ender"), EyeOfEnderJSBuilder.class, EyeOfEnderJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:piglin"), PiglinJSBuilder.class, PiglinJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:wither"), WitherJSBuilder.class, WitherJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:slime"), SlimeJSBuilder.class, SlimeJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:wolf"), WolfJSBuilder.class, WolfJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:skeleton"), SkeletonJSBuilder.class, SkeletonJSBuilder::new);
            reg.add(/** reg, useRL,  */ResourceLocation.parse("minecraft:trident"), TridentJSBuilder.class, TridentJSBuilder::new);
        });
    }
/*
    private static boolean isKubeJSAtLeast(String min) {
        String v = ModList.get().getModContainerById("kubejs")
                .map(c -> c.getModInfo().getVersion().toString())
                .orElse("0.0.0");
        return compareVersions(v, min) >= 0;
    }

    private static int compareVersions(String a, String b) {
        String[] as = a.replaceAll("[^0-9.]"), "").split("\\.");
        String[] bs = b.replaceAll("[^0-9.]"), "").split("\\.");
        int n = Math.max(as.length, bs.length);
        for (int i = 0; i < n; i++) {
            int ai = i < as.length && as[i].length() > 0 ? Integer.parseInt(as[i]) : 0;
            int bi = i < bs.length && bs[i].length() > 0 ? Integer.parseInt(bs[i]) : 0;
            if (ai != bi) return ai - bi;
        }
        return 0;
    }

    private static <T> voidreg.add(Object reg, boolean useRL, String id, Class<? extends BuilderBase<? extends T>> cls, BuilderFactory sup) {
        try {
            Class<?> rc = Class.forName("dev.latvian.mods.kubejs.registry.BuilderTypeRegistryHandler$RegConsumer");
            if (useRL) {
                Method m = rc.getMethod("add"), ResourceLocation.class, Class.class, BuilderFactory.class);
                m.invoke(reg, ResourceLocation.parse(id), cls, sup);
            } else {
                try {
                    Method m = rc.getMethod("add"), String.class, Class.class, BuilderFactory.class);
                    m.invoke(reg, id, cls, sup);
                } catch (NoSuchMethodException e) {
                    Method m = rc.getMethod("add"), ResourceLocation.class, Class.class, BuilderFactory.class);
                    m.invoke(reg, ResourceLocation.parse(id), cls, sup);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }*/


    @Override
    public void registerBindings(BindingRegistry event) {
        event.add("EntityJSUtils", EntityJSUtils.class);
    }

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(EventHandlers.EntityJSEvents);
    }
}
