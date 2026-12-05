package me.brynview.navidrohim.server.config;

import com.google.gson.JsonObject;
import me.brynview.navidrohim.client.hud.compass.entry.impl.EntrySettings;
import me.brynview.navidrohim.client.screen.pin.PinSearchScreen;
import me.brynview.navidrohim.server.weather.sources.WeatherLocationSource;

/*
Any new mod loaders should implement this
 */
public interface CommonConfig
{
    Float getLongitude();

    Float getLatitude();

    Integer getWeatherFetchIntervalInTicks();

    WeatherLocationSource getLocationSource();

    String getPostcode();

    boolean shouldShowLocationToClients();

    boolean hailShouldDealDamage();

    boolean debug();

    boolean shouldRenderCompass();

    boolean shouldRenderHeading();

    boolean shouldShowEntitiesOnCompass();

    boolean shouldShowBuiltinObjectives();

    boolean shouldShowPinBackground();

    boolean shouldShowKeyHelper();

    int entityDetectionDistance();

    int getCompassSize();

    int getCompassY();

    EntrySettings getDefaultPinSettings();

    PinSearchScreen.SortingMethods getDefaultSortingMethod();
}
