package dev.visfox.forbiddenreforged.integration.thaumaturge.mixin.client;

import com.leclowndu93150.thaumaturge.api.research.IResearchCategory;
import com.leclowndu93150.thaumaturge.client.screen.research.ThaumonomiconBrowserScreen;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.visfox.forbiddenreforged.integration.thaumaturge.client.ResearchBackdrop;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Research background as one copy, the Thaumcraft 4 way. The bug: the host's {@code blitLegacyBackground} wraps a 256 GUI px window, so our
 * non-seamless {@code runecircle.png} showed as a quilt. TC4 ({@code GuiResearchBrowser.genResearchBackground} 264-270) showed one window and
 * mapped the pan range over the rest of the texture; {@link ResearchBackdrop} holds that maths.
 *
 * <p>Shape shared by five mods (so they compose): {@code renderBackgroundLayers} HEAD stores the pan state of our tab into static fields;
 * {@code blitLegacyBackground} HEAD draws one clamped copy and cancels only for our namespace (the overlay is {@code thaumaturge:}, untouched).
 *
 * <p>Watch item: on every Thaumaturge update re-check {@code ThaumonomiconBrowserScreen.renderBackgroundLayers(GuiGraphics,int,int)}, the
 * static {@code blitLegacyBackground(GuiGraphics,ResourceLocation,int,int,int,int,float,float,int)} and the fields {@code activeCategory},
 * {@code screenZoom}, {@code guiBoundsLeft/Right/Top/Bottom}.
 */
@Mixin(value = ThaumonomiconBrowserScreen.class, remap = false)
public abstract class ForbiddenResearchBackgroundMixin {
    private static final String NAMESPACE = "forbiddenmagic";
    /** Virtual texture size for the blit: big enough that the window's rounding error is under a texel. */
    private static final int S = 4096;

    private static int forbiddenmagic$locX;
    private static int forbiddenmagic$locY;
    private static float forbiddenmagic$screenZoom = 1.0F;
    private static int forbiddenmagic$guiBoundsLeft;
    private static int forbiddenmagic$guiBoundsRight;
    private static int forbiddenmagic$guiBoundsTop;
    private static int forbiddenmagic$guiBoundsBottom;

    @Shadow
    // may be null (host: @Nullable)
    private Holder.Reference<IResearchCategory> activeCategory;
    @Shadow
    private float screenZoom;
    @Shadow
    private int guiBoundsLeft;
    @Shadow
    private int guiBoundsTop;
    @Shadow
    private int guiBoundsRight;
    @Shadow
    private int guiBoundsBottom;

    @Inject(method = "renderBackgroundLayers", at = @At("HEAD"), require = 0)
    private void forbiddenmagic$store(GuiGraphics g, int locX, int locY, CallbackInfo ci) {
        if (this.activeCategory == null) {
            return;
        }
        ResourceLocation bg = this.activeCategory.value().background();
        if (bg == null || !NAMESPACE.equals(bg.getNamespace())) {
            return;
        }
        forbiddenmagic$locX = locX;
        forbiddenmagic$locY = locY;
        forbiddenmagic$screenZoom = this.screenZoom;
        forbiddenmagic$guiBoundsLeft = this.guiBoundsLeft;
        forbiddenmagic$guiBoundsRight = this.guiBoundsRight;
        forbiddenmagic$guiBoundsTop = this.guiBoundsTop;
        forbiddenmagic$guiBoundsBottom = this.guiBoundsBottom;
    }

    @Inject(method = "blitLegacyBackground", at = @At("HEAD"), cancellable = true, require = 0)
    private static void forbiddenmagic$one_copy(GuiGraphics g, ResourceLocation texture, int x, int y, int w, int h, float offU, float offV,
                                                int size, CallbackInfo ci) {
        if (!NAMESPACE.equals(texture.getNamespace())) {
            return;
        }
        float fw = ResearchBackdrop.span(w, w, h);
        float fh = ResearchBackdrop.span(h, w, h);
        float tx = ResearchBackdrop.pan(forbiddenmagic$locX, forbiddenmagic$guiBoundsLeft, forbiddenmagic$guiBoundsRight, forbiddenmagic$screenZoom);
        float ty = ResearchBackdrop.pan(forbiddenmagic$locY, forbiddenmagic$guiBoundsTop, forbiddenmagic$guiBoundsBottom, forbiddenmagic$screenZoom);
        int uW = Math.round(fw * S);
        int vH = Math.round(fh * S);
        float u = tx * (S - uW);
        float v = ty * (S - vH);
        RenderSystem.enableBlend();
        g.blit(texture, x, y, w, h, u, v, uW, vH, S, S);
        ci.cancel();
    }
}
