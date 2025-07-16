package net.liopyu.entityjs;

import com.mojang.logging.LogUtils;
import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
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
import org.slf4j.Logger;

public class EntityJSPlugin implements KubeJSPlugin {
    public static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void registerBuilderTypes(BuilderTypeRegistry registry) {
        registry.of(Registries.ENTITY_TYPE, reg -> {
            reg.add(ResourceLocation.parse("entityjs:nonliving"), BaseEntityJSBuilder.class, BaseEntityJSBuilder::new);
            reg.add(ResourceLocation.parse("entityjs:living"), BaseLivingEntityJSBuilder.class, BaseLivingEntityJSBuilder::new);
            reg.add(ResourceLocation.parse("entityjs:mob"), MobEntityJSBuilder.class, MobEntityJSBuilder::new);
            reg.add(ResourceLocation.parse("entityjs:animal"), AnimalEntityJSBuilder.class, AnimalEntityJSBuilder::new);
            reg.add(ResourceLocation.parse("entityjs:watercreature"), WaterEntityJSBuilder.class, WaterEntityJSBuilder::new);
            reg.add(ResourceLocation.parse("entityjs:tamable"), TameableMobJSBuilder.class, TameableMobJSBuilder::new);
            reg.add(ResourceLocation.parse("entityjs:arrow"), ArrowEntityJSBuilder.class, ArrowEntityJSBuilder::new);
            reg.add(ResourceLocation.parse("entityjs:projectile"), ProjectileEntityJSBuilder.class, ProjectileEntityJSBuilder::new);
            reg.add(ResourceLocation.parse("entityjs:geckolib_projectile"), ProjectileAnimatableJSBuilder.class, ProjectileAnimatableJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:zombie"), ZombieJSBuilder.class, ZombieJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:allay"), AllayJSBuilder.class, AllayJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:axolotl"), AxolotlJSBuilder.class, AxolotlJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:bat"), BatJSBuilder.class, BatJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:bee"), BeeJSBuilder.class, BeeJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:blaze"), BlazeJSBuilder.class, BlazeJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:boat"), BoatJSBuilder.class, BoatJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:camel"), CamelJSBuilder.class, CamelJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:cat"), CatJSBuilder.class, CatJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:chicken"), ChickenJSBuilder.class, ChickenJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:cow"), CowJSBuilder.class, CowJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:creeper"), CreeperJSBuilder.class, CreeperJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:dolphin"), DolphinJSBuilder.class, DolphinJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:donkey"), DonkeyJSBuilder.class, DonkeyJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:enderman"), EnderManJSBuilder.class, EnderManJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:evoker"), EvokerJSBuilder.class, EvokerJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:ghast"), GhastJSBuilder.class, GhastJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:goat"), GoatJSBuilder.class, GoatJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:guardian"), GuardianJSBuilder.class, GuardianJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:horse"), HorseJSBuilder.class, HorseJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:illusioner"), IllusionerJSBuilder.class, IllusionerJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:iron_golem"), IronGolemJSBuilder.class, IronGolemJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:panda"), PandaJSBuilder.class, PandaJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:parrot"), ParrotJSBuilder.class, ParrotJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:eye_of_ender"), EyeOfEnderJSBuilder.class, EyeOfEnderJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:piglin"), PiglinJSBuilder.class, PiglinJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:wither"), WitherJSBuilder.class, WitherJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:slime"), SlimeJSBuilder.class, SlimeJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:wolf"), WolfJSBuilder.class, WolfJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:skeleton"), SkeletonJSBuilder.class, SkeletonJSBuilder::new);
            reg.add(ResourceLocation.parse("minecraft:trident"), TridentJSBuilder.class, TridentJSBuilder::new);

        });

    }

    @Override
    public void registerBindings(BindingRegistry event) {
        event.add("EntityJSUtils", EntityJSUtils.class);
    }

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(EventHandlers.EntityJSEvents);
    }
}
