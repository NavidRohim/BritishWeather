package me.brynview.navidrohim.client.hud.compass.entry.impl.entrygroup;

import me.brynview.navidrohim.Constants;
import me.brynview.navidrohim.client.ClientCommon;
import me.brynview.navidrohim.client.hud.compass.Compass;
import me.brynview.navidrohim.client.hud.compass.entry.entry.AbstractEntry;
import me.brynview.navidrohim.client.hud.compass.entry.entry.AbstractEntryGroup;
import me.brynview.navidrohim.client.hud.compass.entry.impl.EntrySettings;
import me.brynview.navidrohim.client.hud.compass.entry.impl.TrackedJourney;
import me.brynview.navidrohim.client.hud.compass.entry.impl.pins.PinEntry;
import me.brynview.navidrohim.client.hud.compass.entry.impl.renderers.EntryRenderer;
import me.brynview.navidrohim.util.ColorHelper;
import me.brynview.navidrohim.util.GeneralUtils;
import me.brynview.navidrohim.util.MathHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.component.MapDecorations;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

/*
Entry group for each map in a players inventory.

For each explorer / abandoned camp map, an entry will be added to the compass so the player can go there
without having to hold the map out.
 */
public class MapEntryGroup extends AbstractEntryGroup<MapEntryGroup.MapEntry>
{
    private static final String MARKER = "POI";
    private final TextureAtlas atlas;

    public MapEntryGroup(ResourceKey<Level> level)
    {
        super(level);

        // This constructor is called inside static init block, so I thought getInstance() or getAtlasManager() would fail because they are called too early.
        // But this class must be loaded later or something?
        this.atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.MAP_DECORATIONS);
    }

    public final class MapEntry extends AbstractEntry
    {
        private final class MapEntryRenderer extends EntryRenderer<MapEntry>
        {
            public MapEntryRenderer(MapEntry owner)
            {
                super(owner);
            }

            @Override
            public void drawMarker(GuiGraphicsExtractor guiGraphicsExtractor, Compass.CompassRenderContext context, int x, float yRow)
            {
                TextureAtlasSprite sprite = atlas.getSprite(decoId);
                guiGraphicsExtractor.blitSprite(GuiPipeline.OPAQUE_TEXTURED_BACKGROUND, sprite, x - 4, context.getYRowOnCompass(yRow) - 1, 8, 8);
            }

            @Override
            public void drawRawEntry(GuiGraphicsExtractor guiGraphicsExtractor, Compass.CompassRenderContext context)
            {
                drawMarker(guiGraphicsExtractor, context, screenX, screenYRow);
                drawDistance(guiGraphicsExtractor, context);
            }


        }

        private final ItemStack mapItem;
        private final Identifier decoId;
        private final int mapId;
        private boolean isValid = true;

        private final static EntrySettings settings = new EntrySettings()
                .setShowBackground(false)
                .setShowDistance(true)
                .setShadow(true)
                .setPersistent(false);

        public MapEntry(Vec3 position, Identifier mapDeco, int mapId, ItemStack mapItem)
        {
            super(position, Level.OVERWORLD.identifier().toString(), MARKER, ColorHelper.WHITE, settings);
            this.mapItem = mapItem;
            this.decoId = mapDeco;
            this.renderer = new MapEntryRenderer(this);
            this.mapId = mapId;
        }

        @Override
        public boolean isBuiltIn()
        {
            return true;
        }

        @Override
        public String getExtraInformation(boolean withSeparator)
        {
            return " - #" + mapId;
        }

        @Override
        public void tick(@NotNull LocalPlayer player)
        {
            super.tick(player);
            if ((int) player.getX() == (int) position.x && (int) player.getZ() == (int) position.z && isValid)
            {
                isValid = false;
                mapItem.set(ClientCommon.HAS_REACHED, true);
                MapEntryGroup.this.removeEntry(this);

                Compass.addEntry(new PinEntry("Landmark #" + mapId, GeneralUtils.getDimensionFromPlayer(player), position, highlightColor, EntrySettings.builtin().setPersistent(false), TrackedJourney.empty()));
            }
        }

        @Override
        public boolean shouldRender()
        {
            return isValid;
        }
    }

    /*
    Only get the maps the player currently has at the start tick (When the player first activates the entry HUD)
     */
    @Override
    public void startTick(@NotNull LocalPlayer player, Compass.CompassRenderContext context)
    {
        Inventory inventory = player.getInventory();
        for (ItemStack itemStack : inventory)
        {
            try
            {
                if (itemStack.getItem() instanceof MapItem && !itemStack.getOrDefault(ClientCommon.HAS_REACHED, false)) // Check if MapItem. This is the case for all maps. Normal maps, abandoned camp maps or explorer maps
                {
                    // Get the "decoration" as minecraft calls it. Which is the abandoned structure or POI.
                    MapDecorations.Entry saved = itemStack.get(DataComponents.MAP_DECORATIONS).decorations().get("+"); // What is this key?
                    int mapId = itemStack.get(DataComponents.MAP_ID).id();

                    Vec3 pos = new Vec3(saved.x(), player.getY(), saved.z());
                    // Pure bodge dog shit I swear
                    MapItem.getSavedData(itemStack, player.level())
                            .getDecorations()
                            .forEach(d ->
                                    {
                                        if (saved.type().is(d.getSpriteLocation()))
                                        {
                                            this.addEntry(new MapEntry(pos, d.getSpriteLocation(), mapId, itemStack));
                                        }
                                    }
                            );
                }
            } catch (NullPointerException _) {} // Will be thrown if the map doesn't have a decoration. Which will be the case if the map is just a normal map. Ignore.}
        }
    }

    /*
    Clear all map entries when the entry HUD disappears to prevent old maps from being rendered.
     */
    @Override
    public void endTick(@NotNull LocalPlayer player)
    {
        this.clearEntries();
    }

    @Override
    public boolean isBuiltIn()
    {
        return true;
    }
}
