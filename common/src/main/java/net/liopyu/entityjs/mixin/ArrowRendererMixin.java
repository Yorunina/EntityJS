package net.liopyu.entityjs.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.liopyu.entityjs.client.nonliving.KubeJSArrowEntityRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ArrowRenderer.class)
public abstract class ArrowRendererMixin {
    @Redirect(
            method = "render(Lnet/minecraft/world/entity/projectile/AbstractArrow;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/RenderType;entityCutout(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;"))
    private RenderType entityjs$resolveArrowRenderType(ResourceLocation texture, AbstractArrow arrow, float yaw,
                                                       float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                                                       int light) {
        if ((Object) this instanceof KubeJSArrowEntityRenderer<?> renderer) {
            return renderer.resolveArrowRenderType(arrow, texture);
        }
        return RenderType.entityCutout(texture);
    }
}
