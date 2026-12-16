package ddraig.net.entropica.block.biome37;

import ddraig.net.entropica.Entropica;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

/**
 * All {@code 11} moss strains that can grow across {@code entropica:overgrown_deepslate}
 * (and {@code entropica:overgrown_deepslate_slab}):
 * <ul>
 *   <li>{@link #NORMAL} — standard Overgrown clover-moss mantle.</li>
 *   <li>{@code 5} Non-Glowing Deep Moss Colors ({@code Light 0}):
 *       {@link #TEAL}, {@link #YELLOW}, {@link #RED}, {@link #BLUE}, {@link #PURPLE}.</li>
 *   <li>{@code 5} Glowing Bioluminescent &amp; Noble-Gas Deep Moss Variants ({@code Light 6} on Deepslate, {@code Light 7} as Deep Moss Block):
 *       {@link #GLOWING_ORANGE}, {@link #GLOWING_LIME}, {@link #GLOWING_BLUE},
 *       {@link #GLOWING_NEON} (Red-Crimson Neon discharge), and {@link #GLOWING_ARGON} (Violet-Purple Argon discharge).</li>
 * </ul>
 */
public enum DeepMossType implements StringRepresentable {

    NORMAL("normal", "Normal Overgrowth", "Verdant Deep-Moss", false, 0, ChatFormatting.GREEN, 0x2F7D34, 0x76C95B, "vitae_moss", "vitae_moss"),

    // 5 Non-Glowing Deep Moss Colors
    TEAL("teal", "Deep Moss Teal", "Deep Moss Teal", false, 0, ChatFormatting.DARK_AQUA, 0x1F8C86, 0x62CFC5, "deep_moss_teal_scrap", "deep_moss_teal_block"),
    YELLOW("yellow", "Deep Moss Yellow", "Deep Moss Yellow", false, 0, ChatFormatting.YELLOW, 0xB89B24, 0xF0D85C, "deep_moss_yellow_scrap", "deep_moss_yellow_block"),
    RED("red", "Deep Moss Red", "Deep Moss Red", false, 0, ChatFormatting.RED, 0xA62E32, 0xE6676B, "deep_moss_red_scrap", "deep_moss_red_block"),
    BLUE("blue", "Deep Moss Blue", "Deep Moss Blue", false, 0, ChatFormatting.BLUE, 0x2B58A8, 0x6C9CE8, "deep_moss_blue_scrap", "deep_moss_blue_block"),
    PURPLE("purple", "Deep Moss Purple", "Deep Moss Purple", false, 0, ChatFormatting.DARK_PURPLE, 0x6E359C, 0xB47CE3, "deep_moss_purple_scrap", "deep_moss_purple_block"),

    // 5 Glowing Bioluminescent & Real Noble-Gas Variants (Light 7 on Deepslate / Light 8 as Deep Moss Block)
    GLOWING_ORANGE("glowing_orange", "Glowing Deep Moss Orange", "Glowing Orange Deep-Moss", true, 7, ChatFormatting.GOLD, 0xE68A24, 0xF0B85A, "glowing_deep_moss_orange_scrap", "glowing_deep_moss_orange_block"),
    GLOWING_LIME("glowing_lime", "Glowing Deep Moss Lime", "Glowing Lime Deep-Moss", true, 7, ChatFormatting.GREEN, 0x86DC38, 0xB8EC68, "glowing_deep_moss_lime_scrap", "glowing_deep_moss_lime_block"),
    GLOWING_BLUE("glowing_blue", "Glowing Deep Moss Blue", "Glowing Blue Deep-Moss", true, 7, ChatFormatting.AQUA, 0x3AA0E8, 0x7CC8F2, "glowing_deep_moss_blue_scrap", "glowing_deep_moss_blue_block"),
    GLOWING_NEON("glowing_neon", "Glowing Deep Moss Neon", "Glowing Neon Deep-Moss", true, 7, ChatFormatting.RED, 0xE6342A, 0xF06E52, "glowing_deep_moss_neon_scrap", "glowing_deep_moss_neon_block"),
    GLOWING_ARGON("glowing_argon", "Glowing Deep Moss Argon", "Glowing Argon Deep-Moss", true, 7, ChatFormatting.LIGHT_PURPLE, 0x9E4CE0, 0xCA88F0, "glowing_deep_moss_argon_scrap", "glowing_deep_moss_argon_block");

    private static final DeepMossType[] COLOR_VARIANTS = {
            TEAL, YELLOW, RED, BLUE, PURPLE
    };

