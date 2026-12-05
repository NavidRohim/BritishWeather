package me.brynview.navidrohim.client.screen.pin;

import com.mojang.blaze3d.platform.InputConstants;
import me.brynview.navidrohim.BritishWeather;
import me.brynview.navidrohim.Constants;
import me.brynview.navidrohim.client.hud.compass.Compass;
import me.brynview.navidrohim.client.hud.compass.EntryManager;
import me.brynview.navidrohim.client.hud.compass.entry.entry.AbstractEntry;
import me.brynview.navidrohim.client.hud.compass.entry.impl.renderers.EntryRenderer;
import me.brynview.navidrohim.util.ColorHelper;
import me.brynview.navidrohim.util.GeneralUtils;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.NonNull;

import java.util.*;
import java.util.List;

import static me.brynview.navidrohim.util.ColorHelper.FADED_WHITE;
import static me.brynview.navidrohim.util.ColorHelper.WHITE;

public class PinSearchScreen extends Screen
{
    private final class StyledEditBox extends EditBox
    {
        private int renderColour = FADED_WHITE;
        public StyledEditBox(Font font, Component narration)
        {
            super(font, narration);
            this.setTextColor(FADED_WHITE);
            this.setTextColorUneditable(FADED_WHITE);
            this.setTextShadow(false);
        }

        @Override
        public void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics)
        {
            graphics.fill(getX(), getY(), getX() + width, getY() + height, minecraft.options.getBackgroundColor(Integer.MIN_VALUE));
            graphics.outline(getX(), getY(), width, height, renderColour);
            super.extractWidgetRenderState(graphics);
        }

        public void setRenderColour(int colour)
        {
            this.renderColour = colour;
            this.setTextColor(colour);
        }

