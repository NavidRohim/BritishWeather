package me.brynview.navidrohim.client;

import me.brynview.navidrohim.BritishWeather;
import me.brynview.navidrohim.Constants;
import me.brynview.navidrohim.client.hud.compass.Compass;
import me.brynview.navidrohim.client.keybinds.KeyHandler;
import me.brynview.navidrohim.client.particle.HailParticle;
import me.brynview.navidrohim.client.particle.ModParticles;
import me.brynview.navidrohim.common.WeatherUpdatePacket;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

public class FabricMainClient implements ClientModInitializer
{
    @Override
    public void onInitializeClient()
    {
        ParticleProviderRegistry.getInstance().register(ModParticles.HAIL, HailParticle.Provider::new);
        HudElementRegistry.addFirst(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "compass_hud"), this.compassHudLayer());

        // Reset weather manager upon joining server
        ClientPlayConnectionEvents.DISCONNECT.register((_, _) -> ClientCommon.leaveServerEvent());
        ClientPlayConnectionEvents.JOIN.register((_, _, _) -> ClientCommon.joinServerEvent());
        // Client packet registry
        ClientPlayNetworking.registerGlobalReceiver(WeatherUpdatePacket.TYPE, ((payload, _) ->
                ClientCommon.getWeatherManager().setWeather(payload.condition())));

        // For loading compass entries
        // For ticking compass and what the compass relies on (TimeMethods, entry ticking)
        ClientTickEvents.START_LEVEL_TICK.register((_) -> {
            LocalPlayer player = Minecraft.getInstance().player;
            ClientCommon.tickClient(player);
        });
        ClientLifecycleEvents.CLIENT_STARTED.register((_) -> ClientCommon.initNativeEntryGroups());
        initKeybinds();
        ClientCommon.init();
    }


    private HudElement compassHudLayer()
    {
        return (gpu) ->
        {
            Minecraft mc = Minecraft.getInstance();
            int scaledWidth = mc.getWindow().getGuiScaledWidth();
            int scaledHeight = mc.getWindow().getGuiScaledHeight();

            int cy = scaledHeight - (int) (((float) BritishWeather.getConfig().getCompassY() / 100f) * (float) scaledHeight); // All these float are dumb;
            int cx = scaledWidth / 2;
            int cw = (int) (((float) BritishWeather.getConfig().getCompassSize() / 100f) * (float) scaledWidth); // All these float are dumb

            Compass.getInstance().render(gpu, cw, cx, cy, false);
        };
    }
    private void initKeybinds()
    {
        KeyMappingHelper.registerKeyMapping(KeyHandler.ENTRY_HUD_KEY);
        KeyMappingHelper.registerKeyMapping(KeyHandler.ZOOM_MODIFIER);

        for (KeyHandler.KeybindWrapper keybindWrapper : KeyHandler.KEYBIND_WRAPPERS)
        {
            KeyMappingHelper.registerKeyMapping(keybindWrapper.keybind);
        }
    }
}
