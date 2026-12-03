package me.brynview.navidrohim.client.screen.elements;

public interface DummyCompass
{
    default boolean pinView()
    {
        return false;
    }

    default int getCompassX()
    {
        return 0;
    }
}
