package me.brynview.navidrohim.client.hud.compass.entry.impl;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.phys.Vec2;

import java.util.Map;

public class EntrySettings
{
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
        this.isPersistent = persistent;
        this.showBackground = showBackground;
        this.disappearWhenOOB = disappearWhenOOB;
        this.showDistance = showDistance;
        this.showShadow = showShadow;
        this.onlyInSearchScreen = onlyInSearchScreen;
        this.shouldSnapToAxis = shouldSnapToAxis;
        this.axis = axis;
    }

    public EntrySettings()
    {
    }

    private boolean isPersistent = PERSISTENT_DEFAULT;
    private boolean showBackground = SHOW_BACKGROUND_DEFAULT;
    private boolean disappearWhenOOB = SHOULD_DISAPPEAR_OOB;
    private boolean showDistance = SHOW_DISTANCE_DEFAULT;
    private boolean showShadow = SHOW_SHADOWS_DEFAULT;
    private boolean onlyInSearchScreen = ONLY_SHOW_IN_PIN_SEARCH;
    private boolean shouldSnapToAxis = SHOULD_SNAP_TO_AXIS;
    private Vec2 axis = DEFAULT_AXIS;

    public boolean isPersistent()
    {
        return isPersistent;
    }

    public EntrySettings setPersistent(boolean persistent)
    {
        isPersistent = persistent;
        return this;
    }

    public boolean shouldShowBackground()
    {
        return showBackground;
    }

    public EntrySettings setShowBackground(boolean showBackground)
    {
        this.showBackground = showBackground;
        return this;
    }

    public boolean shouldDisappearWhenOOB()
    {
        return disappearWhenOOB;
    }

    public EntrySettings setDisappearWhenOOB(boolean disappearWhenOOB)
    {
        this.disappearWhenOOB = disappearWhenOOB;
        return this;
    }

    public boolean shouldShowDistance()
    {
        return showDistance;
    }

    public EntrySettings setShowDistance(boolean showDistance)
    {
        this.showDistance = showDistance;
        return this;
    }

    public boolean shouldShowShadow()
    {
        return showShadow;
    }

    public EntrySettings setShadow(boolean showShadow)
    {
        this.showShadow = showShadow;
        return this;
    }

    public Boolean shouldOnlyShowInSearchScreen()
    {
        return onlyInSearchScreen;
    }

    public EntrySettings setOnlyInSearchScreen(boolean onlyInSearchScreen)
    {
        this.onlyInSearchScreen = onlyInSearchScreen;
        return this;
    }

    public Vec2 getYawAndTilt()
    {
        return axis;
    }

    public EntrySettings setYawAndTilt(float yaw, float tilt)
    {
        this.axis = new Vec2(tilt, yaw);
        return this;
    }

    public EntrySettings setYawAndTilt(Vec2 axis)
    {
        this.axis = axis;
        return this;
    }

    public boolean shouldSnapToAxis()
    {
        return shouldSnapToAxis;
    }

    public EntrySettings setShouldSnapToAxis(boolean shouldSnapToAxis)
    {
        this.shouldSnapToAxis = shouldSnapToAxis;
        return this;
    }

    public static EntrySettings defaults()
    {
        return new EntrySettings(PERSISTENT_DEFAULT, SHOW_BACKGROUND_DEFAULT, SHOULD_DISAPPEAR_OOB, SHOW_DISTANCE_DEFAULT, SHOW_SHADOWS_DEFAULT, ONLY_SHOW_IN_PIN_SEARCH, SHOULD_SNAP_TO_AXIS, DEFAULT_AXIS);
    }

    public static EntrySettings builtin()
    {
        return new EntrySettings(true, true, true, true, false, false, false, DEFAULT_AXIS);
    }
}
