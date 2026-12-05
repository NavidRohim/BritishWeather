package me.brynview.navidrohim.client.hud.compass.entry.entry;

import me.brynview.navidrohim.client.hud.compass.Compass;
import me.brynview.navidrohim.client.hud.compass.entry.TickableAndExpirable;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/*
An entry group is just a list of entries. Each entry is normal and can be a subclass of DefaultEntry.
But, the entries will only have the end tick and not any other tick in the TickableAndExpirable interface.
Instead, the EntryGroup will tick which can dictate behaviour for the child entries.
 */
public abstract class AbstractEntryGroup<T extends AbstractEntry> implements TickableAndExpirable
{
    private final String level;

    public AbstractEntryGroup(@Nullable ResourceKey<Level> level)
    {
        this.level = level != null ? level.identifier().toString() : "all";
    }

    private final List<T> entries = new ArrayList<>();

    public List<T> getEntries()
    {
        return entries;
    }

    public void addEntry(T entry)
    {
        entries.add(entry);
    }

    public void removeEntry(T entry)
    {
        entries.remove(entry);
    }

    public void clearEntries()
    {
        entries.clear();
    }

    public void renderExtra(GuiGraphicsExtractor guiGraphicsExtractor, Compass.CompassRenderContext context) {}

    @Override
    public void endTick(@NotNull LocalPlayer player)
    {
        getEntries().forEach(entry -> entry.endTick(player));
    }

    @Override
    public void tick(@NotNull LocalPlayer player)
    {
        getEntries().forEach(entry -> entry.tick(player));
    }

    @Override
    public String getLevel()
    {
        return level;
    }
}