        @Override
        public boolean isBordered()
        {
            return false;
        }
    }

    public enum SortingMethods
    {
        ALPHABETIC(Map.Entry.comparingByKey(), Component.literal("Name")),
        DISTANCE(Map.Entry.comparingByValue(), Component.literal("Distance"));

        private final Comparator<Map.Entry<String, AbstractEntry>> func;
        private final Component name;

        SortingMethods(Comparator<Map.Entry<String, AbstractEntry>> sortingFunction, Component name)
        {
            this.func = sortingFunction;
            this.name = name;
        }

        public Comparator<Map.Entry<String, AbstractEntry>> getComparator()
        {
            return func;
        }

        public Tooltip getTooltip()
        {
            return Tooltip.create(Component.literal("Sort by: ").append(name));
        }
    }

    private static final ScaledWidgetSprites SORT_BY_BUTTON_SPRITE = new ScaledWidgetSprites(Identifier.withDefaultNamespace("friends/sort_alphabetical"), 12, 12);

    private static final Component PIN_SEARCH_NARRATION = Component.translatable("br.search_screen.pin_search.narration");
    private static final Component PIN_SEARCH_BOX_HELP = Component.translatable("br.search_screen.pin_search.hint");
    private static final double FAT_TEXT_SCALE = 1.8D;
    private static final double SCALED_LINE_HEIGHT = Constants.LINE_HEIGHT * FAT_TEXT_SCALE;
    private static final int INFO_BOX_MINIMISED_WIDTH_HEIGHT = 3;

    private static final int HORIZONTAL_SLOT_SPACING = 4; // for each side. 8 total.
    private static final int VERTICAL_SLOT_SPACING = 2; // 2px for top and bottom. Total is 4px.
    private static final int SLOT_HEIGHT = Constants.LINE_HEIGHT + VERTICAL_SLOT_SPACING;

    private SortingMethods sortingMethod = BritishWeather.getConfig().getDefaultSortingMethod();
    private StyledEditBox searchBox;
    private @Nullable SpriteIconButton editButton;
    private @Nullable AbstractEntry selectedEntryOld;
    private @Nullable AbstractEntry selectedEntry;
    private final Compass compass;

    private final LocalPlayer localPlayer;
    private final ResourceKey<Level> levelKey;
    private String typed = "";

    private final HashMap<String, AbstractEntry> entriesMatching = new HashMap<>();
    private List<Map.Entry<String, AbstractEntry>> hints = List.of();
    private int entryIndex = 0;
    private int widestMarker = 0;
    private int masterLayoutWidth = 0;

    // Scroll animation values
    private static final float SCROLL_EASE_SPEED = 18F; // Higher = snappier. ~18 settles in roughly 200ms.
    private float animatedIndex = 0.0F; // Smoothly follows entryIndex for the scroll animation.

    // Common values used for animations
    private float lastFrameTime = 0;
    private long nowOld = -1L;

    // Heading change animation variables
    private float targetTilt = 0;
    private float oldTilt = 0;
    private float targetYaw = 0;
    private float oldYaw = 0;

    private float currentAnimationTime = 0;
    private float changeHeadingAnimationDuration = 0;

    public PinSearchScreen(ResourceKey<Level> level, LocalPlayer localPlayer)
    {
        super(Component.literal("Search"));
        this.levelKey = level;
        this.localPlayer = localPlayer;
        this.compass = Compass.getInstance();
    }

    public PinSearchScreen(ResourceKey<Level> level, LocalPlayer localPlayer, String typed, int entryIndex)
    {
        super(Component.literal("Search"));
        this.levelKey = level;
        this.localPlayer = localPlayer;
        this.typed = typed;
        this.entryIndex = entryIndex;
        this.animatedIndex = entryIndex;
        this.compass = Compass.getInstance();
    }

    @Override
    protected void init()
    {
        LinearLayout master = LinearLayout.horizontal().spacing(3);

        searchBox = new StyledEditBox(font, PIN_SEARCH_NARRATION);
        searchBox.setWidth(170);
        searchBox.setResponder(this::typedString);
        searchBox.setValue(typed);

        SpriteIconButton deleteButton = SpriteIconButton.builder(CommonComponents.GUI_REMOVE, (_) -> deleteWrapper(), true)
                .bounds(0, 0, 20, 20)
                .sprite(Identifier.withDefaultNamespace("friends/cancel"), 15, 15)
                .tooltip(Component.translatable("br.search_screen.delete_button.tooltip"))
                .build();

        SpriteIconButton trackButton = SpriteIconButton.builder(CommonComponents.EMPTY, (_) -> compass.track(selectedEntry), true)
                .bounds(0, 0, 20, 20)
                .sprite(Identifier.withDefaultNamespace("icon/search"), 15, 15)
                .tooltip(Component.translatable("br.search_screen.track_button.tooltip"))
                .build();

        SpriteIconButton teleportButton = SpriteIconButton.builder(CommonComponents.EMPTY, (_) -> compass.teleport(selectedEntry), true)
                .bounds(0, 0, 20, 20)
                .sprite(Identifier.withDefaultNamespace("icon/link"), 15, 15)
                .tooltip(Component.translatable("br.search_screen.teleport_button.tooltip"))
                .build();

        editButton = SpriteIconButton.builder(CommonComponents.GUI_REMOVE, (_) -> compass.editPin(selectedEntry, () -> GeneralUtils.setScreenAndShowNoFlicker(new PinSearchScreen(levelKey, localPlayer, typed, entryIndex))), true)
                .bounds(0, 0, 20, 20)
                .sprite(Identifier.withDefaultNamespace("icon/draft_report"), 15, 15)
                .tooltip(Component.translatable("br.search_screen.edit_button.tooltip"))
                .build(); // TODO: when done editing, return to search screen.

        SpriteIconCycleButton<SortingMethods> sortBy = SpriteIconCycleButton.builder(CommonComponents.EMPTY, (a) -> a.name, sortingMethod)
                .size(16, 16)
                .sprite((_) -> SORT_BY_BUTTON_SPRITE)
                .withTooltip(SortingMethods::getTooltip)
                .withValues(SortingMethods.values())
                .build(5, 5, (_, newWrapper) -> {
                    sortingMethod = newWrapper;
                    refresh();
                });

        master.addChild(searchBox);
        master.addChild(deleteButton);
        master.addChild(trackButton);
        if (minecraft.player.permissions().hasPermission(Permissions.COMMANDS_MODERATOR))
        {
            master.addChild(teleportButton);
        }
        master.addChild(editButton);

        master.arrangeElements();
        master.visitWidgets(this::addRenderableWidget);
        master.setPosition(5, height / 2);

        this.addRenderableWidget(sortBy);
        this.setInitialFocus(searchBox);

        masterLayoutWidth = master.getWidth();

        refresh();
        typedString(searchBox.getValue());
    }

    private void deleteWrapper()
    {
        compass.delete(selectedEntry);
        refresh();
        scrollEntry(0);
    }

    private void lookAt(AbstractEntry entry)
    {
        if (changeHeadingAnimationDuration != 0F)
        {
            return;
        }

        resetLookAtAnimation();

        targetYaw = entry.getRenderer().angleYawFromHeading;
        oldYaw = Mth.wrapDegrees(localPlayer.getYRot());

        targetTilt = entry.getRenderer().angleTiltFromHeading;
        oldTilt = localPlayer.getXRot();

        changeHeadingAnimationDuration = 0.15F;
    }

    private void resetLookAtAnimation()
    {
        targetYaw = 0;
        oldYaw = 0;
        targetTilt = 0;
        oldTilt = 0;
        changeHeadingAnimationDuration = 0F;
        currentAnimationTime = 0;
    }

    @Override
    public boolean keyPressed(@NonNull KeyEvent event)
    {
        if (event.key() == InputConstants.KEY_DOWN)
        {
            return scrollEntry(1);
        } else if (event.key() == InputConstants.KEY_UP)
        {
            return scrollEntry(-1);
        } else {
            return super.keyPressed(event);
        }
    }

    public boolean scrollEntry(int incBy)
    {
        if (entriesMatching.isEmpty() || hints.isEmpty())
        {
            return false;
        }

        entryIndex = Math.clamp(entryIndex + incBy, 0, Math.max(hints.size() - 1, 0));
        selectedEntryOld = selectedEntry;
        selectedEntry = hints.get(entryIndex).getValue();

        if (editButton != null)
        {
            editButton.active = selectedEntry.canBeEdited();
        }

        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY)
    {
        if (scrollY >= 0.45)
        {
            return scrollEntry(1);
        } else if  (scrollY <= -0.45)
        {
            return scrollEntry(-1);
        }
        return super.mouseScrolled(x, y, scrollX, scrollY);
    }

    private void reset()
    {
        selectedEntry = null;
        selectedEntryOld = null;
        entriesMatching.clear();
        searchBox.setSuggestion("");
        hints = List.of();

        resetLookAtAnimation();
    }

    private void typedString(String string)
    {
        typed = string;

        if (string.isEmpty())
        {
            searchBox.setSuggestion(PIN_SEARCH_BOX_HELP.getString());
        } else {
            searchBox.setSuggestion("");
        }

        refresh();
    }

    private void refresh()
    {
        reset();
        for (AbstractEntry allEntry : EntryManager.getEntriesInDimension(levelKey))
        {
            if (typed.isEmpty() || allEntry.getMarker().toLowerCase().contains(typed.toLowerCase()))
            {
                String marker = allEntry.getMarker();
                if (entriesMatching.containsKey(marker))
                {
                    marker += " (%s)".formatted(allEntry.getReadablePosition());
                }

                int markerWidth = (int) (minecraft.font.width(marker) * FAT_TEXT_SCALE);
                if (markerWidth > widestMarker)
                {
                    widestMarker = markerWidth;
                }
                entriesMatching.put(marker, allEntry);
            }
        }

        widestMarker = Math.max(widestMarker, masterLayoutWidth) + 5;
        hints = new ArrayList<>(entriesMatching.entrySet());
        hints.sort(sortingMethod.getComparator());
        scrollEntry(0);
    }

    private void animateYawAndTilt()
    {
        currentAnimationTime += lastFrameTime;

        if (currentAnimationTime >= changeHeadingAnimationDuration)
        {
            resetLookAtAnimation();
            return;
        }

        float animationFinishedPercentage = currentAnimationTime / changeHeadingAnimationDuration; // between 0.0 and 1.0;
        float currentLerpedYaw = Mth.lerp(animationFinishedPercentage, oldYaw, targetYaw);

        localPlayer.setYRot(currentLerpedYaw);
        localPlayer.setXRot(Mth.lerp(animationFinishedPercentage, oldTilt, targetTilt));

        if (localPlayer.getVehicle() != null)
        {
            localPlayer.getVehicle().setYRot(currentLerpedYaw);
        }
    }

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics)
    {
        int xForHint = searchBox.getX();
        int baseHintY = searchBox.getY() + searchBox.getHeight();
        float selectedEntryAnimationProgress = 1;

        updateAnimationTimer();
        updateScrollAnimation();
        animateYawAndTilt();

        if (!entriesMatching.isEmpty() && selectedEntry != null)
        {
            // Calculate if pin is behind player by using dot method.
            for (int i = 0; i < hints.size(); i++)
            {
                Map.Entry<String, AbstractEntry> hint = hints.get(i);
                AbstractEntry entry = hint.getValue();

                if (entry.hasExpired())
                {
                    refresh();
                    return;
                }

                // How far from selected slot `i` is
                float offset = i - animatedIndex;
                // 1 when selected (highlighted entry) 0 is normal size. Any number in between is the animation
                float selectedAnimationProgress = Math.clamp(1.0F - Math.abs(offset), 0.0F, 1.0F);
                float y = yForSlotOffset(offset, baseHintY);
                float scale = Mth.lerp(selectedAnimationProgress, 1.0F, (float) FAT_TEXT_SCALE);

                // Selected entry is white, do colour change animation to white
                int animationColour = ARGB.srgbLerp(selectedAnimationProgress, ColorHelper.shiftColourToOpacity(hint.getValue().highlightColor, 190), hint.getValue().highlightColor);

                if (hint.getValue() == selectedEntry)
                {
                    int fadeColourBox = ARGB.srgbLerp(selectedAnimationProgress, selectedEntryOld != null ? selectedEntryOld.highlightColor : searchBox.renderColour, selectedEntry.highlightColor);
                    searchBox.setRenderColour(fadeColourBox);
                    selectedEntryAnimationProgress = selectedAnimationProgress;
                }

                drawScaledText(graphics, hint.getKey(), xForHint, y, scale, animationColour);

                boolean pinAheadOfPlayer = entry.getPosition()
                        .subtract(localPlayer.position())
                        .dot(localPlayer.getViewVector(0)) > 0;

                if (pinAheadOfPlayer && entry != selectedEntry)
                {
                    drawPinInfo(graphics, selectedAnimationProgress, entry);
                } else if (!pinAheadOfPlayer && entry == selectedEntry)
                {
                    lookAt(selectedEntry);
                }

                if (BritishWeather.getConfig().debug())
                {
                    graphics.centeredText(minecraft.font, "%.2f".formatted(selectedAnimationProgress), xForHint + searchBox.getWidth(), (int) y, WHITE);
                }
            }

            drawPinInfo(graphics, selectedEntryAnimationProgress, selectedEntry);
        } else {
            graphics.text(minecraft.font, Component.literal("Type pin name. Up / down arrow keys to scroll through results."), searchBox.getX(), baseHintY + 5, ColorHelper.FADED_WHITE);
            searchBox.setRenderColour(FADED_WHITE);
        }
        super.extractRenderState(graphics);
    }

    private void updateAnimationTimer()
    {
        long now = Util.getNanos();
        lastFrameTime = nowOld < 0 ? 0.0F : (now - nowOld) / Constants.NANOS_TO_SECONDS_MAGIC;
        nowOld = now;
    }

    private void drawPinInfo(@NotNull GuiGraphicsExtractor graphics, float animationProgress, AbstractEntry entry)
    {
        Vec3 pinPos = entry.getPosition(graphics.partialTicks());
        Vec3 ndc = minecraft.gameRenderer.projectPointToScreen(pinPos);

        int x = (int) ((ndc.x + 1.0) * 0.5 * width);
        int y = (int) ((1.0 - ndc.y) * 0.5 * height);

        if (entry == selectedEntry)
        {
            // Something wrong with the math here.
            AbstractEntry.PinSlots entrySlots = selectedEntry.getPinSlots();
            int finalInfoBoxHeight = (SLOT_HEIGHT * entrySlots.size()) + (VERTICAL_SLOT_SPACING * 2);
            int finalInfoBoxWidth = entrySlots.widestSlot() + (HORIZONTAL_SLOT_SPACING * 2); // 8 is spacing on both sides. 4 on left, 4 on right.

            if ( (x < widestMarker || y < 0 || x + finalInfoBoxWidth > width || y + finalInfoBoxHeight > height) && entry == selectedEntry)
            {
                lookAt(selectedEntry);
            }

            int lerpInfoBoxHeight = (int) Mth.lerp(animationProgress, INFO_BOX_MINIMISED_WIDTH_HEIGHT, finalInfoBoxHeight);
            int lerpInfoBoxWidth = (int) Mth.lerp(animationProgress, INFO_BOX_MINIMISED_WIDTH_HEIGHT, finalInfoBoxWidth);

            // draw info box background
            graphics.fill(x, y, x + lerpInfoBoxWidth, y + lerpInfoBoxHeight, entry.highlightBgColour);
            graphics.outline(x, y, lerpInfoBoxWidth, lerpInfoBoxHeight, entry.highlightColor);

            int markerWidth = minecraft.font.width(entry.getMarker());
            int markerY = y - (minecraft.font.lineHeight + EntryRenderer.LEFT_RIGHT_MARGINS);
            int textColour = ARGB.srgbLerp(animationProgress, ColorHelper.INVISIBLE, entry.highlightColor);

            // draw dummy marker.
            graphics.fill(x, markerY, x + markerWidth + EntryRenderer.HORIZONTAL_BACKGROUND_MARGINS, markerY + minecraft.font.lineHeight + EntryRenderer.VERTICAL_BACKGROUND_MARGINS, entry.highlightBgColour);
            graphics.outline(x, markerY, markerWidth + EntryRenderer.HORIZONTAL_BACKGROUND_MARGINS, minecraft.font.lineHeight + EntryRenderer.VERTICAL_BACKGROUND_MARGINS, textColour);
            graphics.text(minecraft.font, entry.getMarker(), x + EntryRenderer.LEFT_RIGHT_MARGINS, y - minecraft.font.lineHeight, textColour, false);

            // draw actual info slot text
            int baseSlotYPos = y + 4;
            for (int i = 0; i < entrySlots.size(); i++)
            {
                graphics.text(minecraft.font, entrySlots.slots().get(i), x + HORIZONTAL_SLOT_SPACING, baseSlotYPos + (SLOT_HEIGHT * i), textColour, false);
            }
        } else {
            graphics.fill(x - 1, y - 1, x + INFO_BOX_MINIMISED_WIDTH_HEIGHT + 1, y + INFO_BOX_MINIMISED_WIDTH_HEIGHT + 1, entry.highlightBgColour);
            graphics.fill(x, y, x + INFO_BOX_MINIMISED_WIDTH_HEIGHT, y + INFO_BOX_MINIMISED_WIDTH_HEIGHT, entry.highlightColor);
        }
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics)
    {
        Matrix3x2fStack matrixStack = graphics.pose();
        matrixStack.pushMatrix();
        // Map the vertical gradient's local (x, y) to screen (y, height - x)
        matrixStack.mul(new Matrix3x2f(0, -1, 1, 0, 0, height));
        graphics.fillGradient(0, 0, height, widestMarker, -804253680, ColorHelper.TRANSPARENT);
        matrixStack.popMatrix();
    }

    /**
     * Eases {@link #animatedIndex} towards {@link #entryIndex}. Uses exponential smoothing so it is
     * framerate independent and naturally re-targets if the user scrolls again mid-animation.
     */
    private void updateScrollAnimation()
    {
        // Slow transition animatedIndex to entryIndex
        float remaining = entryIndex - animatedIndex;
        // If we are close enough to the index, just set it
        if (Math.abs(remaining) < 0.01F)
        {
            animatedIndex = entryIndex;
            return;
        }

        animatedIndex += remaining * (1.0F - (float) Math.exp(-SCROLL_EASE_SPEED * lastFrameTime));
    }

    /**
     * Y position for an entry {@code offset} slots away from the selected slot.
     * Integer offsets match the static layout exactly. Fractional offsets interpolate between neighbouring slots.
     */
    private float yForSlotOffset(float offset, int baseHintY)
    {
        int lower = Mth.floor(offset);
        float progress = offset - lower;
        return Mth.lerp(progress, yForSlot(lower, baseHintY), yForSlot(lower + 1, baseHintY));
    }

    private float yForSlot(int slot, int baseHintY)
    {
        float selectedY = Mth.floor(searchBox.getY() - SCALED_LINE_HEIGHT);
        if (slot < 0) // Above the selected entry.
        {
            return selectedY - 2 + Constants.LINE_HEIGHT * slot;
        } else if (slot == 0) // The selected entry.
        {
            return selectedY;
        }
        return baseHintY + Constants.LINE_HEIGHT * slot; // Below the search box.
    }

    private void drawScaledText(GuiGraphicsExtractor graphics, String text, int x, float y, float scale, int colour)
    {
        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(x, y);
        pose.scale(scale, scale);
        graphics.text(minecraft.font, text, 0, 0, colour);
        pose.popMatrix();
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }
}
