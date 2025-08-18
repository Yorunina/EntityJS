package net.liopyu.entityjs.util;


import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.liopyu.entityjs.builders.modification.ModifyEntityBuilder;
import net.liopyu.entityjs.events.EntityModificationEventJS;

import java.util.*;
import java.util.function.Consumer;

@EventBusSubscriber
public final class EntityJsDeferred {
    private record Pending(Class<? extends Entity> cls, Consumer<ModifyEntityBuilder> consumer) {
    }

    private static final Map<ResourceLocation, List<Pending>> PENDING = new HashMap<>();

    public static void enqueue(ResourceLocation id, Class<? extends Entity> cls, Consumer<ModifyEntityBuilder> consumer) {
        PENDING.computeIfAbsent(id, k -> new ArrayList<>()).add(new Pending(cls, consumer));
    }

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent e) {
        e.enqueueWork(() -> {
            for (var entry : PENDING.entrySet()) {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(entry.getKey());
                if (type == null) continue;
                for (var p : entry.getValue()) {
                    var mb = (ModifyEntityBuilder) EntityModificationEventJS.getOrCreate(p.cls(), type).getBuilder();
                    p.consumer().accept(mb);
                }
            }
            PENDING.clear();
        });
    }
}