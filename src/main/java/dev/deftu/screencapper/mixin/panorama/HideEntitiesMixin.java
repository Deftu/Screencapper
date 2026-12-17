package dev.deftu.screencapper.mixin.panorama;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.deftu.screencapper.screenshot.capture.input.HiddenLayers;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >=1.21 {
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
//?} else {
/*import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
*///?}

@Mixin(EntityRenderDispatcher.class)
public class HideEntitiesMixin {
    @ModifyReturnValue(method = "shouldRender", at = @At("RETURN"))
    private boolean screencapper$hideInPanorama(boolean original, @Local(argsOnly = true) Entity entity) {
        if (!original || !HiddenLayers.hidesPlayers()) return original;
        if (entity == Minecraft.getInstance().player) return true;
        //? if >=1.21 {
        return !HiddenLayers.hidesAllEntities() && !(entity instanceof Player);
        //?} else {
        /*return !HiddenLayers.hidesAllEntities() && !(entity instanceof PlayerEntity);
        *///?}
    }
}
