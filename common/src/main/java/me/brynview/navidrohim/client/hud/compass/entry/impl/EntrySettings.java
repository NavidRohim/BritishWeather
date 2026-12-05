package me.brynview.navidrohim.client.hud.compass.entry.impl;

import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.brynview.navidrohim.BritishWeather;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec2;

import java.util.List;

public class EntrySettings
{
    public static class OptionWrapper<T>
    {
        private T value;
        private final Tooltip optionDescription;
        private final Component optionDescriptionComponent;
        private final Component optionDisplayName;

        public OptionWrapper(T value, String optionName)
        {
            this.value = value;
            this.optionDescriptionComponent = Component.translatable("br.pin_options." + optionName + ".description");
            this.optionDisplayName = Component.translatable("br.pin_options." + optionName + ".name");
            this.optionDescription = Tooltip.create(optionDescriptionComponent);
        }

        public T getValue()
        {
            return value;
        }

        public void setValue(T value)
        {
            this.value = value;
        }

        public Tooltip getOptionDescription()
        {
            return optionDescription;
        }

        public Component getOptionDescriptionComponent()
        {
            return optionDescriptionComponent;
        }

        public Component getOptionDisplayName()
        {
            return optionDisplayName;
        }

    }

    public static final EntrySettings ABSOLUTE_DEFAULTS = defaults();

    public static final float DEFAULT_ROT = -1.5F;
    public static final boolean SHOW_SHADOWS_DEFAULT = false;
    public static final boolean PERSISTENT_DEFAULT = true;
    public static final boolean SHOW_BACKGROUND_DEFAULT = true;
    public static final boolean SHOW_DISTANCE_DEFAULT = false;
    public static final boolean SHOULD_DISAPPEAR_OOB = true;
    public static final boolean ONLY_SHOW_IN_PIN_SEARCH = false;
    public static final boolean SHOULD_SNAP_TO_AXIS = false;
    public static final Vec2 DEFAULT_AXIS = new Vec2(DEFAULT_ROT, DEFAULT_ROT);

    public static final Codec<EntrySettings> CODEC = RecordCodecBuilder.create(entrySettingsInstance ->
            entrySettingsInstance.group(
                    Codec.BOOL.fieldOf("persistent").forGetter(EntrySettings::isPersistent),
                    Codec.BOOL.fieldOf("showBackground").forGetter(EntrySettings::shouldShowBackground),
                    Codec.BOOL.fieldOf("disappearWhenOutOfBounds").forGetter(EntrySettings::shouldDisappearWhenOOB),
                    Codec.BOOL.fieldOf("showDistance").forGetter(EntrySettings::shouldShowDistance),
                    Codec.BOOL.optionalFieldOf("showShadow", SHOW_SHADOWS_DEFAULT).forGetter(EntrySettings::shouldShowShadow),
                    Codec.BOOL.optionalFieldOf("onlyInSearchScreen", ONLY_SHOW_IN_PIN_SEARCH).forGetter(EntrySettings::shouldOnlyShowInSearchScreen),
                    Codec.BOOL.optionalFieldOf("shouldSnapToAxis", SHOULD_SNAP_TO_AXIS).forGetter(EntrySettings::shouldSnapToAxis),
                    Vec2.CODEC.optionalFieldOf("axis", DEFAULT_AXIS).forGetter(EntrySettings::getYawAndTilt)
            ).apply(entrySettingsInstance, EntrySettings::new)
    );

    private EntrySettings(boolean persistent, boolean showBackground, boolean disappearWhenOOB, boolean showDistance, boolean showShadow, boolean onlyInSearchScreen, boolean shouldSnapToAxis, Vec2 axis)
    {
        this.isPersistent.setValue(persistent);
        this.showBackground.setValue(showBackground);
        this.disappearWhenOOB.setValue(disappearWhenOOB);
        this.showDistance.setValue(showDistance);
        this.showShadow.setValue(showShadow);
        this.onlyInSearchScreen.setValue(onlyInSearchScreen);
        this.shouldSnapToAxis.setValue(shouldSnapToAxis);
        this.axis = axis;
    }

    public EntrySettings()
    {
    }

