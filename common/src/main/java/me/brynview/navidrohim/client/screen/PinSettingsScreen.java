package me.brynview.navidrohim.client.screen;

import me.brynview.navidrohim.Constants;
import me.brynview.navidrohim.client.hud.compass.entry.impl.EntrySettings;
import me.brynview.navidrohim.client.screen.elements.DummyPin;
import me.brynview.navidrohim.client.screen.elements.impl.StyledCheckbox;
import me.brynview.navidrohim.util.ColorHelper;
import me.brynview.navidrohim.util.GeneralUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.FurnaceScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.level.block.FurnaceBlock;

import java.util.List;

import static me.brynview.navidrohim.client.screen.PinManageScreen.PANEL;
import static me.brynview.navidrohim.client.screen.PinManageScreen.PANEL_PADDING;

public class PinSettingsScreen extends Screen implements DummyPin
{
    private static final int OPTIONS_PER_COLUMN = 6;

    private final int currentColour;
    private final String marker;
    private final Screen parent;
    private final EntrySettings settings;
    private final EntrySettings originalEntrySettings;
    private LinearLayout master;

    public PinSettingsScreen(Component title, EntrySettings settings, Screen parent, int currentColour, String marker)
    {
        super(title);
        this.settings = settings;
        this.originalEntrySettings = settings.copy();
        this.parent = parent;
        this.currentColour = currentColour;
        this.marker = marker;
    }

    @Override
    protected void init()
    {
        master = LinearLayout.vertical().spacing(5);
        LinearLayout menuLayout = LinearLayout.horizontal().spacing(5);
        GridLayout optionsGrid = new GridLayout().spacing(5);

        List<EntrySettings.OptionWrapper<Boolean>> optionWrapperList = this.settings.getOptions();
        for (int i = 0; i < optionWrapperList.size(); i++)
        {
            EntrySettings.OptionWrapper<Boolean> optionWrapper = optionWrapperList.get(i);
            Constants.LOG.info(optionWrapper.getValue().toString());
            Checkbox cbTest = Checkbox.builder(optionWrapper.getOptionDisplayName(), font)
                    .onValueChange((_, v) -> optionWrapper.setValue(v))
                    .tooltip(optionWrapper.getOptionDescription())
                    .selected(optionWrapper.getValue())
                    .build();

            //Checkbox cbTest = StyledCheckbox.buildCheckbox((a) -> optionWrapper.setValue(a.isChecked), optionWrapper.getOptionDescription(), optionWrapper.getOptionDisplayName(), optionWrapper.getValue());
            optionsGrid.addChild(cbTest, i % OPTIONS_PER_COLUMN, i / OPTIONS_PER_COLUMN);
        }

        Button doneButton = Button.builder(CommonComponents.GUI_CONTINUE, (_) -> GeneralUtils.setScreenAndShowNoFlicker(parent)).build();
        SpriteIconButton resetButton = SpriteIconButton.builder(Component.literal("Reset"), (_) -> this.reset(), true)
                .sprite(Identifier.withDefaultNamespace("friends/cancel"), 15, 15)
                .bounds(0, 0, 20, 20)
                .tooltip(Component.literal("Reset"))
                .build();
        SpriteIconButton cancelButton = SpriteIconButton.builder(CommonComponents.EMPTY, (_) -> {
                    settings.setValues(originalEntrySettings);
                    GeneralUtils.setScreenAndShowNoFlicker(parent);
                }, true)
                .sprite(Identifier.withDefaultNamespace("friends/cancel"), 15, 15)
                .bounds(0, 0, 20, 20)
                .tooltip(CommonComponents.GUI_CANCEL)
                .build();

        menuLayout.addChild(doneButton);
        menuLayout.addChild(resetButton);
        menuLayout.addChild(cancelButton);

        master.addChild(optionsGrid);
        master.addChild(menuLayout, LayoutSettings::alignHorizontallyCenter);

        master.arrangeElements();
        FrameLayout.centerInRectangle(master, this.getRectangle());
        master.visitWidgets(this::addRenderableWidget);
    }

    public void reset()
    {
        this.settings.setValues(originalEntrySettings);
        this.clearWidgets();
        this.init();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics)
    {
        DummyPin.super.renderDummy(graphics, true, (master.getY() - 20) / 2, currentColour, settings, marker);

        graphics.blitSprite(
                GuiPipeline.OPAQUE_TEXTURED_BACKGROUND,
                PANEL,
                master.getX() - PANEL_PADDING,
                master.getY() - PANEL_PADDING,
                master.getWidth() + PANEL_PADDING * 2,
                master.getHeight() + PANEL_PADDING * 2
        );
        super.extractRenderState(graphics);
    }
}
