package me.brynview.navidrohim.mixin.client;

import com.mojang.renderpearl.api.commands.RenderPass;
import me.brynview.navidrohim.client.ClientCommon;
import me.brynview.navidrohim.common.WeatherCondition;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureManager;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WeatherEffectRenderer.class)
public class WeatherEffectRendererMixin
{

    @Unique
    private static TextureHandle britishweather$hailTexture;

    @Shadow
    @Final
    private TextureManager textureManager;

    @Shadow
    private @Nullable TextureHandle rainTexture;

    @Inject(method = "renderWeather", at = @At("HEAD"), cancellable = true)
    private void injectHailEffect(RenderPass renderPass, TextureHandle texture, int startColumn, int columnCount, CallbackInfo ci)
    {
        WeatherCondition condition = ClientCommon.getWeatherManager().getWeather();

        // Check if it's hailing, and we are in an area that will hail (not snowing)
        // By checking if the current texture for the weather is the rain.
        if (condition.isHail() && rainTexture == texture)
        {
            // Not sure what the following lines do. I am not versed in rendering
            renderPass.setUniform("Sampler0", britishweather$hailTexture.textureView(), britishweather$hailTexture.sampler());
            renderPass.drawIndexed(columnCount * 6, 1, 0, 0, 0);
            ci.cancel();
        }
    }


    //Correct stage to load the hail texture.

    @Inject(method = "prepare", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem$AutoStorageIndexBuffer;requestIndexCount(I)V"))
    private void prepareHailTexture(CallbackInfo ci)
    {
        WeatherCondition condition = ClientCommon.getWeatherManager().getWeather();
        if (condition.isHail())
        {
            britishweather$hailTexture = textureManager.getTexture(condition.getWeatherTexture());
        }
    }
}
