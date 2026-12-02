package me.brynview.navidrohim.client.hud.compass.entry.impl.time;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.brynview.navidrohim.Constants;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.TimeUnit;

public class DimensionTime extends GameTime
{
    public static final MapCodec<DimensionTime> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.fieldOf("currentTick").forGetter(GameTime::getCurrentTick),
                    Codec.LONG.fieldOf("endTick").forGetter(GameTime::getEndTick),
                    ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(DimensionTime::getDimension)
            ).apply(instance, DimensionTime::new)
    );
    public static final String ID = "dimension_time";

    private final ResourceKey<Level> dimension;

    public DimensionTime(int currentTick, long endTick, ResourceKey<Level> dimension)
    {
        super(currentTick, endTick);
        this.dimension = dimension;
    }

    public DimensionTime(TimeUnit unit, long duration, @NotNull LocalPlayer player)
    {
        super(unit, duration, player);
        this.dimension = player.level().dimension();
    }

    @Override
    public void tick(LocalPlayer player)
    {
        if (player.level().dimension() == dimension)
        {
            currentTick++;
        }
    }

    public ResourceKey<Level> getDimension()
    {
        return dimension;
    }

    @Override
    public String getKey()
    {
        return ID;
    }
}
