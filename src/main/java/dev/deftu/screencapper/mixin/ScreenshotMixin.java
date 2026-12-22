package dev.deftu.screencapper.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.deftu.screencapper.ShutterSound;
import dev.deftu.screencapper.metadata.MetadataCollector;
import dev.deftu.screencapper.screenshot.ScreenshotCapture;
import dev.deftu.screencapper.screenshot.capture.CaptureKind;
import dev.deftu.screencapper.screenshot.capture.CaptureResults;
import dev.deftu.screencapper.screenshot.capture.CaptureSource;
import dev.deftu.screencapper.screenshot.capture.FastCapture;
import net.minecraft.client.Screenshot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

import java.io.File;
import java.util.Map;

//? if >=1.21 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;
//?} else {
/*import dev.deftu.screencapper.chat.LegacyChatSuppression;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.text.LiteralText;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

@Mixin(value = Screenshot.class, priority = 1100)
public class ScreenshotMixin {
    //? if >=1.21 {
    @ModifyReturnValue(method = "getFile(Ljava/io/File;)Ljava/io/File;", at = @At("RETURN"))
    //?} else {
    /*@ModifyReturnValue(method = "nextScreenshotFile(Ljava/io/File;)Ljava/io/File;", at = @At("RETURN"))
    *///?}
    private static File screencapper$nameVanilla(File original, File directory) {
        File file = ScreenshotCapture.vanillaFile(directory);
        return file != null ? file : original;
    }

    //? if >=1.21 {
    @ModifyVariable(method = "grab", at = @At("HEAD"), argsOnly = true)
    private static Consumer<Component> screencapper$wrapMessage(Consumer<Component> consumer) {
        return ScreenshotCapture.wrap(consumer, Component::getString);
    }

    //? if >=1.21.11 {
    @WrapOperation(method = "grab(Ljava/io/File;Ljava/lang/String;Lcom/mojang/blaze3d/pipeline/RenderTarget;ILjava/util/function/Consumer;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Screenshot;takeScreenshot(Lcom/mojang/blaze3d/pipeline/RenderTarget;ILjava/util/function/Consumer;)V"))
    private static void screencapper$saveFast(RenderTarget target, int downscale, Consumer<NativeImage> save, Operation<Void> original, File workDir, String forceName, RenderTarget grabbed, int grabbedDownscale, Consumer<Component> callback) {
        ShutterSound.play();
        if (FastCapture.isActive()) screencapper$save(workDir, forceName, target, downscale, callback);
        else original.call(target, downscale, save);
    }
    //?} else {
    /*@Inject(method = "_grab(Ljava/io/File;Ljava/lang/String;Lcom/mojang/blaze3d/pipeline/RenderTarget;Ljava/util/function/Consumer;)V", at = @At("HEAD"), cancellable = true)
    private static void screencapper$saveFast(File workDir, String forceName, RenderTarget target, Consumer<Component> callback, CallbackInfo ci) {
        ShutterSound.play();
        if (!FastCapture.isActive()) return;
        screencapper$save(workDir, forceName, target, 1, callback);
        ci.cancel();
    }
    *///?}

    @Unique
    private static void screencapper$save(File workDir, String forceName, RenderTarget target, int downscale, Consumer<Component> callback) {
        File file = FastCapture.nextFile(workDir, forceName);
        Map<String, String> metadata = MetadataCollector.collect();
        CaptureSource.read(target, downscale, (width, height, pixels, release) -> FastCapture.save(file, width, height, pixels, release, error -> callback.accept(error == null ? CaptureResults.success(file) : CaptureResults.failure(error)), CaptureKind.NORMAL, metadata));
    }
    //?} else {
    /*@Inject(method = "take(Ljava/io/File;Ljava/lang/String;IILcom/mojang/blaze3d/pipeline/RenderTarget;)Lnet/minecraft/network/chat/Component;", at = @At("HEAD"), cancellable = true)
    private static void screencapper$saveFast(File gameDir, String forceName, int width, int height, RenderTarget target, CallbackInfoReturnable<Component> cir) {
        ShutterSound.play();
        if (!FastCapture.isActive()) return;

        File file = FastCapture.nextFile(gameDir, forceName);
        Map<String, String> metadata = MetadataCollector.collect();
        CaptureSource.read(target, width, height, (outWidth, outHeight, pixels, release) ->
            FastCapture.save(file, outWidth, outHeight, pixels, release, error -> CaptureResults.deliver(file, error), CaptureKind.NORMAL, metadata));

        Component placeholder = new LiteralText("");
        LegacyChatSuppression.suppress(placeholder);
        cir.setReturnValue(placeholder);
    }

    @Inject(method = "take(Ljava/io/File;Ljava/lang/String;IILcom/mojang/blaze3d/pipeline/RenderTarget;)Lnet/minecraft/network/chat/Component;", at = @At("RETURN"))
    private static void screencapper$onTaken(CallbackInfoReturnable<Component> cir) {
        Component message = cir.getReturnValue();
        if (message != null && ScreenshotCapture.onMessage(message.getString())) LegacyChatSuppression.suppress(message);
    }
    *///?}
}
