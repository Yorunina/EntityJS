package net.liopyu.entityjs.entities.nonliving.entityjs;

import net.liopyu.entityjs.builders.nonliving.BaseNonAnimatableEntityBuilder;
import net.liopyu.entityjs.builders.nonliving.entityjs.ArrowEntityBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.projectile.AbstractArrow;

public interface IArrowEntityJS {
    BaseNonAnimatableEntityBuilder<?> getArrowBuilder();

    void setPickUpItem(ItemStack stack);

    void copyArrowStateFrom(AbstractArrow source);
}
