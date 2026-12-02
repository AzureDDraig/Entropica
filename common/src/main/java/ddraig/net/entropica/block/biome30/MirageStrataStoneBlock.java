package ddraig.net.entropica.block.biome30;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;

/**
 * Mirage Taiga-Slate ({@code entropica:mirage_strata_stone}) — cold boreal-alpine banded
 * Mirage &amp; Taiga Materia slate rock of 3.30 Mirage Peaks.
 */
public class MirageStrataStoneBlock extends Block {

    public static final MapCodec<MirageStrataStoneBlock> CODEC = simpleCodec(MirageStrataStoneBlock::new);

    public MirageStrataStoneBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }
}
