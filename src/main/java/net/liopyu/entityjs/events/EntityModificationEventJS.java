package net.liopyu.entityjs.events;

import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.typings.Info;
import dev.latvian.mods.kubejs.typings.Param;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.liopyu.entityjs.builders.modification.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.Projectile;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class EntityModificationEventJS implements KubeEvent {
    public static final Map<EntityType<?>, EntityModificationEventJS> eventMap = new HashMap<>();
    private final Object builder;
    private final Entity entity;
    private final Class<? extends Entity> entityClass;

    public EntityModificationEventJS(EntityType<?> entityType, Entity entity) {
        this.entity = entity;
        this.builder = determineModificationType(entityType, entity);
        entityClass = null;
    }

    public EntityModificationEventJS(EntityType<?> entityType, Class<? extends Entity> entityClass) {
        this.entity = null;
        this.entityClass = entityClass;
        this.builder = determineModificationType(entityClass, entityType);
    }

    public static EntityModificationEventJS getOrCreate(EntityType<?> entityType, Entity entity) {
        if (!eventMap.containsKey(entityType)) {
            var event = new EntityModificationEventJS(entityType, entity);
            eventMap.put(entityType, event);
            return event;
        }
        return eventMap.get(entityType);
    }

    public static EntityModificationEventJS getOrCreate(Class<? extends Entity> entityClass, EntityType<?> entityType) {
        if (!eventMap.containsKey(entityType)) {
            var event = new EntityModificationEventJS(entityType, entityClass);
            eventMap.put(entityType, event);
            return event;
        }
        return eventMap.get(entityType);
    }

    @HideFromJS
    public Object getBuilder() {
        return builder;
    }


    @Info(value = """
            Entity type modification event. Allows modification of methods for any existing entity.\s
            \s
            This event determines the entity's type and uses the appropriate builder for modification.\s
            \s
            Builders:\s
                - ModifyPathfinderMobBuilder: For entities extending {@link PathfinderMob}\s
                - ModifyMobBuilder: For entities extending {@link Mob}\s
                - ModifyLivingEntityBuilder: For entities extending {@link LivingEntity}\s
                - ModifyEntityBuilder: For entities extending {@link Entity}\s
            \s
            Example usage:\s
            ```javascript
            EntityJSEvents.modifyEntity(event => {
                event.modify("minecraft:zombie", builder => {
                    builder.onRemovedFromWorld(entity => {
                        // Execute code when the zombie is removed from the world.
                    })
                })
            })
            ```
            """, params = {
            @Param(name = "entityType", value = "The entity type to modify"),
            @Param(name = "modifyBuilder", value = "A consumer to modify the entity type."),
    })
    public void modify(EntityType<?> entityType, Consumer<? extends ModifyEntityBuilder> modifyBuilder) {
        var entity = this.entity;
        boolean entityTypeMatch = entityType == entity.getType();
        if (!entityTypeMatch) return;
        Object builder = getOrCreate(entityType, entity).getBuilder();
        if (builder instanceof ModifyProjectileBuilder) {
            ((Consumer<ModifyProjectileBuilder>) modifyBuilder).accept((ModifyProjectileBuilder) builder);
        } else if (builder instanceof ModifyPathfinderMobBuilder) {
            ((Consumer<ModifyPathfinderMobBuilder>) modifyBuilder).accept((ModifyPathfinderMobBuilder) builder);
        } else if (builder instanceof ModifyMobBuilder) {
            ((Consumer<ModifyMobBuilder>) modifyBuilder).accept((ModifyMobBuilder) builder);
        } else if (builder instanceof ModifyLivingEntityBuilder) {
            ((Consumer<ModifyLivingEntityBuilder>) modifyBuilder).accept((ModifyLivingEntityBuilder) builder);
        } else if (builder instanceof ModifyEntityBuilder) {
            ((Consumer<ModifyEntityBuilder>) modifyBuilder).accept((ModifyEntityBuilder) builder);
        } else {
            throw new IllegalArgumentException("Unsupported builder type or consumer type.");
        }
    }

    public ModifyEntityBuilder determineModificationType(EntityType<?> type, Entity entity) {
        if (entity instanceof PathfinderMob) {
            return new ModifyPathfinderMobBuilder(type);
        } else if (entity instanceof Mob) {
            return new ModifyMobBuilder(type);
        } else if (entity instanceof LivingEntity) {
            return new ModifyLivingEntityBuilder(type);
        } else if (entity instanceof Projectile) {
            return new ModifyProjectileBuilder(type);
        } else {
            return new ModifyEntityBuilder(type);
        }
    }

    public ModifyEntityBuilder determineModificationType(Class<? extends Entity> cls, EntityType<?> type) {
        if (PathfinderMob.class.isAssignableFrom(cls)) {
            return new ModifyPathfinderMobBuilder(type);
        } else if (Mob.class.isAssignableFrom(cls)) {
            return new ModifyMobBuilder(type);
        } else if (LivingEntity.class.isAssignableFrom(cls)) {
            return new ModifyLivingEntityBuilder(type);
        } else if (Projectile.class.isAssignableFrom(cls)) {
            return new ModifyProjectileBuilder(type);
        } else {
            return new ModifyEntityBuilder(type);
        }
    }
}