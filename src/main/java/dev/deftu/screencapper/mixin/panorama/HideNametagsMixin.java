package dev.deftu.screencapper.mixin.panorama;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.deftu.screencapper.screenshot.capture.input.HiddenLayers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >=1.21 {
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRenderer;
//?} else {
/*import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
*///?}
//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
//?} else if >=1.21.2 {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
*///?} else if >=1.21 {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
*///?}
//? if >=26.1 {
import net.minecraft.client.renderer.state.level.CameraRenderState;
//?} else if >=1.21.9 {
/*import net.minecraft.client.renderer.state.CameraRenderState;
*///?}

@Mixin(EntityRenderer.class)
public class HideNametagsMixin {
    //? if >=26.1 {
    @WrapWithCondition(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"))
    private boolean screencapper$hideNametag(EntityRenderer<?, ?> renderer, EntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        return !HiddenLayers.hidesNametags();
    }
    //?} else if >=1.21.9 {
    /*@WrapWithCondition(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;submitNameTag(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V"))
    private boolean screencapper$hideNametag(EntityRenderer<?, ?> renderer, EntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        return !HiddenLayers.hidesNametags();
    }
    *///?} else if >=1.21.2 {
    /*@WrapWithCondition(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;renderNameTag(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"))
    private boolean screencapper$hideNametag(EntityRenderer<?, ?> renderer, EntityRenderState state, Component name, PoseStack poseStack, MultiBufferSource buffers, int light) {
        return !HiddenLayers.hidesNametags();
    }
    *///?} else if >=1.21 {
    /*@WrapWithCondition(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;renderNameTag(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IF)V"))
    private boolean screencapper$hideNametag(EntityRenderer<?> renderer, Entity entity, Component name, PoseStack poseStack, MultiBufferSource buffers, int light, float partialTick) {
        return !HiddenLayers.hidesNametags();
    }
    *///?} else {
    /*@WrapWithCondition(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/EntityRenderer;renderNameTag(Lnet/minecraft/entity/Entity;DDD)V"))
    private boolean screencapper$hideNametag(EntityRenderer<?> renderer, Entity entity, double x, double y, double z) {
        return !HiddenLayers.hidesNametags();
    }
    *///?}
}
