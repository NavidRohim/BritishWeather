package me.brynview.navidrohim.common.config;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import me.brynview.navidrohim.BritishWeather;
import me.brynview.navidrohim.Constants;
import me.brynview.navidrohim.client.hud.compass.entry.impl.EntrySettings;
import me.brynview.navidrohim.client.screen.pin.PinSearchScreen;
import me.brynview.navidrohim.server.config.CommonConfig;
import me.brynview.navidrohim.server.weather.sources.WeatherLocationSource;
import me.brynview.navidrohim.server.weather.sources.WeatherLocationSources;

public class FabricConfig implements CommonConfig
{

    @Override
    public Float getLongitude()
    {
        return FabricConfigSerializer.lon;
    }

    @Override
    public Float getLatitude()
    {
        return FabricConfigSerializer.lat;
    }

    @Override
    public Integer getWeatherFetchIntervalInTicks()
    {
        return FabricConfigSerializer.weatherStatusRefreshIntervalTicks + 1; // Convert to ticks
    }

    @Override
    public WeatherLocationSource getLocationSource()
    {
        return WeatherLocationSources.getSource(FabricConfigSerializer.locationOptions);
    }

    @Override
    public String getPostcode()
    {
        return FabricConfigSerializer.postcode;
    }

    @Override
    public boolean shouldShowLocationToClients()
    {
        return FabricConfigSerializer.shouldShowLocationToClients;
    }

    @Override
    public boolean hailShouldDealDamage()
    {
        return FabricConfigSerializer.hailShouldDealDamage;
    }

    @Override
    public boolean debug()
    {
        return FabricConfigSerializer.debug;
    }

    @Override
    public boolean shouldRenderCompass()
    {
        return FabricConfigSerializer.shouldRenderCompass;
    }

    @Override
    public boolean shouldRenderHeading()
    {
        return FabricConfigSerializer.shouldRenderHeading;
    }

    @Override
    public boolean shouldShowEntitiesOnCompass()
    {
        return FabricConfigSerializer.shouldShowEntitiesOnCompass;
    }

    @Override
    public boolean shouldShowBuiltinObjectives()
    {
        return FabricConfigSerializer.shouldShowBuiltinObjectives;
    }

    @Override
    public boolean shouldShowPinBackground()
    {
        return FabricConfigSerializer.shouldShowPinBackground;
    }

    @Override
    public boolean shouldShowKeyHelper()
    {
        return FabricConfigSerializer.shouldShowKeyHelper;
    }

    @Override
    public int entityDetectionDistance()
    {
        return FabricConfigSerializer.entityDetectionDistance;
    }

    @Override
    public int getCompassSize()
    {
        return FabricConfigSerializer.compassSize;
    }

    @Override
    public int getCompassY()
    {
        return FabricConfigSerializer.compassY;
    }

    @Override
    public EntrySettings getDefaultPinSettings()
    {
        JsonObject savedSettings = FabricConfigSerializer.defaultPinSettings;
        if (savedSettings == null || savedSettings.isEmpty())
        {
            return EntrySettings.ABSOLUTE_DEFAULTS;
        }

        return EntrySettings.CODEC.parse(JsonOps.INSTANCE, savedSettings)
                .resultOrPartial(error -> Constants.LOG.warn("Invalid default pin settings: {}", error))
                .orElseGet(EntrySettings::defaults);
    }

    @Override
    public PinSearchScreen.SortingMethods getDefaultSortingMethod()
    {
        return FabricConfigSerializer.defaultSortingMethod;
    }
}
