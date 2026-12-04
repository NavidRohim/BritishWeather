package me.brynview.navidrohim.client.screen.elements.impl;

import me.brynview.navidrohim.Constants;
import me.brynview.navidrohim.client.screen.elements.AbstractIntegerEditBox;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.NonNull;

public class ColourEditBox extends AbstractIntegerEditBox
{
    private final int maxIntegerValue;
    private final int outlineColour;

    public ColourEditBox(Font font, Component narration, int maxIntegerValue, int defaultValue, String hint, int outlineColour)
    {
        super(font, narration);
        this.setMaxLength(3);
        this.setHint(Component.literal(hint));
        this.setValue(String.valueOf(maxIntegerValue));
        this.setWidth(50);

        this.outlineColour = outlineColour;
        this.maxIntegerValue = maxIntegerValue;
        this.setIntValue(defaultValue);
    }

    @Override
    public int getIntValue()
    {
        int v = super.getIntValue();
        return Math.min(v, this.maxIntegerValue);
    }

    @Override
    public void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics)
    {
        super.extractWidgetRenderState(graphics);
        graphics.outline(this.getX(), this.getY(), this.getWidth(), this.getHeight(), this.outlineColour);
    }
}
