package me.brynview.navidrohim.client.keybinds;

import com.mojang.blaze3d.platform.InputConstants;
import me.brynview.navidrohim.Constants;
import me.brynview.navidrohim.client.hud.compass.Compass;
import me.brynview.navidrohim.client.hud.compass.entry.entry.AbstractEntry;
import me.brynview.navidrohim.util.ColorHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.include.com.google.common.collect.ImmutableCollection;

import java.util.List;
import java.util.function.BiConsumer;

public class KeyHandler
{
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "keybinds"));
    private static final String KEY_BASE = "br.keybind.";
    private static final int SPACING = 4;
    public static final int HOTBAR_WIDTH_HEIGHT_WITH_SPACING = 13;

    private static String getBindingKey(String bindingBaseName)
    {
        return KEY_BASE + bindingBaseName;
    }

    public static final class KeybindWrapper
    {
        public final KeyMapping keybind;
        public final Component description;

        private final BiConsumer<Compass, AbstractEntry> action;
        private final boolean showInTable;
        private boolean isHeld = false;

        public KeybindWrapper(String name, int key, BiConsumer<Compass, AbstractEntry> action, boolean showInTable)
        {
            String bindingKey = getBindingKey(name);
            this.keybind = new KeyMapping(bindingKey, key, CATEGORY);
            this.description = Component.translatable(bindingKey);
            this.action = action;
            this.showInTable = showInTable;
        }

        public Component getFormattedDescriptionString()
        {
            return Component.literal("%s + \"%s\" = %s".formatted(ENTRY_HUD_KEY.getTranslatedKeyMessage().getString(), this.keybind.getTranslatedKeyMessage().getString(), this.description.getString())); // Is there a better way to do this instead of using literal and getting the translation strings?
        }
    }

    public static final KeyMapping ZOOM_MODIFIER = new KeyMapping(
            getBindingKey("zoom_modifier"),
            InputConstants.KEY_RALT,
            CATEGORY
    );

    public static final KeyMapping ENTRY_HUD_KEY = new KeyMapping(
            getBindingKey("showPins"), // The translation key for the key mapping.
            InputConstants.KEY_LALT, // The keycode of the key.
            CATEGORY // The category of the mapping.
    );

    public static final KeybindWrapper DELETE = new KeybindWrapper("delete_pin", InputConstants.KEY_BACKSPACE, Compass::delete, true);
    public static final KeybindWrapper CREATE = new KeybindWrapper("create_pin", InputConstants.KEY_N, Compass::newPin, true);
    public static final KeybindWrapper FIND = new KeybindWrapper("find_pin", InputConstants.KEY_X, Compass::find, true);
    public static final KeybindWrapper EDIT = new KeybindWrapper("edit_pin", InputConstants.KEY_B, Compass::editPin, true);
    public static final KeybindWrapper TRACK = new KeybindWrapper("track_pin", InputConstants.KEY_MINUS, Compass::track, true);
    public static final KeybindWrapper DEBUG = new KeybindWrapper("debug", InputConstants.KEY_END, (_, _) -> {}, false);
    public static final KeybindWrapper TELEPORT = new KeybindWrapper("teleport", InputConstants.KEY_TAB, Compass::teleport, true);

    public static final List<KeybindWrapper> KEYBIND_WRAPPERS = List.of(DELETE, CREATE, FIND, EDIT, TRACK, DEBUG, TELEPORT);

    private static void doKeyCheck()
    {
        Compass compass = Compass.getInstance();
        for (KeybindWrapper keybindWrapper : KEYBIND_WRAPPERS)
        {
            if (keybindWrapper.keybind.isDown() && !keybindWrapper.isHeld)
            {
                keybindWrapper.action.accept(compass, compass.highlightedEntry);
                keybindWrapper.isHeld = true;
            } else if (!keybindWrapper.keybind.isDown() && keybindWrapper.isHeld)
            {
                keybindWrapper.isHeld = false;
            }
        }
    }

    public static void tick()
    {
        if (ENTRY_HUD_KEY.isDown())
        {
            doKeyCheck();
        }
    }

    private static int getYPosition(GuiGraphicsExtractor guiGraphics, int forI)
    {
        return guiGraphics.guiHeight() - (HOTBAR_WIDTH_HEIGHT_WITH_SPACING + (SPACING + 9 * forI)); // 25 is hotbar height (22px) plus 3px for spacing. 9 is lineHeight
    }

    public static void extractKeyHelper(GuiGraphicsExtractor guiGraphics, Font font, int x)
    {
        extractKeyHelper(guiGraphics, font, x, List.of());
    }

    public static void extractKeyHelper(GuiGraphicsExtractor guiGraphicsExtractor, Font font, int x, List<KeybindWrapper> excludeBindings)
    {
        int i = 0;

        for (KeybindWrapper keybindWrapper : KEYBIND_WRAPPERS)
        {
            if (keybindWrapper.showInTable && !excludeBindings.contains(keybindWrapper))
            {
                i++;
                int y = getYPosition(guiGraphicsExtractor, i);
                guiGraphicsExtractor.text(font, keybindWrapper.getFormattedDescriptionString(), x, y, ColorHelper.WHITE);
            }
        }
    }
}
