package me.brynview.navidrohim.client.integration;

import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.api.bind.InputBinding;
import dev.isxander.controlify.api.bind.InputBindingBuilder;
import dev.isxander.controlify.api.bind.InputBindingSupplier;
import dev.isxander.controlify.api.entrypoint.ControlifyEntrypoint;
import dev.isxander.controlify.api.entrypoint.InitContext;
import dev.isxander.controlify.api.entrypoint.PreInitContext;
import dev.isxander.controlify.api.event.ControlifyEvents;
import dev.isxander.controlify.bindings.BindContext;
import me.brynview.navidrohim.BritishWeather;
import me.brynview.navidrohim.Constants;
import me.brynview.navidrohim.client.hud.compass.Compass;
import me.brynview.navidrohim.client.keybinds.KeyHandler;
import me.brynview.navidrohim.client.screen.PinSearchScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class ControlifyIntegration implements ControlifyEntrypoint
{
    private static final Component CATEGORY = Component.translatable("key.category.britishweather.keybinds");
    private final Map<KeyMapping, InputBindingSupplier> compassBindings = new HashMap<>();

    @Override
    public void onControlifyPreInit(PreInitContext context)
    {
        registerKey(context, "pin_view", KeyHandler.ENTRY_HUD_KEY);
        for (KeyHandler.KeybindWrapper action : KeyHandler.KEYBIND_WRAPPERS)
        {
            if (action == KeyHandler.DEBUG)
            {
                continue;
            }
            registerKey(context, action.name, action.keybind);
        }

        InputBindingSupplier zoomIn = context.bindings().registerBinding(builder ->
                configure(builder, "zoom_in", BindContext.IN_GAME).addKeyCorrelation(KeyHandler.ZOOM_MODIFIER));
        InputBindingSupplier zoomOut = registerAction(context, "zoom_out", BindContext.IN_GAME);
        BindContext pinSearch = new BindContext(
                Identifier.fromNamespaceAndPath(Constants.MOD_ID, "pin_search"),
                mc -> mc.gui.screen() instanceof PinSearchScreen);
        context.bindings().registerBindContext(pinSearch);
        InputBindingSupplier nextPin = registerAction(context, "next_pin", pinSearch);
        InputBindingSupplier previousPin = registerAction(context, "previous_pin", pinSearch);

        KeyHandler.setControllerBindings(this::controllerBinding);
        ControlifyEvents.ACTIVE_CONTROLLER_TICKED.register(event -> {
            var controller = event.controller();
            Minecraft minecraft = Minecraft.getInstance();
            Screen screen = minecraft.gui.screen();
            if (screen instanceof PinSearchScreen search)
            {
                int step = Boolean.compare(nextPin.on(controller).justPressed(), previousPin.on(controller).justPressed());
                if (step != 0)
                {
                    search.scrollEntry(step);
                }
            }
            else if (screen == null && minecraft.player != null && BritishWeather.getConfig().shouldRenderCompass())
            {
                int step = Boolean.compare(zoomIn.on(controller).justPressed(), zoomOut.on(controller).justPressed());
                if (step != 0)
                {
                    Compass.getInstance().displayZoom(step);
                }
            }
        });
    }

    private void registerKey(PreInitContext context, String id, KeyMapping key)
    {
        compassBindings.put(key, context.bindings().registerBinding(builder ->
                configure(builder, id, BindContext.IN_GAME)
                        .name(Component.translatable(key.getName()))
                        .addKeyCorrelation(key)));
    }

    private static InputBindingSupplier registerAction(PreInitContext context, String id, BindContext bindContext)
    {
        return context.bindings().registerBinding(builder -> configure(builder, id, bindContext));
    }

    private static InputBindingBuilder configure(InputBindingBuilder builder, String id, BindContext context)
    {
        return builder.id(Constants.MOD_ID, id).category(CATEGORY).allowedContexts(context);
    }

    private @Nullable KeyHandler.ControllerBinding controllerBinding(KeyMapping key)
    {
        InputBindingSupplier supplier = compassBindings.get(key);
        ControlifyApi api = ControlifyApi.get();
        if (supplier == null || !api.currentInputMode().isController())
        {
            return null;
        }
        return api.getCurrentController().map(supplier::on).map(ControllerBinding::new).orElse(null);
    }

    private record ControllerBinding(InputBinding binding) implements KeyHandler.ControllerBinding
    {
        @Override
        public boolean isDown()
        {
            return binding.digitalNow();
        }

        @Override
        public Component glyph()
        {
            return binding.inputGlyph();
        }
    }

    @Override
    public void onControlifyInit(InitContext context) {}

    @Override
    public void onControllersDiscovered(ControlifyApi controlify) {}
}
