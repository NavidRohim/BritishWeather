package me.brynview.navidrohim.common;

import me.brynview.navidrohim.Constants;
import me.brynview.navidrohim.client.hud.compass.entry.impl.EntrySettings;
import me.brynview.navidrohim.client.screen.pin.PinSearchScreen;
import me.brynview.navidrohim.server.config.CommonConfig;
import me.brynview.navidrohim.server.weather.sources.WeatherLocationSource;

/*
Default config that will be used if YACL is not installed.
Values in this config cannot be changed as there is no interface to do so.
 */
public class DefaultConfig implements CommonConfig
{

    public DefaultConfig()
    {
        Constants.LOG.warn("Using default config as YACL is not installed.");
    }

    @Override
    public Float getLongitude()
    {
        return Constants.DefaultConfigValues.longitude;
    }

    @Override
    public Float getLatitude()
    {
        return Constants.DefaultConfigValues.latitude;
    }

    @Override
    public Integer getWeatherFetchIntervalInTicks()
    {
        return Constants.DefaultConfigValues.weatherRefreshInterval;
    }

    @Override
    public WeatherLocationSource getLocationSource()
    {
        return Constants.DefaultConfigValues.defaultLocationMethod;
    }

    @Override
    public String getPostcode()
    {
        return Constants.DefaultConfigValues.postcode;
    }

    @Override
    public boolean shouldShowLocationToClients()
    {
        return Constants.DefaultConfigValues.shouldShowLocationToClients;
    }

    @Override
    public boolean hailShouldDealDamage()
    {
        return Constants.DefaultConfigValues.hailShouldDealDamage;
    }

    @Override
    public boolean debug()
    {
        return Constants.DefaultConfigValues.debug;
    }

    @Override
    public boolean shouldRenderCompass()
    {
        return Constants.DefaultConfigValues.shouldRenderCompass;
    }

    @Override
    public boolean shouldRenderHeading()
    {
        return Constants.DefaultConfigValues.shouldRenderHeading;
    }

    @Override
    public boolean shouldShowEntitiesOnCompass()
    {
        return Constants.DefaultConfigValues.shouldShowEntitiesOnCompass;
    }

    @Override
    public boolean shouldShowBuiltinObjectives() {return Constants.DefaultConfigValues.shouldShowBuiltinObjectives;}

    @Override
    public boolean shouldShowPinBackground()
    {
        return Constants.DefaultConfigValues.shouldShowPinBackground;
    }

    @Override
    public boolean shouldShowKeyHelper()
    {
        return Constants.DefaultConfigValues.shouldShowKeyHelper;
    }

    @Override
    public int entityDetectionDistance()
    {
        return Constants.DefaultConfigValues.entityDetectionDistance;
    }

    @Override
    public int getCompassSize()
    {
        return Constants.DefaultConfigValues.compassSize;
    }

    @Override
    public int getCompassY()
    {
        return Constants.DefaultConfigValues.compassY;
    }

    @Override
    public EntrySettings getDefaultPinSettings()
    {
        return EntrySettings.ABSOLUTE_DEFAULTS;
    }

    @Override
    public PinSearchScreen.SortingMethods getDefaultSortingMethod()
    {
        return PinSearchScreen.SortingMethods.ALPHABETIC;
    }
}
