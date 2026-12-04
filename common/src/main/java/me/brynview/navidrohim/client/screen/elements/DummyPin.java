package me.brynview.navidrohim.client.screen.elements;

import me.brynview.navidrohim.BritishWeather;
import me.brynview.navidrohim.client.hud.compass.Compass;
import me.brynview.navidrohim.client.hud.compass.entry.impl.EntrySettings;
import me.brynview.navidrohim.client.hud.compass.entry.impl.renderers.EntryRenderer;
import me.brynview.navidrohim.util.ColorHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface DummyPin
{
    String DUMMY_DISTANCE_MARKER = "0m -";
    int DUMMY_MARKER_WIDTH_HALF = 11;

    EntrySettings getEntrySettings();

    int pinColour();

    int getY();

    String pinMarker();

    default void renderDummy(GuiGraphicsExtractor guiGraphicsExtractor)
    {
        if (getEntrySettings().shouldOnlyShowInSearchScreen())
        {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        Compass compass = Compass.getInstance();

        int scaledWidth = mc.getWindow().getGuiScaledWidth();

        int cw = (int) (((float) BritishWeather.getConfig().getCompassSize() / 100f) * (float) scaledWidth);
        compass.draw(guiGraphicsExtractor, cw, scaledWidth / 2, getY(), false, false);

        int entryDummyX = compass.context.centerX;
        int colour = pinColour();
        String marker = pinMarker();

        int finalMarkerLen = mc.font.width(marker) / 2;
        int textCorner = entryDummyX - finalMarkerLen;

        // 11 represents half the text width of the dummy distance marker. Because the distance marker in this case is final (won't change) there is no reason to calculate the width every time.
        int dummyXWidthHalf = entryDummyX - DUMMY_MARKER_WIDTH_HALF;
        int backgroundY = compass.context.getYRowOnCompass(-1) - 1;

        if (getEntrySettings().shouldShowBackground())
        {
            // wooo hardcoded everything without variables or comments
            int x = (textCorner + finalMarkerLen * 2) + 2;
            guiGraphicsExtractor.fill(textCorner - 2, backgroundY - 2, x, backgroundY + mc.font.lineHeight, ColorHelper.getBackgroundColour(colour));

            if (!getEntrySettings().isPersistent())
            {
                EntryRenderer.drawDottedOutline(guiGraphicsExtractor, textCorner - 3, backgroundY - 2, (finalMarkerLen * 2) + 5, mc.font.lineHeight + 2, colour);
            } else {
                guiGraphicsExtractor.outline(textCorner - 3, backgroundY - 3, (finalMarkerLen * 2) + 6, mc.font.lineHeight + 4, colour);
            }
        }

        if (getEntrySettings().shouldShowDistance())
        {
            guiGraphicsExtractor.text(mc.font, DUMMY_DISTANCE_MARKER, dummyXWidthHalf, compass.context.getYRowOnCompass(1), colour, getEntrySettings().shouldShowShadow());
        }

        guiGraphicsExtractor.text(mc.font, marker, textCorner, backgroundY, colour, getEntrySettings().shouldShowShadow());
        guiGraphicsExtractor.verticalLine(entryDummyX, compass.context.getYRowOnCompass(0) - 2, compass.context.getYRowOnCompass(0.5), colour);
    }
}
