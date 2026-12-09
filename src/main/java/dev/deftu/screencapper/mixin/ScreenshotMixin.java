package dev.deftu.screencapper.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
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

import java.io.File;
import java.util.Map;

//? if >=1.21 {
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.Consumer;
//?} else {
/*import dev.deftu.screencapper.chat.LegacyChatSuppression;
import net.minecraft.client.render.pipeline.RenderTarget;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

@Mixin(Screenshot.class)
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

    //? if >=26.1 {
    @WrapOperation(method = "grab(Ljava/io/File;Ljava/lang/String;Lcom/mojang/blaze3d/pipeline/RenderTarget;ILjava/util/function/Consumer;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Screenshot;takeScreenshot(Lcom/mojang/blaze3d/pipeline/RenderTarget;ILjava/util/function/Consumer;)V"))
    private static void screencapper$saveFast(RenderTarget target, int downscale, Consumer<NativeImage> save, Operation<Void> original, @Local(argsOnly = true, name = "workDir") File workDir, @Local(argsOnly = true, name = "forceName") String forceName, @Local(argsOnly = true, name = "callback") Consumer<Component> callback) {
        ShutterSound.play();
        if (FastCapture.isActive()) screencapper$save(workDir, forceName, target, downscale, callback);
        else original.call(target, downscale, save);
    }
    //?} else if >=1.21.8 {
    /*@WrapOperation(method = "grab(Ljava/io/File;Ljava/lang/String;Lcom/mojang/blaze3d/pipeline/RenderTarget;ILjava/util/function/Consumer;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Screenshot;takeScreenshot(Lcom/mojang/blaze3d/pipeline/RenderTarget;ILjava/util/function/Consumer;)V"))
    private static void screencapper$saveFast(RenderTarget target, int downscale, Consumer<NativeImage> save, Operation<Void> original, @Local(argsOnly = true) File workDir, @Local(argsOnly = true) String forceName, @Local(argsOnly = true) Consumer<Component> callback) {
        ShutterSound.play();
        if (FastCapture.isActive()) screencapper$save(workDir, forceName, target, downscale, callback);
        else original.call(target, downscale, save);
    }
    *///?} else if >=1.21.5 {
    /*@WrapOperation(method = "grab(Ljava/io/File;Ljava/lang/String;Lcom/mojang/blaze3d/pipeline/RenderTarget;Ljava/util/function/Consumer;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Screenshot;takeScreenshot(Lcom/mojang/blaze3d/pipeline/RenderTarget;Ljava/util/function/Consumer;)V"))
    private static void screencapper$saveFast(RenderTarget target, Consumer<NativeImage> save, Operation<Void> original, @Local(argsOnly = true) File workDir, @Local(argsOnly = true) String forceName, @Local(argsOnly = true) Consumer<Component> callback) {
        ShutterSound.play();
        if (FastCapture.isActive()) screencapper$save(workDir, forceName, target, 1, callback);
        else original.call(target, save);
    }
    *///?} else {
    /*@WrapMethod(method = "_grab(Ljava/io/File;Ljava/lang/String;Lcom/mojang/blaze3d/pipeline/RenderTarget;Ljava/util/function/Consumer;)V")
    private static void screencapper$saveFast(File workDir, String forceName, RenderTarget target, Consumer<Component> callback, Operation<Void> original) {
        ShutterSound.play();
        if (FastCapture.isActive()) screencapper$save(workDir, forceName, target, 1, callback);
        else original.call(workDir, forceName, target, callback);
    }
    *///?}

    @Unique
    private static void screencapper$save(File workDir, String forceName, RenderTarget target, int downscale, Consumer<Component> callback) {
        File file = FastCapture.nextFile(workDir, forceName);
        Map<String, String> metadata = MetadataCollector.collect();
        CaptureSource.read(target, downscale, (width, height, pixels, release) -> FastCapture.save(file, width, height, pixels, release, error ->
            callback.accept(error == null ? CaptureResults.success(file) : CaptureResults.failure(error)), CaptureKind.NORMAL, metadata));
    }
    //?} else {
    /*@WrapMethod(method = "take(Ljava/io/File;Ljava/lang/String;IILnet/minecraft/client/render/pipeline/RenderTarget;)Lnet/minecraft/text/Text;")
    private static Text screencapper$saveFast(File gameDir, String forceName, int width, int height, RenderTarget target, Operation<Text> original) {
        ShutterSound.play();
        if (!FastCapture.isActive()) return original.call(gameDir, forceName, width, height, target);

        File file = FastCapture.nextFile(gameDir, forceName);
        Map<String, String> metadata = MetadataCollector.collect();
        CaptureSource.read(target, width, height, (outWidth, outHeight, pixels, release) ->
            FastCapture.save(file, outWidth, outHeight, pixels, release, error -> CaptureResults.deliver(file, error), CaptureKind.NORMAL, metadata));

        Text placeholder = new LiteralText("");
        LegacyChatSuppression.suppress(placeholder);
        return placeholder;
    }

    @Inject(method = "take(Ljava/io/File;Ljava/lang/String;IILnet/minecraft/client/render/pipeline/RenderTarget;)Lnet/minecraft/text/Text;", at = @At("RETURN"))
    private static void screencapper$onTaken(CallbackInfoReturnable<Text> cir) {
        Text message = cir.getReturnValue();
        if (message != null && ScreenshotCapture.onMessage(message.getString())) LegacyChatSuppression.suppress(message);
    }
    *///?}
}