    private final OptionWrapper<Boolean> isPersistent = new OptionWrapper<>(PERSISTENT_DEFAULT, "persistent");
    private final OptionWrapper<Boolean> showBackground = new OptionWrapper<>(SHOW_BACKGROUND_DEFAULT, "show_background");
    private final OptionWrapper<Boolean> disappearWhenOOB = new OptionWrapper<>(SHOULD_DISAPPEAR_OOB, "disappear_when_oob");
    private final OptionWrapper<Boolean> showDistance = new OptionWrapper<>(SHOW_DISTANCE_DEFAULT, "show_info");
    private final OptionWrapper<Boolean> showShadow = new OptionWrapper<>(SHOW_SHADOWS_DEFAULT, "show_shadow");
    private final OptionWrapper<Boolean> onlyInSearchScreen = new OptionWrapper<>(ONLY_SHOW_IN_PIN_SEARCH, "only_in_search_screen");
    private final OptionWrapper<Boolean> shouldSnapToAxis = new OptionWrapper<>(SHOULD_SNAP_TO_AXIS, "should_snap_to_axis");
    private Vec2 axis = DEFAULT_AXIS;

    private final List<OptionWrapper<Boolean>> OPTIONS = List.of(isPersistent, showBackground, disappearWhenOOB, showDistance, showShadow, onlyInSearchScreen, shouldSnapToAxis);

    public boolean isPersistent()
    {
        return isPersistent.getValue();
    }

    public EntrySettings setPersistent(boolean persistent)
    {
        isPersistent.setValue(persistent);
        return this;
    }

    public boolean shouldShowBackground()
    {
        return showBackground.getValue();
    }

    public EntrySettings setShowBackground(boolean showBackground)
    {
        this.showBackground.setValue(showBackground);
        return this;
    }

    public boolean shouldDisappearWhenOOB()
    {
        return disappearWhenOOB.getValue();
    }

    public EntrySettings setDisappearWhenOOB(boolean disappearWhenOOB)
    {
        this.disappearWhenOOB.setValue(disappearWhenOOB);
        return this;
    }

    public boolean shouldShowDistance()
    {
        return showDistance.getValue();
    }

    public EntrySettings setShowDistance(boolean showDistance)
    {
        this.showDistance.setValue(showDistance);
        return this;
    }

    public boolean shouldShowShadow()
    {
        return showShadow.getValue();
    }

    public EntrySettings setShadow(boolean showShadow)
    {
        this.showShadow.setValue(showShadow);
        return this;
    }

    public Boolean shouldOnlyShowInSearchScreen()
    {
        return onlyInSearchScreen.getValue();
    }

    public EntrySettings setOnlyInSearchScreen(boolean onlyInSearchScreen)
    {
        this.onlyInSearchScreen.setValue(onlyInSearchScreen);
        return this;
    }

    public Vec2 getYawAndTilt()
    {
        return axis;
    }

    public EntrySettings setYawAndTilt(Vec2 axis)
    {
        this.axis = axis;
        return this;
    }

    public boolean shouldSnapToAxis()
    {
        return shouldSnapToAxis.getValue();
    }

    public EntrySettings setShouldSnapToAxis(boolean shouldSnapToAxis)
    {
        this.shouldSnapToAxis.setValue(shouldSnapToAxis);
        return this;
    }

    public List<OptionWrapper<Boolean>> getOptions()
    {
        return OPTIONS;
    }

    public EntrySettings copy()
    {
        return new EntrySettings(isPersistent(), shouldShowBackground(), shouldDisappearWhenOOB(), shouldShowDistance(), shouldShowShadow(), shouldOnlyShowInSearchScreen(), shouldSnapToAxis(), axis);
    }

    public void setValues(EntrySettings settings)
    {
        this.setShowBackground(settings.shouldShowBackground());
        this.setDisappearWhenOOB(settings.shouldDisappearWhenOOB());
        this.setShowDistance(settings.shouldShowDistance());
        this.setShadow(settings.shouldShowShadow());
        this.setOnlyInSearchScreen(settings.shouldOnlyShowInSearchScreen());
        this.setShouldSnapToAxis(settings.shouldSnapToAxis());
        this.setYawAndTilt(settings.getYawAndTilt());
        this.setPersistent(settings.isPersistent());
    }

    public static EntrySettings defaults()
    {
        return new EntrySettings(PERSISTENT_DEFAULT, SHOW_BACKGROUND_DEFAULT, SHOULD_DISAPPEAR_OOB, SHOW_DISTANCE_DEFAULT, SHOW_SHADOWS_DEFAULT, ONLY_SHOW_IN_PIN_SEARCH, SHOULD_SNAP_TO_AXIS, DEFAULT_AXIS);
    }

    public static EntrySettings configuredDefaults()
    {
        return BritishWeather.getConfig().getDefaultPinSettings();
    }

    public JsonObject encodeForConfig()
    {
        return CODEC.encodeStart(JsonOps.INSTANCE, this).getOrThrow().getAsJsonObject();
    }

    public static EntrySettings builtin()
    {
        return new EntrySettings(true, true, true, true, false, false, false, DEFAULT_AXIS);
    }
}
