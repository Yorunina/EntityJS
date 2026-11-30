package net.liopyu.entityjs.mixin;

import net.liopyu.entityjs.builders.nonliving.entityjs.ArrowEntityBuilder;
import net.liopyu.entityjs.entities.nonliving.entityjs.IArrowEntityJS;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {
    @Unique
    private boolean entityjs$canPassThroughBlocks() {
        return (Object) this instanceof IArrowEntityJS arrow
                && arrow.getArrowBuilder() instanceof ArrowEntityBuilder<?> builder
                && builder.canPassThroughBlocks;
    }

    @Redirect(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;"))
    private VoxelShape entityjs$arrowCollisionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return entityjs$canPassThroughBlocks() ? Shapes.empty() : state.getCollisionShape(level, pos);
    }

    @Redirect(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;"))
    private BlockHitResult entityjs$arrowBlockHit(Level level, ClipContext context) {
        if (!entityjs$canPassThroughBlocks()) {
            return level.clip(context);
        }

        // A block hit would shorten the segment used for entity hits.
        Vec3 end = context.getTo();
        Vec3 backwards = context.getFrom().subtract(end);
        return BlockHitResult.miss(end, Direction.getNearest(backwards.x, backwards.y, backwards.z),
                BlockPos.containing(end));
    }
}
