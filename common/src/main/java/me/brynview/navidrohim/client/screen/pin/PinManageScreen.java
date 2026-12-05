package me.brynview.navidrohim.client.screen.pin;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.device.GpuDevice;
import me.brynview.navidrohim.Constants;
import me.brynview.navidrohim.client.hud.compass.Compass;
import me.brynview.navidrohim.client.hud.compass.EntryManager;
import me.brynview.navidrohim.client.hud.compass.entry.impl.EntrySettings;
import me.brynview.navidrohim.client.hud.compass.entry.impl.TrackedJourney;
import me.brynview.navidrohim.client.hud.compass.entry.impl.pins.PinEntry;
import me.brynview.navidrohim.client.hud.compass.entry.impl.pins.TimedPin;
import me.brynview.navidrohim.client.hud.compass.entry.TimeKeeper;
import me.brynview.navidrohim.client.screen.DatePicker;
import me.brynview.navidrohim.client.screen.elements.DummyPin;
import me.brynview.navidrohim.client.screen.elements.impl.ColourEditBox;
import me.brynview.navidrohim.client.screen.elements.AbstractIntegerEditBox;
import me.brynview.navidrohim.util.ColorHelper;
import me.brynview.navidrohim.util.GeneralUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.nio.ByteBuffer;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class PinManageScreen extends Screen implements DummyPin
{
    public static final Identifier PANEL = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "containers/panel");
    public static final int PANEL_PADDING = 20;

    private final static ImmutableMap<String, Vec3> easterEggPositions = ImmutableMap.of(
            "Spyglass Point", new Vec3(50.71108, 60, 1.89721),
            "Cooper dean", new Vec3(50.7485, 60, 1.8320),
            "Desiro", new Vec3(50.7275, 60, 1.8639),
            "Yeomans road", new Vec3(50.756656, 60, 1.840821),
            "Two Riversmeet", new Vec3(50.73319, 60, 1.76834),
            "Avon Causeway", new Vec3(50.78001, 60, 1.78842)
    );

    private final Vec3 pinPosition;
    private final String level;

    protected boolean isSelectingColour = false;
    protected int frameCounter = 0;
    protected final Minecraft mc;

    private static final int SQUARE_WH = 20;
    private static final int PICKER_BG = ColorHelper.rgb(110, 110, 110, 255);
    private static final int SEPERATOR_COLOUR = ColorHelper.rgb(185, 185, 185, 170);
    private static final int PICKER_GLASS_SIZE = SQUARE_WH;
    private static final int PICKER_GLASS_OFFSET = 22;
    private static final int PICKER_COLOUR_SPACING = 4;

    private static final ChatFormatting[] defaultFormatting = List.of(ChatFormatting.UNDERLINE, ChatFormatting.ITALIC).toArray(new ChatFormatting[0]);
    private static final Component pressAnyToExit = Component.translatable("br.pin_creation_screen.press_any_to_exit").withStyle(ChatFormatting.ITALIC);
    private static final Component title = Component.literal("Pin manager");

    private static final Component timer = Component.translatable("br.dialogue.timer").withStyle(defaultFormatting);
    private static final Component colours = Component.translatable("br.dialogue.colours").withStyle(defaultFormatting);
    private static final Component general = Component.translatable("br.dialogue.general").withStyle(defaultFormatting);

    private static final Tooltip colourDropperTooltip = Tooltip.create(Component.translatable("br.pin_creation_screen.colour_picker.tooltip"));
    private static final Tooltip calendarRealTime = Tooltip.create(Component.translatable("br.pin_creation_screen.calendar"));

    private int pickerColour = 255;
    private int red = 255;
    private int green = 255;
    private int blue = 255;

    private String marker = "Pin label..";

    GpuBuffer pixelBuffer;
    RenderTarget mainRenderTarget;
    CommandEncoder encoder;

    private EditBox markerBox;

    private ColourEditBox rBox;
    private ColourEditBox gBox;
    private ColourEditBox bBox;
    private LinearLayout masterLayout;
    private LinearLayout optionsLayout;
    private SpriteIconButton colourDropperButton;

    private final @Nullable Runnable afterAction;
    PinEntry pin;
    EntrySettings settings;
    boolean isEditing;

    IntegerEditBox integerEditBox;
    TimeKeeper.TimeMethods timeMethod = TimeKeeper.TimeMethods.REALTIME;
    TimeUnit selectedTimeUnit = TimeUnit.SECONDS;

    public PinManageScreen(@NotNull LocalPlayer player, @Nullable PinEntry editablePin, @Nullable Runnable after)
    {
        super(title);
        this.pinPosition = player.position();
        this.level = GeneralUtils.getDimensionFromPlayer(player);
        this.pin = editablePin;
        this.isEditing = editablePin != null;
        this.mc = Minecraft.getInstance();

        GpuDevice device = RenderSystem.getDevice();

        mainRenderTarget = mc.gameRenderer.mainRenderTarget();
        encoder = device.createCommandEncoder();
        pixelBuffer = device.createBuffer(
                () -> "Colour picker pixel readback",
                GpuBuffer.USAGE_MAP_READ | GpuBuffer.USAGE_COPY_DST,
                4
        );

        afterAction = after;
        settings = editablePin != null ? editablePin.getSettings() : EntrySettings.configuredDefaults().setYawAndTilt(player.getRotationVector());
    }

    @Override
    protected void init()
    {
        if (isEditing)
        {
            // Colour
            int colour = pin.getHighlightColor();

            red = ARGB.red(colour);
            green = ARGB.green(colour);
            blue = ARGB.blue(colour);

            marker = pin.getMarker();
        }

        // Define layouts
        masterLayout = LinearLayout.horizontal().spacing(18);
        optionsLayout = LinearLayout.vertical().spacing(5);

        LinearLayout timerLayout = LinearLayout.vertical().spacing(5);
        LinearLayout colourLayout = LinearLayout.vertical().spacing(5);

        // Define general element, that aren't part of any layout.
        this.markerBox = new EditBox(mc.font, CommonComponents.EMPTY);
        markerBox.setValue(marker);

        Button settings = Button.builder(Component.literal("Settings"), (_) ->
        {
            saveState();
            GeneralUtils.setScreenAndShowNoFlicker(new PinSettingsScreen(CommonComponents.EMPTY, getEntrySettings(), this, pinColour(), pinMarker()));
        }).build();
        Button doneButton = Button.builder(CommonComponents.GUI_CONTINUE, (_) -> this.enterSelection()).build();

        // Colour elements
        this.rBox = new ColourEditBox(mc.font, CommonComponents.EMPTY, 255, red, "Red..", ColorHelper.RED);
        this.gBox = new ColourEditBox(mc.font, CommonComponents.EMPTY, 255, green, "Green..", ColorHelper.GREEN);
        this.bBox = new ColourEditBox(mc.font, CommonComponents.EMPTY, 255, blue, "Blue..", ColorHelper.BLUE);
        this.colourDropperButton = SpriteIconButton.builder(Component.literal("Eyedropper"), (_) -> this.toggleDropper(), true)
                .sprite(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "icon/dropper"), 12, 12)
                .bounds(0, 0, SQUARE_WH, SQUARE_WH)
                .tooltip(colourDropperTooltip)
                .build();

        this.integerEditBox = new IntegerEditBox(mc.font, CommonComponents.EMPTY);
        this.integerEditBox.setWidth(125);

        SpriteIconButton selectFromCalenderButton = SpriteIconButton.builder(CommonComponents.EMPTY, (_) -> {
                    this.saveState();
                    minecraft.setScreenAndShow(new DatePicker(this, this::calenderCallback));
                }, true)
                .sprite(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "icon/calendar"), 12, 12)
                .tooltip(calendarRealTime)
                .build();
        selectFromCalenderButton.active = timeMethod == TimeKeeper.TimeMethods.REALTIME;

        CycleButton<TimeUnit> timeUnitCycleButton = CycleButton.builder((timeUnit -> Component.literal(timeUnit.name().toLowerCase())), selectedTimeUnit)
                .withValues(TimeUnit.values())
                .create(Component.literal("Unit"), (_, newTimeUnit) -> this.selectedTimeUnit = newTimeUnit);

        CycleButton<TimeKeeper.TimeMethods> methodsCycleButton = CycleButton.builder(tu -> Component.literal(tu.getDisplayName()), timeMethod)
                .withValues(TimeKeeper.TimeMethods.values())
                .withTooltip(TimeKeeper.TimeMethods::getDescription)
                .create(Component.literal("Count in"), (_, newTimeMethod) ->
                {
                    timeMethod = newTimeMethod;
                    selectFromCalenderButton.active = newTimeMethod == TimeKeeper.TimeMethods.REALTIME;
                });
        // Add children to layouts
        colourLayout.addChild(this.rBox);
        colourLayout.addChild(this.gBox);
        colourLayout.addChild(this.bBox);
        colourLayout.addChild(colourDropperButton);

        optionsLayout.addChild(markerBox);
        optionsLayout.addChild(settings);
        optionsLayout.addChild(doneButton);

        timerLayout.addChild(timeUnitCycleButton);
        timerLayout.addChild(methodsCycleButton);
        timerLayout.addChild(integerEditBox);

        masterLayout.addChild(timerLayout);
        masterLayout.addChild(optionsLayout);
        masterLayout.addChild(colourLayout);
        // Arranging and rendering

        masterLayout.arrangeElements();
        FrameLayout.centerInRectangle(masterLayout, this.getRectangle());
        masterLayout.visitWidgets(this::addRenderableWidget);

        selectFromCalenderButton.setRectangle(SQUARE_WH, SQUARE_WH, integerEditBox.getRight() + 5, integerEditBox.getY());
        this.addRenderableWidget(selectFromCalenderButton);

        selectFromCalenderButton.active = methodsCycleButton.active = timeUnitCycleButton.active = integerEditBox.active = !isEditing;

    }

    private void calenderCallback(ZonedDateTime zonedDateTime, Instant instant, Long aLong, Component component)
    {
        long timeSecs = Math.max(1L, zonedDateTime.toEpochSecond() - ZonedDateTime.now().toEpochSecond());
        integerEditBox.setLongValue(timeSecs);
        selectedTimeUnit = TimeUnit.SECONDS;
    }

    private void create()
    {
        long expiryTime = this.integerEditBox.getLongValue();
        Vec3 finalPos = easterEggPositions.getOrDefault(pinMarker(), pinPosition);

        if (expiryTime == 0)
        {
            Compass.addEntry(new PinEntry(pinMarker(), level, finalPos, pinColour(), settings, TrackedJourney.empty())); // no
        } else
        {
            assert minecraft.player != null : "Player is somehow null.";
            TimeKeeper chosenMethod = timeMethod.createTimeMethod(selectedTimeUnit, expiryTime, minecraft.player);
            Compass.addEntry(new TimedPin(pinMarker(), level, finalPos, pinColour(), settings, TrackedJourney.empty(), chosenMethod)); // no
        }
    }

    private void edit()
    {
        pin.setMarker(pinMarker());
        pin.setHighlightColor(pinColour());
        pin.getRenderer().onFocus();
    }

    private void saveState()
    {
        red = rBox.getIntValue();
        green = gBox.getIntValue();
        blue = bBox.getIntValue();
        marker = markerBox.getValue();
    }

    private void enterSelection()
    {
        if (!isEditing)
        {
            create();
        } else {
            edit();
        }

        EntryManager.savePins();
        this.onClose();

        if (afterAction != null)
        {
            afterAction.run();
        }
    }

    private void enableColourDropper(boolean enabled)
    {
        isSelectingColour = enabled;
        frameCounter = 0;
    }

    private void toggleDropper()
    {
        enableColourDropper(!isSelectingColour);
    }

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics)
    {
        if (!isSelectingColour)
        {
            super.extractRenderState(graphics);
        } else
        {
            renderColourDropper(graphics);
        }
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics)
    {
        if (!isSelectingColour)
        {
            super.extractBackground(graphics);

            graphics.blitSprite(
                    GuiPipeline.OPAQUE_TEXTURED_BACKGROUND,
                    PANEL,
                    masterLayout.getX() - PANEL_PADDING,
                    masterLayout.getY() - (PANEL_PADDING + 5),
                    masterLayout.getWidth() + PANEL_PADDING * 2,
                    masterLayout.getHeight() + PANEL_PADDING * 2
            );

            graphics.verticalLine(optionsLayout.getRectangle().right() + 9, masterLayout.getRectangle().top(), masterLayout.getRectangle().bottom(), SEPERATOR_COLOUR);
            graphics.verticalLine(optionsLayout.getRectangle().left() - 9, masterLayout.getRectangle().top(), masterLayout.getRectangle().bottom(), SEPERATOR_COLOUR);

            int colourPreviewX = colourDropperButton.getRight() + 8;
            int colourPreviewY = colourDropperButton.getY();

            graphics.fill(colourPreviewX, colourPreviewY, colourPreviewX + SQUARE_WH, colourPreviewY + SQUARE_WH, pinColour());
            graphics.outline(colourPreviewX, colourPreviewY, SQUARE_WH, SQUARE_WH, ColorHelper.BLACK);
            DummyPin.super.renderDummy(graphics, false, masterLayout.getRectangle().top() - (PANEL_PADDING + 8), pinColour(), settings, pinMarker());

            int infoTextHeight = masterLayout.getY() - 13;
            graphics.text(font, timer, integerEditBox.getX() + 4, infoTextHeight, integerEditBox.active ? ColorHelper.WHITE : ColorHelper.FADED_WHITE);
            graphics.text(font, colours, colourDropperButton.getX() + 4, infoTextHeight, ColorHelper.WHITE);
            graphics.text(font, general, markerBox.getX() + 4, infoTextHeight, ColorHelper.WHITE);
        }
    }

    @Override
    public boolean keyPressed(@NonNull KeyEvent event)
    {
        if (isSelectingColour)
        {
            enableColourDropper(false);
            return true;
        } else if (event.keycode() == 13)
        {
            enterSelection();
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick)
    {
        boolean didAction = true;
        if (isSelectingColour && frameCounter >= 10)
        {
            enableColourDropper(false);
            colourPicked(red, green, blue);
        } else {
            didAction = super.mouseClicked(event, doubleClick);
        }

        return didAction;
    }

    private void colourPicked(int r, int g, int b)
    {
        this.rBox.setIntValue(r);

        this.gBox.setIntValue(g);
        this.bBox.setIntValue(b);
        frameCounter = 0;
    }

    private void renderColourDropper(GuiGraphicsExtractor guiGraphicsExtractor)
    {

        frameCounter++;
        guiGraphicsExtractor.centeredText(font, pressAnyToExit, width / 2, 45, ColorHelper.WHITE);
        int mX = guiGraphicsExtractor.mouseX();
        int mY = guiGraphicsExtractor.mouseY();

        if (frameCounter % 10 == 0)
        {
            int width = mc.getWindow().getWidth();
            int height = mc.getWindow().getHeight();

            int x = mX * width / mc.getWindow().getGuiScaledWidth();
            int y = height - 1 - mY * height / mc.getWindow().getGuiScaledHeight();

            // Check `FrontendCommandEncoder` for actual param names
            encoder.copyTextureToBuffer(
                    mainRenderTarget.getColorTexture(),
                    pixelBuffer,
                    0, 0, // offset, mip
                    x, y, // x, y of screen
                    1, 1 // width, height of area to capture relative to x, y
            );

            readPixel(pixelBuffer);
        }

        int mXOutline = mX - PICKER_GLASS_OFFSET;
        int mYOutline = mY - PICKER_GLASS_OFFSET;

        guiGraphicsExtractor.requestCursor(CursorTypes.CROSSHAIR);

        guiGraphicsExtractor.fill(mXOutline, mYOutline, mXOutline + PICKER_GLASS_SIZE, mYOutline + PICKER_GLASS_SIZE, PICKER_BG);
        guiGraphicsExtractor.outline(mXOutline, mYOutline, PICKER_GLASS_SIZE, PICKER_GLASS_SIZE, ColorHelper.WHITE);
        guiGraphicsExtractor.fill(mXOutline + PICKER_COLOUR_SPACING, mYOutline + PICKER_COLOUR_SPACING, mXOutline + (PICKER_GLASS_SIZE - PICKER_COLOUR_SPACING), mYOutline + (PICKER_GLASS_SIZE - PICKER_COLOUR_SPACING), pickerColour);

        DummyPin.super.renderDummy(guiGraphicsExtractor, true, 25, pickerColour, settings, pinMarker());
    }

    private void readPixel(GpuBuffer pixelBuffer)
    {
        try (GpuBufferSlice.MappedView view = pixelBuffer.map(0L, 4L, true, false))
        {
            ByteBuffer data = view.data();
            red = Byte.toUnsignedInt(data.get(0));
            green = Byte.toUnsignedInt(data.get(1));
            blue = Byte.toUnsignedInt(data.get(2));
            pickerColour = ColorHelper.rgb(red, green, blue, 255);
        }
    }

    public EntrySettings getEntrySettings()
    {
        return settings;
    }

    public int pinColour()
    {
        return ColorHelper.rgb(rBox.getIntValue(), gBox.getIntValue(), bBox.getIntValue(), 255);
    }

    public String pinMarker()
    {
        return this.markerBox.getValue();
    }

    private final class IntegerEditBox extends AbstractIntegerEditBox
    {

        public IntegerEditBox(Font font, Component narration)
        {
            super(font, narration);
            this.setHint(Component.literal("Expire in..."));
        }

        @Override
        public void setFocused(boolean focused)
        {
            super.setFocused(focused);
            if (focused)
            {
                this.setSuggestion(" %s".formatted(selectedTimeUnit.name().toLowerCase()));
            } else
            {
                this.setSuggestion("");
            }
        }
    }
}