    private static final DeepMossType[] GLOWING_VARIANTS = {
            GLOWING_ORANGE, GLOWING_LIME, GLOWING_BLUE, GLOWING_NEON, GLOWING_ARGON
    };

    private static final DeepMossType[] ALL_SPECIAL_VARIANTS = {
            TEAL, YELLOW, RED, BLUE, PURPLE,
            GLOWING_ORANGE, GLOWING_LIME, GLOWING_BLUE, GLOWING_NEON, GLOWING_ARGON
    };

    private final String serializedName;
    private final String loreTitle;
    private final String mushroomPrefix;
    private final boolean glowing;
    private final int lightEmission;
    private final ChatFormatting chatColor;
    private final int particleHex;
    private final int accentSporeHex;
    private final String scrapItemId;
    private final String mossBlockId;
    @Nullable
    private final DustParticleOptions particleOptions;

    DeepMossType(
            String serializedName,
            String loreTitle,
            String mushroomPrefix,
            boolean glowing,
            int lightEmission,
            ChatFormatting chatColor,
            int particleHex,
            int accentSporeHex,
            String scrapItemId,
            String mossBlockId
    ) {
        this.serializedName = serializedName;
        this.loreTitle = loreTitle;
        this.mushroomPrefix = mushroomPrefix;
        this.glowing = glowing;
        this.lightEmission = lightEmission;
        this.chatColor = chatColor;
        this.particleHex = particleHex;
        this.accentSporeHex = accentSporeHex;
        this.scrapItemId = scrapItemId;
        this.mossBlockId = mossBlockId;
        this.particleOptions = glowing ? new DustParticleOptions(particleHex, 0.48F) : null;
    }

    @Override
    public String getSerializedName() {
        return this.serializedName;
    }

    public String getLoreTitle() {
        return this.loreTitle;
    }

    public String getMushroomPrefix() {
        return this.mushroomPrefix;
    }

    public boolean isGlowing() {
        return this.glowing;
    }

    public int getLightEmission() {
        return this.lightEmission;
    }

    public int getCapLightEmission() {
        return this.glowing ? 8 : 0;
    }

    public int getGillLightEmission() {
        return this.glowing ? 10 : 0;
    }

    public int getSmallMushroomLightEmission() {
        return this.glowing ? 6 : 0;
    }

    public ChatFormatting getChatColor() {
        return this.chatColor;
    }

    public int getParticleHex() {
        return this.particleHex;
    }

    public int getAccentSporeHex() {
        return this.accentSporeHex;
    }

    public String getScrapItemId() {
        return this.scrapItemId;
    }

    public String getMossBlockId() {
        return this.mossBlockId;
    }

    @Nullable
    public DustParticleOptions getParticleOptions() {
        return this.particleOptions;
    }

    public static DeepMossType[] colorVariants() {
        return COLOR_VARIANTS.clone();
    }

    public static DeepMossType[] glowingVariants() {
        return GLOWING_VARIANTS.clone();
    }

    public static DeepMossType[] specialVariants() {
        return ALL_SPECIAL_VARIANTS.clone();
    }

    public Item resolveScrapItem() {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Entropica.MODID, this.scrapItemId);
        return BuiltInRegistries.ITEM.getOptional(id).orElse(Items.MOSS_CARPET);
    }

    public net.minecraft.world.level.block.Block resolveMossBlock() {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Entropica.MODID, this.mossBlockId);
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(net.minecraft.world.level.block.Blocks.MOSS_BLOCK);
    }

    public <T extends Comparable<T>> ItemStack applyToStack(ItemStack stack, Property<DeepMossType> property) {
        if (this != NORMAL) {
            stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(property, this));
        }
        return stack;
    }

    /**
     * Resolves which Deep Moss strain grows when Overgrown turf spreads onto bare {@code minecraft:deepslate}.
     * Spreading is strictly {@code 100%} true-to-strain: each colored or glowing Deep Moss colony propagates
     * only its own exact color onto neighboring {@code Deepslate}, and verdant {@link #NORMAL} Overgrown blocks
     * propagate {@link #NORMAL} onto {@code Deepslate} without mutating into random colors.
     */
    public static DeepMossType chooseRandomGrowthForDeepslate(
            @Nullable RandomSource random,
            BlockPos targetPos,
            int brightness,
            @Nullable DeepMossType sourceStrain
    ) {
        return sourceStrain != null ? sourceStrain : NORMAL;
    }
}
