package dev.deftu.screencapper.mixin.input;

import org.spongepowered.asm.mixin.Mixin;

//? if >=1.21 {
import dev.deftu.screencapper.gui.ScreenshotPreview;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?} else {
/*import net.minecraft.client.gui.screens.Screen;
*///?}
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else if >=1.21 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

@Mixin(Screen.class)
public class ScreenOverlayMixin {
    //? if >=26.4 {
    /*@Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("TAIL"))
    private void screencapper$drawPreview(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ScreenshotPreview.renderOverScreen(graphics);
    }
    *///?} else if >=26.1 {
    @Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("TAIL"))
    private void screencapper$drawPreview(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        ScreenshotPreview.renderOverScreen(graphics);
    }
    //?} else if >=1.21.11 {
    /*@Inject(method = "renderWithTooltipAndSubtitles", at = @At("TAIL"))
    private void screencapper$drawPreview(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        ScreenshotPreview.renderOverScreen(graphics);
    }
    *///?} else if >=1.21 {
    /*@Inject(method = "renderWithTooltip", at = @At("TAIL"))
    private void screencapper$drawPreview(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        ScreenshotPreview.renderOverScreen(graphics);
    }
    *///?}
}
