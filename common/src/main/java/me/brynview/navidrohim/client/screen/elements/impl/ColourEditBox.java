package me.brynview.navidrohim.client.screen.elements.impl;

import me.brynview.navidrohim.client.screen.elements.AbstractIntegerEditBox;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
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
    public void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks)
    {
        super.extractWidgetRenderState(graphics, mouseX, mouseY, partialTicks);
        graphics.outline(this.getX(), this.getY(), this.getWidth(), this.getHeight(), this.outlineColour);
    }
}
