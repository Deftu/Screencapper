package dev.deftu.screencapper.screenshot.capture

import net.minecraft.client.Minecraft
import java.util.function.Supplier

//? if >=1.21 {
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.platform.NativeImage
import net.minecraft.client.Screenshot
//?} else {
/*import com.mojang.blaze3d.pipeline.RenderTarget
import net.minecraft.client.render.platform.GLX
import com.mojang.blaze3d.platform.GlStateManager
import org.lwjgl.BufferUtils
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL12
*///?}

object CaptureSource {
    fun interface Sink {
        fun accept(width: Int, height: Int, pixels: Supplier<IntArray>, release: Runnable)
    }

    @JvmStatic
    fun readMain(sink: Sink) {
        val minecraft = Minecraft.getInstance()
        //? if >=26.2 {
        read(minecraft.gameRenderer.mainRenderTarget(), 1, sink)
        //?} else if >=1.21 {
        /*read(minecraft.mainRenderTarget, 1, sink)
        *///?} else {
        /*if (ArgentumFramebuffer.deferIfDirect { readMain(sink) }) return
        read(minecraft.mainRenderTarget, minecraft.width, minecraft.height, sink)
        *///?}
    }

    //? if >=1.21 {
    @JvmStatic
    fun read(target: RenderTarget, downscale: Int, sink: Sink) {
        //? if >=1.21.11 {
        Screenshot.takeScreenshot(target, downscale) { image -> deliver(image, sink) }
        //?} else {
        /*require(downscale == 1) { "Downscaled captures need 1.21.8 or newer" }
        deliver(Screenshot.takeScreenshot(target), sink)
        *///?}
    }

    private fun deliver(image: NativeImage, sink: Sink) {
        sink.accept(image.width, image.height, { argb(image) }, { image.close() })
    }

    //? if >=1.21.11 {
    private fun argb(image: NativeImage): IntArray = image.pixels
    //?} else {
    /*// Every other getter on this version returns ABGR
    @Suppress("DEPRECATION")
    private fun argb(image: NativeImage): IntArray = image.makePixelArray()
    *///?}
    //?} else {
    /*@JvmStatic
    fun read(target: RenderTarget, width: Int, height: Int, sink: Sink) {
        val fbo = GLX.useFbo()
        val readWidth = if (fbo) target.width else width
        val readHeight = if (fbo) target.height else height
        val outWidth = if (fbo) target.viewWidth else width
        val outHeight = if (fbo) target.viewHeight else height

        val buffer = BufferUtils.createIntBuffer(readWidth * readHeight)
        GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1)
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1)
        if (fbo) {
            GlStateManager.bindTexture(target.colorTextureId)
            GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, buffer)
        } else {
            GL11.glReadPixels(0, 0, width, height, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, buffer)
        }
        val raw = IntArray(readWidth * readHeight)
        buffer.get(raw)
        sink.accept(outWidth, outHeight, { FastCapture.flipped(raw, readWidth, outWidth, outHeight) }, {})
    }
    *///?}
}
