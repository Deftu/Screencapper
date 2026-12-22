package dev.deftu.screencapper.mixin.panorama;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.deftu.screencapper.screenshot.capture.input.HiddenLayers;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Objects;

//? if >=1.21 {
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
//?} else {
/*import net.minecraft.client.render.entity.EntityRenderDispatcher;
*///?}

@Mixin(EntityRenderDispatcher.class)
public class HideEntitiesMixin {
    @ModifyReturnValue(method = "shouldRender", at = @At("RETURN"))
    private boolean screencapper$hideInPanorama(boolean original, Entity entity) {
        if (!original || !HiddenLayers.hidesPlayers()) return original;
        if (Objects.equals(entity, Minecraft.getInstance().player)) return true;
        return !HiddenLayers.hidesAllEntities() && !(entity instanceof Player);
    }
}
