package me.brynview.navidrohim.util;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.awt.*;

public class ColorHelper {

    public record ColourAndShadow(int colour, boolean shadow)
    {}

    public static final int TRANSPARENT = rgb(0, 0, 0, 0);
    public static final int FADED_WHITE = rgb(210, 210, 210, 240);
    public static final int WHITE = decode("#FFFFFF").getRGB();
    public static final int RED = decode("#FF0000").getRGB();
    public static final int GREEN = decode("#00FF00").getRGB();
    public static final int BLUE = decode("#0000FF").getRGB();
    public static final int BLACK = decode("#000000").getRGB();

    // Colours for compass elements
    public static final int CENTER_COLOR = decode("#FF0A01").getRGB(); // Red
    public static final int COMPASS_BG_SHADOW_COLOUR = ARGB.scaleRGB(WHITE, 0.25f);
    public static final int DEATH_RED = rgb(255, 40, 40, 255);
    public static final int INVISIBLE = rgb(255, 255, 255, 0);

    // Colours for entity markers
    public static final int PLAYER = rgb(125, 255, 125, 255);
    public static final int NEUTRAL = rgb(255, 255, 255, 255);
    public static final int HOSTILE = rgb(255, 125, 125, 255);
    public static final int ALLY = rgb(48, 174, 242, 255);

    public static final int OBJECTIVE_MARKER_COLOUR = rgb(243, 238, 159, 255);

    public static final int BORDER_COLOUR = 0xFF202020;

    public static final int SCALE_MAX = 255; // Max value of what the entity distance scale should be (entity further away = lower, closer = higher)

    public static int rgb(int r, int g, int b, int a) {
        return new Color(r, g, b, a).getRGB();
    }

    public static Color decode(String color) {
        return Color.decode(color);
    }

    public static int getOpacity(int step, int currentV, boolean invert)
    {
        int percentageOfMax = SCALE_MAX / step * currentV;
        if (invert)
        {
            return Math.abs(SCALE_MAX - percentageOfMax);
        }
        return percentageOfMax;
    }

    public static int shiftColourToOpacity(int colour, int opacity)
    {
        return (colour & 0x00FFFFFF) | (opacity << 24);
    }

    public static ColourAndShadow getColourForEntity(LivingEntity entity, @Nullable LocalPlayer owner, int opacity)
    {
        int colour = NEUTRAL;
        boolean shadow = false;
        switch (entity)
        {
            case Player _ ->
            {
                colour = PLAYER;
                shadow = true;
            }
            case Monster _ ->
            {
                colour = HOSTILE;
            }
            case OwnableEntity tamableAnimal ->
            {
                if (tamableAnimal.getOwnerReference() != null && tamableAnimal.getOwnerReference().getUUID().equals(owner.getUUID()) ||
                    tamableAnimal instanceof AbstractHorse horseLike && horseLike.isTamed()
                )
                {
                    colour = ALLY;
                    shadow = true;
                }
            }
            default ->
            {
            }
        }

        return new ColourAndShadow(shiftColourToOpacity(colour, opacity), shadow);
    }

    public static int getBackgroundColour(int colour)
    {
        int r = ARGB.red(colour);
        int g = ARGB.green(colour);
        int b = ARGB.blue(colour);

        // Calculate and return perceived luminance (0.0 to 255.0)
        double lum = (r * 0.299) + (g * 0.587) + (b * 0.114);

        return lum > 128 ? ColorHelper.BLACK : ColorHelper.WHITE;
    }
}
