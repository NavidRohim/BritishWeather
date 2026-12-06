package me.brynview.navidrohim.client.hud.compass.entry.entry;

import me.brynview.navidrohim.client.hud.compass.Compass;
import me.brynview.navidrohim.client.hud.compass.entry.TickableAndExpirable;
import me.brynview.navidrohim.client.hud.compass.entry.impl.EntrySettings;
import me.brynview.navidrohim.client.hud.compass.entry.impl.renderers.EntryRenderer;
import me.brynview.navidrohim.util.ColorHelper;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.NotImplementedException;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractEntry implements TickableAndExpirable, Comparable<AbstractEntry>
{
    public record PinSlots(List<String> slots, int widestSlot, int size)
    {
    }

    protected String marker; // What text will be rendered on the compass.
    protected Vec3 position; // Position of the entry in-game.
    protected final String level; // What dimension the entry was made in.
    protected final String entryId; // Unique entry ID. Not used for anything at the moment.

    protected static final Compass compass = Compass.getInstance();

    protected EntryRenderer<?> renderer;
    protected EntrySettings settings;

    public int highlightColor;
    public int highlightBgColour;
    public int defaultColour;
    public int distanceFromPlayer;

    public AbstractEntry(Vec3 position, String level, String marker, int colour, EntrySettings settings)
    {
        this.settings = settings;
        this.level = level;
        this.position = position;

        if (this.isSingleton())
        {
            // Non-singleton ID is made up of the entries class, then xyz position, then dimension.
            this.entryId = "%s.".formatted(getType());
        } else
        {
            this.entryId = "%s.%s.%s.%s.%s".formatted(getType(), (int) this.getPosition().x, (int) this.getPosition().y, (int) this.getPosition().z, level);
            // If singleton, it is just the class name so it can be overridden.
        }

        this.setHighlightColor(colour);
        this.setMarker(marker);
    }

    public Vec3 getPosition()
    {
        return position;
    }

    public Vec3 getPosition(float partialTicks)
    {
        return position;
    }

    public String getReadablePosition()
    {
        return "X: %s Y: %s Z: %s".formatted((int) position.x, (int) position.y, (int) position.z);
    }

    public String getLevel()
    {
        return level;
    }

    public String getMarker()
    {
        return marker;
    }

    public void setMarker(String marker)
    {
        this.marker = marker;
    }

    public boolean shouldRender()
    {
        return true;
    }

    public EntryRenderer<?> getRenderer()
    {
        return renderer;
    }

    public int getHighlightColor()
    {
        return highlightColor;
    }

    public void setHighlightColor(int highlightColor)
    {
        this.highlightColor = highlightColor;
        this.highlightBgColour = ColorHelper.getBackgroundColour(highlightColor);
        this.defaultColour = ColorHelper.shiftColourToOpacity(highlightColor, 170);
    }

    protected List<String> getInfoSlots()
    {
        List<String> slots = new ArrayList<>();

        if (!canBeEdited())
        {
            slots.add("This pin cannot be edited.");
        }
        slots.add(getReadablePosition());
        slots.add("Distance: %s blocks away".formatted(distanceFromPlayer));

        return slots;
    }

    public final PinSlots getPinSlots()
    {
        List<String> slots = getInfoSlots();
        int widestSlot = 0;

        for (String slot : slots)
        {
            int slotWidth = compass.mc.font.width(slot);
            if (slotWidth > widestSlot)
            {
                widestSlot = slotWidth;
            }
        }

        return new PinSlots(slots, widestSlot, slots.size());
    }

    public boolean isSingleton()
    {
        return false;
    }

    public boolean absoluteSingleton()
    {
        return false;
    }

    public final String getId()
    {
        return this.entryId;
    }

    public EntrySettings getSettings()
    {
        return settings;
    }

    @Override
    public String toString()
    {
        return getId();
    }

    public String getExtraInformation(boolean withSeparator)
    {
        return "";
    }

    public String debugString()
    {
        return "DEBUG: isTracked=%s, id=%s, isSingleton=%s, isPersistent=%s".formatted(isTracked(), getId(), isSingleton(), getSettings().isPersistent());
    }

    public boolean canBeEdited()
    {
        return true;
    }

    public boolean isTracked()
    {
        return false;
    }

    public void track(Vec3 position)
    {
        throw new NotImplementedException();
    }

    public void untrack()
    {
        throw new NotImplementedException();
    }

    @Override
    public int compareTo(@NonNull AbstractEntry o)
    {
        return Double.compare(distanceFromPlayer, o.distanceFromPlayer);
    }

    @Override
    public void tick(@NotNull LocalPlayer player)
    {
        distanceFromPlayer = (int) position.distanceTo(player.position()); // TODO: This does NOT need to recalculate every render frame. Fix tomorrow by calculating on every tick or so.
    }
}
