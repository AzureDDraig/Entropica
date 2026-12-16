package ddraig.net.entropica.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.entity.projectile.SpellProjectileEntity;
import ddraig.net.entropica.registry.AestheticGlassRegistry;
import ddraig.net.entropica.spell.vfx.SpellParticleHelper;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom 3D procedural emissive renderer for {@link SpellProjectileEntity}.
 * Replaces flat item-sprite rendering with multi-layered 3D crystalline lances,
 * gravitational-lensed black hole singularities, spinning prismatic chakrams,
 * celestial armillary stars, crackling voltaic javelins, double-helix pods,
 * pixel-art multi-style Materia ribbon trails, and ornate arcane filigree collars
 * across both player spell bolts and all 92 Grot ranged spell bolts.
 */
public class SpellProjectileRenderer extends EntityRenderer<SpellProjectileEntity, SpellProjectileRenderer.SpellProjectileRenderState> {

    private static final int FULL_LIGHT = 15728880;
    private static final int NO_OVERLAY = OverlayTexture.NO_OVERLAY;
    private static final Vec3 LOCAL_FORWARD_Z = new Vec3(0.0D, 0.0D, 1.0D);

    private static final class HeadUvState {
        float uScroll = 0.0F;
        boolean clampU = false;
        float vMin = 0.16F;
        float vMax = 0.84F;
    }

    private static final ThreadLocal<HeadUvState> HEAD_UV = ThreadLocal.withInitial(HeadUvState::new);

    /**
     * Resolves the dedicated pixel-art VFX mask texture for a spell or Grot projectile head.
     * Pure headless-safe lookup with zero OpenGL state dependencies.
     */
    public static ResourceLocation resolveProjectileHeadTexture(@Nullable EssenceType essence, byte archetype) {
        if (archetype == SpellParticleHelper.ARCHETYPE_WIND_SLASH
                || archetype == SpellParticleHelper.ARCHETYPE_PRISMATIC_CHAKRAM) {
            return SpellVfxRenderTypes.SLASH_CRESCENT_TEXTURE;
        }
        if (archetype == SpellParticleHelper.ARCHETYPE_VOLTAIC_JAVELIN
                || archetype == SpellParticleHelper.ARCHETYPE_BALL_LIGHTNING
                || essence == EssenceType.LIGHTNING
                || essence == EssenceType.STATIC) {
            return SpellVfxRenderTypes.VOLTAIC_CORE_TEXTURE;
        }
        return switch (archetype) {
            case SpellParticleHelper.ARCHETYPE_DUST_DEVIL,
                 SpellParticleHelper.ARCHETYPE_SQUALL_VORTEX,
                 SpellParticleHelper.ARCHETYPE_NETHERFIRE_COMET,
                 SpellParticleHelper.ARCHETYPE_MOLTEN_METEOR,
                 SpellParticleHelper.ARCHETYPE_HYDRO_ORB,
                 SpellParticleHelper.ARCHETYPE_CHOKING_DUST_POD,
                 SpellParticleHelper.ARCHETYPE_FUNGAL_PUFFBALL -> SpellVfxRenderTypes.VORTEX_PLUME_TEXTURE;
            case SpellParticleHelper.ARCHETYPE_CRYSTALLINE_LANCE,
                 SpellParticleHelper.ARCHETYPE_GLACIAL_SHARD,
                 SpellParticleHelper.ARCHETYPE_GLACIAL_ICE_LANCE,
                 SpellParticleHelper.ARCHETYPE_QUAKE_SPIRE,
                 SpellParticleHelper.ARCHETYPE_FROST_RESIN_SPIKE -> SpellVfxRenderTypes.WARD_HEX_TEXTURE;
            default -> SpellVfxRenderTypes.BEAM_STREAK_TEXTURE;
        };
    }

    private static boolean isVoltaicRibbonTrail(@Nullable EssenceType essence, byte archetype) {
        return essence == EssenceType.LIGHTNING
                || essence == EssenceType.STATIC
                || essence == EssenceType.STORM
                || archetype == SpellParticleHelper.ARCHETYPE_VOLTAIC_JAVELIN
                || archetype == SpellParticleHelper.ARCHETYPE_BALL_LIGHTNING;
    }

    public static class SpellProjectileRenderState extends EntityRenderState {
        public float ageTicks;
        public Vec3 velocity = new Vec3(0.0D, 0.0D, 1.0D);
        public EssenceType essence = EssenceType.REGULAR;
        public int primaryRgb = 0x62E8FF;
        public int accentRgb = 0xDF78FF;
        public byte archetype = SpellParticleHelper.ARCHETYPE_ARCANE_BOLT;
        public int tier = 1;
        public byte flags = 0;
        public int entitySeed = 0;
        public float halfHeight = 0.125F;
        public final List<Vec3> relativeTrail = new ArrayList<>(15);
    }

    public SpellProjectileRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected int getBlockLightLevel(SpellProjectileEntity entity, BlockPos pos) {
        return 15;
    }

    @Override
    public SpellProjectileRenderState createRenderState() {
        return new SpellProjectileRenderState();
    }

    @Override
    public void extractRenderState(SpellProjectileEntity entity, SpellProjectileRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.ageTicks = entity.tickCount + partialTick;
        Vec3 vel = entity.getDeltaMovement();
        state.velocity = vel.lengthSqr() > 1.0E-5D ? vel : Vec3.directionFromRotation(entity.getXRot(), entity.getYRot());
        state.essence = entity.getVisualEssenceType();
        state.archetype = entity.getVisualArchetype();
        state.tier = entity.getVisualPotencyTier();
        state.flags = entity.getVisualFlags();
        state.entitySeed = entity.getId();
        state.halfHeight = entity.getBbHeight() * 0.5F;

        long vfxClock = ddraig.net.entropica.spell.vfx.SpellWorldVfxManager.getClientVfxTicks();
        double animTime = (vfxClock > 0L ? (vfxClock & 0x3FFFFL) : (entity.level() != null ? entity.level().getGameTime() : 0L)) + partialTick;
        if (state.essence.isDynamic()) {
            state.primaryRgb = SpellParticleHelper.resolveVibrantPrimaryRgb(state.essence, animTime + state.entitySeed * 3);
            state.accentRgb = SpellParticleHelper.resolveVibrantAccentRgb(state.essence, entity.getVisualSecondaryEssenceType(), animTime + state.entitySeed * 3);
        } else {
            state.primaryRgb = entity.getColorTint();
            state.accentRgb = entity.getAccentColor();
        }

        state.relativeTrail.clear();
        float clampedPt = Mth.clamp(partialTick, 0.0F, 1.0F);
        double centerOffY = entity.getBbHeight() * 0.5D;
        Vec3 interpBase = entity.getPosition(partialTick);
        Vec3 interpPos = interpBase.add(0.0D, centerOffY, 0.0D);
        state.relativeTrail.add(new Vec3(0.0D, centerOffY, 0.0D));

        java.util.ArrayDeque<Vec3> trailDeque = entity.getClientTrailPoints();
        if (!trailDeque.isEmpty()) {
            List<Vec3> rawTrail = new ArrayList<>(trailDeque);
            int rawSize = rawTrail.size();
            Vec3 curEntityPos = entity.position();
            if (rawSize == 1 && rawTrail.get(0).distanceToSqr(curEntityPos) < 0.0025D) {
                Vec3 prevTickPos = new Vec3(entity.xo, entity.yo, entity.zo);
                if (prevTickPos.distanceToSqr(interpBase) > 1.0E-5D) {
                    Vec3 rel = prevTickPos.add(0.0D, centerOffY, 0.0D).subtract(interpPos).add(0.0D, centerOffY, 0.0D);
                    state.relativeTrail.add(rel);
                }
            } else {
                int startIdx = (rawSize >= 2 && rawTrail.get(0).distanceToSqr(curEntityPos) < 0.0025D) ? 1 : 0;
                boolean moving = curEntityPos.distanceToSqr(entity.xo, entity.yo, entity.zo) > 0.0025D;
                boolean slideOldestTail = (moving && rawSize >= 28 && rawSize >= startIdx + 2);
                for (int idx = startIdx; idx < rawSize; idx++) {
                    Vec3 worldPt = rawTrail.get(idx);
                    if (slideOldestTail && idx == rawSize - 1) {
                        worldPt = worldPt.lerp(rawTrail.get(idx - 1), clampedPt);
                    }
                    Vec3 rel = worldPt.add(0.0D, centerOffY, 0.0D).subtract(interpPos).add(0.0D, centerOffY, 0.0D);
                    state.relativeTrail.add(rel);
                }
            }
        }
    }

    @Override
    public void submit(SpellProjectileRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        float tierScale = 0.85F + (state.tier - 1) * 0.07F;
        if ((state.flags & SpellProjectileEntity.VFLAG_SPLIT_CHILD) != 0) {
            tierScale *= 0.68F;
        } else if ((state.flags & SpellProjectileEntity.VFLAG_ORBITAL) != 0) {
            tierScale *= 0.80F;
        }
        if ((state.flags & SpellProjectileEntity.VFLAG_HEAVY_FLUID) != 0) {
            tierScale *= 1.38F;
        }
        final float scale = tierScale;

        float pr = ((state.primaryRgb >> 16) & 0xFF) / 255.0F;
        float pg = ((state.primaryRgb >> 8) & 0xFF) / 255.0F;
        float pb = (state.primaryRgb & 0xFF) / 255.0F;

        float ar = ((state.accentRgb >> 16) & 0xFF) / 255.0F;
        float ag = ((state.accentRgb >> 8) & 0xFF) / 255.0F;
        float ab = (state.accentRgb & 0xFF) / 255.0F;

        final EssenceType essenceSnap = state.essence;
        final byte archSnap = state.archetype;
        final float ageSnap = state.ageTicks;
        final int tierSnap = state.tier;
        final byte flagsSnap = state.flags;
        final int seedSnap = state.entitySeed;

        // 1. World-aligned 3D multi-style pixel-art ribbon wake (before rotating local head!)
        if (state.relativeTrail.size() >= 2) {
            List<Vec3> trailSnap = new ArrayList<>(state.relativeTrail);
            final boolean voltaicTrail = isVoltaicRibbonTrail(essenceSnap, archSnap);
            final ResourceLocation trailTex = voltaicTrail
                    ? SpellVfxRenderTypes.VOLTAIC_CORE_TEXTURE
                    : SpellVfxRenderTypes.RIBBON_VARIANTS_TEXTURE;
            final RenderType trailRenderType = SpellVfxRenderTypes.spellEnergyForEssence(essenceSnap, trailTex);
            final int ribbonRow = voltaicTrail ? 0 : Mth.clamp(SpellVfxRenderTypes.resolveRibbonVariantRow(essenceSnap), 0, 3);
            collector.submitCustomGeometry(poseStack, trailRenderType, (pose, vc) -> {
                renderRibbonTrail(pose.pose(), vc, trailSnap, scale, essenceSnap, archSnap,
                        voltaicTrail, ribbonRow, seedSnap, ageSnap, pr, pg, pb, ar, ag, ab);
            });
        }

        // 2. Center & orient local pose along velocity vector (+Z forward in local space)
        poseStack.pushPose();
        poseStack.translate(0.0F, state.halfHeight, 0.0F);

        // Singularity archetype renders true astrophysical black hole + counter-rotating accretion disc, astrolabe halo & glints!
        if (archSnap == SpellParticleHelper.ARCHETYPE_SINGULARITY_ORB) {
            GravitationalLensingRenderer.renderBlackHole(
                    poseStack,
                    collector,
                    0.13F * scale,
                    ageSnap * 1.6F,
                    FULL_LIGHT,
                    NO_OVERLAY
            );
            RenderType shockType = SpellVfxRenderTypes.spellEnergyForEssence(
                    essenceSnap, SpellVfxRenderTypes.SHOCKWAVE_RING_TEXTURE);
            collector.submitCustomGeometry(poseStack, shockType, (pose, vc) -> {
                renderSingularityAccretionDisc(pose.pose(), vc, scale, ageSnap, pr, pg, pb, ar, ag, ab);
            });
            RenderType astrolabeType = SpellVfxRenderTypes.spellEnergyForEssence(
                    essenceSnap, SpellVfxRenderTypes.CAST_CIRCLE_ATLAS_TEXTURE);
            collector.submitCustomGeometry(poseStack, astrolabeType, (pose, vc) -> {
                renderSingularityAstrolabeHalo(pose.pose(), vc, scale, ageSnap, tierSnap, pr, pg, pb, ar, ag, ab);
            });
            RenderType sparkType = SpellVfxRenderTypes.spellEnergyForEssence(
                    essenceSnap, SpellVfxRenderTypes.ARCANE_SPARK_FLAIR_TEXTURE);
            collector.submitCustomGeometry(poseStack, sparkType, (pose, vc) -> {
                renderSingularityOrbitingGlints(pose.pose(), vc, scale, ageSnap, seedSnap, pr, pg, pb, ar, ag, ab);
            });
            poseStack.popPose();
            return;
        }

        Vec3 fwd = state.velocity.normalize();
        float yawRad = (float) Mth.atan2(fwd.x, fwd.z);
        float pitchRad = (float) -Math.asin(Mth.clamp(fwd.y, -1.0D, 1.0D));

        poseStack.mulPose(Axis.YP.rotation(yawRad));
        poseStack.mulPose(Axis.XP.rotation(pitchRad));

        // 3. Main 3D Textured Projectile Head Pass (interior v = 0.16..0.84, axial u scroll = -ageTicks * 0.14F)
        final ResourceLocation headTex = resolveProjectileHeadTexture(essenceSnap, archSnap);
        final RenderType headRenderType = SpellVfxRenderTypes.spellTranslucent(headTex);
        final boolean clampHeadU = (headTex == SpellVfxRenderTypes.SLASH_CRESCENT_TEXTURE);

        collector.submitCustomGeometry(poseStack, headRenderType, (pose, vc) -> {
            HeadUvState huv = HEAD_UV.get();
            huv.uScroll = -ageSnap * 0.14F;
            huv.clampU = clampHeadU;
            huv.vMin = 0.16F;
            huv.vMax = 0.84F;

            Matrix4f mat = pose.pose();
            switch (archSnap) {
                case SpellParticleHelper.ARCHETYPE_CRYSTALLINE_LANCE ->
                        renderCrystallineLance(mat, vc, scale, ageSnap, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_PRISMATIC_CHAKRAM ->
                        renderPrismaticChakram(mat, vc, scale, ageSnap);
                case SpellParticleHelper.ARCHETYPE_SOLAR_CROWN ->
                        renderSolarCrown(mat, vc, scale, ageSnap, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_MOLTEN_METEOR ->
                        renderMoltenMeteor(mat, vc, scale, ageSnap, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_BIO_HELIX -> {
                    if (essenceSnap == EssenceType.BLOOD) {
                        renderSanguineCoagulationNeedle(mat, vc, scale, ageSnap, seedSnap, pr, pg, pb, ar, ag, ab);
                    } else {
                        renderBioHelix(mat, vc, scale, ageSnap, pr, pg, pb, ar, ag, ab);
                    }
                }
                case SpellParticleHelper.ARCHETYPE_VOLTAIC_JAVELIN ->
                        renderVoltaicJavelin(mat, vc, scale, ageSnap, seedSnap, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_WIND_SPIRAL -> {
                    renderWindSpiral(mat, vc, scale, ageSnap, pr, pg, pb, ar, ag, ab);
                    if (essenceSnap == EssenceType.AURA) {
                        renderSpiritualGaleLotusCollar(mat, vc, scale, ageSnap);
                    }
                }
                case SpellParticleHelper.ARCHETYPE_WIND_SLASH ->
                        renderFlyingWindSlash(mat, vc, scale, ageSnap, seedSnap, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_HYDRO_ORB ->
                        renderHydroOrb(mat, vc, scale, ageSnap, seedSnap,
                                (flagsSnap & SpellProjectileEntity.VFLAG_HEAVY_FLUID) != 0, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_BRIAR_SEED ->
                        renderBriarSeed(mat, vc, scale, ageSnap, seedSnap, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_QUAKE_SPIRE ->
                        renderQuakeSpire(mat, vc, scale, ageSnap, seedSnap,
                                (flagsSnap & SpellProjectileEntity.VFLAG_HEAVY_FLUID) != 0, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_GLACIAL_SHARD ->
                        renderGlacialShard(mat, vc, scale, ageSnap, seedSnap,
                                (flagsSnap & SpellProjectileEntity.VFLAG_HEAVY_FLUID) != 0, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_NETHERFIRE_COMET ->
                        renderNetherfireComet(mat, vc, scale, ageSnap, seedSnap, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_DAWN_STAR ->
                        renderDawnStar(mat, vc, scale, ageSnap, seedSnap, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_UMBRAL_SNARE ->
                        renderShadowSnareMissile(mat, vc, scale, ageSnap, seedSnap, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_UNDEAD_SKULL ->
                        renderUndeadSkullMissile(mat, vc, scale, ageSnap, seedSnap,
                                (flagsSnap & SpellProjectileEntity.VFLAG_HEAVY_FLUID) != 0, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_DUST_DEVIL ->
                        renderDustDevilMissile(mat, vc, scale, ageSnap, seedSnap, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_BALL_LIGHTNING ->
                        renderBallLightningOrb(mat, vc, scale, ageSnap, seedSnap, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_SQUALL_VORTEX ->
                        renderSquallVortexSlug(mat, vc, scale, ageSnap, seedSnap, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_GLACIAL_ICE_LANCE ->
                        renderGlacialIceLance(mat, vc, scale, ageSnap, seedSnap,
                                (flagsSnap & SpellProjectileEntity.VFLAG_HEAVY_FLUID) != 0, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_OVERGROWTH_BRIAR_POD ->
                        renderOvergrowthBriarPod(mat, vc, scale, ageSnap, seedSnap, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_CHOKING_DUST_POD ->
                        renderChokingDustPod(mat, vc, scale, ageSnap, seedSnap, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_FUNGAL_PUFFBALL ->
                        renderFungalPuffball(mat, vc, scale, ageSnap, seedSnap, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_FROST_RESIN_SPIKE ->
                        renderFrostResinSpike(mat, vc, scale, ageSnap, seedSnap, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_OASIS_SUCCULENT_SEED ->
                        renderOasisSucculentSeed(mat, vc, scale, ageSnap, seedSnap, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_VITAE_HELIX ->
                        renderVitaeDoubleHelix(mat, vc, scale, ageSnap, seedSnap, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_AMBER_BUBBLE_ORB ->
                        renderAmberStasisBubbleOrb(mat, vc, scale, ageSnap, seedSnap, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_PENUMBRA_CRESCENT_SCYTHE ->
                        renderPenumbraCrescentScythe(mat, vc, scale, ageSnap, seedSnap, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_NECRO_SPORE_POD ->
                        renderNecroSporePod(mat, vc, scale, ageSnap, seedSnap, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_CELESTIAL_COMET ->
                        renderCelestialCometMissile(mat, vc, scale, ageSnap, seedSnap, pr, pg, pb, ar, ag, ab);
                case SpellParticleHelper.ARCHETYPE_SOULFLAME_SKULL ->
                        renderSoulflameSkullMissile(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_STEAM_GEYSER_ORB ->
                        renderSteamGeyserOrb(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_WHITE_HOLE_ORB ->
                        renderWhiteHoleSingularityOrb(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_BLACK_HOLE_ORB ->
                        renderBlackHoleSingularityOrb(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_SOLAR_HORIZON_JAVELIN ->
                        renderSolarHorizonJavelin(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_ABYSSAL_DEPTH_CHARGE_ORB ->
                        renderAbyssalDepthChargeOrb(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_GILDED_PAVISE_SHIELD ->
                        renderGildedPaviseShieldSlug(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_AURORA_RIBBON_LANCE ->
                        renderAuroraRibbonLance(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_MIRAGE_SAND_JAVELIN ->
                        renderMirageSandJavelin(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_WRAITH_SKULL ->
                        renderWraithSkullMissile(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_TOMBSTONE_BOULDER ->
                        renderTombstoneBoulderSlug(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_COMBUSTION_HEARTH_ORB ->
                        renderCombustionHearthOrb(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_PENUMBRAL_ECLIPSE_BOLT ->
                        renderPenumbralTwilightEclipseBolt(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_HOARFROST_RIME_JAVELIN ->
                        renderHoarfrostRimeJavelin(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_VERNAL_AQUIFER_ORB ->
                        renderVernalBlossomAquiferOrb(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_DIELECTRIC_MORTAR_ORB ->
                        renderDielectricBallLightningMortar(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_ELDERWOOD_SUN_JAVELIN ->
                        renderElderwoodSunBoughJavelin(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_SWAMPLAND_GAS_POD ->
                        renderPutridSwamplandGasPod(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_PRIMORDIAL_DAWN_TEAR ->
                        renderPrimordialDawnTearGlobule(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_STYGIAN_ANNIHILATION_SKULL ->
                        renderStygianHellfireAnnihilationSkull(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_APEX_CELESTIAL_METEORITE ->
                        renderApexCelestialMeteorite(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_ENTROPIC_SINGULARITY_SKULL_ORB ->
                        renderEntropicSingularitySkullOrb(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_HOLY_SOLAR_SINGULARITY_DART ->
                        renderHolySolarSingularityDart(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_WORLD_TREE_SEED_POD ->
                        renderWorldTreeSeedPod(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_HELLFIRE_RAILGUN_SLUG ->
                        renderCatastrophicHellfireRailgunSlug(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_PERMAFROST_LANCE ->
                        renderAbsoluteZeroPermafrostLance(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_BLACK_HOLE_RAILGUN_DART ->
                        renderBlackHoleRailgunDart(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_SEEKING_CROWN_OF_DAWN ->
                        renderSeekingCrownOfDawn(mat, vc, scale, ageSnap, seedSnap);
                case SpellParticleHelper.ARCHETYPE_SINGULARITY_EQUILIBRIUM_LANCE ->
                        renderSingularityEquilibriumLance(mat, vc, scale, ageSnap, seedSnap);
                default ->
                        renderArcaneBolt(mat, vc, scale, ageSnap, pr, pg, pb, ar, ag, ab);
            }

            // Homing seeker ring cue ahead of nose
            if ((flagsSnap & SpellProjectileEntity.VFLAG_HOMING) != 0) {
                Vec3 rx = new Vec3(1.0D, 0.0D, 0.0D);
                Vec3 ry = new Vec3(0.0D, 1.0D, 0.0D);
                renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, 0.34D * scale), rx, ry,
                        0.15F * scale, 0.19F * scale, 16, 1.0F, 1.0F, 1.0F, 0.72F);
            }

            // Wall-phasing spectral outer aura ring
            if ((flagsSnap & SpellProjectileEntity.VFLAG_WALL_PHASING) != 0) {
                float pulse = 0.85F + 0.15F * Mth.sin(ageSnap * 0.35F);
                renderElongatedBipyramid(mat, vc, 0.28F * scale * pulse, 0.42F * scale * pulse, 0.38F * scale * pulse,
                        6, 0.0F, ar, ag, ab, 0.24F);
            }
        });

        // 4. Ornate Arcane Filigree & Hot-Core Pass (spinning spell-circle collars + orbiting diamond glints!)
        final RenderType filigreeCircleType = SpellVfxRenderTypes.spellEnergyForEssence(
                essenceSnap, SpellVfxRenderTypes.CAST_CIRCLE_ATLAS_TEXTURE);
        collector.submitCustomGeometry(poseStack, filigreeCircleType, (pose, vc) -> {
            renderProjectileFiligreeCollar(pose.pose(), vc, scale, essenceSnap, archSnap,
                    tierSnap, flagsSnap, seedSnap, ageSnap, pr, pg, pb, ar, ag, ab);
        });

        final RenderType sparkFlairType = SpellVfxRenderTypes.spellEnergyForEssence(
                essenceSnap, SpellVfxRenderTypes.ARCANE_SPARK_FLAIR_TEXTURE);
        collector.submitCustomGeometry(poseStack, sparkFlairType, (pose, vc) -> {
            renderProjectileOrbitingFlairGlints(pose.pose(), vc, scale, essenceSnap, archSnap,
                    tierSnap, seedSnap, ageSnap, pr, pg, pb, ar, ag, ab);
        });

        poseStack.popPose();
    }

    // =========================================================================
    // ARCHETYPE 0: ARCANE BOLT (GYROSCOPIC PLASMA ORB)
    // =========================================================================

    private static void renderArcaneBolt(
            Matrix4f mat, VertexConsumer vc, float scale, float age,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float spin = age * 0.22F;
        // White-hot inner kernel
        renderElongatedBipyramid(mat, vc, 0.11F * scale, 0.22F * scale, 0.18F * scale, 6, spin,
                1.0F, 1.0F, 1.0F, 0.96F);
        // Materia plasma shell
        renderElongatedBipyramid(mat, vc, 0.19F * scale, 0.34F * scale, 0.30F * scale, 6, -spin * 0.7F,
                pr, pg, pb, 0.68F);

        // Two counter-rotating gyroscopic arcane rings
        Vec3 rx = new Vec3(Mth.cos(spin), Mth.sin(spin) * 0.45D, 0.0D).normalize();
        Vec3 rz = new Vec3(0.0D, Mth.cos(spin) * 0.45D, 1.0D).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, rx, rz, 0.24F * scale, 0.30F * scale, 18, ar, ag, ab, 0.82F);

        Vec3 rx2 = new Vec3(Mth.cos(-spin), 0.0D, Mth.sin(-spin)).normalize();
        Vec3 ry2 = new Vec3(-Mth.sin(-spin) * 0.5D, 1.0D, Mth.cos(-spin) * 0.5D).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, rx2, ry2, 0.22F * scale, 0.27F * scale, 18, pr, pg, pb, 0.72F);
    }

    // =========================================================================
    // ARCHETYPE 1: CRYSTALLINE / RAILGUN LANCE
    // =========================================================================

    private static void renderCrystallineLance(
            Matrix4f mat, VertexConsumer vc, float scale, float age,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float spin = age * 0.32F;
        // Razor needle white-hot core
        renderElongatedBipyramid(mat, vc, 0.075F * scale, 0.68F * scale, 0.42F * scale, 6, spin,
                1.0F, 1.0F, 1.0F, 0.96F);
        // Faceted outer crystal spearhead
        renderElongatedBipyramid(mat, vc, 0.155F * scale, 0.82F * scale, 0.52F * scale, 6, spin,
                pr, pg, pb, 0.74F);

        // Twin counter-rotating shock collars along shaft
        Vec3 rx = new Vec3(Mth.cos(spin), Mth.sin(spin), 0.0D);
        Vec3 ry = new Vec3(-Mth.sin(spin), Mth.cos(spin), 0.0D);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, 0.08D * scale), rx, ry,
                0.18F * scale, 0.26F * scale, 6, ar, ag, ab, 0.88F);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, -0.22D * scale), ry, rx,
                0.12F * scale, 0.19F * scale, 6, 1.0F, 1.0F, 1.0F, 0.76F);
    }

    // =========================================================================
    // ARCHETYPE 2: PRISMATIC OSCILLATING LIGHT-DISC (#51 PRISMATIC)
    // =========================================================================

    private static void renderPrismaticChakram(Matrix4f mat, VertexConsumer vc, float scale, float age) {
        float spin = age * 0.58F;
        float wobble = 0.22F * Mth.sin(age * 0.42F);
        int blades = 12;
        float rIn = 0.14F * scale;
        float rMid = 0.40F * scale;
        float rTip = 0.54F * scale;

        // 1. White-hot diamond prism hub + counter-rotating spectrum outer octahedron
        renderElongatedBipyramid(mat, vc, 0.13F * scale, 0.15F * scale, 0.15F * scale, 8, -spin,
                1.0F, 1.0F, 1.0F, 0.98F);
        int coreRgb = AestheticGlassRegistry.hsbToRgb((age * 0.045F) % 1.0F, 0.65F, 1.0F);
        renderElongatedBipyramid(mat, vc, 0.20F * scale, 0.21F * scale, 0.21F * scale, 8, spin * 0.75F,
                ((coreRgb >> 16) & 0xFF) / 255.0F,
                ((coreRgb >> 8) & 0xFF) / 255.0F,
                (coreRgb & 0xFF) / 255.0F,
                0.76F);

        // 2. Oscillating rainbow refractive chakram disc + faceted diamond sawtooth outer star tips
        for (int i = 0; i < blades; i++) {
            float a0 = spin + (float) (Math.PI * 2.0D * i / blades);
            float a1 = spin + (float) (Math.PI * 2.0D * (i + 1) / blades);
            float aMid = (a0 + a1) * 0.5F;

            int rgb = AestheticGlassRegistry.hsbToRgb(((i / (float) blades) + age * 0.035F) % 1.0F, 0.80F, 1.0F);
            float cr = ((rgb >> 16) & 0xFF) / 255.0F;
            float cg = ((rgb >> 8) & 0xFF) / 255.0F;
            float cb = (rgb & 0xFF) / 255.0F;

            double yTilt0 = Mth.sin(a0 * 2.0F + age * 0.35F) * 0.035D * scale + wobble * 0.08D * Mth.cos(a0);
            double yTilt1 = Mth.sin(a1 * 2.0F + age * 0.35F) * 0.035D * scale + wobble * 0.08D * Mth.cos(a1);
            double yTip = wobble * 0.10D * Mth.cos(aMid);

            Vec3 in0 = new Vec3(Mth.cos(a0) * rIn, yTilt0 * 0.4D, Mth.sin(a0) * rIn);
            Vec3 out0 = new Vec3(Mth.cos(a0) * rMid, yTilt0, Mth.sin(a0) * rMid);
            Vec3 out1 = new Vec3(Mth.cos(a1) * rMid, yTilt1, Mth.sin(a1) * rMid);
            Vec3 in1 = new Vec3(Mth.cos(a1) * rIn, yTilt1 * 0.4D, Mth.sin(a1) * rIn);
            emitDoubleSidedQuad(mat, vc, in0, out0, out1, in1, cr, cg, cb, 0.90F);

            // Upper & lower crystal bevels to give genuine 3D prism thickness
            Vec3 ridgeMid = new Vec3(Mth.cos(aMid) * ((rIn + rMid) * 0.52F), 0.045D * scale, Mth.sin(aMid) * ((rIn + rMid) * 0.52F));
            emitDoubleSidedQuad(mat, vc, in0, out0, ridgeMid, ridgeMid, 1.0F, 1.0F, 1.0F, 0.68F);

            Vec3 tip = new Vec3(Mth.cos(aMid) * rTip, yTip, Mth.sin(aMid) * rTip);
            emitDoubleSidedQuad(mat, vc, out0, tip, tip, out1, 1.0F, 1.0F, 1.0F, 0.95F);
        }

        // 3. Twin oscillating gimbal prism-halos + 4 trailing chromatic light filaments
        Vec3 g1x = new Vec3(Mth.cos(spin * 0.65F), 0.32D * Mth.cos(age * 0.30F), Mth.sin(spin * 0.65F)).normalize();
        Vec3 g1z = new Vec3(-Mth.sin(spin * 0.65F), 0.32D * Mth.sin(age * 0.30F), Mth.cos(spin * 0.65F)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, g1x, g1z, 0.26F * scale, 0.31F * scale, 20, 0.447F, 0.965F, 1.000F, 0.85F);

        for (int f = 0; f < 4; f++) {
            float fAng = -spin * 0.8F + (float) (Math.PI * 0.5D * f);
            int fRgb = AestheticGlassRegistry.hsbToRgb(((f * 0.25F) + age * 0.04F) % 1.0F, 0.78F, 1.0F);
            float fr = ((fRgb >> 16) & 0xFF) / 255.0F;
            float fg = ((fRgb >> 8) & 0xFF) / 255.0F;
            float fb = (fRgb & 0xFF) / 255.0F;
            Vec3 root = new Vec3(Mth.cos(fAng) * 0.24D * scale, 0.02D * scale * (f % 2 == 0 ? 1 : -1), Mth.sin(fAng) * 0.24D * scale);
            Vec3 tail = new Vec3(Mth.cos(fAng - 0.55F) * 0.12D * scale, 0.0D, -0.68D * scale);
            Vec3 halfW = new Vec3(0.0D, 0.032D * scale, 0.0D);
            emitDoubleSidedQuad(mat, vc, root.subtract(halfW), root.add(halfW), tail.add(halfW.scale(0.3D)), tail.subtract(halfW.scale(0.3D)),
                    fr, fg, fb, 0.84F);
        }
    }

    // =========================================================================
    // ARCHETYPE 4: SOLAR / CELESTIAL ARMILLARY STAR
    // =========================================================================

    private static void renderSolarCrown(
            Matrix4f mat, VertexConsumer vc, float scale, float age,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float spin = age * 0.18F;
        // 3 orthogonal stellar spikes forming a 6-ray blazing star
        renderElongatedBipyramid(mat, vc, 0.09F * scale, 0.42F * scale, 0.42F * scale, 4, spin,
                1.0F, 1.0F, 1.0F, 0.96F);
        renderTransverseSpikes(mat, vc, 0.40F * scale, 0.085F * scale, spin, ar, ag, ab, 0.90F);

        // Outer golden/celestial corona shell
        renderElongatedBipyramid(mat, vc, 0.20F * scale, 0.24F * scale, 0.24F * scale, 8, -spin,
                pr, pg, pb, 0.58F);

        // Tilted celestial armillary halo
        Vec3 rx = new Vec3(Mth.cos(spin), 0.35D, Mth.sin(spin)).normalize();
        Vec3 rz = new Vec3(-Mth.sin(spin), 0.35D, Mth.cos(spin)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, rx, rz, 0.30F * scale, 0.37F * scale, 22, pr, pg, pb, 0.84F);
    }

    // =========================================================================
    // ARCHETYPE 5: MOLTEN METEOR / IGNEOUS BOULDER
    // =========================================================================

    private static void renderMoltenMeteor(
            Matrix4f mat, VertexConsumer vc, float scale, float age,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float tumble = age * 0.28F;
        // 1. White-hot / molten-gold (#FFD15C) incandescent magma heart
        renderElongatedBipyramid(mat, vc, 0.17F * scale, 0.21F * scale, 0.21F * scale, 6, tumble,
                1.0F, 0.94F, 0.68F, 0.98F);
        // 2. Boiling volcanic red-orange (#B83C08) liquid magma mantle
        renderElongatedBipyramid(mat, vc, 0.25F * scale, 0.28F * scale, 0.27F * scale, 6, -tumble * 1.25F,
                pr, pg, pb, 0.88F);
        // 3. Fractured dark obsidian-pumice boulder crust plates tumbling over glowing lava seams!
        renderElongatedBipyramid(mat, vc, 0.29F * scale, 0.24F * scale, 0.30F * scale, 5, tumble * 0.75F + 0.9F,
                0.165F, 0.090F, 0.071F, 0.82F);
        for (int p = 0; p < 6; p++) {
            float pAng = tumble * 0.9F + (float) (Math.PI * 2.0D * p / 6.0D);
            Vec3 crustPos = new Vec3(
                    Mth.cos(pAng) * 0.22D * scale,
                    Mth.sin(pAng * 1.5F) * 0.14D * scale,
                    -0.06D * scale + Mth.sin(pAng) * 0.18D * scale
            );
            booleanslag: {
                boolean glowing = (p % 2 == 0);
                renderLocalSegment(mat, vc,
                        crustPos.subtract(0.0D, 0.0D, 0.08D * scale),
                        crustPos.add(0.0D, 0.0D, 0.08D * scale),
                        0.058F * scale,
                        glowing ? ar : 0.165F,
                        glowing ? ag : 0.090F,
                        glowing ? ab : 0.071F,
                        glowing ? 0.94F : 0.86F);
                break booleanslag;
            }
        }
    }

    // =========================================================================
    // ARCHETYPE 6: BIO-POD & DOUBLE HELIX
    // =========================================================================

    private static void renderBioHelix(
            Matrix4f mat, VertexConsumer vc, float scale, float age,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float pulse = 1.0F + 0.10F * Mth.sin(age * 0.35F);
        renderElongatedBipyramid(mat, vc, 0.11F * scale * pulse, 0.26F * scale, 0.20F * scale, 6, age * 0.15F,
                1.0F, 1.0F, 1.0F, 0.92F);
        renderElongatedBipyramid(mat, vc, 0.18F * scale * pulse, 0.34F * scale, 0.28F * scale, 6, -age * 0.15F,
                pr, pg, pb, 0.68F);

        // Twin helical strands wrapping around the bolt
        int steps = 10;
        float helixR = 0.22F * scale;
        for (int s = 0; s < 2; s++) {
            float phase = (float) (s * Math.PI) - age * 0.35F;
            Vec3 prev = null;
            for (int i = 0; i <= steps; i++) {
                float t = (float) i / steps;
                float z = Mth.lerp(t, 0.32F * scale, -0.45F * scale);
                float env = Mth.sin(t * (float) Math.PI);
                float ang = phase + t * 4.2F;
                Vec3 pt = new Vec3(Mth.cos(ang) * helixR * env, Mth.sin(ang) * helixR * env, z);
                if (prev != null) {
                    renderLocalSegment(mat, vc, prev, pt, 0.038F * scale,
                            s == 0 ? pr : ar, s == 0 ? pg : ag, s == 0 ? pb : ab, 0.85F);
                }
                prev = pt;
            }
        }
    }

    // =========================================================================
    // ARCHETYPE 7: VOLTAIC LIGHTNING JAVELIN
    // =========================================================================

    private static void renderVoltaicJavelin(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        // Blazing lightning spear core
        renderElongatedBipyramid(mat, vc, 0.08F * scale, 0.64F * scale, 0.44F * scale, 4, age * 0.4F,
                1.0F, 1.0F, 1.0F, 0.96F);
        renderElongatedBipyramid(mat, vc, 0.14F * scale, 0.74F * scale, 0.50F * scale, 4, -age * 0.4F,
                pr, pg, pb, 0.72F);

        // 3 crackling 3D jagged arcs dancing from nose to tail
        float flickerFrame = age * 0.85F;
        int flickerSalt = seed * 13;
        for (int a = 0; a < 3; a++) {
            Vec3 prev = new Vec3(0.0D, 0.0D, 0.65D * scale);
            int segs = 5;
            for (int i = 1; i <= segs; i++) {
                float t = (float) i / segs;
                float z = Mth.lerp(t, 0.65F * scale, -0.52F * scale);
                Vec3 curr;
                if (i == segs) {
                    curr = new Vec3(0.0D, 0.0D, z);
                } else {
                    float jx = (smoothHash01(flickerFrame, flickerSalt + a * 31, i * 7) - 0.5F) * 0.42F * scale;
                    float jy = (smoothHash01(flickerFrame, flickerSalt + a * 31, i * 7 + 3) - 0.5F) * 0.42F * scale;
                    curr = new Vec3(jx, jy, z);
                }
                renderLocalSegment(mat, vc, prev, curr, 0.036F * scale, ar, ag, ab, 0.88F);
                renderLocalSegment(mat, vc, prev, curr, 0.016F * scale, 1.0F, 1.0F, 1.0F, 0.95F);
                prev = curr;
            }
        }
    }

    // =========================================================================
    // 3D VELOCITY-ALIGNED RIBBON WAKE
    // =========================================================================

    private static void renderRibbonTrail(
            Matrix4f mat,
            VertexConsumer vc,
            List<Vec3> rawPts,
            float scale,
            EssenceType essence,
            byte archetype,
            boolean voltaicTrail,
            int ribbonRow,
            int trailSeed,
            float ageTicks,
            float pr, float pg, float pb,
            float ar, float ag, float ab
    ) {
        List<Vec3> pts;
        if (voltaicTrail && rawPts.size() >= 2) {
            pts = new ArrayList<>(rawPts.size() * 2);
            float kinkFrame = ageTicks * 1.65F;
            int kinkSalt = trailSeed * 19;
            pts.add(rawPts.get(0));
            int subIdx = 1;
            int rawSegments = rawPts.size() - 1;
            for (int k = 0; k < rawSegments; k++) {
                Vec3 a = rawPts.get(k);
                Vec3 b = rawPts.get(k + 1);
                Vec3 span = b.subtract(a);
                if (span.lengthSqr() > 1.0E-5D) {
                    Vec3 dir = span.normalize();
                    Vec3 ref = Math.abs(dir.y) > 0.92D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
                    Vec3 latX = dir.cross(ref).normalize();
                    Vec3 latY = latX.cross(dir).normalize();

                    float tMid = (k + 0.5F) / rawSegments;
                    float ampMid = 0.092F * scale * (1.0F - tMid * 0.45F);
                    float jxMid = (smoothHash01(kinkFrame, kinkSalt, subIdx * 13 + 3) - 0.5F) * 2.0F * ampMid;
                    float jyMid = (smoothHash01(kinkFrame, kinkSalt, subIdx * 13 + 9) - 0.5F) * 2.0F * ampMid;
                    pts.add(a.lerp(b, 0.5D).add(latX.scale(jxMid)).add(latY.scale(jyMid)));
                    subIdx++;

                    float tEnd = (float) (k + 1) / rawSegments;
                    float ampEnd = 0.072F * scale * (1.0F - tEnd * 0.50F);
                    float jxEnd = (smoothHash01(kinkFrame, kinkSalt, subIdx * 13 + 5) - 0.5F) * 2.0F * ampEnd;
                    float jyEnd = (smoothHash01(kinkFrame, kinkSalt, subIdx * 13 + 11) - 0.5F) * 2.0F * ampEnd;
                    pts.add(b.add(latX.scale(jxEnd)).add(latY.scale(jyEnd)));
                    subIdx++;
                } else {
                    pts.add(b);
                }
            }
        } else {
            pts = rawPts;
        }

        int count = pts.size();
        if (count < 2) {
            return;
        }
        boolean windSlash = (archetype == SpellParticleHelper.ARCHETYPE_WIND_SLASH);
        boolean umbralSnare = (archetype == SpellParticleHelper.ARCHETYPE_UMBRAL_SNARE);
        float maxHalfW = (windSlash ? 0.34F : (umbralSnare ? 0.185F : 0.155F)) * scale;

        final float v0 = voltaicTrail ? (1.5F / 32.0F) : ((ribbonRow * 32 + 1) / 128.0F);
        final float v1 = voltaicTrail ? (30.5F / 32.0F) : ((ribbonRow * 32 + 31) / 128.0F);
        final float vCore0 = voltaicTrail ? 0.40F : ((ribbonRow * 32 + 12) / 128.0F);
        final float vCore1 = voltaicTrail ? 0.60F : ((ribbonRow * 32 + 20) / 128.0F);
        final float voltaicUScroll = -ageTicks * 0.28F;

        for (int i = 0; i < count - 1; i++) {
            Vec3 p0 = pts.get(i);
            Vec3 p1 = pts.get(i + 1);
            Vec3 seg = p1.subtract(p0);
            if (seg.lengthSqr() < 1.0E-6D) continue;

            float t0 = (float) i / (count - 1);
            float t1 = (float) (i + 1) / (count - 1);

            float u0 = voltaicTrail ? (t0 * 2.6F + voltaicUScroll) : (t0 * 0.98F);
            float u1 = voltaicTrail ? (t1 * 2.6F + voltaicUScroll) : (t1 * 0.98F);

            float w0 = maxHalfW * (1.0F - t0);
            float w1 = maxHalfW * (1.0F - t1);

            float a0 = 0.82F * (1.0F - t0 * 0.65F);
            float a1 = 0.82F * (1.0F - t1 * 0.65F);

            float r0 = Mth.lerp(t0, pr, ar);
            float g0 = Mth.lerp(t0, pg, ag);
            float b0 = Mth.lerp(t0, pb, ab);

            float r1 = Mth.lerp(t1, pr, ar);
            float g1 = Mth.lerp(t1, pg, ag);
            float b1 = Mth.lerp(t1, pb, ab);

            if (essence == EssenceType.PRISMATIC || essence == EssenceType.ENTROPICA) {
                int c0 = AestheticGlassRegistry.hsbToRgb((t0 + ageTicks * 0.04F) % 1.0F, 0.75F, 1.0F);
                int c1 = AestheticGlassRegistry.hsbToRgb((t1 + ageTicks * 0.04F) % 1.0F, 0.75F, 1.0F);
                r0 = ((c0 >> 16) & 0xFF) / 255.0F; g0 = ((c0 >> 8) & 0xFF) / 255.0F; b0 = (c0 & 0xFF) / 255.0F;
                r1 = ((c1 >> 16) & 0xFF) / 255.0F; g1 = ((c1 >> 8) & 0xFF) / 255.0F; b1 = (c1 & 0xFF) / 255.0F;
            }

            Vec3 fwd = seg.normalize();
            Vec3 ref = Math.abs(fwd.y) > 0.92D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
            Vec3 right = fwd.cross(ref).normalize();
            Vec3 up = right.cross(fwd).normalize();

            // Crossed horizontal + vertical pixel-art ribbon planes so wake looks full from every angle
            emitGradientDoubleSidedQuadUv(mat, vc,
                    p0.subtract(right.scale(w0)), p0.add(right.scale(w0)),
                    p1.add(right.scale(w1)), p1.subtract(right.scale(w1)),
                    u0, v0, u1, v1,
                    r0, g0, b0, a0, r1, g1, b1, a1);
            float vScale = windSlash ? 0.38F : 1.0F;
            emitGradientDoubleSidedQuadUv(mat, vc,
                    p0.subtract(up.scale(w0 * vScale)), p0.add(up.scale(w0 * vScale)),
                    p1.add(up.scale(w1 * vScale)), p1.subtract(up.scale(w1 * vScale)),
                    u0, v0, u1, v1,
                    r0, g0, b0, a0, r1, g1, b1, a1);

            // Subtle smooth sky-lightning side forks along high-voltage wakes
            if (voltaicTrail && (i == 2 || i == 5) && t0 < 0.72F) {
                float forkFrame = ageTicks * 1.4F;
                int forkSalt = trailSeed * 11 + i * 7;
                float forkX = smoothHash01(forkFrame, forkSalt, 19) * 2.0F - 1.0F;
                float forkY = smoothHash01(forkFrame, forkSalt, 37) * 2.0F - 1.0F;
                Vec3 lateral = right.scale(forkX).add(up.scale(forkY));
                lateral = lateral.lengthSqr() > 1.0E-4D ? lateral.normalize() : right;
                Vec3 forkDir = lateral.add(fwd.scale(0.65D)).normalize();
                Vec3 forkTip = p0.add(forkDir.scale(0.24D * scale * (1.0F - t0 * 0.45F)));
                renderLocalSegmentUv(mat, vc, p0, forkTip, 0.026F * scale * (1.0F - t0 * 0.4F),
                        u0, v0, u0 + 0.55F, v1,
                        1.0F, 0.98F, 0.88F, 0.86F * (1.0F - t0));
            }

            if (windSlash) {
                // Twin razor wingtip contrails streaming from the outer horns of the flying Crescent Wind-Blade!
                double tipSpan0 = 0.72D * scale * (1.0F - t0 * 0.35F);
                double tipSpan1 = 0.72D * scale * (1.0F - t1 * 0.35F);
                for (int side = -1; side <= 1; side += 2) {
                    Vec3 tip0 = p0.add(right.scale(side * tipSpan0)).add(up.scale(side * 0.18D * scale));
                    Vec3 tip1 = p1.add(right.scale(side * tipSpan1)).add(up.scale(side * 0.18D * scale));
                    renderLocalSegmentUv(mat, vc, tip0, tip1, 0.026F * scale * (1.0F - t0 * 0.6F),
                            u0, v0, u1, v1,
                            1.0F, 0.99F, 0.96F, 0.85F * (1.0F - t0));
                }
            }

            // Bright thin inner core filament along first half of trail (or light-drinking obsidian core for Shadow Snare!)
            if (t0 < 0.55F) {
                float cw0 = w0 * (umbralSnare ? 0.48F : 0.35F);
                float cw1 = w1 * (umbralSnare ? 0.48F : 0.35F);
                float cr = umbralSnare ? 0.08F : 1.0F;
                float cg = umbralSnare ? 0.05F : 1.0F;
                float cb = umbralSnare ? 0.10F : 1.0F;
                emitGradientDoubleSidedQuadUv(mat, vc,
                        p0.subtract(right.scale(cw0)), p0.add(right.scale(cw0)),
                        p1.add(right.scale(cw1)), p1.subtract(right.scale(cw1)),
                        u0, v0, u1, v1,
                        cr, cg, cb, a0 * 0.94F, cr, cg, cb, a1 * 0.55F);
            }

            // Twin 3D helical corkscrew slipstream filaments wrapped around Air / Aura wakes!
            if (essence == EssenceType.AIR || essence == EssenceType.AURA) {
                float helixR0 = (0.24F * scale) * (1.0F - t0 * 0.72F);
                float helixR1 = (0.24F * scale) * (1.0F - t1 * 0.72F);
                float phase0 = -ageTicks * 0.65F + t0 * 14.0F;
                float phase1 = -ageTicks * 0.65F + t1 * 14.0F;
                for (int h = 0; h < 2; h++) {
                    float off = h * (float) Math.PI;
                    Vec3 hp0 = p0.add(right.scale(Mth.cos(phase0 + off) * helixR0))
                            .add(up.scale(Mth.sin(phase0 + off) * helixR0));
                    Vec3 hp1 = p1.add(right.scale(Mth.cos(phase1 + off) * helixR1))
                            .add(up.scale(Mth.sin(phase1 + off) * helixR1));
                    float sr = (h == 0) ? 1.0F : pr;
                    float sg = (h == 0) ? 0.99F : pg;
                    float sb = (h == 0) ? 0.96F : pb;
                    renderLocalSegmentUv(mat, vc, hp0, hp1, 0.028F * scale * (1.0F - t0 * 0.65F),
                            u0, v0, u1, v1,
                            sr, sg, sb, 0.84F * (1.0F - t0));
                }
            } else if (archetype == SpellParticleHelper.ARCHETYPE_HYDRO_ORB) {
                // Twin undulating whitewater & cerulean liquid wake streams for Hydro-Cannon Slug & Viscous Fluid Mass!
                float waveR0 = (0.20F * scale) * (1.0F - t0 * 0.68F);
                float waveR1 = (0.20F * scale) * (1.0F - t1 * 0.68F);
                float phase0 = -ageTicks * 0.48F + t0 * 10.5F;
                float phase1 = -ageTicks * 0.48F + t1 * 10.5F;
                for (int h = 0; h < 2; h++) {
                    float off = h * (float) Math.PI;
                    Vec3 hp0 = p0.add(right.scale(Mth.cos(phase0 + off) * waveR0))
                            .add(up.scale(Mth.sin(phase0 + off) * waveR0 * 0.75D));
                    Vec3 hp1 = p1.add(right.scale(Mth.cos(phase1 + off) * waveR1))
                            .add(up.scale(Mth.sin(phase1 + off) * waveR1 * 0.75D));
                    float sr = (h == 0) ? 0.88F : 0.14F;
                    float sg = (h == 0) ? 0.98F : 0.70F;
                    float sb = (h == 0) ? 1.00F : 1.00F;
                    renderLocalSegmentUv(mat, vc, hp0, hp1, 0.032F * scale * (1.0F - t0 * 0.60F),
                            u0, v0, u1, v1,
                            sr, sg, sb, 0.82F * (1.0F - t0));
                }
            } else if (archetype == SpellParticleHelper.ARCHETYPE_BRIAR_SEED) {
                // Twin coiling 3D thorny vine creeper strands (#1A5923 forest green & #B4FF78 sprout-lime)
                float vineR0 = (0.19F * scale) * (1.0F - t0 * 0.65F);
                float vineR1 = (0.19F * scale) * (1.0F - t1 * 0.65F);
                float phase0 = -ageTicks * 0.52F + t0 * 12.0F;
                float phase1 = -ageTicks * 0.52F + t1 * 12.0F;
                for (int v = 0; v < 2; v++) {
                    float off = v * (float) Math.PI;
                    Vec3 vp0 = p0.add(right.scale(Mth.cos(phase0 + off) * vineR0))
                            .add(up.scale(Mth.sin(phase0 + off) * vineR0));
                    Vec3 vp1 = p1.add(right.scale(Mth.cos(phase1 + off) * vineR1))
                            .add(up.scale(Mth.sin(phase1 + off) * vineR1));
                    float vr = (v == 0) ? 0.10F : 0.71F;
                    float vg = (v == 0) ? 0.35F : 1.00F;
                    float vb = (v == 0) ? 0.14F : 0.47F;
                    renderLocalSegmentUv(mat, vc, vp0, vp1, 0.028F * scale * (1.0F - t0 * 0.55F),
                            u0, v0, u1, v1,
                            vr, vg, vb, 0.86F * (1.0F - t0));
                }
            } else if (archetype == SpellParticleHelper.ARCHETYPE_QUAKE_SPIRE) {
                // Section 6.5 Quake Spire: twin jagged subterranean seismic fault-seam fissures (#773214 & #FFC278)!
                float seamSpread0 = (0.22F * scale) * (1.0F - t0 * 0.42F);
                float seamSpread1 = (0.22F * scale) * (1.0F - t1 * 0.42F);
                for (int f = 0; f < 2; f++) {
                    float side = (f == 0) ? -1.0F : 1.0F;
                    float zig0 = ((i + f) % 2 == 0 ? 1.0F : -1.0F) * 0.38F * seamSpread0;
                    float zig1 = ((i + 1 + f) % 2 == 0 ? 1.0F : -1.0F) * 0.38F * seamSpread1;
                    Vec3 fp0 = p0.add(right.scale(side * seamSpread0 + zig0)).add(up.scale(-0.22D * seamSpread0));
                    Vec3 fp1 = p1.add(right.scale(side * seamSpread1 + zig1)).add(up.scale(-0.22D * seamSpread1));
                    renderLocalSegmentUv(mat, vc, fp0, fp1, 0.034F * scale * (1.0F - t0 * 0.50F),
                            u0, v0, u1, v1,
                            0.467F, 0.196F, 0.078F, 0.92F * (1.0F - t0));
                    renderLocalSegmentUv(mat, vc, fp0, fp1, 0.016F * scale * (1.0F - t0 * 0.50F),
                            u0, v0, u1, v1,
                            1.00F, 0.76F, 0.47F, 0.96F * (1.0F - t0));
                }
            } else if (archetype == SpellParticleHelper.ARCHETYPE_GLACIAL_SHARD) {
                // Section 6.6 Glacial Ice-Shard: twin spiraling crystalline hoarfrost & permafrost-blue (#2C82C9 / #98DCF2) rime wakes!
                float frostR0 = (0.19F * scale) * (1.0F - t0 * 0.62F);
                float frostR1 = (0.19F * scale) * (1.0F - t1 * 0.62F);
                float phase0 = -ageTicks * 0.46F + t0 * 11.5F;
                float phase1 = -ageTicks * 0.46F + t1 * 11.5F;
                for (int f = 0; f < 2; f++) {
                    float off = f * (float) Math.PI;
                    Vec3 fp0 = p0.add(right.scale(Mth.cos(phase0 + off) * frostR0))
                            .add(up.scale(Mth.sin(phase0 + off) * frostR0));
                    Vec3 fp1 = p1.add(right.scale(Mth.cos(phase1 + off) * frostR1))
                            .add(up.scale(Mth.sin(phase1 + off) * frostR1));
                    float cr = (f == 0) ? 0.92F : 0.173F;
                    float cg = (f == 0) ? 0.98F : 0.510F;
                    float cb = (f == 0) ? 1.00F : 0.788F;
                    renderLocalSegmentUv(mat, vc, fp0, fp1, 0.028F * scale * (1.0F - t0 * 0.58F),
                            u0, v0, u1, v1,
                            cr, cg, cb, 0.88F * (1.0F - t0));
                }
            } else if (archetype == SpellParticleHelper.ARCHETYPE_NETHERFIRE_COMET) {
                // Section 6.7 Netherfire Comet: roaring braided hellfire flame tongues (#B83C08 & #FFD15C) & molten slag wake!
                float blazeR0 = (0.24F * scale) * (1.0F - t0 * 0.45F);
                float blazeR1 = (0.24F * scale) * (1.0F - t1 * 0.45F);
                float phase0 = -ageTicks * 0.52F + t0 * 9.5F;
                float phase1 = -ageTicks * 0.52F + t1 * 9.5F;
                for (int f = 0; f < 3; f++) {
                    float off = (float) (Math.PI * 2.0D * f / 3.0D);
                    Vec3 fp0 = p0.add(right.scale(Mth.cos(phase0 + off) * blazeR0))
                            .add(up.scale(Mth.sin(phase0 + off) * blazeR0));
                    Vec3 fp1 = p1.add(right.scale(Mth.cos(phase1 + off) * blazeR1))
                            .add(up.scale(Mth.sin(phase1 + off) * blazeR1));
                    boolean goldCore = (f == 0);
                    float cr = goldCore ? 1.00F : 0.722F;
                    float cg = goldCore ? 0.820F : 0.235F;
                    float cb = goldCore ? 0.361F : 0.031F;
                    renderLocalSegmentUv(mat, vc, fp0, fp1, (goldCore ? 0.034F : 0.044F) * scale * (1.0F - t0 * 0.50F),
                            u0, v0, u1, v1,
                            cr, cg, cb, 0.92F * (1.0F - t0));
                }
            } else if (archetype == SpellParticleHelper.ARCHETYPE_DAWN_STAR) {
                // Section 6.8 Homing Dawn Star: twin luminous solar-gold (#FFE278) & incandescent ivory-white (#FFFDF0) starlight corona wakes!
                float sunR0 = (0.21F * scale) * (1.0F - t0 * 0.58F);
                float sunR1 = (0.21F * scale) * (1.0F - t1 * 0.58F);
                float phase0 = -ageTicks * 0.44F + t0 * 10.0F;
                float phase1 = -ageTicks * 0.44F + t1 * 10.0F;
                for (int s = 0; s < 2; s++) {
                    float off = s * (float) Math.PI;
                    Vec3 sp0 = p0.add(right.scale(Mth.cos(phase0 + off) * sunR0))
                            .add(up.scale(Mth.sin(phase0 + off) * sunR0));
                    Vec3 sp1 = p1.add(right.scale(Mth.cos(phase1 + off) * sunR1))
                            .add(up.scale(Mth.sin(phase1 + off) * sunR1));
                    boolean ivory = (s == 0);
                    float cr = 1.00F;
                    float cg = ivory ? 0.992F : 0.886F;
                    float cb = ivory ? 0.941F : 0.471F;
                    renderLocalSegmentUv(mat, vc, sp0, sp1, (ivory ? 0.028F : 0.036F) * scale * (1.0F - t0 * 0.52F),
                            u0, v0, u1, v1,
                            cr, cg, cb, 0.92F * (1.0F - t0));
                }
            } else if (archetype == SpellParticleHelper.ARCHETYPE_DUST_DEVIL) {
                // Section 6.12 Dust Devil Missile: twin swirling #C2B28F dune sandstone & #F5E4BE desert ivory vortex trails!
                float funnelR0 = (0.24F * scale) * (1.0F - t0 * 0.50F);
                float funnelR1 = (0.24F * scale) * (1.0F - t1 * 0.50F);
                float phase0 = -ageTicks * 0.62F + t0 * 12.5F;
                float phase1 = -ageTicks * 0.62F + t1 * 12.5F;
                for (int d = 0; d < 2; d++) {
                    float off = d * (float) Math.PI;
                    Vec3 dp0 = p0.add(right.scale(Mth.cos(phase0 + off) * funnelR0))
                            .add(up.scale(Mth.sin(phase0 + off) * funnelR0));
                    Vec3 dp1 = p1.add(right.scale(Mth.cos(phase1 + off) * funnelR1))
                            .add(up.scale(Mth.sin(phase1 + off) * funnelR1));
                    boolean sunlit = (d == 0);
                    float cr = sunlit ? 0.961F : 0.761F;
                    float cg = sunlit ? 0.894F : 0.698F;
                    float cb = sunlit ? 0.745F : 0.561F;
                    renderLocalSegmentUv(mat, vc, dp0, dp1, (sunlit ? 0.032F : 0.044F) * scale * (1.0F - t0 * 0.45F),
                            u0, v0, u1, v1,
                            cr, cg, cb, 0.90F * (1.0F - t0));
                }
            } else if (archetype == SpellParticleHelper.ARCHETYPE_BALL_LIGHTNING) {
                // Section 6.13 Plasma Bolt (Ball Lightning): jagged crackling #FFE600 & #FFFDF0 electric plasma arcs!
                float rawFrame = ageTicks * 1.35F;
                int f0 = Mth.floor(rawFrame);
                float frame = f0 + smoothStep(rawFrame - f0);
                float j0 = Mth.sin((i + frame) * 2.9F) * 0.16F * scale * (1.0F - t0 * 0.45F);
                float j1 = Mth.sin((i + 1 + frame) * 2.9F) * 0.16F * scale * (1.0F - t1 * 0.45F);
                float k0 = Mth.cos((i + frame) * 3.7F) * 0.16F * scale * (1.0F - t0 * 0.45F);
                float k1 = Mth.cos((i + 1 + frame) * 3.7F) * 0.16F * scale * (1.0F - t1 * 0.45F);
                Vec3 zp0 = p0.add(right.scale(j0)).add(up.scale(k0));
                Vec3 zp1 = p1.add(right.scale(j1)).add(up.scale(k1));
                renderLocalSegmentUv(mat, vc, zp0, zp1, 0.048F * scale * (1.0F - t0 * 0.40F),
                        u0, v0, u1, v1,
                        1.00F, 0.902F, 0.00F, 0.90F * (1.0F - t0));
                renderLocalSegmentUv(mat, vc, zp0, zp1, 0.022F * scale * (1.0F - t0 * 0.40F),
                        u0, v0, u1, v1,
                        1.00F, 1.00F, 0.96F, 0.98F * (1.0F - t0));
            } else if (archetype == SpellParticleHelper.ARCHETYPE_MOLTEN_METEOR) {
                // Section 6.14 Molten Magma Boulder: viscous #B83C08 liquid lava wake & tumbling dark pumice slag droplets!
                float sag0 = t0 * t0 * 0.14F * scale;
                float sag1 = t1 * t1 * 0.14F * scale;
                Vec3 mp0 = p0.subtract(up.scale(sag0));
                Vec3 mp1 = p1.subtract(up.scale(sag1));
                renderLocalSegmentUv(mat, vc, mp0, mp1, 0.062F * scale * (1.0F - t0 * 0.55F),
                        u0, v0, u1, v1,
                        0.722F, 0.235F, 0.031F, 0.88F * (1.0F - t0));
                renderLocalSegmentUv(mat, vc, mp0, mp1, 0.028F * scale * (1.0F - t0 * 0.55F),
                        u0, v0, u1, v1,
                        1.00F, 0.820F, 0.361F, 0.96F * (1.0F - t0));
            } else if (archetype == SpellParticleHelper.ARCHETYPE_SQUALL_VORTEX) {
                // Section 6.15 Squall Tempest Slug: twin swirling #429BA3 tempest-teal rain & #D8FAFF gale-wind slipstream spirals!
                float sr0 = (0.24F * scale) * (1.0F - t0 * 0.55F);
                float sr1 = (0.24F * scale) * (1.0F - t1 * 0.55F);
                float ph0 = -ageTicks * 0.78F + t0 * 13.5F;
                float ph1 = -ageTicks * 0.78F + t1 * 13.5F;
                for (int h = 0; h < 2; h++) {
                    float off = h * (float) Math.PI;
                    Vec3 sp0 = p0.add(right.scale(Mth.cos(ph0 + off) * sr0)).add(up.scale(Mth.sin(ph0 + off) * sr0));
                    Vec3 sp1 = p1.add(right.scale(Mth.cos(ph1 + off) * sr1)).add(up.scale(Mth.sin(ph1 + off) * sr1));
                    boolean foam = (h == 1);
                    renderLocalSegmentUv(mat, vc, sp0, sp1, (foam ? 0.030F : 0.045F) * scale * (1.0F - t0 * 0.45F),
                            u0, v0, u1, v1,
                            foam ? 0.847F : 0.259F,
                            foam ? 0.980F : 0.608F,
                            foam ? 1.000F : 0.639F,
                            0.92F * (1.0F - t0));
                }
            } else if (archetype == SpellParticleHelper.ARCHETYPE_GLACIAL_ICE_LANCE) {
                // Section 6.16 Glacial Ice-Lance: heavy blue-ice (#2C82C9) & pale cryo-blue (#98DCF2) piercing wake!
                float gr0 = (0.21F * scale) * (1.0F - t0 * 0.60F);
                float gr1 = (0.21F * scale) * (1.0F - t1 * 0.60F);
                float gph0 = -ageTicks * 0.48F + t0 * 10.5F;
                float gph1 = -ageTicks * 0.48F + t1 * 10.5F;
                for (int h = 0; h < 2; h++) {
                    float off = h * (float) Math.PI;
                    Vec3 gp0 = p0.add(right.scale(Mth.cos(gph0 + off) * gr0)).add(up.scale(Mth.sin(gph0 + off) * gr0));
                    Vec3 gp1 = p1.add(right.scale(Mth.cos(gph1 + off) * gr1)).add(up.scale(Mth.sin(gph1 + off) * gr1));
                    boolean pale = (h == 0);
                    renderLocalSegmentUv(mat, vc, gp0, gp1, (pale ? 0.040F : 0.032F) * scale * (1.0F - t0 * 0.48F),
                            u0, v0, u1, v1,
                            pale ? 0.596F : 0.173F,
                            pale ? 0.863F : 0.510F,
                            pale ? 0.949F : 0.788F,
                            0.90F * (1.0F - t0));
                }
            } else if (archetype == SpellParticleHelper.ARCHETYPE_OVERGROWTH_BRIAR_POD) {
                // Section 6.17 Verdant Briar-Spike Seed: twining #1A5923 jungle vine & #773214 earthen root trail!
                float br0 = (0.20F * scale) * (1.0F - t0 * 0.55F);
                float br1 = (0.20F * scale) * (1.0F - t1 * 0.55F);
                float bph0 = ageTicks * 0.52F + t0 * 11.0F;
                float bph1 = ageTicks * 0.52F + t1 * 11.0F;
                for (int h = 0; h < 2; h++) {
                    float off = h * (float) Math.PI;
                    Vec3 bp0 = p0.add(right.scale(Mth.cos(bph0 + off) * br0)).add(up.scale(Mth.sin(bph0 + off) * br0));
                    Vec3 bp1 = p1.add(right.scale(Mth.cos(bph1 + off) * br1)).add(up.scale(Mth.sin(bph1 + off) * br1));
                    boolean vine = (h == 0);
                    renderLocalSegmentUv(mat, vc, bp0, bp1, (vine ? 0.042F : 0.034F) * scale * (1.0F - t0 * 0.48F),
                            u0, v0, u1, v1,
                            vine ? 0.173F : 0.467F,
                            vine ? 0.902F : 0.196F,
                            vine ? 0.408F : 0.078F,
                            0.90F * (1.0F - t0));
                }
            } else if (archetype == SpellParticleHelper.ARCHETYPE_AMBER_BUBBLE_ORB) {
                // Section 6.25 Amber Stasis Bubble Orb: viscous golden resin (#F29B2E / #773214) & #FF6B9D amber wake droplets!
                float sag0 = t0 * t0 * 0.10F * scale;
                float sag1 = t1 * t1 * 0.10F * scale;
                Vec3 ap0 = p0.subtract(up.scale(sag0));
                Vec3 ap1 = p1.subtract(up.scale(sag1));
                renderLocalSegmentUv(mat, vc, ap0, ap1, 0.052F * scale * (1.0F - t0 * 0.50F),
                        u0, v0, u1, v1,
                        0.949F, 0.608F, 0.180F, 0.78F * (1.0F - t0));
                if (i % 2 == 0) {
                    boolean pinkGem = ((i / 2) % 2 == 0);
                    renderOctahedronAtUv(mat, vc, ap0, 0.046F * scale * (1.0F - t0 * 0.45F), 0.056F * scale * (1.0F - t0 * 0.45F),
                            i * 0.7F, 0.08F, vCore0, 0.28F, vCore1,
                            pinkGem ? 1.000F : 0.467F,
                            pinkGem ? 0.420F : 0.196F,
                            pinkGem ? 0.616F : 0.078F,
                            0.92F * (1.0F - t0));
                }
            } else if (archetype == SpellParticleHelper.ARCHETYPE_PENUMBRA_CRESCENT_SCYTHE) {
                // Section 6.26 Penumbra Crescent Scythe: fused #211A21 abyssal shadow & #FFEA78 coronal gold wake!
                float er0 = (0.20F * scale) * (1.0F - t0 * 0.50F);
                float er1 = (0.20F * scale) * (1.0F - t1 * 0.50F);
                float eph0 = -ageTicks * 0.68F + t0 * 10.5F;
                float eph1 = -ageTicks * 0.68F + t1 * 10.5F;
                for (int s = 0; s < 2; s++) {
                    float off = s * (float) Math.PI;
                    Vec3 ep0 = p0.add(right.scale(Mth.cos(eph0 + off) * er0)).add(up.scale(Mth.sin(eph0 + off) * er0));
                    Vec3 ep1 = p1.add(right.scale(Mth.cos(eph1 + off) * er1)).add(up.scale(Mth.sin(eph1 + off) * er1));
                    boolean corona = (s == 0);
                    renderLocalSegmentUv(mat, vc, ep0, ep1, (corona ? 0.032F : 0.048F) * scale * (1.0F - t0 * 0.45F),
                            u0, v0, u1, v1,
                            corona ? 1.000F : 0.129F,
                            corona ? 0.918F : 0.102F,
                            corona ? 0.471F : 0.129F,
                            0.92F * (1.0F - t0));
                }
            } else if (archetype == SpellParticleHelper.ARCHETYPE_NECRO_SPORE_POD) {
                // Section 6.27 Contagious Necro-Spore Pod: rotting #4D6453 vines & #34CC48 necrotic mold trail!
                float br0 = (0.19F * scale) * (1.0F - t0 * 0.52F);
                float br1 = (0.19F * scale) * (1.0F - t1 * 0.52F);
                float bph0 = ageTicks * 0.46F + t0 * 10.0F;
                float bph1 = ageTicks * 0.46F + t1 * 10.0F;
                for (int s = 0; s < 2; s++) {
                    float off = s * (float) Math.PI;
                    Vec3 bp0 = p0.add(right.scale(Mth.cos(bph0 + off) * br0)).add(up.scale(Mth.sin(bph0 + off) * br0));
                    Vec3 bp1 = p1.add(right.scale(Mth.cos(bph1 + off) * br1)).add(up.scale(Mth.sin(bph1 + off) * br1));
                    boolean mold = (s == 0);
                    renderLocalSegmentUv(mat, vc, bp0, bp1, (mold ? 0.036F : 0.044F) * scale * (1.0F - t0 * 0.45F),
                            u0, v0, u1, v1,
                            mold ? 0.204F : 0.302F,
                            mold ? 0.800F : 0.392F,
                            mold ? 0.282F : 0.325F,
                            0.90F * (1.0F - t0));
                }
            }
        }
    }

    // =========================================================================
    // ARCHETYPE 8: AERODYNAMIC WIND SPIRAL (MAJESTIC VALKYRIE GALE-LANCE)
    // =========================================================================

    private static void renderWindSpiral(
            Matrix4f mat, VertexConsumer vc, float scale, float age,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float spin = age * 0.58F;
        // 1. Gleaming ivory-white supersonic needle core + golden-buff compressed wind spearhead
        renderElongatedBipyramid(mat, vc, 0.082F * scale, 0.74F * scale, 0.52F * scale, 6, spin,
                1.0F, 1.0F, 1.0F, 0.97F);
        renderElongatedBipyramid(mat, vc, 0.155F * scale, 0.84F * scale, 0.58F * scale, 6, -spin * 0.65F,
                pr, pg, pb, 0.76F);

        // 2. Four swept Valkyrie wind-blade fins curving gracefully backward from nose to tail
        for (int fin = 0; fin < 4; fin++) {
            float finAng = spin * 0.85F + (float) (Math.PI * 0.5D * fin);
            Vec3 radial = new Vec3(Mth.cos(finAng), Mth.sin(finAng), 0.0D);
            Vec3 rootFront = radial.scale(0.08D * scale).add(0.0D, 0.0D, 0.42D * scale);
            Vec3 tipOuter = radial.scale(0.42D * scale).add(0.0D, 0.0D, -0.08D * scale);
            Vec3 tipSweep = radial.scale(0.34D * scale).add(0.0D, 0.0D, -0.46D * scale);
            Vec3 rootBack = radial.scale(0.06D * scale).add(0.0D, 0.0D, -0.32D * scale);

            boolean brightFin = (fin % 2 == 0);
            emitDoubleSidedQuad(mat, vc, rootFront, tipOuter, tipSweep, rootBack,
                    brightFin ? ar : pr, brightFin ? ag : pg, brightFin ? ab : pb, 0.82F);
            renderLocalSegment(mat, vc, rootFront, tipOuter, 0.018F * scale, 1.0F, 1.0F, 1.0F, 0.94F);
        }

        // 3. Twin conical supersonic Prandtl-Glauert Mach vapor cones around nose & mid-body
        renderLocalConicalSkirt(mat, vc, 0.46F * scale, 0.06F * scale, 0.08F * scale, 0.34F * scale,
                20, spin, ar, ag, ab, 0.56F, 0.08F);
        renderLocalConicalSkirt(mat, vc, 0.10F * scale, -0.34F * scale, 0.14F * scale, 0.46F * scale,
                22, -spin * 0.8F, pr, pg, pb, 0.46F, 0.05F);

        // 4. Quadruple counter-spiraling corkscrew slipstream ribbons coiling around the flight axis
        int steps = 16;
        for (int strand = 0; strand < 4; strand++) {
            float dirSign = (strand < 2) ? 1.0F : -1.0F;
            float phaseBase = dirSign * spin * 1.25F + (float) (Math.PI * (strand % 2));
            boolean accentStrand = (strand % 2 == 0);
            float sr = accentStrand ? ar : pr;
            float sg = accentStrand ? ag : pg;
            float sb = accentStrand ? ab : pb;

            for (int s = 0; s < steps; s++) {
                float t0 = s / (float) steps;
                float t1 = (s + 1) / (float) steps;
                double z0 = (0.58D - t0 * 1.38D) * scale;
                double z1 = (0.58D - t1 * 1.38D) * scale;
                float r0 = (0.11F + 0.28F * Mth.sin(t0 * (float) Math.PI)) * scale;
                float r1 = (0.11F + 0.28F * Mth.sin(t1 * (float) Math.PI)) * scale;
                float a0 = phaseBase - dirSign * t0 * 11.5F;
                float a1 = phaseBase - dirSign * t1 * 11.5F;

                Vec3 p0 = new Vec3(Mth.cos(a0) * r0, Mth.sin(a0) * r0, z0);
                Vec3 p1 = new Vec3(Mth.cos(a1) * r1, Mth.sin(a1) * r1, z1);
                renderLocalSegment(mat, vc, p0, p1, 0.035F * scale * (1.0F - t0 * 0.45F), sr, sg, sb, 0.88F * (1.0F - t0 * 0.50F));
            }
        }

        // 5. Counter-spinning aerodynamic deflection halos ahead of nose & mid-body
        Vec3 rx = new Vec3(Mth.cos(spin), Mth.sin(spin), 0.0D);
        Vec3 ry = new Vec3(-Mth.sin(spin), Mth.cos(spin), 0.0D);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, 0.22D * scale), rx, ry,
                0.24F * scale, 0.32F * scale, 20, ar, ag, ab, 0.88F);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, -0.20D * scale), ry, rx,
                0.32F * scale, 0.40F * scale, 20, pr, pg, pb, 0.72F);
    }

    // =========================================================================
    // ARCHETYPE 9: FLYING 3D CRESCENT WIND-BLADE SLASH (AIR HARM PROJECTILE)
    // =========================================================================

    /**
     * Flying 3D form of {@code SpellWorldVfxRenderer.renderCrescentSlash} (used by Air {@code TOUCH_STRIKE}):
     * renders triple intersecting razor-sharp 168° swept Crescent Wind-Blades slicing forward along {@code +Z}
     * with golden-buff trailing concavity, radiant silver-ivory bevels, and blazing white-hot cutting rims!
     */
    private static void renderFlyingWindSlash(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        Vec3 fwd = new Vec3(0.0D, 0.0D, 1.0D);
        Vec3 flatRight = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 flatUp = new Vec3(0.0D, 1.0D, 0.0D);

        float flutter = Mth.sin(age * 0.45F + seed) * 5.0F;
        float breathe = 1.0F + 0.06F * Mth.sin(age * 0.65F);

        for (int layer = 0; layer < 3; layer++) {
            float baseTiltDeg = (seed % 2 == 0) ? 24.0F : -24.0F;
            if (layer == 1) {
                baseTiltDeg = -baseTiltDeg * 1.15F - flutter * 0.8F;
            } else if (layer == 2) {
                baseTiltDeg = 6.0F + flutter * 0.5F;
            } else {
                baseTiltDeg += flutter;
            }

            float tilt = (float) Math.toRadians(baseTiltDeg);
            Vec3 planeRight = flatRight.scale(Mth.cos(tilt)).add(flatUp.scale(Mth.sin(tilt))).normalize();
            Vec3 planeNormal = fwd.cross(planeRight).normalize();

            float fade = (layer == 0) ? 1.0F : 0.82F;
            float scaleLayer = (layer == 0) ? 1.0F : (layer == 1 ? 0.88F : 1.14F);
            float reach = 0.96F * scale * scaleLayer * breathe;
            int segs = 22;
            float totalArc = (float) Math.toRadians(168.0D);
            float sweepShift = Mth.sin(age * 0.35F + layer * 1.7F) * 0.08F;

            // Offset arc center slightly aft so the convex cutting edge sits right at the projectile nose (+0.45*scale)
            Vec3 origin = new Vec3(0.0D, 0.0D, -0.44D * scale)
                    .add(planeNormal.scale((layer - 1) * 0.085D * scale));

            for (int i = 0; i < segs; i++) {
                float t0 = (float) i / segs;
                float t1 = (float) (i + 1) / segs;
                float a0 = (t0 - 0.5F) * totalArc + sweepShift;
                float a1 = (t1 - 0.5F) * totalArc + sweepShift;

                float prof0 = Mth.sin(t0 * (float) Math.PI);
                float prof1 = Mth.sin(t1 * (float) Math.PI);

                Vec3 dir0 = fwd.scale(Mth.cos(a0)).add(planeRight.scale(Mth.sin(a0))).normalize();
                Vec3 dir1 = fwd.scale(Mth.cos(a1)).add(planeRight.scale(Mth.sin(a1))).normalize();

                float inner0 = reach * (1.0F - 0.44F * prof0);
                float inner1 = reach * (1.0F - 0.44F * prof1);

                Vec3 pIn0 = origin.add(dir0.scale(inner0));
                Vec3 pOut0 = origin.add(dir0.scale(reach));
                Vec3 pOut1 = origin.add(dir1.scale(reach));
                Vec3 pIn1 = origin.add(dir1.scale(inner1));

                // Upper & lower 3D beveled crescent blade faces meeting at the razor cutting edge (pOut0..pOut1)
                double halfThick0 = 0.028D * scale * prof0;
                double halfThick1 = 0.028D * scale * prof1;
                Vec3 nOff0 = planeNormal.scale(halfThick0);
                Vec3 nOff1 = planeNormal.scale(halfThick1);

                float su0 = 0.04F + t0 * 0.92F;
                float su1 = 0.04F + t1 * 0.92F;

                emitPerVertexDoubleSidedQuadUv(mat, vc,
                        pIn0.add(nOff0), pOut0, pOut1, pIn1.add(nOff1),
                        su0, 0.14F, su0, 0.86F, su1, 0.86F, su1, 0.14F,
                        pr, pg, pb, 0.22F * fade * prof0,
                        ar, ag, ab, 0.92F * fade * prof0,
                        ar, ag, ab, 0.92F * fade * prof1,
                        pr, pg, pb, 0.22F * fade * prof1);

                emitPerVertexDoubleSidedQuadUv(mat, vc,
                        pIn0.subtract(nOff0), pOut0, pOut1, pIn1.subtract(nOff1),
                        su0, 0.14F, su0, 0.86F, su1, 0.86F, su1, 0.14F,
                        pr, pg, pb, 0.18F * fade * prof0,
                        ar, ag, ab, 0.88F * fade * prof0,
                        ar, ag, ab, 0.88F * fade * prof1,
                        pr, pg, pb, 0.18F * fade * prof1);

                // Blazing white-hot razor cutting rim (identical to Touch/Strike renderCrescentSlash!)
                Vec3 pRim0 = origin.add(dir0.scale(reach * (1.0F - 0.09F * prof0)));
                Vec3 pRim1 = origin.add(dir1.scale(reach * (1.0F - 0.09F * prof1)));
                emitPerVertexDoubleSidedQuadUv(mat, vc,
                        pRim0, pOut0, pOut1, pRim1,
                        su0, 0.42F, su0, 0.58F, su1, 0.58F, su1, 0.42F,
                        1.0F, 1.0F, 1.0F, 0.88F * fade * prof0,
                        1.0F, 1.0F, 1.0F, 0.99F * fade * prof0,
                        1.0F, 1.0F, 1.0F, 0.99F * fade * prof1,
                        1.0F, 1.0F, 1.0F, 0.88F * fade * prof1);
            }
        }
    }

    // =========================================================================
    // ARCHETYPE 10: FLUID-DENSE 3D HYDRO-CANNON ORB & VISCOUS FLUID MASS (#2 WATER)
    // =========================================================================

    private static void renderHydroOrb(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed, boolean heavyFluid,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float slosh = age * (heavyFluid ? 0.28F : 0.42F) + seed * 0.7F;
        float zStretch = heavyFluid ? 1.10F : 1.26F;

        // 1. Gleaming pressurized white-seafoam hydrostatic core
        renderUndulatingFluidSphere(mat, vc, Vec3.ZERO, 0.125F * scale, 1.08F, 6, 10, slosh * 1.3F, 0.04F,
                0.90F, 0.99F, 1.00F, 0.95F);

        // 2. Dense deep-azure (#225C7C) pressurized ocean fluid body
        renderUndulatingFluidSphere(mat, vc, Vec3.ZERO, 0.225F * scale, zStretch, 8, 14, slosh, heavyFluid ? 0.11F : 0.075F,
                0.133F, 0.361F, 0.486F, 0.86F);

        // 3. Translucent cerulean surface-tension meniscus shell undulating in counter-phase
        renderUndulatingFluidSphere(mat, vc, new Vec3(0.0D, 0.0D, -0.02D * scale), 0.295F * scale, zStretch * 1.05F,
                8, 14, -slosh * 0.85F, heavyFluid ? 0.13F : 0.09F,
                pr, pg, pb, 0.52F);

        // 4. Foaming whitewater bow-wave cap parting around the nose (+Z)
        float bowFront = 0.31F * scale * zStretch;
        renderLocalConicalSkirt(mat, vc, bowFront, -0.04F * scale, 0.07F * scale, 0.33F * scale,
                18, slosh * 0.6F, 0.88F, 0.98F, 1.00F, 0.74F, 0.10F);

        // 5. Twin counter-rotating internal whirlpool current bands
        Vec3 ux1 = new Vec3(Mth.cos(slosh), Mth.sin(slosh) * 0.42D, 0.18D).normalize();
        Vec3 uz1 = new Vec3(-Mth.sin(slosh) * 0.35D, Mth.cos(slosh), 0.35D).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, ux1, uz1, 0.24F * scale, 0.32F * scale, 18, ar, ag, ab, 0.78F);

        Vec3 ux2 = new Vec3(Mth.cos(-slosh * 0.8F), 0.28D, Mth.sin(-slosh * 0.8F)).normalize();
        Vec3 uz2 = new Vec3(-Mth.sin(-slosh * 0.8F), 0.28D, Mth.cos(-slosh * 0.8F)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, ux2, uz2, 0.26F * scale, 0.34F * scale, 18, 0.86F, 0.98F, 1.00F, 0.64F);

        // 6. Trailing & sloshing 3D satellite water droplets (extra droplets for Viscous Fluid Mass!)
        int dropletCount = heavyFluid ? 5 : 3;
        for (int d = 0; d < dropletCount; d++) {
            float dPhase = slosh * 0.95F + d * ((float) (Math.PI * 2.0D) / dropletCount);
            float orbitR = (heavyFluid ? 0.28F : 0.20F) * scale * (0.75F + 0.25F * Mth.sin(age * 0.3F + d));
            double dz = (-0.28D - 0.16D * d + 0.06D * Mth.sin(dPhase * 1.4F)) * scale;
            Vec3 dropCenter = new Vec3(Mth.cos(dPhase) * orbitR, Mth.sin(dPhase) * orbitR, dz);
            float dropRad = (0.065F - d * 0.007F) * scale;
            renderUndulatingFluidSphere(mat, vc, dropCenter, Math.max(0.03F * scale, dropRad), 1.35F,
                    4, 8, dPhase, 0.04F,
                    (d % 2 == 0) ? pr : 0.86F, (d % 2 == 0) ? pg : 0.98F, 1.00F, 0.78F);
        }
    }

    // =========================================================================
    // ARCHETYPE 11: THORNED BRIAR SEED (SPIKED BOTANICAL SEED POD & VINES)
    // =========================================================================

    private static void renderBriarSeed(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int entitySeed,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float spin = age * 0.34F + (entitySeed & 31) * 0.17F;
        float pulse = 0.94F + 0.06F * Mth.sin(age * 0.40F);

        // 1. Glowing sprout-lime botanical embryo core (#B4FF78)
        renderElongatedBipyramid(mat, vc, 0.125F * scale * pulse, 0.34F * scale, 0.24F * scale, 6, spin,
                0.71F, 1.00F, 0.47F, 0.96F);

        // 2. Ribbed forest-green (#1A5923) & vibrant emerald (#2CE668) botanical seed pod husk
        renderElongatedBipyramid(mat, vc, 0.235F * scale * pulse, 0.48F * scale, 0.34F * scale, 8, -spin * 0.55F,
                0.10F, 0.35F, 0.14F, 0.88F);
        renderElongatedBipyramid(mat, vc, 0.205F * scale, 0.52F * scale, 0.30F * scale, 6, spin * 0.40F,
                0.17F, 0.90F, 0.41F, 0.62F);

        // 3. Four swept emerald calyx sepal leaves cupping the rear of the seed pod
        for (int s = 0; s < 4; s++) {
            float sAng = -spin * 0.65F + (float) (Math.PI * 0.5D * s);
            Vec3 rad = new Vec3(Mth.cos(sAng), Mth.sin(sAng), 0.0D);
            Vec3 tang = new Vec3(-Mth.sin(sAng), Mth.cos(sAng), 0.0D);
            Vec3 base = rad.scale(0.08D * scale).add(0.0D, 0.0D, -0.14D * scale);
            Vec3 left = rad.scale(0.24D * scale).add(tang.scale(0.085D * scale)).add(0.0D, 0.0D, -0.26D * scale);
            Vec3 tip = rad.scale(0.32D * scale).add(0.0D, 0.0D, -0.44D * scale);
            Vec3 right = rad.scale(0.24D * scale).subtract(tang.scale(0.085D * scale)).add(0.0D, 0.0D, -0.26D * scale);
            emitGradientDoubleSidedQuad(mat, vc, base, left, tip, right,
                    0.10F, 0.35F, 0.14F, 0.92F,
                    0.17F, 0.90F, 0.41F, 0.80F);
        }

        // 4. Eight protruding 3D bark-to-lime razor thorn barbs (#5C3A1E base -> #B4FF78 razor tip)
        for (int t = 0; t < 8; t++) {
            boolean frontTier = (t < 4);
            float tierZ = (frontTier ? 0.14F : -0.06F) * scale;
            float tiltZ = (frontTier ? 0.18F : -0.14F) * scale;
            float tAng = spin + (frontTier ? 0.0F : (float) (Math.PI * 0.25D))
                    + (float) (Math.PI * 0.5D * (t % 4));
            Vec3 rad = new Vec3(Mth.cos(tAng), Mth.sin(tAng), 0.0D);
            Vec3 tang = new Vec3(-Mth.sin(tAng), Mth.cos(tAng), 0.0D);

            Vec3 rootCenter = rad.scale(0.17D * scale).add(0.0D, 0.0D, tierZ);
            Vec3 barbTip = rad.scale(0.46D * scale).add(0.0D, 0.0D, tierZ + tiltZ);
            double w = 0.048D * scale;
            Vec3 b0 = rootCenter.add(tang.scale(w));
            Vec3 b1 = rootCenter.add(0.0D, 0.0D, w);
            Vec3 b2 = rootCenter.subtract(tang.scale(w));
            Vec3 b3 = rootCenter.subtract(0.0D, 0.0D, w);

            emitGradientDoubleSidedQuad(mat, vc, b0, b1, barbTip, barbTip,
                    0.36F, 0.23F, 0.12F, 0.95F, 0.71F, 1.00F, 0.47F, 0.96F);
            emitGradientDoubleSidedQuad(mat, vc, b1, b2, barbTip, barbTip,
                    0.36F, 0.23F, 0.12F, 0.95F, 0.71F, 1.00F, 0.47F, 0.96F);
            emitGradientDoubleSidedQuad(mat, vc, b2, b3, barbTip, barbTip,
                    0.36F, 0.23F, 0.12F, 0.95F, 0.71F, 1.00F, 0.47F, 0.96F);
            emitGradientDoubleSidedQuad(mat, vc, b3, b0, barbTip, barbTip,
                    0.36F, 0.23F, 0.12F, 0.95F, 0.71F, 1.00F, 0.47F, 0.96F);
        }

        // 5. Nose puncture thorn spearpoint
        Vec3 noseBaseL = new Vec3(-0.045D * scale, 0.0D, 0.42D * scale);
        Vec3 noseBaseR = new Vec3(0.045D * scale, 0.0D, 0.42D * scale);
        Vec3 noseBaseU = new Vec3(0.0D, 0.045D * scale, 0.42D * scale);
        Vec3 noseBaseD = new Vec3(0.0D, -0.045D * scale, 0.42D * scale);
        Vec3 noseTip = new Vec3(0.0D, 0.0D, 0.72D * scale);
        emitGradientDoubleSidedQuad(mat, vc, noseBaseL, noseBaseR, noseTip, noseTip,
                0.17F, 0.90F, 0.41F, 0.94F, 0.85F, 1.00F, 0.62F, 0.98F);
        emitGradientDoubleSidedQuad(mat, vc, noseBaseU, noseBaseD, noseTip, noseTip,
                0.17F, 0.90F, 0.41F, 0.94F, 0.85F, 1.00F, 0.62F, 0.98F);

        // 6. Two spiraling thorny vine tendrils trailing behind the seed
        int vineSegs = 10;
        for (int v = 0; v < 2; v++) {
            float vOff = v * (float) Math.PI;
            for (int s = 0; s < vineSegs; s++) {
                float t0 = (float) s / vineSegs;
                float t1 = (float) (s + 1) / vineSegs;
                float a0 = -spin * 1.4F + vOff + t0 * 5.2F;
                float a1 = -spin * 1.4F + vOff + t1 * 5.2F;
                float r0 = (0.10F + 0.14F * t0) * scale * (1.0F - t0 * 0.35F);
                float r1 = (0.10F + 0.14F * t1) * scale * (1.0F - t1 * 0.35F);
                Vec3 p0 = new Vec3(Mth.cos(a0) * r0, Mth.sin(a0) * r0, (-0.22D - 0.72D * t0) * scale);
                Vec3 p1 = new Vec3(Mth.cos(a1) * r1, Mth.sin(a1) * r1, (-0.22D - 0.72D * t1) * scale);
                renderLocalSegment(mat, vc, p0, p1, 0.022F * scale * (1.0F - t0 * 0.55F),
                        (v == 0) ? 0.10F : 0.17F, (v == 0) ? 0.35F : 0.90F, (v == 0) ? 0.14F : 0.41F,
                        0.88F * (1.0F - t0 * 0.70F));
            }
        }
    }

    private static void renderUndulatingFluidSphere(
            Matrix4f mat, VertexConsumer vc,
            Vec3 center, float radius, float zStretch,
            int latBands, int lonSegs, float wavePhase, float waveAmp,
            float r, float g, float b, float a
    ) {
        HeadUvState huv = HEAD_UV.get();
        for (int lat = 0; lat < latBands; lat++) {
            float v0 = (float) lat / latBands;
            float v1 = (float) (lat + 1) / latBands;
            float phi0 = (v0 - 0.5F) * (float) Math.PI;
            float phi1 = (v1 - 0.5F) * (float) Math.PI;

            float tv0 = Mth.lerp(v0, huv.vMin, huv.vMax);
            float tv1 = Mth.lerp(v1, huv.vMin, huv.vMax);

            float cp0 = Mth.cos(phi0);
            float sp0 = Mth.sin(phi0);
            float cp1 = Mth.cos(phi1);
            float sp1 = Mth.sin(phi1);

            for (int lon = 0; lon < lonSegs; lon++) {
                float uFrac0 = (float) lon / lonSegs;
                float uFrac1 = (float) (lon + 1) / lonSegs;
                float th0 = (float) (Math.PI * 2.0D * uFrac0);
                float th1 = (float) (Math.PI * 2.0D * uFrac1);

                float tu0 = huv.clampU ? Mth.lerp(uFrac0, 0.18F, 0.82F) : (huv.uScroll + uFrac0);
                float tu1 = huv.clampU ? Mth.lerp(uFrac1, 0.18F, 0.82F) : (huv.uScroll + uFrac1);

                float w00 = 1.0F + waveAmp * Mth.sin(th0 * 2.0F + phi0 * 3.0F + wavePhase);
                float w10 = 1.0F + waveAmp * Mth.sin(th1 * 2.0F + phi0 * 3.0F + wavePhase);
                float w11 = 1.0F + waveAmp * Mth.sin(th1 * 2.0F + phi1 * 3.0F + wavePhase);
                float w01 = 1.0F + waveAmp * Mth.sin(th0 * 2.0F + phi1 * 3.0F + wavePhase);

                Vec3 p00 = center.add(cp0 * Mth.cos(th0) * radius * w00, cp0 * Mth.sin(th0) * radius * w00, sp0 * radius * zStretch * w00);
                Vec3 p10 = center.add(cp0 * Mth.cos(th1) * radius * w10, cp0 * Mth.sin(th1) * radius * w10, sp0 * radius * zStretch * w10);
                Vec3 p11 = center.add(cp1 * Mth.cos(th1) * radius * w11, cp1 * Mth.sin(th1) * radius * w11, sp1 * radius * zStretch * w11);
                Vec3 p01 = center.add(cp1 * Mth.cos(th0) * radius * w01, cp1 * Mth.sin(th0) * radius * w01, sp1 * radius * zStretch * w01);

                emitDoubleSidedQuadUv(mat, vc, p00, p01, p11, p10, tu0, tv0, tu1, tv1, r, g, b, a);
            }
        }
    }

    private static void renderLocalConicalSkirt(
            Matrix4f mat, VertexConsumer vc,
            float zFront, float zBack, float rFront, float rBack,
            int segs, float rotOffset,
            float r, float g, float b, float aFront, float aBack
    ) {
        HeadUvState huv = HEAD_UV.get();
        float uFront = huv.clampU ? 0.20F : (huv.uScroll - zFront * 0.75F);
        float uBack = huv.clampU ? 0.80F : (huv.uScroll - zBack * 0.75F);
        if (!huv.clampU && Math.abs(uBack - uFront) < 0.25F) {
            uBack = uFront + 0.50F;
        }
        for (int i = 0; i < segs; i++) {
            float a0 = rotOffset + (float) (Math.PI * 2.0D * i / segs);
            float a1 = rotOffset + (float) (Math.PI * 2.0D * (i + 1) / segs);
            Vec3 f0 = new Vec3(Mth.cos(a0) * rFront, Mth.sin(a0) * rFront, zFront);
            Vec3 f1 = new Vec3(Mth.cos(a1) * rFront, Mth.sin(a1) * rFront, zFront);
            Vec3 b1 = new Vec3(Mth.cos(a1) * rBack, Mth.sin(a1) * rBack, zBack);
            Vec3 b0 = new Vec3(Mth.cos(a0) * rBack, Mth.sin(a0) * rBack, zBack);
            emitGradientDoubleSidedQuadUv(mat, vc, f0, f1, b1, b0,
                    uFront, huv.vMin, uBack, huv.vMax,
                    r, g, b, aFront, r, g, b, aBack);
        }
    }

    // =========================================================================
    // ARCHETYPE 12: TECTONIC QUAKE SPIRE (CHISELED GRANITE & TERRACOTTA MONOLITH)
    // =========================================================================

    private static void renderQuakeSpire(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed, boolean heavyTectonic,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float s = heavyTectonic ? (scale * 1.32F) : scale;
        float spin = age * (heavyTectonic ? 0.14F : 0.24F) + (seed & 0xFF) * 0.03F;

        // 1. Glowing amber-quartz (#FFC278) seismic core crystal inside the fractured stone monolith
        renderElongatedBipyramid(mat, vc, 0.12F * s, 0.72F * s, 0.44F * s, 6, spin * 1.4F,
                1.00F, 0.80F, 0.50F, 0.96F);

        // 2. Heavy 6-sided chiseled granite (#5A524C) & burnt earthen terracotta (#773214) spearhead monolith
        Vec3 nose = new Vec3(0.0D, 0.0D, 0.86D * s);
        Vec3 tail = new Vec3(0.0D, 0.0D, -0.52D * s);
        float waistR = 0.24F * s;
        for (int i = 0; i < 6; i++) {
            float a0 = spin + (float) (Math.PI * 2.0D * i / 6.0D);
            float a1 = spin + (float) (Math.PI * 2.0D * (i + 1) / 6.0D);
            Vec3 w0 = new Vec3(Mth.cos(a0) * waistR, Mth.sin(a0) * waistR, -0.04D * s);
            Vec3 w1 = new Vec3(Mth.cos(a1) * waistR, Mth.sin(a1) * waistR, -0.04D * s);

            boolean graniteFace = (i % 2 == 0);
            float fr = graniteFace ? 0.353F : 0.467F;
            float fg = graniteFace ? 0.322F : 0.196F;
            float fb = graniteFace ? 0.298F : 0.078F;
            emitDoubleSidedQuad(mat, vc, nose, w0, w1, nose, fr, fg, fb, 0.94F);
            emitDoubleSidedQuad(mat, vc, tail, w1, w0, tail, pr * 0.85F, pg * 0.85F, pb * 0.85F, 0.90F);

            // Glowing amber fault-line seam along every alternate granite ridge!
            if (graniteFace) {
                renderLocalSegment(mat, vc, w0, nose, 0.017F * s, ar, ag, ab, 0.95F);
            }
        }

        // 3. Four jagged stalagmite stone buttress shards jutting outward & backward around the waist
        for (int sp = 0; sp < 4; sp++) {
            float spAng = -spin * 0.65F + (float) (Math.PI * 0.5D * sp);
            Vec3 rad = new Vec3(Mth.cos(spAng), Mth.sin(spAng), 0.0D);
            Vec3 tang = new Vec3(-Mth.sin(spAng), Mth.cos(spAng), 0.0D);
            Vec3 root = rad.scale(0.14D * s).add(0.0D, 0.0D, 0.12D * s);
            Vec3 tip = rad.scale(0.42D * s).add(0.0D, 0.0D, -0.34D * s);
            Vec3 sideA = root.add(tang.scale(0.075D * s));
            Vec3 sideB = root.subtract(tang.scale(0.075D * s));
            emitDoubleSidedQuad(mat, vc, sideA, sideB, tip, tip, 0.467F, 0.196F, 0.078F, 0.92F);
            renderLocalSegment(mat, vc, root, tip, 0.018F * s, 1.00F, 0.76F, 0.47F, 0.90F);
        }

        // 4. Octagonal seismic fault collar ring
        Vec3 rx = new Vec3(Mth.cos(spin), Mth.sin(spin), 0.0D);
        Vec3 ry = new Vec3(-Mth.sin(spin), Mth.cos(spin), 0.0D);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, -0.06D * s), rx, ry,
                0.28F * s, 0.36F * s, 8, ar, ag, ab, 0.85F);

        // 5. Dense Tectonic Mass (Slow/Heavy Flow Mutation): 3 heavy chiseled boulders orbiting the spire!
        if (heavyTectonic) {
            for (int b = 0; b < 3; b++) {
                float bAng = -age * 0.22F + (float) (Math.PI * 2.0D * b / 3.0D);
                Vec3 bCenter = new Vec3(Mth.cos(bAng) * 0.52D * scale, Mth.sin(bAng) * 0.52D * scale, -0.10D * scale);
                Vec3 bx = new Vec3(1.0D, 0.0D, 0.0D);
                Vec3 by = new Vec3(0.0D, 1.0D, 0.0D);
                Vec3 bz = new Vec3(0.0D, 0.0D, 1.0D);
                float br = 0.14F * scale;
                for (int face = 0; face < 4; face++) {
                    float fa0 = bAng + (float) (Math.PI * 0.5D * face);
                    float fa1 = bAng + (float) (Math.PI * 0.5D * (face + 1));
                    Vec3 c0 = bCenter.add(bx.scale(Mth.cos(fa0) * br)).add(by.scale(Mth.sin(fa0) * br));
                    Vec3 c1 = bCenter.add(bx.scale(Mth.cos(fa1) * br)).add(by.scale(Mth.sin(fa1) * br));
                    Vec3 top = bCenter.add(bz.scale(br * 1.15D));
                    Vec3 bot = bCenter.subtract(bz.scale(br * 1.15D));
                    emitDoubleSidedQuad(mat, vc, top, c0, c1, top, 0.353F, 0.322F, 0.298F, 0.94F);
                    emitDoubleSidedQuad(mat, vc, bot, c1, c0, bot, 0.467F, 0.196F, 0.078F, 0.92F);
                }
            }
        }
    }

    // =========================================================================
    // ARCHETYPE 13: GLACIAL ICE-SHARD (CRYSTALLINE FROST NEEDLE & RIME PLATES)
    // =========================================================================

    private static void renderGlacialShard(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed, boolean heavyPermafrost,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float s = heavyPermafrost ? (scale * 1.28F) : scale;
        float spin = age * (heavyPermafrost ? 0.18F : 0.34F) + (seed & 0x7F) * 0.04F;

        // 1. Razor diamond-white (#EBF9FF) inner cryogenic needle core
        renderElongatedBipyramid(mat, vc, 0.085F * s, 0.84F * s, 0.52F * s, 6, spin,
                0.95F, 0.99F, 1.00F, 0.98F);

        // 2. Aerodynamic 6-sided faceted Glacial Cyan (#98DCF2) & Permafrost Blue (#2C82C9) crystal spearhead
        Vec3 nose = new Vec3(0.0D, 0.0D, 0.96D * s);
        Vec3 tail = new Vec3(0.0D, 0.0D, -0.60D * s);
        float waistR = 0.185F * s;
        for (int i = 0; i < 6; i++) {
            float a0 = spin + (float) (Math.PI * 2.0D * i / 6.0D);
            float a1 = spin + (float) (Math.PI * 2.0D * (i + 1) / 6.0D);
            Vec3 w0 = new Vec3(Mth.cos(a0) * waistR, Mth.sin(a0) * waistR, 0.02D * s);
            Vec3 w1 = new Vec3(Mth.cos(a1) * waistR, Mth.sin(a1) * waistR, 0.02D * s);

            boolean cyanFacet = (i % 2 == 0);
            float fr = cyanFacet ? 0.596F : 0.173F;
            float fg = cyanFacet ? 0.863F : 0.510F;
            float fb = cyanFacet ? 0.949F : 0.788F;
            emitDoubleSidedQuad(mat, vc, nose, w0, w1, nose, fr, fg, fb, 0.82F);
            emitDoubleSidedQuad(mat, vc, tail, w1, w0, tail, fr * 0.92F, fg * 0.95F, fb, 0.76F);

            if (cyanFacet) {
                renderLocalSegment(mat, vc, w0, nose, 0.015F * s, 0.94F, 0.99F, 1.00F, 0.96F);
            }
        }

        // 3. Six swept-back razor icicle barbs jutting outward from the crystalline waist
        for (int b = 0; b < 6; b++) {
            float bAng = -spin * 0.72F + (float) (Math.PI * 2.0D * b / 6.0D);
            Vec3 rad = new Vec3(Mth.cos(bAng), Mth.sin(bAng), 0.0D);
            Vec3 tang = new Vec3(-Mth.sin(bAng), Mth.cos(bAng), 0.0D);
            Vec3 root = rad.scale(0.11D * s).add(0.0D, 0.0D, 0.16D * s);
            Vec3 tip = rad.scale(0.38D * s).add(0.0D, 0.0D, -0.32D * s);
            Vec3 sideA = root.add(tang.scale(0.052D * s));
            Vec3 sideB = root.subtract(tang.scale(0.052D * s));
            boolean brightBarb = (b % 2 == 0);
            emitDoubleSidedQuad(mat, vc, sideA, sideB, tip, tip,
                    brightBarb ? 0.92F : 0.596F, brightBarb ? 0.98F : 0.863F, 1.00F, 0.88F);
        }

        // 4. Counter-rotating 6-pointed crystalline snowflake collar ring
        Vec3 rx = new Vec3(Mth.cos(-spin * 0.85F), Mth.sin(-spin * 0.85F), 0.0D);
        Vec3 ry = new Vec3(-Mth.sin(-spin * 0.85F), Mth.cos(-spin * 0.85F), 0.0D);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, -0.04D * s), rx, ry,
                0.22F * s, 0.30F * s, 6, 0.92F, 0.98F, 1.00F, 0.90F);
        for (int p = 0; p < 6; p++) {
            float pAng = (float) (Math.PI * 2.0D * p / 6.0D);
            Vec3 spokeDir = rx.scale(Mth.cos(pAng)).add(ry.scale(Mth.sin(pAng)));
            renderLocalSegment(mat, vc,
                    spokeDir.scale(0.18D * s).add(0.0D, 0.0D, -0.04D * s),
                    spokeDir.scale(0.42D * s).add(0.0D, 0.0D, -0.10D * s),
                    0.018F * s, 0.94F, 0.99F, 1.00F, 0.92F);
        }

        // 5. Permafrost Creep (Slow/Heavy Flow Mutation): 3 orbiting Blue-Ice permafrost rime crystals!
        if (heavyPermafrost) {
            for (int rIdx = 0; rIdx < 3; rIdx++) {
                float rAng = -age * 0.24F + (float) (Math.PI * 2.0D * rIdx / 3.0D);
                Vec3 cPos = new Vec3(Mth.cos(rAng) * 0.48D * scale, Mth.sin(rAng) * 0.48D * scale, -0.12D * scale);
                Vec3 bx = new Vec3(1.0D, 0.0D, 0.0D);
                Vec3 by = new Vec3(0.0D, 1.0D, 0.0D);
                Vec3 bz = new Vec3(0.0D, 0.0D, 1.0D);
                float cr = 0.13F * scale;
                for (int face = 0; face < 6; face++) {
                    float fa0 = rAng + (float) (Math.PI * 2.0D * face / 6.0D);
                    float fa1 = rAng + (float) (Math.PI * 2.0D * (face + 1) / 6.0D);
                    Vec3 c0 = cPos.add(bx.scale(Mth.cos(fa0) * cr)).add(by.scale(Mth.sin(fa0) * cr));
                    Vec3 c1 = cPos.add(bx.scale(Mth.cos(fa1) * cr)).add(by.scale(Mth.sin(fa1) * cr));
                    Vec3 top = cPos.add(bz.scale(cr * 1.45D));
                    Vec3 bot = cPos.subtract(bz.scale(cr * 1.45D));
                    emitDoubleSidedQuad(mat, vc, top, c0, c1, top, 0.173F, 0.510F, 0.788F, 0.90F);
                    emitDoubleSidedQuad(mat, vc, bot, c1, c0, bot, 0.596F, 0.863F, 0.949F, 0.88F);
                }
            }
        }
    }

    // =========================================================================
    // ARCHETYPE 14: NETHERFIRE COMET (MOLTEN MAGMA ORB, SLAG PLATES & FLAME CORONA)
    // =========================================================================

    private static void renderNetherfireComet(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float pulse = 0.94F + 0.08F * Mth.sin(age * 0.42F + (seed & 0x1F));
        float spin = age * 0.28F + (seed & 0x3F) * 0.05F;
        float s = scale * pulse;

        // 1. White-hot / molten-gold (#FFD15C) incandescent magma heart
        renderElongatedBipyramid(mat, vc, 0.22F * s, 0.26F * s, 0.26F * s, 8, spin,
                1.00F, 0.90F, 0.52F, 0.98F);

        // 2. Roaring Volcanic Red-Orange (#B83C08) molten magma orb shell laced with glowing lava seams
        renderElongatedBipyramid(mat, vc, 0.31F * s, 0.36F * s, 0.38F * s, 8, -spin * 0.65F,
                0.722F, 0.235F, 0.031F, 0.88F);
        for (int seam = 0; seam < 4; seam++) {
            float sAng = -spin * 0.65F + (float) (Math.PI * 0.5D * seam);
            Vec3 u = new Vec3(Mth.cos(sAng), Mth.sin(sAng), 0.0D);
            Vec3 v = new Vec3(0.0D, 0.0D, 1.0D);
            renderLocalRing(mat, vc, Vec3.ZERO, u, v, 0.29F * s, 0.335F * s, 14,
                    1.00F, 0.820F, 0.361F, 0.95F);
        }

        // 3. Six fractured dark basalt-slag crust plates tumbling across the boiling magma surface
        for (int c = 0; c < 6; c++) {
            float cAng = spin * 0.85F + (float) (Math.PI * 2.0D * c / 6.0D);
            float zBob = 0.14F * Mth.sin(age * 0.24F + c * 1.1F);
            Vec3 rad = new Vec3(Mth.cos(cAng), Mth.sin(cAng), zBob).normalize();
            Vec3 tang = new Vec3(-Mth.sin(cAng), Mth.cos(cAng), 0.0D);
            Vec3 zVec = rad.cross(tang).normalize();
            Vec3 center = rad.scale(0.335D * s);
            Vec3 p0 = center.add(tang.scale(0.11D * s)).add(zVec.scale(0.09D * s));
            Vec3 p1 = center.subtract(tang.scale(0.11D * s)).add(zVec.scale(0.08D * s));
            Vec3 p2 = center.subtract(tang.scale(0.09D * s)).subtract(zVec.scale(0.10D * s));
            Vec3 p3 = center.add(tang.scale(0.10D * s)).subtract(zVec.scale(0.09D * s));
            emitDoubleSidedQuad(mat, vc, p0, p1, p2, p3, 0.165F, 0.090F, 0.071F, 0.94F);
            renderLocalSegment(mat, vc, p0, p2, 0.015F * s, 1.00F, 0.820F, 0.361F, 0.96F);
        }

        // 4. Six roaring 3D swept-back comet flame tongues trailing behind the magma orb
        for (int f = 0; f < 6; f++) {
            float fAng = -spin * 1.15F + (float) (Math.PI * 2.0D * f / 6.0D);
            float flicker = 0.82F + 0.24F * Mth.sin(age * 0.55F + f * 1.3F);
            Vec3 rad = new Vec3(Mth.cos(fAng), Mth.sin(fAng), 0.0D);
            Vec3 tang = new Vec3(-Mth.sin(fAng), Mth.cos(fAng), 0.0D);
            Vec3 root = rad.scale(0.26D * s).add(0.0D, 0.0D, 0.06D * s);
            Vec3 tip = rad.scale(0.12D * s).add(0.0D, 0.0D, -0.88D * s * flicker);
            Vec3 sideA = root.add(tang.scale(0.095D * s));
            Vec3 sideB = root.subtract(tang.scale(0.095D * s));
            boolean goldTongue = (f % 2 == 0);
            emitDoubleSidedQuad(mat, vc, sideA, sideB, tip, tip,
                    goldTongue ? 1.00F : 0.88F,
                    goldTongue ? 0.820F : 0.29F,
                    goldTongue ? 0.361F : 0.05F,
                    0.86F);
        }
    }

    // =========================================================================
    // ARCHETYPE 15: HOMING DAWN STAR (SECTION 6.8 RADIANT MATERIA)
    // =========================================================================

    private static void renderDawnStar(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float pulse = 0.92F + 0.08F * Mth.sin(age * 0.32F + seed);
        float s = scale * pulse;
        float spin = age * 0.16F + (seed % 11) * 0.27F;

        // 1. Incandescent white-gold photosphere core (#FFFDF0) + faceted #FFE278 concentrated sunlight orb
        renderElongatedBipyramid(mat, vc, 0.21F * s, 0.22F * s, 0.22F * s, 8, spin,
                1.00F, 0.995F, 0.95F, 0.99F);
        renderElongatedBipyramid(mat, vc, 0.31F * s, 0.33F * s, 0.33F * s, 8, -spin * 0.75F,
                1.00F, 0.886F, 0.471F, 0.82F);

        // 2. 8-point 3D compass-rose sunburst rays radiating from the floating sunlight orb
        renderTransverseSpikes(mat, vc, 0.68F * s, 0.078F * s, spin * 0.65F,
                1.00F, 0.99F, 0.92F, 0.96F);
        renderTransverseSpikes(mat, vc, 0.50F * s, 0.062F * s, spin * 0.65F + (float) (Math.PI * 0.25D),
                1.00F, 0.886F, 0.471F, 0.90F);
        Vec3 zAxis = new Vec3(0.0D, 0.0D, 1.0D);
        Vec3 xAxis = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 yAxis = new Vec3(0.0D, 1.0D, 0.0D);
        renderSpikeAlongAxis(mat, vc, zAxis, xAxis, yAxis, 0.64F * s, 0.072F * s,
                1.00F, 0.96F, 0.78F, 0.94F);

        // 3. Twin counter-rotating tilted golden armillary halos
        Vec3 h1U = new Vec3(Mth.cos(spin), 0.36D, Mth.sin(spin)).normalize();
        Vec3 h1V = new Vec3(-Mth.sin(spin), 0.36D, Mth.cos(spin)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, h1U, h1V, 0.42F * s, 0.49F * s, 24,
                1.00F, 0.886F, 0.471F, 0.88F);

        Vec3 h2U = new Vec3(Mth.cos(-spin * 1.15F), -0.40D, Mth.sin(-spin * 1.15F)).normalize();
        Vec3 h2V = new Vec3(-Mth.sin(-spin * 1.15F), -0.40D, Mth.cos(-spin * 1.15F)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, h2U, h2V, 0.50F * s, 0.55F * s, 24,
                1.00F, 0.99F, 0.92F, 0.80F);

        // 4. 4 orbiting starlight satellite motes circling the Dawn Star
        for (int m = 0; m < 4; m++) {
            float mAng = spin * 1.45F + (float) (Math.PI * 0.5D * m);
            double zOff = 0.14D * Mth.sin(age * 0.25F + m * 1.57F) * s;
            Vec3 motePos = new Vec3(Mth.cos(mAng) * 0.58D * s, Mth.sin(mAng) * 0.58D * s, zOff);
            Vec3 mr = new Vec3(1.0D, 0.0D, 0.0D);
            Vec3 mu = new Vec3(0.0D, 1.0D, 0.0D);
            renderLocalRing(mat, vc, motePos, mr, mu, 0.0F, 0.058F * s, 6,
                    1.00F, (m % 2 == 0) ? 0.99F : 0.886F, (m % 2 == 0) ? 0.94F : 0.471F, 0.95F);
        }
    }

    // =========================================================================
    // ARCHETYPE 16: SHADOW SNARE MISSILE (UMBRAL BASE #8 — SECTION 6.9)
    // =========================================================================

    private static void renderShadowSnareMissile(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float spin = age * 0.24F + (seed & 7) * 0.41F;
        float pulse = 0.94F + 0.06F * Mth.sin(age * 0.32F + seed);
        float s = scale * pulse;

        // 1. Light-absorbing #211A21 obsidian shadow-needle core + smoky twilight-violet sheath
        renderElongatedBipyramid(mat, vc, 0.11F * s, 0.72F * s, 0.48F * s, 6, spin,
                0.085F, 0.058F, 0.095F, 0.97F);
        renderElongatedBipyramid(mat, vc, 0.21F * s, 0.84F * s, 0.56F * s, 6, -spin * 0.65F,
                0.180F, 0.125F, 0.220F, 0.84F);
        renderElongatedBipyramid(mat, vc, 0.26F * s, 0.62F * s, 0.40F * s, 6, spin * 0.50F,
                0.48F, 0.28F, 0.78F, 0.42F);

        // 2. Twin counter-rotating inverted eclipse corona collars drinking ambient light
        Vec3 e1U = new Vec3(Mth.cos(spin), Mth.sin(spin), 0.18D).normalize();
        Vec3 e1V = new Vec3(-Mth.sin(spin), Mth.cos(spin), 0.18D).normalize();
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, 0.10D * s), e1U, e1V, 0.22F * s, 0.31F * s, 18,
                0.129F, 0.102F, 0.129F, 0.92F);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, 0.10D * s), e1U, e1V, 0.30F * s, 0.34F * s, 18,
                0.56F, 0.36F, 1.00F, 0.82F);

        Vec3 e2U = new Vec3(Mth.cos(-spin * 1.25F), -0.32D, Mth.sin(-spin * 1.25F)).normalize();
        Vec3 e2V = new Vec3(-Mth.sin(-spin * 1.25F), -0.32D, Mth.cos(-spin * 1.25F)).normalize();
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, -0.18D * s), e2U, e2V, 0.18F * s, 0.25F * s, 16,
                0.129F, 0.102F, 0.129F, 0.88F);

        // 3. 4 swept barbed shadow-tether tendrils streaming behind the piercing snare needle
        for (int t = 0; t < 4; t++) {
            float tAng = spin * 0.85F + (float) (Math.PI * 0.5D * t);
            Vec3 base = new Vec3(Mth.cos(tAng) * 0.15D * s, Mth.sin(tAng) * 0.15D * s, 0.06D * s);
            Vec3 mid = new Vec3(
                    Mth.cos(tAng + 0.45F) * (0.34D + 0.04D * Mth.sin(age * 0.38F + t)) * s,
                    Mth.sin(tAng + 0.45F) * (0.34D + 0.04D * Mth.sin(age * 0.38F + t)) * s,
                    -0.38D * s
            );
            Vec3 tail = new Vec3(Mth.cos(tAng + 0.92F) * 0.22D * s, Mth.sin(tAng + 0.92F) * 0.22D * s, -0.86D * s);
            renderLocalSegment(mat, vc, base, mid, 0.042F * s, 0.129F, 0.102F, 0.129F, 0.92F);
            renderLocalSegment(mat, vc, mid, tail, 0.028F * s, 0.52F, 0.32F, 0.88F, 0.78F);
        }
    }

    // =========================================================================
    // ARCHETYPE 17: NECROTIC BONE-SHARD / SKULL MISSILE (UNDEAD BASE #9 — SECTION 6.10)
    // =========================================================================

    private static void renderUndeadSkullMissile(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed, boolean creepingTombDust,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float pulse = 0.95F + 0.05F * Mth.sin(age * 0.30F + seed);
        float s = scale * pulse * (creepingTombDust ? 1.24F : 1.0F);
        Vec3 right = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 up = new Vec3(0.0D, 1.0D, 0.0D);

        // 1. Sharp serrated Bleached Bone-Shard Spear Nose (#E6DFCF) + Desiccated Tombstone Ossuary Core (#4D6453)
        renderElongatedBipyramid(mat, vc, 0.16F * s, 0.58F * s, 0.34F * s, 6, 0.0F,
                0.902F, 0.875F, 0.812F, 0.96F);
        // Sculpted Cranium Vault Dome & Zygomatic Cheekbone Plates
        for (int i = 0; i < 6; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / 6.0D);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / 6.0D);
            Vec3 w0 = new Vec3(Mth.cos(a0) * 0.25D * s, 0.06D * s + Mth.sin(a0) * 0.21D * s, 0.04D * s);
            Vec3 w1 = new Vec3(Mth.cos(a1) * 0.25D * s, 0.06D * s + Mth.sin(a1) * 0.21D * s, 0.04D * s);
            Vec3 brow = new Vec3(0.0D, 0.10D * s, 0.30D * s);
            Vec3 occiput = new Vec3(0.0D, 0.05D * s, -0.24D * s);
            boolean tombTint = (i == 1 || i == 2);
            float cr = tombTint ? 0.302F : 0.902F;
            float cg = tombTint ? 0.392F : 0.875F;
            float cb = tombTint ? 0.325F : 0.812F;
            emitDoubleSidedQuad(mat, vc, brow, w0, w1, brow, cr, cg, cb, 0.95F);
            emitDoubleSidedQuad(mat, vc, occiput, w1, w0, occiput, 0.302F, 0.392F, 0.325F, 0.92F);
        }

        // 2. Twin Blazing Necrotic Soul-Green (#5EE088) Eye Sockets on the Skull Visage
        for (int side = -1; side <= 1; side += 2) {
            Vec3 eyePos = new Vec3(side * 0.105D * s, 0.065D * s, 0.27D * s);
            Vec3 eyePlaneU = right.add(new Vec3(0.0D, 0.0D, -side * 0.28D)).normalize();
            renderLocalRing(mat, vc, eyePos, eyePlaneU, up, 0.038F * s, 0.072F * s, 8,
                    0.16F, 0.21F, 0.18F, 0.96F);
            renderLocalRing(mat, vc, eyePos.add(0.0D, 0.0D, 0.01D * s), eyePlaneU, up, 0.0F, 0.046F * s, 8,
                    0.369F, 0.878F, 0.533F, 0.98F);
        }

        // 3. Chattering Articulated Mandible Jaw & 4 Bleached Fang Teeth
        double jawDrop = (0.045D + 0.032D * Math.abs(Mth.sin(age * 0.38F + seed))) * s;
        Vec3 jawHingeL = new Vec3(-0.15D * s, -0.04D * s, 0.06D * s);
        Vec3 jawHingeR = new Vec3(0.15D * s, -0.04D * s, 0.06D * s);
        Vec3 chinTip = new Vec3(0.0D, -0.09D * s - jawDrop, 0.28D * s);
        renderLocalSegment(mat, vc, jawHingeL, chinTip, 0.036F * s, 0.86F, 0.83F, 0.76F, 0.95F);
        renderLocalSegment(mat, vc, jawHingeR, chinTip, 0.036F * s, 0.86F, 0.83F, 0.76F, 0.95F);
        for (int tooth = 0; tooth < 4; tooth++) {
            double tx = (-0.09D + 0.06D * tooth) * s;
            Vec3 gum = new Vec3(tx, -0.02D * s, 0.25D * s);
            Vec3 fangTip = new Vec3(tx * 0.92D, -0.085D * s - jawDrop * 0.35D, 0.27D * s);
            renderLocalSegment(mat, vc, gum, fangTip, 0.018F * s, 0.94F, 0.92F, 0.86F, 0.96F);
        }

        // 4. Articulated Spinal Vertebrae Wake & Streaming #5EE088 Necrotic Ectoplasm Soul-Wisp Ribbons
        for (int v = 0; v < 4; v++) {
            double vz = (-0.18D - v * 0.15D) * s;
            double swayX = 0.045D * Mth.sin(age * 0.34F - v * 0.85F + seed) * s;
            double swayY = 0.035D * Mth.cos(age * 0.28F - v * 0.85F + seed) * s;
            float vr = (0.14F - v * 0.024F) * s;
            Vec3 vPos = new Vec3(swayX, swayY, vz);
            renderLocalRing(mat, vc, vPos, right, up, vr * 0.52F, vr, 6,
                    (v % 2 == 0) ? 0.902F : 0.302F,
                    (v % 2 == 0) ? 0.875F : 0.392F,
                    (v % 2 == 0) ? 0.812F : 0.325F,
                    0.90F - v * 0.12F);
        }
        for (int w = 0; w < 3; w++) {
            float wAng = age * 0.26F + (float) (Math.PI * 2.0D * w / 3.0D);
            Vec3 wStart = new Vec3(Mth.cos(wAng) * 0.12D * s, Mth.sin(wAng) * 0.12D * s, -0.08D * s);
            Vec3 wMid = new Vec3(Mth.cos(wAng + 0.7F) * 0.24D * s, Mth.sin(wAng + 0.7F) * 0.24D * s, -0.46D * s);
            Vec3 wEnd = new Vec3(Mth.cos(wAng + 1.4F) * 0.14D * s, Mth.sin(wAng + 1.4F) * 0.14D * s, -0.92D * s);
            renderLocalSegment(mat, vc, wStart, wMid, 0.042F * s, 0.369F, 0.878F, 0.533F, 0.84F);
            renderLocalSegment(mat, vc, wMid, wEnd, 0.024F * s, 0.302F, 0.392F, 0.325F, 0.68F);
        }

        // 5. Section 6.10 Creeping Tomb-Dust (Flow Slow): heavy, sluggish creeping fog of #4D6453 grave dust!
        if (creepingTombDust) {
            float fogSpin = age * 0.11F;
            for (int f = 0; f < 3; f++) {
                float fAng = fogSpin * (f % 2 == 0 ? 1.0F : -1.15F) + f * 1.05F;
                Vec3 fu = new Vec3(Mth.cos(fAng), 0.35D * (f - 1), Mth.sin(fAng)).normalize();
                Vec3 fv = new Vec3(-Mth.sin(fAng), 0.55D, Mth.cos(fAng)).normalize();
                renderLocalRing(mat, vc, new Vec3(0.0D, -0.06D * s, (-0.12D * f) * s), fu, fv,
                        (0.32F + 0.10F * f) * s, (0.56F + 0.14F * f) * s, 18,
                        0.302F, 0.392F, 0.325F, 0.58F - f * 0.10F);
            }
            renderElongatedBipyramid(mat, vc, 0.48F * s, 0.52F * s, 0.78F * s, 8, -fogSpin * 0.6F,
                    0.302F, 0.392F, 0.325F, 0.34F);
        }
    }

    // =========================================================================
    // ARCHETYPE 18: DUST DEVIL MISSILE (ARID #11 MINIATURE DESERT VORTEX)
    // =========================================================================

    private static void renderDustDevilMissile(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float spin = age * 0.68F + (seed & 31) * 0.21F;
        float s = scale * 1.06F;

        // 1. Compressed terracotta-sandstone (#9C7A4C) inner eye & conical #C2B28F vortex funnel body
        renderElongatedBipyramid(mat, vc, 0.11F * s, 0.46F * s, 0.44F * s, 6, spin * 1.15F,
                0.612F, 0.478F, 0.298F, 0.94F);
        renderLocalConicalSkirt(mat, vc, 0.38F * s, -0.42F * s, 0.42F * s, 0.08F * s,
                20, spin, pr, pg, pb, 0.68F, 0.07F);
        renderLocalConicalSkirt(mat, vc, 0.34F * s, -0.36F * s, 0.30F * s, 0.05F * s,
                16, -spin * 1.25F, ar, ag, ab, 0.54F, 0.05F);

        // 2. Five stacked wobbling desert funnel-cloud rings widening from tail tip to leading vortex mouth
        for (int rIdx = 0; rIdx < 5; rIdx++) {
            float frac = rIdx / 4.0F;
            float rz = Mth.lerp(frac, -0.38F, 0.36F) * s;
            float outerR = Mth.lerp(frac, 0.11F, 0.44F) * s;
            float innerR = outerR * 0.64F;
            float wobbleX = 0.045F * Mth.sin(spin * 0.85F + rIdx * 1.15F) * s;
            float wobbleY = 0.045F * Mth.cos(spin * 0.85F + rIdx * 1.15F) * s;
            float tilt = 0.20F * Mth.sin(spin + rIdx * 0.9F);
            Vec3 ru = new Vec3(1.0D, tilt, 0.14D * Mth.cos(spin + rIdx)).normalize();
            Vec3 rv = new Vec3(-tilt, 1.0D, 0.14D * Mth.sin(spin + rIdx)).normalize();
            boolean sunlit = (rIdx % 2 == 0);
            renderLocalRing(mat, vc, new Vec3(wobbleX, wobbleY, rz), ru, rv,
                    innerR, outerR, 18,
                    sunlit ? ar : pr, sunlit ? ag : pg, sunlit ? ab : pb,
                    0.86F - (1.0F - frac) * 0.18F);
        }

        // 3. Six orbiting 3D sharp sandstone shrapnel grains whirling around the dust devil rim
        for (int g = 0; g < 6; g++) {
            float gAng = spin * 1.35F + (float) (Math.PI * 2.0D * g / 6.0D);
            float gz = (-0.22F + (g % 3) * 0.22F) * s;
            float gr = (0.24F + (g % 3) * 0.10F) * s;
            Vec3 grainCenter = new Vec3(Mth.cos(gAng) * gr, Mth.sin(gAng) * gr, gz);
            Vec3 tangent = new Vec3(-Mth.sin(gAng), Mth.cos(gAng), 0.35D).normalize();
            Vec3 grainA = grainCenter.subtract(tangent.scale(0.065D * s));
            Vec3 grainB = grainCenter.add(tangent.scale(0.065D * s));
            boolean terracotta = (g % 2 == 0);
            renderLocalSegment(mat, vc, grainA, grainB, 0.028F * s,
                    terracotta ? 0.612F : 0.961F,
                    terracotta ? 0.478F : 0.894F,
                    terracotta ? 0.298F : 0.745F,
                    0.95F);
        }
    }

    // =========================================================================
    // ARCHETYPE 19: PLASMA BOLT / BALL LIGHTNING (LIGHTNING #12 SPHERE)
    // =========================================================================

    private static void renderBallLightningOrb(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float spin = age * 0.78F + (seed & 31) * 0.19F;
        float pulse = 0.92F + 0.10F * Mth.sin(age * 0.95F + seed);
        float s = scale * pulse;

        // 1. White-hot plasma core sphere + crackling #FFE600 Ball-Lightning outer plasma shell
        renderElongatedBipyramid(mat, vc, 0.20F * s, 0.20F * s, 0.20F * s, 8, spin,
                1.00F, 0.99F, 0.92F, 0.99F);
        renderElongatedBipyramid(mat, vc, 0.31F * s, 0.31F * s, 0.31F * s, 10, -spin * 0.85F,
                1.00F, 0.902F, 0.00F, 0.74F);

        // 2. Three fast-tumbling gyroscopic Faraday plasma rings around the Ball-Lightning sphere
        for (int c = 0; c < 3; c++) {
            float cAng = spin * (c % 2 == 0 ? 1.15F : -1.30F) + c * 1.047F;
            Vec3 ru = new Vec3(Mth.cos(cAng), Mth.sin(cAng) * 0.65D, 0.45D * (c - 1)).normalize();
            Vec3 rv = new Vec3(-Mth.sin(cAng), Mth.cos(cAng), 0.35D).normalize();
            boolean cyanArc = (c == 2);
            renderLocalRing(mat, vc, Vec3.ZERO, ru, rv, 0.33F * s, 0.40F * s, 18,
                    cyanArc ? ar : 1.00F, cyanArc ? ag : 0.902F, cyanArc ? ab : 0.00F, 0.92F);
        }

        // 3. Eight smooth 3D jagged corona lightning arcs leaping off the Ball-Lightning core!
        float rawFlicker = age * 1.4F;
        int fl0 = Mth.floor(rawFlicker);
        float flicker = (fl0 + smoothStep(rawFlicker - fl0)) + (seed & 63);
        for (int aIdx = 0; aIdx < 8; aIdx++) {
            float phi = (flicker * 0.93F) + (float) (Math.PI * 2.0D * aIdx / 8.0D);
            float elev = Mth.sin((flicker + aIdx * 3) * 1.7F) * 0.72F;
            Vec3 dir = new Vec3(Mth.cos(phi), elev, Mth.sin(phi)).normalize();
            Vec3 perp = new Vec3(-dir.z, 0.35D, dir.x).normalize();
            Vec3 p0 = dir.scale(0.18D * s);
            Vec3 p1 = dir.scale(0.34D * s).add(perp.scale(0.09D * s * ((aIdx & 1) == 0 ? 1.0D : -1.0D)));
            Vec3 p2 = dir.scale(0.50D * s).subtract(perp.scale(0.06D * s));
            renderLocalSegment(mat, vc, p0, p1, 0.026F * s, 1.00F, 0.902F, 0.00F, 0.96F);
            renderLocalSegment(mat, vc, p1, p2, 0.018F * s, 1.00F, 1.00F, 0.94F, 0.98F);
        }
    }

    // =========================================================================
    // ARCHETYPE 20: SQUALL TEMPEST SLUG (STORM #14 GALE-WIND & RAIN VORTEX)
    // =========================================================================

    private static void renderSquallVortexSlug(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float spin = age * 0.82F + (seed & 31) * 0.17F;
        float s = scale * (0.94F + 0.08F * Mth.sin(age * 0.65F + seed));
        Vec3 rx = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 ry = new Vec3(0.0D, 1.0D, 0.0D);

        // 1. High-pressure #429BA3 tempest-teal water slug core + #D8FAFF seafoam slipstream spearhead
        renderElongatedBipyramid(mat, vc, 0.14F * s, 0.44F * s, 0.34F * s, 8, spin,
                0.847F, 0.980F, 1.000F, 0.98F);
        renderElongatedBipyramid(mat, vc, 0.22F * s, 0.52F * s, 0.42F * s, 8, -spin * 0.9F,
                0.259F, 0.608F, 0.639F, 0.84F);

        // 2. Four spinning hurricane squall funnel rings tapering from nose to tail
        for (int ring = 0; ring < 4; ring++) {
            float rt = ring / 3.0F;
            double rz = Mth.lerp(rt, 0.26D * s, -0.34D * s);
            float rad = Mth.lerp(rt, 0.18F * s, 0.38F * s);
            boolean foam = (ring % 2 == 0);
            renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, rz), rx, ry, rad * 0.80F, rad, 18,
                    foam ? 0.847F : 0.259F,
                    foam ? 0.980F : 0.608F,
                    foam ? 1.000F : 0.639F,
                    0.88F * (1.0F - rt * 0.25F));
        }

        // 3. Six driving rain-droplet streaks whipping around the turbulent gale vortex!
        for (int d = 0; d < 6; d++) {
            float dAng = -spin * 1.35F + (float) (Math.PI * 2.0D * d / 6.0D);
            double dr = (0.28D + 0.06D * (d % 2)) * s;
            double dz = (0.14D - 0.10D * (d % 3)) * s;
            Vec3 dropNose = new Vec3(Mth.cos(dAng) * dr, Mth.sin(dAng) * dr, dz + 0.12D * s);
            Vec3 dropTail = new Vec3(Mth.cos(dAng - 0.35F) * dr, Mth.sin(dAng - 0.35F) * dr, dz - 0.14D * s);
            renderLocalSegment(mat, vc, dropTail, dropNose, 0.026F * s, 0.847F, 0.980F, 1.000F, 0.95F);
        }
    }

    // =========================================================================
    // ARCHETYPE 21: GLACIAL ICE-LANCE (GLACIAL #15 HEAVY BLUE-ICE SPEAR)
    // =========================================================================

    private static void renderGlacialIceLance(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed, boolean heavyPermafrost,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float s = heavyPermafrost ? (scale * 1.32F) : (scale * 1.12F);
        float spin = age * (heavyPermafrost ? 0.16F : 0.28F) + (seed & 0x3F) * 0.05F;
        Vec3 rx = new Vec3(Mth.cos(spin), Mth.sin(spin), 0.0D);
        Vec3 ry = new Vec3(-Mth.sin(spin), Mth.cos(spin), 0.0D);

        // 1. Long diamond-white (#E0FFFF) sub-zero core shaft + heavy 8-faceted Blue-Ice (#2C82C9 / #98DCF2) spearhead
        renderElongatedBipyramid(mat, vc, 0.105F * s, 1.08F * s, 0.72F * s, 8, spin,
                0.88F, 1.00F, 1.00F, 0.98F);
        renderElongatedBipyramid(mat, vc, 0.245F * s, 1.16F * s, 0.68F * s, 8, spin,
                0.173F, 0.510F, 0.788F, 0.78F);
        renderElongatedBipyramid(mat, vc, 0.195F * s, 0.98F * s, 0.58F * s, 6, -spin * 0.65F,
                0.596F, 0.863F, 0.949F, 0.86F);

        // 2. Four broad swept-back aerodynamic Blue-Ice spear fins for 2-target piercing stability
        for (int f = 0; f < 4; f++) {
            float fAng = spin + (float) (Math.PI * 0.5D * f);
            Vec3 rad = new Vec3(Mth.cos(fAng), Mth.sin(fAng), 0.0D);
            Vec3 tang = new Vec3(-Mth.sin(fAng), Mth.cos(fAng), 0.0D);
            Vec3 lead = rad.scale(0.14D * s).add(0.0D, 0.0D, 0.34D * s);
            Vec3 outerTip = rad.scale(0.46D * s).add(0.0D, 0.0D, -0.36D * s);
            Vec3 rearRoot = rad.scale(0.12D * s).add(0.0D, 0.0D, -0.48D * s);
            boolean paleFin = (f % 2 == 0);
            emitDoubleSidedQuad(mat, vc,
                    lead.add(tang.scale(0.025D * s)), rearRoot.subtract(tang.scale(0.025D * s)),
                    outerTip, outerTip,
                    paleFin ? 0.596F : 0.173F,
                    paleFin ? 0.863F : 0.510F,
                    paleFin ? 0.949F : 0.788F,
                    0.90F);
            renderLocalSegment(mat, vc, lead, outerTip, 0.018F * s, 0.90F, 0.99F, 1.00F, 0.96F);
        }

        // 3. Dual counter-rotating cryo-slurry compression rings along the lance shaft
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, 0.08D * s), rx, ry,
                0.24F * s, 0.32F * s, 16, 0.596F, 0.863F, 0.949F, 0.90F);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, -0.26D * s), rx, ry,
                0.18F * s, 0.25F * s, 16, 0.88F, 1.00F, 1.00F, 0.86F);

        // 4. Permafrost Creep (Slow Flow Modifier): 3 orbiting solid Blue-Ice monolith crystals!
        if (heavyPermafrost) {
            for (int c = 0; c < 3; c++) {
                float cAng = -age * 0.22F + (float) (Math.PI * 2.0D * c / 3.0D);
                Vec3 cPos = new Vec3(Mth.cos(cAng) * 0.52D * scale, Mth.sin(cAng) * 0.52D * scale, -0.10D * scale);
                Vec3 bx = new Vec3(1.0D, 0.0D, 0.0D);
                Vec3 by = new Vec3(0.0D, 1.0D, 0.0D);
                Vec3 bz = new Vec3(0.0D, 0.0D, 1.0D);
                float cr = 0.14F * scale;
                for (int face = 0; face < 6; face++) {
                    float fa0 = cAng + (float) (Math.PI * 2.0D * face / 6.0D);
                    float fa1 = cAng + (float) (Math.PI * 2.0D * (face + 1) / 6.0D);
                    Vec3 p0 = cPos.add(bx.scale(Mth.cos(fa0) * cr)).add(by.scale(Mth.sin(fa0) * cr));
                    Vec3 p1 = cPos.add(bx.scale(Mth.cos(fa1) * cr)).add(by.scale(Mth.sin(fa1) * cr));
                    Vec3 top = cPos.add(bz.scale(cr * 1.55D));
                    Vec3 bot = cPos.subtract(bz.scale(cr * 1.55D));
                    emitDoubleSidedQuad(mat, vc, top, p0, p1, top, 0.173F, 0.510F, 0.788F, 0.92F);
                    emitDoubleSidedQuad(mat, vc, bot, p1, p0, bot, 0.596F, 0.863F, 0.949F, 0.90F);
                }
            }
        }
    }

    // =========================================================================
    // ARCHETYPE 22: VERDANT BRIAR-SPIKE SEED (OVERGROWTH #16 SEED POD & EARTHEN THORNS)
    // =========================================================================

    private static void renderOvergrowthBriarPod(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float spin = age * 0.42F + (seed & 31) * 0.13F;
        float s = scale * (1.02F + 0.06F * Mth.sin(age * 0.55F + seed));
        Vec3 rx = new Vec3(Mth.cos(spin), Mth.sin(spin), 0.0D);
        Vec3 ry = new Vec3(-Mth.sin(spin), Mth.cos(spin), 0.0D);

        // 1. Glowing emerald seed pod core (#2CE668 / #1A5923)
        renderElongatedBipyramid(mat, vc, 0.16F * s, 0.42F * s, 0.34F * s, 6, spin,
                0.706F, 1.000F, 0.471F, 0.96F);
        renderElongatedBipyramid(mat, vc, 0.25F * s, 0.50F * s, 0.40F * s, 6, -spin * 0.7F,
                0.102F, 0.349F, 0.137F, 0.88F);

        // 2. Six jagged earthen stone & wooden thorns (#773214 / #5A3A1E) wrapping the explosive seed pod
        for (int t = 0; t < 6; t++) {
            float tAng = spin + (float) (Math.PI * 2.0D * t / 6.0D);
            Vec3 rad = new Vec3(Mth.cos(tAng), Mth.sin(tAng), 0.0D);
            Vec3 tang = new Vec3(-Mth.sin(tAng), Mth.cos(tAng), 0.0D);
            Vec3 root = rad.scale(0.16D * s).add(0.0D, 0.0D, 0.14D * s);
            Vec3 tip = rad.scale(0.44D * s).add(0.0D, 0.0D, (t % 2 == 0 ? 0.18D : -0.22D) * s);
            boolean stoneThorn = (t % 2 == 0);
            emitDoubleSidedQuad(mat, vc,
                    root.add(tang.scale(0.055D * s)), root.subtract(tang.scale(0.055D * s)),
                    tip, tip,
                    stoneThorn ? 0.467F : 0.102F,
                    stoneThorn ? 0.196F : 0.349F,
                    stoneThorn ? 0.078F : 0.137F,
                    0.94F);
            renderLocalSegment(mat, vc, root, tip, 0.020F * s, 0.706F, 1.000F, 0.471F, 0.92F);
        }

        // 3. Intertwined mossy-root collar ring
        renderLocalRing(mat, vc, Vec3.ZERO, rx, ry, 0.24F * s, 0.32F * s, 14,
                0.467F, 0.196F, 0.078F, 0.90F);
    }

    // =========================================================================
    // ARCHETYPE 23: CHOKING DUST-POD (DUST #17 COMPACTED MINERAL POWDER SPHERE)
    // =========================================================================

    private static void renderChokingDustPod(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float spin = age * 0.48F + (seed & 31) * 0.17F;
        float s = scale * (1.02F + 0.05F * Mth.sin(age * 0.62F + seed));

        // 1. Compacted sphere of fine mineral powder (#C2B28F sandstone dun + #F2ECE1 chalk-white core)
        renderElongatedBipyramid(mat, vc, 0.19F * s, 0.22F * s, 0.22F * s, 8, spin,
                0.949F, 0.925F, 0.882F, 0.96F);
        renderElongatedBipyramid(mat, vc, 0.28F * s, 0.31F * s, 0.29F * s, 8, -spin * 0.85F,
                0.761F, 0.698F, 0.561F, 0.88F);

        // 2. Twin counter-rotating abrasive mineral sandpaper rings
        Vec3 rx1 = new Vec3(Mth.cos(spin), 0.38D, Mth.sin(spin)).normalize();
        Vec3 rz1 = new Vec3(-Mth.sin(spin), 0.38D, Mth.cos(spin)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, rx1, rz1, 0.28F * s, 0.37F * s, 18,
                0.949F, 0.925F, 0.882F, 0.90F);

        Vec3 rx2 = new Vec3(Mth.cos(-spin * 1.2F), -0.42D, Mth.sin(-spin * 1.2F)).normalize();
        Vec3 rz2 = new Vec3(-Mth.sin(-spin * 1.2F), -0.42D, Mth.cos(-spin * 1.2F)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, rx2, rz2, 0.25F * s, 0.33F * s, 16,
                0.549F, 0.490F, 0.396F, 0.86F);

        // 3. Six orbiting fine mineral grit grains trailing behind the compacted pod
        for (int g = 0; g < 6; g++) {
            float gAng = -spin * 1.4F + (float) (Math.PI * 2.0D * g / 6.0D);
            Vec3 gPos = new Vec3(Mth.cos(gAng) * 0.34D * s, Mth.sin(gAng) * 0.34D * s, (-0.12D - (g % 2) * 0.14D) * s);
            boolean chalkGrain = (g % 2 == 0);
            Vec3 gx = new Vec3(0.06F * s, 0.0D, 0.0D);
            Vec3 gy = new Vec3(0.0D, 0.06F * s, 0.0D);
            emitDoubleSidedQuad(mat, vc,
                    gPos.subtract(gx).subtract(gy), gPos.add(gx).subtract(gy),
                    gPos.add(gx).add(gy), gPos.subtract(gx).add(gy),
                    chalkGrain ? 0.949F : 0.761F,
                    chalkGrain ? 0.925F : 0.698F,
                    chalkGrain ? 0.882F : 0.561F,
                    0.92F);
        }
    }

    // =========================================================================
    // ARCHETYPE 24: AERODYNAMIC FUNGAL PUFFBALL (#18 SPORE — #1A5923 / #A88654)
    // =========================================================================

    private static void renderFungalPuffball(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float breathe = 0.92F + 0.12F * Mth.sin(age * 0.24F + seed * 0.1F);
        float spin = age * 0.16F;

        // 1. Inner glowing buff-air-gold (#A88654 / #E8C882) spore-sac kernel
        renderElongatedBipyramid(mat, vc, 0.18F * scale * breathe, 0.20F * scale * breathe, 0.18F * scale * breathe,
                8, spin, 0.910F, 0.784F, 0.510F, 0.95F);

        // 2. Bulbous #1A5923 Nature-Green fungal puffball cap dome & soft stem base
        renderElongatedBipyramid(mat, vc, 0.28F * scale * breathe, 0.30F * scale * breathe, 0.22F * scale * breathe,
                10, -spin * 0.5F, 0.102F, 0.349F, 0.137F, 0.86F);

        // 3. Golden gill collar ring & drifting windborne slipstream ring
        Vec3 rx = new Vec3(Mth.cos(spin), Mth.sin(spin) * 0.25D, 0.0D).normalize();
        Vec3 ry = new Vec3(-Mth.sin(spin) * 0.25D, 1.0D, Mth.cos(spin) * 0.25D).normalize();
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, -0.04D * scale), rx, ry,
                0.24F * scale * breathe, 0.36F * scale * breathe, 18, 0.659F, 0.525F, 0.329F, 0.90F);

        Vec3 rx2 = new Vec3(Mth.cos(-spin * 1.4F), 0.0D, Mth.sin(-spin * 1.4F)).normalize();
        Vec3 rz2 = new Vec3(-Mth.sin(-spin * 1.4F) * 0.35D, 1.0D, Mth.cos(-spin * 1.4F) * 0.35D).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, rx2, rz2,
                0.30F * scale, 0.38F * scale, 16, 0.173F, 0.902F, 0.408F, 0.78F);

        // 4. 5 buoyant orbiting dual-tone (#1A5923 / #A88654) fungal spore motes
        for (int i = 0; i < 5; i++) {
            float mAng = spin * 1.65F + (float) (Math.PI * 2.0D * i / 5.0D);
            float mRad = (0.35F + 0.06F * Mth.sin(age * 0.30F + i)) * scale;
            double mx = Mth.cos(mAng) * mRad;
            double my = Mth.sin(mAng) * mRad;
            double mz = 0.10D * scale * Mth.cos(age * 0.22F + i * 1.3F);
            Vec3 p0 = new Vec3(mx, my, mz - 0.055D * scale);
            Vec3 p1 = new Vec3(mx, my, mz + 0.055D * scale);
            boolean goldMote = (i % 2 == 0);
            renderLocalSegment(mat, vc, p0, p1, 0.048F * scale,
                    goldMote ? 0.910F : 0.173F,
                    goldMote ? 0.784F : 0.902F,
                    goldMote ? 0.510F : 0.408F,
                    0.94F);
        }
    }

    // =========================================================================
    // SINGULARITY ACCRETION DISC & ORNATE ARCANE FILIGREE / FLAIR PASSES
    // =========================================================================

    private static void renderSingularityAccretionDisc(
            Matrix4f mat, VertexConsumer vc, float scale, float ageTicks,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float rot = ageTicks * 0.16F;
        Vec3 n1 = new Vec3(0.20D * Mth.sin(rot * 0.45F), 0.94D, 0.20D * Mth.cos(rot * 0.45F)).normalize();
        Vec3 n2 = new Vec3(-0.24D * Mth.cos(rot * 0.40F), 0.92D, 0.24D * Mth.sin(rot * 0.40F)).normalize();
        emitPlanarQuadUv(mat, vc, Vec3.ZERO, n1, rot, 0.44F * scale,
                0.0F, 0.0F, 1.0F, 1.0F, pr, pg, pb, 0.88F);
        emitPlanarQuadUv(mat, vc, Vec3.ZERO, n2, -rot * 1.35F, 0.35F * scale,
                0.0F, 0.0F, 1.0F, 1.0F, ar, ag, ab, 0.80F);
    }

    private static void renderSingularityAstrolabeHalo(
            Matrix4f mat, VertexConsumer vc, float scale, float ageTicks, int tier,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float rot = ageTicks * 0.18F;
        Vec3 nAstro = new Vec3(0.32D * Mth.cos(rot * 0.55F), 0.86D, -0.32D * Mth.sin(rot * 0.55F)).normalize();
        emitCastCircleAtlasQuad(mat, vc, Vec3.ZERO, nAstro, 0, 0, -rot * 0.95F, 0.50F * scale,
                ar, ag, ab, 0.86F);
        if (tier >= 5) {
            Vec3 nRune = new Vec3(-0.30D * Mth.sin(rot * 0.50F), 0.88D, 0.30D * Mth.cos(rot * 0.50F)).normalize();
            emitCastCircleAtlasQuad(mat, vc, Vec3.ZERO, nRune, 0, 1, rot * 1.40F, 0.36F * scale,
                    pr, pg, pb, 0.80F);
        }
    }

    private static void renderSingularityOrbitingGlints(
            Matrix4f mat, VertexConsumer vc, float scale, float ageTicks, int seed,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        int glintCount = 4;
        float baseSpin = ageTicks * 0.28F + (seed & 15) * 0.37F;
        for (int g = 0; g < glintCount; g++) {
            float ang = baseSpin + (float) (Math.PI * 2.0D * g / glintCount);
            float orbitR = (0.40F + 0.05F * (g & 1)) * scale;
            double gy = 0.08D * Mth.sin(ageTicks * 0.40F + g * 1.57F) * scale;
            Vec3 pos = new Vec3(Mth.cos(ang) * orbitR, gy, Mth.sin(ang) * orbitR);
            float glintSize = 0.085F * scale * (0.85F + 0.15F * Mth.sin(ageTicks * 0.60F + g * 1.9F));
            boolean accent = (g & 1) == 0;
            emitSparkFlairMote(mat, vc, pos, g & 1, 0, ageTicks * 0.32F + g, glintSize,
                    accent ? ar : pr, accent ? ag : pg, accent ? ab : pb, 0.92F);
        }
    }

    private static void renderProjectileFiligreeCollar(
            Matrix4f mat, VertexConsumer vc, float scale,
            EssenceType essence, byte archetype, int tier, byte flags, int seed, float ageTicks,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        boolean darkBlend = SpellVfxRenderTypes.usesDarkNonAdditiveBlend(essence);
        float baseAlpha = (archetype == SpellParticleHelper.ARCHETYPE_UMBRAL_SNARE) ? 0.62F : 0.88F;
        float spin = ageTicks * 0.26F + (seed & 31) * 0.19F;
        float pulse = 0.94F + 0.06F * Mth.sin(ageTicks * 0.42F + (seed & 7));

        // 1. Spinning miniature arcane Astrolabe spell-circle collar (0,0) perpendicular to +Z just behind the bolt waist
        Vec3 collarCenter = new Vec3(0.0D, 0.0D, -0.10D * scale);
        emitCastCircleAtlasQuad(mat, vc, collarCenter, LOCAL_FORWARD_Z, 0, 0,
                spin, 0.35F * scale * pulse, pr, pg, pb, baseAlpha);

        // 2. Hot-core Starburst Filigree Rosette (1,1) slightly forward at the bolt heart
        float hr = darkBlend ? ar : Mth.lerp(0.55F, pr, 1.0F);
        float hg = darkBlend ? ag : Mth.lerp(0.55F, pg, 1.0F);
        float hb = darkBlend ? ab : Mth.lerp(0.55F, pb, 1.0F);
        emitCastCircleAtlasQuad(mat, vc, new Vec3(0.0D, 0.0D, 0.03D * scale), LOCAL_FORWARD_Z, 1, 1,
                -spin * 1.25F, 0.21F * scale * pulse, hr, hg, hb, baseAlpha * 0.92F);

        // 3. Second smaller counter-rotating Scriptorium Rune-Script ring (0,1) when tier >= 5
        if (tier >= 5) {
            emitCastCircleAtlasQuad(mat, vc, new Vec3(0.0D, 0.0D, -0.22D * scale), LOCAL_FORWARD_Z, 0, 1,
                    -spin * 1.55F, 0.26F * scale * pulse, ar, ag, ab, baseAlpha * 0.90F);
        }

        // 4. Crisp Dodecagram seeker reticle (1,0) ahead of nose when homing
        if ((flags & SpellProjectileEntity.VFLAG_HOMING) != 0) {
            emitCastCircleAtlasQuad(mat, vc, new Vec3(0.0D, 0.0D, 0.36D * scale), LOCAL_FORWARD_Z, 1, 0,
                    spin * 1.70F, 0.19F * scale, hr, hg, hb, baseAlpha * 0.84F);
        }
    }

    private static void renderProjectileOrbitingFlairGlints(
            Matrix4f mat, VertexConsumer vc, float scale,
            EssenceType essence, byte archetype, int tier, int seed, float ageTicks,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        int glintCount = tier >= 7 ? 4 : (tier >= 4 ? 3 : 2);
        boolean darkBlend = SpellVfxRenderTypes.usesDarkNonAdditiveBlend(essence);
        float baseAlpha = (archetype == SpellParticleHelper.ARCHETYPE_UMBRAL_SNARE) ? 0.60F : 0.92F;
        float baseSpin = -ageTicks * 0.34F + (seed & 15) * 0.41F;

        for (int g = 0; g < glintCount; g++) {
            float ang = baseSpin + (float) (Math.PI * 2.0D * g / glintCount);
            float orbitR = (0.31F + 0.05F * (g & 1)) * scale;
            double gz = (-0.08D - 0.065D * g + 0.05D * Mth.sin(ageTicks * 0.45F + g * 1.7F)) * scale;
            Vec3 pos = new Vec3(Mth.cos(ang) * orbitR, Mth.sin(ang) * orbitR, gz);
            float glintSize = (0.076F + 0.012F * ((g + 1) & 1)) * scale
                    * (0.85F + 0.15F * Mth.sin(ageTicks * 0.65F + g * 2.1F));
            boolean bright = (g & 1) == 0;
            float mr = bright ? (darkBlend ? ar : Mth.lerp(0.55F, ar, 1.0F)) : pr;
            float mg = bright ? (darkBlend ? ag : Mth.lerp(0.55F, ag, 1.0F)) : pg;
            float mb = bright ? (darkBlend ? ab : Mth.lerp(0.55F, ab, 1.0F)) : pb;
            emitSparkFlairMote(mat, vc, pos, g & 1, 0, ageTicks * 0.30F + g, glintSize,
                    mr, mg, mb, baseAlpha);
        }
    }

    private static void emitCastCircleAtlasQuad(
            Matrix4f mat, VertexConsumer vc,
            Vec3 center, Vec3 axisNormal, int col, int row,
            float spinRad, float halfSize,
            float r, float g, float b, float a
    ) {
        float u0 = (col * 64 + 2) / 128.0F;
        float u1 = (col * 64 + 62) / 128.0F;
        float v0 = (row * 64 + 2) / 128.0F;
        float v1 = (row * 64 + 62) / 128.0F;
        emitPlanarQuadUv(mat, vc, center, axisNormal, spinRad, halfSize, u0, v0, u1, v1, r, g, b, a);
    }

    private static void emitSparkFlairMote(
            Matrix4f mat, VertexConsumer vc,
            Vec3 center, int col, int row,
            float spinRad, float halfSize,
            float r, float g, float b, float a
    ) {
        float u0 = (col * 32 + 2) / 64.0F;
        float u1 = (col * 32 + 30) / 64.0F;
        float v0 = (row * 32 + 2) / 64.0F;
        float v1 = (row * 32 + 30) / 64.0F;
        emitPlanarQuadUv(mat, vc, center, LOCAL_FORWARD_Z, spinRad, halfSize, u0, v0, u1, v1, r, g, b, a);
        Vec3 sideNormal = new Vec3(Mth.cos(spinRad * 0.5F), Mth.sin(spinRad * 0.5F), 0.0D);
        emitPlanarQuadUv(mat, vc, center, sideNormal, -spinRad * 0.75F, halfSize * 0.92F,
                u0, v0, u1, v1, r, g, b, a * 0.88F);
    }

    private static void emitPlanarQuadUv(
            Matrix4f mat, VertexConsumer vc,
            Vec3 center, Vec3 axisNormal, float spinRad, float halfSize,
            float u0, float v0, float u1, float v1,
            float r, float g, float b, float a
    ) {
        Vec3 n = axisNormal.lengthSqr() > 1.0E-6D ? axisNormal.normalize() : LOCAL_FORWARD_Z;
        Vec3 ref = Math.abs(n.y) > 0.92D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 e1 = n.cross(ref).normalize();
        Vec3 e2 = e1.cross(n).normalize();
        float cs = Mth.cos(spinRad);
        float sn = Mth.sin(spinRad);
        Vec3 uAxis = e1.scale(cs).add(e2.scale(sn)).scale(halfSize);
        Vec3 vAxis = e2.scale(cs).subtract(e1.scale(sn)).scale(halfSize);

        Vec3 p0 = center.subtract(uAxis).subtract(vAxis);
        Vec3 p1 = center.subtract(uAxis).add(vAxis);
        Vec3 p2 = center.add(uAxis).add(vAxis);
        Vec3 p3 = center.add(uAxis).subtract(vAxis);
        emitDoubleSidedQuadUv(mat, vc, p0, p1, p2, p3, u0, v0, u1, v1, r, g, b, a);
    }

    // =========================================================================
    // LOCAL 3D PRIMITIVE HELPERS
    // =========================================================================

    private static void renderElongatedBipyramid(
            Matrix4f mat,
            VertexConsumer vc,
            float waistRadius,
            float noseLength,
            float tailLength,
            int sides,
            float rollRad,
            float r, float g, float b, float a
    ) {
        HeadUvState huv = HEAD_UV.get();
        float uNose = huv.clampU ? 0.20F : (huv.uScroll - noseLength * 0.75F);
        float uWaist = huv.clampU ? 0.50F : huv.uScroll;
        float uTail = huv.clampU ? 0.80F : (huv.uScroll + tailLength * 0.75F);
        float vMid = 0.50F;
        float tv0 = huv.vMin;
        float tv1 = huv.vMax;

        Vec3 nose = new Vec3(0.0D, 0.0D, noseLength);
        Vec3 tail = new Vec3(0.0D, 0.0D, -tailLength);

        for (int i = 0; i < sides; i++) {
            float a0 = rollRad + (float) (Math.PI * 2.0D * i / sides);
            float a1 = rollRad + (float) (Math.PI * 2.0D * (i + 1) / sides);

            Vec3 w0 = new Vec3(Mth.cos(a0) * waistRadius, Mth.sin(a0) * waistRadius, 0.0D);
            Vec3 w1 = new Vec3(Mth.cos(a1) * waistRadius, Mth.sin(a1) * waistRadius, 0.0D);

            emitPerVertexDoubleSidedQuadUv(mat, vc, nose, w0, w1, nose,
                    uNose, vMid, uWaist, tv0, uWaist, tv1, uNose, vMid,
                    r, g, b, a, r, g, b, a, r, g, b, a, r, g, b, a);
            float tailA = a * 0.88F;
            emitPerVertexDoubleSidedQuadUv(mat, vc, tail, w1, w0, tail,
                    uTail, vMid, uWaist, tv1, uWaist, tv0, uTail, vMid,
                    r, g, b, tailA, r, g, b, tailA, r, g, b, tailA, r, g, b, tailA);
        }
    }

    private static void renderTransverseSpikes(
            Matrix4f mat,
            VertexConsumer vc,
            float tipLen,
            float waist,
            float roll,
            float r, float g, float b, float a
    ) {
        Vec3 rx = new Vec3(Mth.cos(roll), Mth.sin(roll), 0.0D);
        Vec3 ry = new Vec3(-Mth.sin(roll), Mth.cos(roll), 0.0D);
        Vec3 rz = new Vec3(0.0D, 0.0D, 1.0D);

        renderSpikeAlongAxis(mat, vc, rx, ry, rz, tipLen, waist, r, g, b, a);
        renderSpikeAlongAxis(mat, vc, ry, rx, rz, tipLen, waist, r, g, b, a);
    }

    private static void renderSpikeAlongAxis(
            Matrix4f mat, VertexConsumer vc,
            Vec3 mainAxis, Vec3 perpA, Vec3 perpB,
            float tipLen, float waist,
            float r, float g, float b, float a
    ) {
        HeadUvState huv = HEAD_UV.get();
        float uPos = huv.clampU ? 0.20F : (huv.uScroll - tipLen * 0.75F);
        float uMid = huv.clampU ? 0.50F : huv.uScroll;
        float uNeg = huv.clampU ? 0.80F : (huv.uScroll + tipLen * 0.75F);
        Vec3 posTip = mainAxis.scale(tipLen);
        Vec3 negTip = mainAxis.scale(-tipLen);
        Vec3[] ring = new Vec3[]{
                perpA.scale(waist),
                perpB.scale(waist),
                perpA.scale(-waist),
                perpB.scale(-waist)
        };
        for (int i = 0; i < 4; i++) {
            Vec3 w0 = ring[i];
            Vec3 w1 = ring[(i + 1) % 4];
            emitPerVertexDoubleSidedQuadUv(mat, vc, posTip, w0, w1, posTip,
                    uPos, 0.50F, uMid, huv.vMin, uMid, huv.vMax, uPos, 0.50F,
                    r, g, b, a, r, g, b, a, r, g, b, a, r, g, b, a);
            emitPerVertexDoubleSidedQuadUv(mat, vc, negTip, w1, w0, negTip,
                    uNeg, 0.50F, uMid, huv.vMax, uMid, huv.vMin, uNeg, 0.50F,
                    r, g, b, a, r, g, b, a, r, g, b, a, r, g, b, a);
        }
    }

    private static void renderLocalRing(
            Matrix4f mat, VertexConsumer vc,
            Vec3 center, Vec3 u, Vec3 v,
            float rIn, float rOut, int segs,
            float r, float g, float b, float a
    ) {
        HeadUvState huv = HEAD_UV.get();
        for (int i = 0; i < segs; i++) {
            float f0 = (float) i / segs;
            float f1 = (float) (i + 1) / segs;
            float a0 = (float) (Math.PI * 2.0D * f0);
            float a1 = (float) (Math.PI * 2.0D * f1);
            float tu0 = huv.clampU ? Mth.lerp(f0, 0.14F, 0.86F) : (huv.uScroll + f0 * 2.0F);
            float tu1 = huv.clampU ? Mth.lerp(f1, 0.14F, 0.86F) : (huv.uScroll + f1 * 2.0F);
            Vec3 d0 = u.scale(Mth.cos(a0)).add(v.scale(Mth.sin(a0)));
            Vec3 d1 = u.scale(Mth.cos(a1)).add(v.scale(Mth.sin(a1)));
            emitDoubleSidedQuadUv(mat, vc,
                    center.add(d0.scale(rIn)), center.add(d0.scale(rOut)),
                    center.add(d1.scale(rOut)), center.add(d1.scale(rIn)),
                    tu0, huv.vMin, tu1, huv.vMax,
                    r, g, b, a);
        }
    }

    private static void renderLocalSegment(
            Matrix4f mat, VertexConsumer vc,
            Vec3 p0, Vec3 p1, float halfW,
            float r, float g, float b, float a
    ) {
        HeadUvState huv = HEAD_UV.get();
        float u0 = huv.clampU ? 0.18F : (huv.uScroll - (float) p0.z * 0.75F);
        float u1 = huv.clampU ? 0.82F : (huv.uScroll - (float) p1.z * 0.75F);
        if (!huv.clampU && Math.abs(u1 - u0) < 0.25F) {
            u1 = u0 + 0.45F;
        }
        renderLocalSegmentUv(mat, vc, p0, p1, halfW, u0, 0.12F, u1, 0.88F, r, g, b, a);
    }

    private static void renderLocalSegmentUv(
            Matrix4f mat, VertexConsumer vc,
            Vec3 p0, Vec3 p1, float halfW,
            float u0, float tv0, float u1, float tv1,
            float r, float g, float b, float a
    ) {
        Vec3 span = p1.subtract(p0);
        if (span.lengthSqr() < 1.0E-6D) return;
        Vec3 fwd = span.normalize();
        Vec3 ref = Math.abs(fwd.y) > 0.92D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 right = fwd.cross(ref).normalize().scale(halfW);
        Vec3 up = right.normalize().cross(fwd).normalize().scale(halfW);

        emitDoubleSidedQuadUv(mat, vc, p0.subtract(right), p0.add(right), p1.add(right), p1.subtract(right),
                u0, tv0, u1, tv1, r, g, b, a);
        emitDoubleSidedQuadUv(mat, vc, p0.subtract(up), p0.add(up), p1.add(up), p1.subtract(up),
                u0, tv0, u1, tv1, r, g, b, a);
    }

    private static void emitDoubleSidedQuad(
            Matrix4f mat, VertexConsumer vc,
            Vec3 v0, Vec3 v1, Vec3 v2, Vec3 v3,
            float r, float g, float b, float a
    ) {
        HeadUvState huv = HEAD_UV.get();
        float u0;
        float u1;
        if (huv.clampU) {
            u0 = 0.22F;
            u1 = 0.78F;
        } else {
            u0 = huv.uScroll - (float) v0.z * 0.65F;
            u1 = huv.uScroll - (float) v2.z * 0.65F;
            if (Math.abs(u1 - u0) < 0.22F) {
                u1 = u0 + 0.45F;
            }
        }
        emitDoubleSidedQuadUv(mat, vc, v0, v1, v2, v3, u0, huv.vMin, u1, huv.vMax, r, g, b, a);
    }

    private static void emitDoubleSidedQuadUv(
            Matrix4f mat, VertexConsumer vc,
            Vec3 v0, Vec3 v1, Vec3 v2, Vec3 v3,
            float u0, float tv0, float u1, float tv1,
            float r, float g, float b, float a
    ) {
        vc.addVertex(mat, (float) v0.x, (float) v0.y, (float) v0.z)
                .setColor(r, g, b, a).setUv(u0, tv0).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
        vc.addVertex(mat, (float) v1.x, (float) v1.y, (float) v1.z)
                .setColor(r, g, b, a).setUv(u0, tv1).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
        vc.addVertex(mat, (float) v2.x, (float) v2.y, (float) v2.z)
                .setColor(r, g, b, a).setUv(u1, tv1).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
        vc.addVertex(mat, (float) v3.x, (float) v3.y, (float) v3.z)
                .setColor(r, g, b, a).setUv(u1, tv0).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);

        vc.addVertex(mat, (float) v3.x, (float) v3.y, (float) v3.z)
                .setColor(r, g, b, a).setUv(u1, tv0).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
        vc.addVertex(mat, (float) v2.x, (float) v2.y, (float) v2.z)
                .setColor(r, g, b, a).setUv(u1, tv1).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
        vc.addVertex(mat, (float) v1.x, (float) v1.y, (float) v1.z)
                .setColor(r, g, b, a).setUv(u0, tv1).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
        vc.addVertex(mat, (float) v0.x, (float) v0.y, (float) v0.z)
                .setColor(r, g, b, a).setUv(u0, tv0).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
    }

    private static void emitGradientDoubleSidedQuad(
            Matrix4f mat, VertexConsumer vc,
            Vec3 v0, Vec3 v1, Vec3 v2, Vec3 v3,
            float r0, float g0, float b0, float a0,
            float r1, float g1, float b1, float a1
    ) {
        HeadUvState huv = HEAD_UV.get();
        float u0;
        float u1;
        if (huv.clampU) {
            u0 = 0.22F;
            u1 = 0.78F;
        } else {
            u0 = huv.uScroll - (float) v0.z * 0.65F;
            u1 = huv.uScroll - (float) v2.z * 0.65F;
            if (Math.abs(u1 - u0) < 0.22F) {
                u1 = u0 + 0.45F;
            }
        }
        emitGradientDoubleSidedQuadUv(mat, vc, v0, v1, v2, v3,
                u0, huv.vMin, u1, huv.vMax,
                r0, g0, b0, a0, r1, g1, b1, a1);
    }

    private static void emitGradientDoubleSidedQuadUv(
            Matrix4f mat, VertexConsumer vc,
            Vec3 v0, Vec3 v1, Vec3 v2, Vec3 v3,
            float u0, float tv0, float u1, float tv1,
            float r0, float g0, float b0, float a0,
            float r1, float g1, float b1, float a1
    ) {
        vc.addVertex(mat, (float) v0.x, (float) v0.y, (float) v0.z)
                .setColor(r0, g0, b0, a0).setUv(u0, tv0).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
        vc.addVertex(mat, (float) v1.x, (float) v1.y, (float) v1.z)
                .setColor(r0, g0, b0, a0).setUv(u0, tv1).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
        vc.addVertex(mat, (float) v2.x, (float) v2.y, (float) v2.z)
                .setColor(r1, g1, b1, a1).setUv(u1, tv1).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
        vc.addVertex(mat, (float) v3.x, (float) v3.y, (float) v3.z)
                .setColor(r1, g1, b1, a1).setUv(u1, tv0).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);

        vc.addVertex(mat, (float) v3.x, (float) v3.y, (float) v3.z)
                .setColor(r1, g1, b1, a1).setUv(u1, tv0).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
        vc.addVertex(mat, (float) v2.x, (float) v2.y, (float) v2.z)
                .setColor(r1, g1, b1, a1).setUv(u1, tv1).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
        vc.addVertex(mat, (float) v1.x, (float) v1.y, (float) v1.z)
                .setColor(r0, g0, b0, a0).setUv(u0, tv1).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
        vc.addVertex(mat, (float) v0.x, (float) v0.y, (float) v0.z)
                .setColor(r0, g0, b0, a0).setUv(u0, tv0).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
    }

    private static void emitPerVertexDoubleSidedQuadUv(
            Matrix4f mat, VertexConsumer vc,
            Vec3 v0, Vec3 v1, Vec3 v2, Vec3 v3,
            float u0, float tv0, float u1, float tv1, float u2, float tv2, float u3, float tv3,
            float r0, float g0, float b0, float a0,
            float r1, float g1, float b1, float a1,
            float r2, float g2, float b2, float a2,
            float r3, float g3, float b3, float a3
    ) {
        vc.addVertex(mat, (float) v0.x, (float) v0.y, (float) v0.z)
                .setColor(r0, g0, b0, a0).setUv(u0, tv0).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
        vc.addVertex(mat, (float) v1.x, (float) v1.y, (float) v1.z)
                .setColor(r1, g1, b1, a1).setUv(u1, tv1).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
        vc.addVertex(mat, (float) v2.x, (float) v2.y, (float) v2.z)
                .setColor(r2, g2, b2, a2).setUv(u2, tv2).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
        vc.addVertex(mat, (float) v3.x, (float) v3.y, (float) v3.z)
                .setColor(r3, g3, b3, a3).setUv(u3, tv3).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);

        vc.addVertex(mat, (float) v3.x, (float) v3.y, (float) v3.z)
                .setColor(r3, g3, b3, a3).setUv(u3, tv3).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
        vc.addVertex(mat, (float) v2.x, (float) v2.y, (float) v2.z)
                .setColor(r2, g2, b2, a2).setUv(u2, tv2).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
        vc.addVertex(mat, (float) v1.x, (float) v1.y, (float) v1.z)
                .setColor(r1, g1, b1, a1).setUv(u1, tv1).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
        vc.addVertex(mat, (float) v0.x, (float) v0.y, (float) v0.z)
                .setColor(r0, g0, b0, a0).setUv(u0, tv0).setOverlay(NO_OVERLAY).setLight(FULL_LIGHT).setNormal(0.0F, 1.0F, 0.0F);
    }

    // =========================================================================
    // ARCHETYPE 25: HARDENED FROST-RESIN SPIKE (TAIGA #19 — #1A5923 / #98DCF2)
    // =========================================================================

    private static void renderFrostResinSpike(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float spin = age * 0.28F + (seed & 0xFF) * 0.05F;
        // 1. Sub-zero dark coniferous evergreen resin core lance (#1A5923) + golden-amber sap vein
        renderElongatedBipyramid(mat, vc, 0.13F * scale, 0.88F * scale, 0.42F * scale, 6, spin,
                0.102F, 0.349F, 0.137F, 0.96F);
        renderElongatedBipyramid(mat, vc, 0.065F * scale, 0.72F * scale, 0.30F * scale, 4, -spin * 1.4F,
                0.86F, 0.64F, 0.24F, 0.92F);

        // 2. Translucent razor-faceted #98DCF2 Frost-Cyan outer ice jacket
        renderElongatedBipyramid(mat, vc, 0.19F * scale, 1.02F * scale, 0.50F * scale, 6, spin + 0.52F,
                0.596F, 0.863F, 0.949F, 0.62F);

        // 3. Eight backwards-swept frosted evergreen pine-needle barbs for pinning targets
        for (int b = 0; b < 8; b++) {
            float bAng = spin + (float) (Math.PI * 2.0D * b / 8.0D);
            double zRoot = ((b % 2 == 0) ? 0.24D : -0.06D) * scale;
            Vec3 root = new Vec3(Mth.cos(bAng) * 0.14D * scale, Mth.sin(bAng) * 0.14D * scale, zRoot);
            Vec3 tip = new Vec3(Mth.cos(bAng) * 0.36D * scale, Mth.sin(bAng) * 0.36D * scale, zRoot - 0.28D * scale);
            boolean frostTip = (b % 2 == 0);
            renderLocalSegment(mat, vc, root, tip, 0.028F * scale,
                    frostTip ? 0.596F : 0.102F,
                    frostTip ? 0.863F : 0.349F,
                    frostTip ? 0.949F : 0.137F,
                    0.94F);
        }

        // 4. Dual counter-spiraling pine-sap & frost-rime wake tendrils
        for (int s = 0; s < 2; s++) {
            float off = s * (float) Math.PI;
            for (int seg = 0; seg < 8; seg++) {
                float t0 = seg / 8.0F;
                float t1 = (seg + 1) / 8.0F;
                float a0 = -spin * 1.6F + off + t0 * 4.4F;
                float a1 = -spin * 1.6F + off + t1 * 4.4F;
                float r0 = (0.14F + 0.10F * t0) * scale * (1.0F - t0 * 0.45F);
                float r1 = (0.14F + 0.10F * t1) * scale * (1.0F - t1 * 0.45F);
                Vec3 p0 = new Vec3(Mth.cos(a0) * r0, Mth.sin(a0) * r0, (-0.28D - 0.65D * t0) * scale);
                Vec3 p1 = new Vec3(Mth.cos(a1) * r1, Mth.sin(a1) * r1, (-0.28D - 0.65D * t1) * scale);
                renderLocalSegment(mat, vc, p0, p1, 0.020F * scale * (1.0F - t0 * 0.5F),
                        (s == 0) ? 0.596F : 0.102F,
                        (s == 0) ? 0.863F : 0.349F,
                        (s == 0) ? 0.949F : 0.137F,
                        0.85F * (1.0F - t0 * 0.72F));
            }
        }
    }

    // =========================================================================
    // ARCHETYPE 26: MIRACLE DESERT BLOOM SEED (OASIS #20 — #1A5923 / #C2B28F)
    // =========================================================================

    private static void renderOasisSucculentSeed(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float spin = age * 0.24F + (seed & 0xFF) * 0.04F;
        // 1. Sparkling springwater core heart + plump 6-ribbed #1A5923 succulent seed bulb
        renderUndulatingFluidSphere(mat, vc, Vec3.ZERO, 0.14F * scale, 1.35F, 5, 10, age * 0.35F, 0.06F,
                0.220F, 0.780F, 0.960F, 0.95F);
        renderElongatedBipyramid(mat, vc, 0.23F * scale, 0.56F * scale, 0.42F * scale, 6, spin,
                0.102F, 0.349F, 0.137F, 0.88F);

        // 2. Six unfurling #C2B28F sunlit desert-blossom petals & golden cactus spines around the nose
        for (int p = 0; p < 6; p++) {
            float pAng = spin * 0.85F + (float) (Math.PI * 2.0D * p / 6.0D);
            Vec3 baseA = new Vec3(Mth.cos(pAng - 0.22F) * 0.14D * scale, Mth.sin(pAng - 0.22F) * 0.14D * scale, 0.16D * scale);
            Vec3 baseB = new Vec3(Mth.cos(pAng + 0.22F) * 0.14D * scale, Mth.sin(pAng + 0.22F) * 0.14D * scale, 0.16D * scale);
            Vec3 petalTip = new Vec3(Mth.cos(pAng) * 0.38D * scale, Mth.sin(pAng) * 0.38D * scale, 0.38D * scale);
            emitGradientDoubleSidedQuad(mat, vc, baseA, baseB, petalTip, petalTip,
                    0.761F, 0.698F, 0.561F, 0.96F,
                    0.980F, 0.880F, 0.620F, 0.94F);
        }

        // 3. Equatorial springwater halo ring + trailing water/pollen spirals
        Vec3 rx = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 ry = new Vec3(0.0D, 1.0D, 0.0D);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, 0.04D * scale), rx, ry,
                0.24F * scale, 0.30F * scale, 16, 0.220F, 0.780F, 0.960F, 0.78F);

        for (int s = 0; s < 2; s++) {
            float off = s * (float) Math.PI;
            for (int seg = 0; seg < 8; seg++) {
                float t0 = seg / 8.0F;
                float t1 = (seg + 1) / 8.0F;
                float a0 = -spin * 1.5F + off + t0 * 4.6F;
                float a1 = -spin * 1.5F + off + t1 * 4.6F;
                float r0 = (0.15F + 0.10F * t0) * scale * (1.0F - t0 * 0.45F);
                float r1 = (0.15F + 0.10F * t1) * scale * (1.0F - t1 * 0.45F);
                Vec3 p0 = new Vec3(Mth.cos(a0) * r0, Mth.sin(a0) * r0, (-0.24D - 0.62D * t0) * scale);
                Vec3 p1 = new Vec3(Mth.cos(a1) * r1, Mth.sin(a1) * r1, (-0.24D - 0.62D * t1) * scale);
                renderLocalSegment(mat, vc, p0, p1, 0.020F * scale * (1.0F - t0 * 0.5F),
                        (s == 0) ? 0.761F : 0.220F,
                        (s == 0) ? 0.698F : 0.780F,
                        (s == 0) ? 0.561F : 0.960F,
                        0.86F * (1.0F - t0 * 0.72F));
            }
        }
    }

    // =========================================================================
    // ARCHETYPE 27: SPIRALING VITALITY HELIX (VITAE #21 — #FF6B9D / #FFD1E3)
    // =========================================================================

    private static void renderVitaeDoubleHelix(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float spin = age * 0.34F + (seed & 0xFF) * 0.05F;
        float heartbeat = 0.88F + 0.16F * Mth.abs(Mth.sin(age * 0.30F));

        // 1. Pulsating #FF6B9D / #FFD1E3 anatomical heart-orb core!
        renderElongatedBipyramid(mat, vc, 0.13F * scale * heartbeat, 0.34F * scale * heartbeat, 0.26F * scale * heartbeat,
                8, spin, 1.000F, 0.820F, 0.890F, 0.96F);
        renderElongatedBipyramid(mat, vc, 0.19F * scale * heartbeat, 0.44F * scale * heartbeat, 0.34F * scale * heartbeat,
                8, -spin * 0.6F, 1.000F, 0.420F, 0.616F, 0.78F);

        // 2. Intertwined 3D DNA Double-Helix strands (#FF6B9D vibrant rose + #FFD1E3 pearl blush) + glowing base-pair rungs!
        int steps = 12;
        for (int i = 0; i < steps; i++) {
            float t0 = i / (float) steps;
            float t1 = (i + 1) / (float) steps;
            double z0 = (0.48D - 1.24D * t0) * scale;
            double z1 = (0.48D - 1.24D * t1) * scale;
            float r0 = (0.22F * Mth.sin(t0 * (float) Math.PI * 0.92F + 0.12F) + 0.05F) * scale;
            float r1 = (0.22F * Mth.sin(t1 * (float) Math.PI * 0.92F + 0.12F) + 0.05F) * scale;
            float a0 = -spin * 1.65F + t0 * 6.8F;
            float a1 = -spin * 1.65F + t1 * 6.8F;

            Vec3 s1a = new Vec3(Mth.cos(a0) * r0, Mth.sin(a0) * r0, z0);
            Vec3 s1b = new Vec3(Mth.cos(a1) * r1, Mth.sin(a1) * r1, z1);
            Vec3 s2a = new Vec3(-Mth.cos(a0) * r0, -Mth.sin(a0) * r0, z0);
            Vec3 s2b = new Vec3(-Mth.cos(a1) * r1, -Mth.sin(a1) * r1, z1);

            float fade = 1.0F - t0 * 0.45F;
            renderLocalSegment(mat, vc, s1a, s1b, 0.028F * scale, 1.000F, 0.420F, 0.616F, 0.95F * fade);
            renderLocalSegment(mat, vc, s2a, s2b, 0.026F * scale, 1.000F, 0.820F, 0.890F, 0.92F * fade);

            // Base-pair cellular rung bridging the two helix strands!
            if (i % 2 == 1) {
                renderLocalSegment(mat, vc, s1a, s2a, 0.016F * scale, 1.000F, 0.920F, 0.960F, 0.88F * fade);
            }
        }

        // 3. Forward cellular pulse halo ring
        Vec3 rx = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 ry = new Vec3(0.0D, 1.0D, 0.0D);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, 0.12D * scale), rx, ry,
                0.22F * scale * heartbeat, 0.28F * scale * heartbeat, 18, 1.000F, 0.420F, 0.616F, 0.84F);
    }

    // =========================================================================
    // BLOOD #22: SANGUINE COAGULATION NEEDLE (#8A0303 / #FF384C)
    // =========================================================================

    private static void renderSanguineCoagulationNeedle(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float spin = age * 0.42F + (seed & 0xFF) * 0.06F;

        // 1. Razor-sharp elongated hardened #8A0303 crimson blood needle + incandescent arterial scarlet core!
        renderElongatedBipyramid(mat, vc, 0.075F * scale, 0.96F * scale, 0.62F * scale,
                6, spin * 0.5F, 1.000F, 0.220F, 0.298F, 0.98F);
        renderElongatedBipyramid(mat, vc, 0.135F * scale, 0.88F * scale, 0.54F * scale,
                6, spin, 0.541F, 0.012F, 0.012F, 0.94F);

        // 2. Four swept serrated coagulation barbs swept backward behind the needle tip!
        for (int b = 0; b < 4; b++) {
            float bAng = spin + (float) (Math.PI * 0.5D * b);
            Vec3 noseAnchor = new Vec3(Mth.cos(bAng) * 0.055D * scale, Mth.sin(bAng) * 0.055D * scale, 0.34D * scale);
            Vec3 midSpine = new Vec3(Mth.cos(bAng) * 0.10D * scale, Mth.sin(bAng) * 0.10D * scale, 0.02D * scale);
            Vec3 barbTip = new Vec3(Mth.cos(bAng) * 0.30D * scale, Mth.sin(bAng) * 0.30D * scale, -0.34D * scale);
            emitGradientDoubleSidedQuad(mat, vc, noseAnchor, midSpine, barbTip, barbTip,
                    0.541F, 0.012F, 0.012F, 0.96F,
                    0.940F, 0.140F, 0.200F, 0.92F);
        }

        // 3. Two writhing capillary blood tendrils spiraling along the needle wake
        for (int s = 0; s < 2; s++) {
            float off = s * (float) Math.PI;
            for (int seg = 0; seg < 8; seg++) {
                float t0 = seg / 8.0F;
                float t1 = (seg + 1) / 8.0F;
                float a0 = -spin * 1.8F + off + t0 * 5.2F;
                float a1 = -spin * 1.8F + off + t1 * 5.2F;
                float r0 = (0.14F + 0.08F * t0) * scale * (1.0F - t0 * 0.45F);
                float r1 = (0.14F + 0.08F * t1) * scale * (1.0F - t1 * 0.45F);
                Vec3 p0 = new Vec3(Mth.cos(a0) * r0, Mth.sin(a0) * r0, (0.12D - 0.86D * t0) * scale);
                Vec3 p1 = new Vec3(Mth.cos(a1) * r1, Mth.sin(a1) * r1, (0.12D - 0.86D * t1) * scale);
                boolean bright = (s == 1);
                renderLocalSegment(mat, vc, p0, p1, 0.022F * scale * (1.0F - t0 * 0.4F),
                        bright ? 1.000F : 0.541F,
                        bright ? 0.220F : 0.012F,
                        bright ? 0.298F : 0.012F,
                        0.90F * (1.0F - t0 * 0.65F));
            }
        }
    }

    // =========================================================================
    // AURA #23: SPIRITUAL GALE LANCE CHAKRA LOTUS COLLAR (#FF6B9D / #A88654)
    // =========================================================================

    private static void renderSpiritualGaleLotusCollar(Matrix4f mat, VertexConsumer vc, float scale, float age) {
        float spin = age * 0.48F;
        Vec3 rx = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 ry = new Vec3(0.0D, 1.0D, 0.0D);
        // 8-petal dual-tone #FF6B9D / #A88654 chakra lotus mandala spinning around the compressed pranic wind lance!
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, 0.16D * scale), rx, ry,
                0.24F * scale, 0.31F * scale, 18, 0.839F, 0.706F, 0.471F, 0.90F);
        for (int p = 0; p < 8; p++) {
            float pAng = -spin + (float) (Math.PI * 2.0D * p / 8.0D);
            Vec3 baseL = new Vec3(Mth.cos(pAng - 0.18F) * 0.22D * scale, Mth.sin(pAng - 0.18F) * 0.22D * scale, 0.18D * scale);
            Vec3 baseR = new Vec3(Mth.cos(pAng + 0.18F) * 0.22D * scale, Mth.sin(pAng + 0.18F) * 0.22D * scale, 0.18D * scale);
            Vec3 tip = new Vec3(Mth.cos(pAng) * 0.44D * scale, Mth.sin(pAng) * 0.44D * scale, 0.04D * scale);
            boolean pink = (p % 2 == 0);
            emitDoubleSidedQuad(mat, vc, baseL, baseR, tip, tip,
                    pink ? 1.000F : 0.839F,
                    pink ? 0.420F : 0.706F,
                    pink ? 0.616F : 0.471F,
                    0.92F);
        }
    }

    // =========================================================================
    // ARCHETYPE 28: AMBER STASIS BUBBLE ORB (#FF6B9D / #773214 / #F29B2E)
    // =========================================================================

    private static void renderAmberStasisBubbleOrb(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float spin = age * 0.28F + (seed & 0xFF) * 0.04F;
        float pulse = 0.92F + 0.08F * Mth.sin(age * 0.24F);
        Vec3 center = Vec3.ZERO;

        // 1. Suspended #FF6B9D living-pink vital crystal heart & #773214 deep earth amber facets preserved inside the resin!
        renderOctahedronAt(mat, vc, center, 0.16F * scale * pulse, 0.24F * scale * pulse, spin * 0.85F,
                1.000F, 0.420F, 0.616F, 0.98F);
        renderElongatedBipyramid(mat, vc, 0.11F * scale, 0.30F * scale, 0.26F * scale, 6, -spin * 0.55F,
                0.467F, 0.196F, 0.078F, 0.94F);

        // 2. 4 suspended prehistoric crystal inclusions floating inside the golden sap sphere
        for (int g = 0; g < 4; g++) {
            float gAng = spin * 0.70F + (float) (Math.PI * 0.5D * g);
            double gz = ((g % 2 == 0) ? 0.10D : -0.10D) * scale;
            Vec3 gemPos = new Vec3(Mth.cos(gAng) * 0.20D * scale, Mth.sin(gAng) * 0.20D * scale, gz);
            boolean rose = (g % 2 == 0);
            renderOctahedronAt(mat, vc, gemPos, 0.055F * scale, 0.072F * scale, gAng,
                    rose ? 1.000F : 0.467F,
                    rose ? 0.420F : 0.196F,
                    rose ? 0.616F : 0.078F,
                    0.95F);
        }

        // 3. Aerodynamic sphere of viscous translucent golden resin (#F29B2E) & deep amber sheen
        renderUndulatingFluidSphere(mat, vc, center, 0.33F * scale, 1.18F,
                8, 14, age * 0.22F, 0.06F,
                0.949F, 0.608F, 0.180F, 0.56F);
        renderUndulatingFluidSphere(mat, vc, center, 0.38F * scale, 1.24F,
                7, 12, -age * 0.16F, 0.05F,
                pr, pg, pb, 0.28F);

        // 4. Viscous golden-brown #773214 / #FF6B9D surface-tension equatorial bands
        Vec3 rx = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 ry = new Vec3(0.0D, 1.0D, 0.0D);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, 0.04D * scale), rx, ry,
                0.34F * scale, 0.40F * scale, 18, 0.467F, 0.196F, 0.078F, 0.84F);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, -0.10D * scale), rx, ry,
                0.28F * scale, 0.33F * scale, 16, ar, ag, ab, 0.80F);
    }

    private static void renderOctahedronAt(
            Matrix4f mat, VertexConsumer vc, Vec3 c,
            float rXY, float rZ, float rot,
            float r, float g, float b, float a
    ) {
        HeadUvState huv = HEAD_UV.get();
        float u0 = huv.clampU ? 0.22F : (huv.uScroll - (float) (c.z + rZ) * 0.75F);
        float u1 = huv.clampU ? 0.78F : (huv.uScroll - (float) (c.z - rZ) * 0.75F);
        renderOctahedronAtUv(mat, vc, c, rXY, rZ, rot, u0, huv.vMin, u1, huv.vMax, r, g, b, a);
    }

    private static void renderOctahedronAtUv(
            Matrix4f mat, VertexConsumer vc, Vec3 c,
            float rXY, float rZ, float rot,
            float u0, float tv0, float u1, float tv1,
            float r, float g, float b, float a
    ) {
        float uMid = (u0 + u1) * 0.5F;
        float vMid = (tv0 + tv1) * 0.5F;
        Vec3 front = c.add(0.0D, 0.0D, rZ);
        Vec3 back = c.add(0.0D, 0.0D, -rZ);
        float br = r * 0.88F;
        float bg = g * 0.88F;
        float bb = b * 0.88F;
        for (int i = 0; i < 4; i++) {
            float a0 = rot + (float) (Math.PI * 0.5D * i);
            float a1 = rot + (float) (Math.PI * 0.5D * (i + 1));
            Vec3 p0 = c.add(Mth.cos(a0) * rXY, Mth.sin(a0) * rXY, 0.0D);
            Vec3 p1 = c.add(Mth.cos(a1) * rXY, Mth.sin(a1) * rXY, 0.0D);
            emitPerVertexDoubleSidedQuadUv(mat, vc, front, p0, p1, front,
                    u0, vMid, uMid, tv0, uMid, tv1, u0, vMid,
                    r, g, b, a, r, g, b, a, r, g, b, a, r, g, b, a);
            emitPerVertexDoubleSidedQuadUv(mat, vc, back, p1, p0, back,
                    u1, vMid, uMid, tv1, uMid, tv0, u1, vMid,
                    br, bg, bb, a, br, bg, bb, a, br, bg, bb, a, br, bg, bb, a);
        }
    }

    // =========================================================================
    // ARCHETYPE 29: PENUMBRA CRESCENT SCYTHE (#FFEA78 / #211A21)
    // =========================================================================

    private static void renderPenumbraCrescentScythe(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float spin = age * 0.82F + (seed & 0xFF) * 0.05F;
        // 1. Pitch-black #211A21 eclipse singularity eye encircled by blazing #FFEA78 coronal gold!
        renderOctahedronAt(mat, vc, Vec3.ZERO, 0.16F * scale, 0.12F * scale, -spin * 0.5F,
                0.085F, 0.065F, 0.090F, 0.98F);
        Vec3 planeU = new Vec3(1.0D, 0.18D, 0.0D).normalize();
        Vec3 planeV = new Vec3(0.0D, 0.18D, 1.0D).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, planeU, planeV,
                0.18F * scale, 0.25F * scale, 20, 1.000F, 0.918F, 0.471F, 0.96F);

        // 2. Spinning 3D Crescent Scythe of fused shadow (#211A21) & blazing coronal gold (#FFEA78) edge!
        int segs = 16;
        float arcSpan = 4.05F; // ~232-degree wide reaper crescent
        float outerR = 0.62F * scale;
        for (int i = 0; i < segs; i++) {
            float t0 = i / (float) segs;
            float t1 = (i + 1) / (float) segs;
            float prof0 = Mth.sin(t0 * (float) Math.PI);
            float prof1 = Mth.sin(t1 * (float) Math.PI);
            float a0 = spin + (t0 - 0.5F) * arcSpan;
            float a1 = spin + (t1 - 0.5F) * arcSpan;

            double rOut0 = outerR * (0.78D + 0.22D * prof0);
            double rOut1 = outerR * (0.78D + 0.22D * prof1);
            double rMid0 = rOut0 - (0.11D * scale * prof0);
            double rMid1 = rOut1 - (0.11D * scale * prof1);
            double rIn0 = rOut0 - (0.28D * scale * prof0);
            double rIn1 = rOut1 - (0.28D * scale * prof1);

            Vec3 out0 = planeU.scale(Mth.cos(a0) * rOut0).add(planeV.scale(Mth.sin(a0) * rOut0));
            Vec3 out1 = planeU.scale(Mth.cos(a1) * rOut1).add(planeV.scale(Mth.sin(a1) * rOut1));
            Vec3 mid0 = planeU.scale(Mth.cos(a0) * rMid0).add(planeV.scale(Mth.sin(a0) * rMid0));
            Vec3 mid1 = planeU.scale(Mth.cos(a1) * rMid1).add(planeV.scale(Mth.sin(a1) * rMid1));
            Vec3 in0 = planeU.scale(Mth.cos(a0) * rIn0).add(planeV.scale(Mth.sin(a0) * rIn0));
            Vec3 in1 = planeU.scale(Mth.cos(a1) * rIn1).add(planeV.scale(Mth.sin(a1) * rIn1));

            // Inner abyssal void-black (#211A21) scythe body
            emitDoubleSidedQuad(mat, vc, in0, mid0, mid1, in1, 0.129F, 0.102F, 0.129F, 0.96F);
            // Razor blazing coronal gold (#FFEA78) outer cutting edge!
            emitGradientDoubleSidedQuad(mat, vc, mid0, out0, out1, mid1,
                    1.000F, 0.918F, 0.471F, 0.95F,
                    1.000F, 0.985F, 0.860F, 0.99F);
        }
    }

    // =========================================================================
    // ARCHETYPE 30: CONTAGIOUS NECRO-SPORE POD (#4D6453 / #34CC48)
    // =========================================================================

    private static void renderNecroSporePod(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float spin = age * 0.32F + (seed & 0xFF) * 0.05F;
        float pulse = 0.88F + 0.14F * Mth.sin(age * 0.34F);

        // 1. Pulsating #34CC48 necrotic mold heart encased in #4D6453 rotting tombstone-bark bulb!
        renderUndulatingFluidSphere(mat, vc, Vec3.ZERO, 0.24F * scale * pulse, 1.15F,
                7, 12, age * 0.28F, 0.10F,
                0.204F, 0.800F, 0.282F, 0.92F);
        renderUndulatingFluidSphere(mat, vc, Vec3.ZERO, 0.31F * scale, 1.22F,
                6, 10, -age * 0.20F, 0.09F,
                0.302F, 0.392F, 0.325F, 0.68F);

        // 2. 6 bleached skeletal bone-thorns (#E6DFCF) & rotting vine ribs jutting from the pod!
        for (int t = 0; t < 6; t++) {
            float tAng = spin + (float) (Math.PI * 2.0D * t / 6.0D);
            double zOff = ((t % 2 == 0) ? 0.10D : -0.10D) * scale;
            Vec3 root = new Vec3(Mth.cos(tAng) * 0.22D * scale, Mth.sin(tAng) * 0.22D * scale, zOff);
            Vec3 tip = new Vec3(Mth.cos(tAng) * 0.46D * scale, Mth.sin(tAng) * 0.46D * scale, zOff - 0.14D * scale);
            boolean bone = (t % 2 == 0);
            renderLocalSegment(mat, vc, root, tip, 0.032F * scale,
                    bone ? 0.902F : 0.204F,
                    bone ? 0.875F : 0.800F,
                    bone ? 0.812F : 0.282F,
                    0.96F);
        }
    }

    // =========================================================================
    // ARCHETYPE 31: CELESTIAL COMET MISSILE (#41304E / #FFE600)
    // =========================================================================

    private static void renderCelestialCometMissile(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed,
            float pr, float pg, float pb, float ar, float ag, float ab
    ) {
        float spin = age * 0.36F + (seed & 0xFF) * 0.05F;
        float pulse = 0.90F + 0.12F * Mth.sin(age * 0.42F);

        // 1. Incandescent #FFE600 pulsar core encased inside a faceted #41304E cosmic star-matter comet head!
        renderElongatedBipyramid(mat, vc, 0.16F * scale * pulse, 0.16F * scale * pulse, 0.28F * scale * pulse,
                8, spin, 1.000F, 0.902F, 0.000F, 0.98F);
        renderElongatedBipyramid(mat, vc, 0.26F * scale, 0.26F * scale, 0.42F * scale,
                8, -spin * 0.65F, 0.255F, 0.188F, 0.306F, 0.84F);

        // 2. Twin gyroscopic pulsar rings (#FFE600 & #41304E)
        Vec3 r1u = new Vec3(Mth.cos(spin), 0.35D, Mth.sin(spin)).normalize();
        Vec3 r1v = new Vec3(-Mth.sin(spin), 0.85D, Mth.cos(spin)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, r1u, r1v, 0.28F * scale, 0.36F * scale, 20,
                1.000F, 0.902F, 0.000F, 0.94F);
        Vec3 r2u = new Vec3(Mth.cos(-spin * 0.8F), -0.40D, Mth.sin(-spin * 0.8F)).normalize();
        Vec3 r2v = new Vec3(-Mth.sin(-spin * 0.8F), 0.80D, Mth.cos(-spin * 0.8F)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, r2u, r2v, 0.32F * scale, 0.40F * scale, 20,
                0.255F, 0.188F, 0.306F, 0.88F);

        // 3. Blazing dual-ribbon cosmic comet tail streaming behind the nucleus (-Z) + crackling #FFE600 lightning arcs!
        for (int t = 0; t < 4; t++) {
            float tAng = spin * 0.7F + (float) (Math.PI * 0.5D * t);
            Vec3 head0 = new Vec3(Mth.cos(tAng) * 0.18D * scale, Mth.sin(tAng) * 0.18D * scale, -0.05D * scale);
            Vec3 head1 = new Vec3(Mth.cos(tAng + 0.45F) * 0.18D * scale, Mth.sin(tAng + 0.45F) * 0.18D * scale, -0.05D * scale);
            Vec3 tail0 = new Vec3(Mth.cos(tAng - 0.35F) * 0.05D * scale, Mth.sin(tAng - 0.35F) * 0.05D * scale, -1.15D * scale);
            Vec3 tail1 = new Vec3(Mth.cos(tAng + 0.10F) * 0.05D * scale, Mth.sin(tAng + 0.10F) * 0.05D * scale, -1.15D * scale);
            boolean gold = (t % 2 == 0);
            emitGradientDoubleSidedQuad(mat, vc, head0, head1, tail1, tail0,
                    gold ? 1.000F : 0.255F, gold ? 0.902F : 0.188F, gold ? 0.000F : 0.306F, 0.92F,
                    gold ? 1.000F : 0.255F, gold ? 0.902F : 0.188F, gold ? 0.000F : 0.306F, 0.04F);
        }
        for (int a = 0; a < 4; a++) {
            float aAng = -spin * 1.3F + (float) (Math.PI * 0.5D * a);
            Vec3 p0 = new Vec3(Mth.cos(aAng) * 0.24D * scale, Mth.sin(aAng) * 0.24D * scale, 0.10D * scale);
            Vec3 p1 = new Vec3(Mth.cos(aAng + 0.8F) * 0.38D * scale, Mth.sin(aAng + 0.8F) * 0.38D * scale, -0.45D * scale);
            renderLocalSegment(mat, vc, p0, p1, 0.028F * scale, 1.000F, 0.902F, 0.000F, 0.96F);
        }
    }

    // =========================================================================
    // ARCHETYPE 32: SCREAMING SOULFLAME SKULL (#1DF0E5 / #0D6469)
    // =========================================================================

    private static void renderSoulflameSkullMissile(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float pulse = 0.93F + 0.09F * Mth.sin(age * 0.36F + seed);
        float s = scale * pulse;
        Vec3 right = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 up = new Vec3(0.0D, 1.0D, 0.0D);

        // 1. Sculpted Phantasmal Cranium Dome (#1DF0E5 cyan soulfire brow + #0D6469 soul-ember teal occiput)
        for (int i = 0; i < 6; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / 6.0D);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / 6.0D);
            Vec3 w0 = new Vec3(Mth.cos(a0) * 0.26D * s, 0.06D * s + Mth.sin(a0) * 0.22D * s, 0.05D * s);
            Vec3 w1 = new Vec3(Mth.cos(a1) * 0.26D * s, 0.06D * s + Mth.sin(a1) * 0.22D * s, 0.05D * s);
            Vec3 brow = new Vec3(0.0D, 0.11D * s, 0.32D * s);
            Vec3 occiput = new Vec3(0.0D, 0.05D * s, -0.26D * s);
            emitDoubleSidedQuad(mat, vc, brow, w0, w1, brow, 0.114F, 0.941F, 0.898F, 0.92F);
            emitDoubleSidedQuad(mat, vc, occiput, w1, w0, occiput, 0.051F, 0.392F, 0.412F, 0.88F);
        }

        // 2. Twin Shrieking White-Cyan Eye Sockets & Wide-Open Screaming Mandible Jaw!
        for (int side = -1; side <= 1; side += 2) {
            Vec3 eyePos = new Vec3(side * 0.11D * s, 0.07D * s, 0.28D * s);
            Vec3 eyeU = right.add(new Vec3(0.0D, 0.0D, -side * 0.28D)).normalize();
            renderLocalRing(mat, vc, eyePos, eyeU, up, 0.0F, 0.058F * s, 8, 0.88F, 1.00F, 0.99F, 0.99F);
        }
        double screamDrop = (0.065D + 0.038D * Math.abs(Mth.sin(age * 0.42F + seed))) * s;
        Vec3 hingeL = new Vec3(-0.16D * s, -0.04D * s, 0.06D * s);
        Vec3 hingeR = new Vec3(0.16D * s, -0.04D * s, 0.06D * s);
        Vec3 chin = new Vec3(0.0D, -0.10D * s - screamDrop, 0.29D * s);
        renderLocalSegment(mat, vc, hingeL, chin, 0.038F * s, 0.114F, 0.941F, 0.898F, 0.96F);
        renderLocalSegment(mat, vc, hingeR, chin, 0.038F * s, 0.114F, 0.941F, 0.898F, 0.96F);

        // 3. Roaring 4-ribbon cyan soulfire comet tail streaming behind the screaming skull!
        float spin = age * 0.34F;
        for (int f = 0; f < 4; f++) {
            float fAng = spin + (float) (Math.PI * 0.5D * f);
            Vec3 h0 = new Vec3(Mth.cos(fAng) * 0.22D * s, Mth.sin(fAng) * 0.22D * s, -0.04D * s);
            Vec3 h1 = new Vec3(Mth.cos(fAng + 0.55F) * 0.22D * s, Mth.sin(fAng + 0.55F) * 0.22D * s, -0.04D * s);
            Vec3 t0 = new Vec3(Mth.cos(fAng - 0.30F) * 0.06D * s, Mth.sin(fAng - 0.30F) * 0.06D * s, -1.10D * s);
            Vec3 t1 = new Vec3(Mth.cos(fAng + 0.15F) * 0.06D * s, Mth.sin(fAng + 0.15F) * 0.06D * s, -1.10D * s);
            boolean bright = (f % 2 == 0);
            emitGradientDoubleSidedQuad(mat, vc, h0, h1, t1, t0,
                    bright ? 0.114F : 0.051F, bright ? 0.941F : 0.392F, bright ? 0.898F : 0.412F, 0.90F,
                    0.051F, 0.392F, 0.412F, 0.04F);
        }
    }

    // =========================================================================
    // ARCHETYPE 33: SCALDING STEAM-BURST GEYSER ORB (#E0F7FA / #30A9B0)
    // =========================================================================

    private static void renderSteamGeyserOrb(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float spin = age * 0.38F + (seed & 0xFF) * 0.04F;
        float pulse = 0.90F + 0.14F * Mth.sin(age * 0.44F);

        // 1. Boiling #30A9B0 aquatic cyan liquid core encased inside pressurized #E0F7FA scalding steam sphere!
        renderUndulatingFluidSphere(mat, vc, Vec3.ZERO, 0.18F * scale * pulse, 1.05F,
                7, 12, age * 0.35F, 0.09F,
                0.188F, 0.663F, 0.690F, 0.96F);
        renderUndulatingFluidSphere(mat, vc, Vec3.ZERO, 0.29F * scale, 1.12F,
                7, 12, -age * 0.26F, 0.12F,
                0.878F, 0.969F, 0.980F, 0.68F);

        // 2. Twin venting pneumatic pressure hoops (#E0F7FA & #30A9B0)
        Vec3 u1 = new Vec3(Mth.cos(spin), 0.30D, Mth.sin(spin)).normalize();
        Vec3 v1 = new Vec3(-Mth.sin(spin), 0.86D, Mth.cos(spin)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, u1, v1, 0.30F * scale, 0.38F * scale, 20,
                0.878F, 0.969F, 0.980F, 0.92F);
        Vec3 u2 = new Vec3(Mth.cos(-spin * 0.85F), -0.35D, Mth.sin(-spin * 0.85F)).normalize();
        Vec3 v2 = new Vec3(-Mth.sin(-spin * 0.85F), 0.82D, Mth.cos(-spin * 0.85F)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, u2, v2, 0.26F * scale, 0.33F * scale, 20,
                0.188F, 0.663F, 0.690F, 0.90F);

        // 3. 4 hissing steam jets venting backward (-Z)
        for (int j = 0; j < 4; j++) {
            float jAng = spin * 0.9F + (float) (Math.PI * 0.5D * j);
            Vec3 p0 = new Vec3(Mth.cos(jAng) * 0.18D * scale, Mth.sin(jAng) * 0.18D * scale, -0.08D * scale);
            Vec3 p1 = new Vec3(Mth.cos(jAng - 0.3F) * 0.32D * scale, Mth.sin(jAng - 0.3F) * 0.32D * scale, -0.78D * scale);
            boolean white = (j % 2 == 0);
            renderLocalSegment(mat, vc, p0, p1, 0.036F * scale,
                    white ? 0.878F : 0.188F,
                    white ? 0.969F : 0.663F,
                    white ? 0.980F : 0.690F,
                    0.88F);
        }
    }

    // =========================================================================
    // ARCHETYPE 34: WHITE HOLE SINGULARITY ORB (NULL_R #30 — #FFFFFF / #41304E)
    // =========================================================================

    private static void renderWhiteHoleSingularityOrb(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float spin = age * 0.32F + (seed & 0xFF) * 0.05F;
        float pulse = 0.92F + 0.14F * Mth.sin(age * 0.42F);

        // 1. Incandescent #FFFFFF white-hole antimatter core sphere wrapped in #41304E cosmic violet event-horizon shell!
        renderUndulatingFluidSphere(mat, vc, Vec3.ZERO, 0.20F * scale * pulse, 1.00F,
                7, 12, age * 0.28F, 0.05F,
                1.000F, 1.000F, 1.000F, 0.99F);
        renderUndulatingFluidSphere(mat, vc, Vec3.ZERO, 0.31F * scale, 1.04F,
                7, 12, -age * 0.22F, 0.08F,
                0.255F, 0.188F, 0.306F, 0.72F);

        // 2. Twin gyroscopic accretion & event-horizon gravity rings (#FFFFFF & #41304E)
        Vec3 u1 = new Vec3(Mth.cos(spin), 0.34D, Mth.sin(spin)).normalize();
        Vec3 v1 = new Vec3(-Mth.sin(spin), 0.88D, Mth.cos(spin)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, u1, v1, 0.33F * scale, 0.42F * scale, 22,
                1.000F, 1.000F, 1.000F, 0.96F);
        Vec3 u2 = new Vec3(Mth.cos(-spin * 0.82F), -0.38D, Mth.sin(-spin * 0.82F)).normalize();
        Vec3 v2 = new Vec3(-Mth.sin(-spin * 0.82F), 0.84D, Mth.cos(-spin * 0.82F)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, u2, v2, 0.28F * scale, 0.37F * scale, 22,
                0.255F, 0.188F, 0.306F, 0.94F);

        // 3. 6 radially pulsing antimatter starburst rays (#FFFFFF / #41304E)
        for (int r = 0; r < 6; r++) {
            float rAng = spin * 0.75F + (float) (Math.PI * 2.0D * r / 6.0D);
            float zTilt = ((r % 3) - 1) * 0.24F;
            Vec3 dir = new Vec3(Mth.cos(rAng), Mth.sin(rAng), zTilt).normalize();
            float rayLen = (0.44F + 0.10F * Mth.sin(age * 0.50F + r * 1.05F)) * scale;
            boolean white = (r % 2 == 0);
            renderLocalSegment(mat, vc, dir.scale(0.16D * scale), dir.scale(rayLen), 0.032F * scale,
                    white ? 1.000F : 0.255F,
                    white ? 1.000F : 0.188F,
                    white ? 1.000F : 0.306F,
                    0.94F);
        }
    }

    // =========================================================================
    // ARCHETYPE 35: BLACK HOLE SINGULARITY ORB (NULL_U #31 — #110B17 / #41304E)
    // =========================================================================

    private static void renderBlackHoleSingularityOrb(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float spin = age * 0.30F + (seed & 0xFF) * 0.05F;
        float pulse = 0.94F + 0.10F * Mth.sin(age * 0.38F);

        // 1. Light-devouring #110B17 abyssal pitch-black event-horizon sphere encased in warping #41304E cosmic violet shell!
        renderUndulatingFluidSphere(mat, vc, Vec3.ZERO, 0.22F * scale * pulse, 1.00F,
                7, 12, -age * 0.24F, 0.04F,
                0.067F, 0.043F, 0.090F, 0.99F);
        renderUndulatingFluidSphere(mat, vc, Vec3.ZERO, 0.32F * scale, 1.05F,
                7, 12, age * 0.20F, 0.08F,
                0.255F, 0.188F, 0.306F, 0.74F);

        // 2. Wide cosmic violet accretion disk & tilted abyssal pitch-black gravitational lensing hoop (#110B17 / #41304E)
        Vec3 u1 = new Vec3(Mth.cos(spin), 0.26D, Mth.sin(spin)).normalize();
        Vec3 v1 = new Vec3(-Mth.sin(spin), 0.90D, Mth.cos(spin)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, u1, v1, 0.26F * scale, 0.46F * scale, 24,
                0.255F, 0.188F, 0.306F, 0.95F);
        Vec3 u2 = new Vec3(Mth.cos(-spin * 0.80F), -0.36D, Mth.sin(-spin * 0.80F)).normalize();
        Vec3 v2 = new Vec3(-Mth.sin(-spin * 0.80F), 0.84D, Mth.cos(-spin * 0.80F)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, u2, v2, 0.30F * scale, 0.39F * scale, 22,
                0.067F, 0.043F, 0.090F, 0.96F);

        // 3. 6 inward-spiraling dark matter tendrils being devoured into the black hole core!
        for (int t = 0; t < 6; t++) {
            float tAng = -spin * 0.95F + (float) (Math.PI * 2.0D * t / 6.0D);
            Vec3 outer = new Vec3(Mth.cos(tAng) * 0.46D * scale, Mth.sin(tAng) * 0.46D * scale, -0.18D * scale);
            Vec3 inner = new Vec3(Mth.cos(tAng + 0.55F) * 0.14D * scale, Mth.sin(tAng + 0.55F) * 0.14D * scale, 0.04D * scale);
            boolean dark = (t % 2 == 0);
            renderLocalSegment(mat, vc, outer, inner, 0.032F * scale,
                    dark ? 0.067F : 0.255F,
                    dark ? 0.043F : 0.188F,
                    dark ? 0.090F : 0.306F,
                    0.94F);
        }
    }

    // =========================================================================
    // ARCHETYPE 36: SOLAR HORIZON JAVELIN (DAWN #32 — #FFEA78 / #A88654)
    // =========================================================================

    private static void renderSolarHorizonJavelin(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float spin = age * 0.44F + (seed & 0xFF) * 0.04F;
        float s = scale * 1.08F;

        // 1. Sleek aerodynamic #FFEA78 sunrise gold spearhead & shaft (+Z forward, -Z tail)
        renderElongatedBipyramid(mat, vc, 0.13F * s, 0.68F * s, 0.78F * s, 6, spin * 0.35F,
                1.000F, 0.918F, 0.471F, 0.99F);
        renderElongatedBipyramid(mat, vc, 0.075F * s, 0.72F * s, 0.84F * s, 4, -spin * 0.35F,
                1.000F, 0.985F, 0.880F, 0.98F);

        // 2. 4 swept #A88654 buff-air aerodynamic wind-feather fins along the javelin flanks
        for (int f = 0; f < 4; f++) {
            float fAng = spin * 0.55F + (float) (Math.PI * 0.5D * f);
            Vec3 nose = new Vec3(Mth.cos(fAng) * 0.08D * s, Mth.sin(fAng) * 0.08D * s, 0.34D * s);
            Vec3 wingTip = new Vec3(Mth.cos(fAng) * 0.34D * s, Mth.sin(fAng) * 0.34D * s, -0.22D * s);
            Vec3 tail = new Vec3(Mth.cos(fAng) * 0.06D * s, Mth.sin(fAng) * 0.06D * s, -0.68D * s);
            emitGradientDoubleSidedQuad(mat, vc, nose, wingTip, tail, tail,
                    1.000F, 0.918F, 0.471F, 0.94F,
                    0.659F, 0.525F, 0.329F, 0.72F);
        }

        // 3. Twin atmospheric slipstream rings (#FFEA78 & #A88654)
        Vec3 rx = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 ry = new Vec3(0.0D, 1.0D, 0.0D);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, 0.14D * s), rx, ry,
                0.22F * s, 0.29F * s, 20, 1.000F, 0.918F, 0.471F, 0.95F);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, -0.34D * s), rx, ry,
                0.28F * s, 0.36F * s, 20, 0.659F, 0.525F, 0.329F, 0.88F);
    }

    // =========================================================================
    // ARCHETYPE 37: ABYSSAL DEPTH CHARGE ORB (ABYSS #33 — #211A21 / #225C7C)
    // =========================================================================

    private static void renderAbyssalDepthChargeOrb(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float spin = age * 0.32F + (seed & 0xFF) * 0.05F;
        float pulse = 0.94F + 0.10F * Mth.sin(age * 0.36F);

        // 1. Pressurized #211A21 pitch-black oceanic ink core encased in #225C7C deep-trench navy water sphere!
        renderUndulatingFluidSphere(mat, vc, Vec3.ZERO, 0.23F * scale * pulse, 1.02F,
                7, 12, -age * 0.22F, 0.05F,
                0.129F, 0.102F, 0.129F, 0.99F);
        renderUndulatingFluidSphere(mat, vc, Vec3.ZERO, 0.34F * scale, 1.06F,
                7, 12, age * 0.26F, 0.09F,
                0.133F, 0.361F, 0.486F, 0.78F);

        // 2. Counter-rotating hydrostatic trench pressure hoops (#225C7C & #211A21)
        Vec3 u1 = new Vec3(Mth.cos(spin), 0.28D, Mth.sin(spin)).normalize();
        Vec3 v1 = new Vec3(-Mth.sin(spin), 0.90D, Mth.cos(spin)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, u1, v1, 0.28F * scale, 0.44F * scale, 22,
                0.133F, 0.361F, 0.486F, 0.94F);
        Vec3 u2 = new Vec3(Mth.cos(-spin * 0.82F), -0.34D, Mth.sin(-spin * 0.82F)).normalize();
        Vec3 v2 = new Vec3(-Mth.sin(-spin * 0.82F), 0.85D, Mth.cos(-spin * 0.82F)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, u2, v2, 0.31F * scale, 0.40F * scale, 22,
                0.129F, 0.102F, 0.129F, 0.96F);

        // 3. 6 writhing cephalopod ink-tentacle wakes trailing behind the depth charge!
        for (int t = 0; t < 6; t++) {
            float tAng = spin * 0.88F + (float) (Math.PI * 2.0D * t / 6.0D);
            double wave = 0.08D * scale * Mth.sin(age * 0.34F + t * 1.1F);
            Vec3 base = new Vec3(Mth.cos(tAng) * 0.20D * scale, Mth.sin(tAng) * 0.20D * scale, -0.06D * scale);
            Vec3 tip = new Vec3(Mth.cos(tAng + 0.45F) * 0.38D * scale + wave,
                    Mth.sin(tAng + 0.45F) * 0.38D * scale - wave, -0.52D * scale);
            boolean ink = (t % 2 == 0);
            renderLocalSegment(mat, vc, base, tip, 0.034F * scale,
                    ink ? 0.129F : 0.133F,
                    ink ? 0.102F : 0.361F,
                    ink ? 0.129F : 0.486F,
                    0.95F);
        }
    }

    // =========================================================================
    // ARCHETYPE 38: GILDED BASTION SHIELD-SLUG (AEGIS #34 — #FFEA78 / #773214)
    // =========================================================================

    private static void renderGildedPaviseShieldSlug(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float s = scale * 1.06F;
        float pulse = 0.95F + 0.06F * Mth.sin(age * 0.30F + (seed & 15));

        // 1. Curved 3-panel flying pavise tower shield (+Z forward face, #773214 granite body + #FFEA78 holy gold trim)
        double zMid = 0.24D * s;
        double zFlank = 0.10D * s;
        double yTop = 0.34D * s;
        double yBot = -0.36D * s;
        Vec3 cTL = new Vec3(-0.14D * s, yTop, zMid);
        Vec3 cTR = new Vec3(0.14D * s, yTop, zMid);
        Vec3 cBR = new Vec3(0.11D * s, yBot, zMid);
        Vec3 cBL = new Vec3(-0.11D * s, yBot, zMid);
        emitDoubleSidedQuad(mat, vc, cTL, cTR, cBR, cBL, 0.467F, 0.196F, 0.078F, 0.99F);

        Vec3 lTL = new Vec3(-0.34D * s, yTop * 0.90D, zFlank);
        Vec3 lBL = new Vec3(-0.28D * s, yBot * 0.86D, zFlank);
        emitDoubleSidedQuad(mat, vc, lTL, cTL, cBL, lBL, 0.467F, 0.196F, 0.078F, 0.96F);

        Vec3 rTR = new Vec3(0.34D * s, yTop * 0.90D, zFlank);
        Vec3 rBR = new Vec3(0.28D * s, yBot * 0.86D, zFlank);
        emitDoubleSidedQuad(mat, vc, cTR, rTR, rBR, cBR, 0.467F, 0.196F, 0.078F, 0.96F);

        // 2. Holy gold (#FFEA78) cross-boss & quartz battering spike on the front of the pavise!
        renderLocalSegment(mat, vc, new Vec3(0.0D, yTop * 0.95D, zMid + 0.03D * s),
                new Vec3(0.0D, yBot * 0.95D, zMid + 0.03D * s), 0.048F * s, 1.000F, 0.918F, 0.471F, 0.99F);
        renderLocalSegment(mat, vc, new Vec3(-0.28D * s, 0.04D * s, zMid + 0.02D * s),
                new Vec3(0.28D * s, 0.04D * s, zMid + 0.02D * s), 0.046F * s, 1.000F, 0.918F, 0.471F, 0.99F);
        renderElongatedBipyramid(mat, vc, 0.11F * s * pulse, 0.46F * s, 0.22F * s, 4, age * 0.18F,
                1.000F, 0.965F, 0.820F, 0.98F);

        // 3. Trailing kinetic bastion shockwave ring (#FFEA78)
        Vec3 rx = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 ry = new Vec3(0.0D, 1.0D, 0.0D);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, -0.24D * s), rx, ry,
                0.28F * s, 0.38F * s, 18, 1.000F, 0.918F, 0.471F, 0.90F);
    }

    // =========================================================================
    // ARCHETYPE 39: PRISMATIC AURORA RIBBON-LANCE (AURORA #35 — #FFEA78 / #98DCF2)
    // =========================================================================

    private static void renderAuroraRibbonLance(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float s = scale * 1.06F;
        float spin = age * 0.28F + (seed & 15) * 0.4F;

        // 1. Piercing crystalline cryo-cyan (#98DCF2) spearhead & solar-white refracting needle core
        renderElongatedBipyramid(mat, vc, 0.075F * s, 0.72F * s, 0.44F * s, 6, spin,
                1.000F, 0.985F, 0.920F, 0.99F);
        renderElongatedBipyramid(mat, vc, 0.155F * s, 0.86F * s, 0.54F * s, 6, -spin * 0.65F,
                0.596F, 0.863F, 0.949F, 0.86F);

        // 2. Twin undulating polar aurora ribbons (#FFEA78 solar gold & #98DCF2 cryo cyan) streaming behind the lance!
        int segs = 10;
        for (int rIdx = 0; rIdx < 2; rIdx++) {
            boolean goldRibbon = (rIdx == 0);
            float phase = spin * 1.35F + (rIdx * (float) Math.PI);
            Vec3 prev = null;
            for (int i = 0; i <= segs; i++) {
                float u = i / (float) segs;
                double z = (0.34D - u * 1.24D) * s;
                double rad = (0.14D + 0.16D * Mth.sin(u * (float) Math.PI)) * s;
                float ang = phase + u * 4.2F;
                Vec3 cur = new Vec3(Mth.cos(ang) * rad, Mth.sin(ang) * rad, z);
                if (prev != null) {
                    Vec3 perp = new Vec3(-Mth.sin(ang) * 0.048D * s, Mth.cos(ang) * 0.048D * s, 0.0D);
                    emitDoubleSidedQuad(mat, vc, prev.subtract(perp), prev.add(perp), cur.add(perp), cur.subtract(perp),
                            goldRibbon ? 1.000F : 0.596F,
                            goldRibbon ? 0.918F : 0.863F,
                            goldRibbon ? 0.471F : 0.949F,
                            0.94F * (1.0F - 0.35F * u));
                }
                prev = cur;
            }
        }

        // 3. Refracting hexagonal cryo-prism collar (#FFEA78)
        Vec3 rx = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 ry = new Vec3(0.0D, 1.0D, 0.0D);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, 0.08D * s), rx, ry,
                0.20F * s, 0.28F * s, 6, 1.000F, 0.918F, 0.471F, 0.95F);
    }

    // =========================================================================
    // ARCHETYPE 40: SHIMMERING MIRAGE SAND-DART (MIRAGE #36 — #FFEA78 / #C2B28F)
    // =========================================================================

    private static void renderMirageSandJavelin(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float s = scale * 1.06F;
        float spin = age * 0.30F + (seed & 15) * 0.35F;
        float shimmer = 0.72F + 0.26F * Mth.sin(age * 0.42F + seed);

        // 1. Sunlit golden javelin core (#FFEA78) + carved desert sandstone spearhead (#C2B28F)
        renderElongatedBipyramid(mat, vc, 0.080F * s, 0.70F * s, 0.46F * s, 4, spin,
                1.000F, 0.918F, 0.471F, 0.98F);
        renderElongatedBipyramid(mat, vc, 0.155F * s, 0.84F * s, 0.56F * s, 4, -spin * 0.5F,
                0.761F, 0.698F, 0.561F, 0.88F);

        // 2. Twin flickering heat-haze phantom ghost-darts flanking the real javelin!
        for (int side = -1; side <= 1; side += 2) {
            double ox = side * (0.20D + 0.05D * Mth.sin(age * 0.36F + side)) * s;
            double oy = 0.04D * Mth.cos(age * 0.32F + side) * s;
            Vec3 nose = new Vec3(ox, oy, 0.48D * s);
            Vec3 tail = new Vec3(ox * 1.15D, oy, -0.44D * s);
            renderLocalSegment(mat, vc, tail, nose, 0.042F * s,
                    1.000F, 0.918F, 0.471F, 0.58F * shimmer);
        }

        // 3. Swirling golden-sandstone heat-haze distortion rings
        Vec3 rx = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 ry = new Vec3(0.0D, 1.0D, 0.0D);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, 0.10D * s), rx, ry,
                0.19F * s, 0.27F * s, 18, 1.000F, 0.918F, 0.471F, 0.92F);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, -0.22D * s), rx, ry,
                0.24F * s, 0.32F * s, 18, 0.761F, 0.698F, 0.561F, 0.80F * shimmer);
    }

    // =========================================================================
    // ARCHETYPE 41: SPECTRAL WRAITH-SKULL MISSILE (WRAITH #37 — #41304E / #4D6453)
    // =========================================================================

    private static void renderWraithSkullMissile(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float s = scale * 1.08F;
        float spin = age * 0.28F + (seed & 15) * 0.31F;
        float jawOpen = 0.065F + 0.045F * Mth.abs(Mth.sin(age * 0.44F + seed));

        // 1. Abyssal Void Indigo (#41304E) inner skull kernel + Necrotic Moss (#4D6453) ectoplasm cranium!
        renderElongatedBipyramid(mat, vc, 0.16F * s, 0.32F * s, 0.24F * s, 6, 0.0F,
                0.255F, 0.188F, 0.306F, 0.96F);
        renderElongatedBipyramid(mat, vc, 0.23F * s, 0.40F * s, 0.30F * s, 6, 0.52F,
                0.302F, 0.392F, 0.325F, 0.82F);

        // 2. Screaming hinged ectoplasm jawbone & blazing void-soul eye sockets!
        Vec3 jawL = new Vec3(-0.12D * s, (-0.11D - jawOpen) * s, 0.10D * s);
        Vec3 jawR = new Vec3(0.12D * s, (-0.11D - jawOpen) * s, 0.10D * s);
        Vec3 chin = new Vec3(0.0D, (-0.18D - jawOpen) * s, 0.28D * s);
        emitGradientDoubleSidedQuad(mat, vc, jawL, jawR, chin, chin,
                0.255F, 0.188F, 0.306F, 0.96F,
                0.302F, 0.392F, 0.325F, 0.92F);

        for (int eye = -1; eye <= 1; eye += 2) {
            Vec3 eBase = new Vec3(eye * 0.095D * s, 0.055D * s, 0.24D * s);
            Vec3 eTip = new Vec3(eye * 0.105D * s, 0.065D * s, 0.36D * s);
            renderLocalSegment(mat, vc, eBase, eTip, 0.036F * s, 0.620F, 0.880F, 0.720F, 0.98F);
        }

        // 3. Swirling #41304E void-phase halo & 4 tattered #4D6453 / #41304E ectoplasm shroud streamers!
        Vec3 rx = new Vec3(Mth.cos(spin), Mth.sin(spin) * 0.35D, 0.0D).normalize();
        Vec3 ry = new Vec3(-Mth.sin(spin) * 0.35D, Mth.cos(spin), 0.0D).normalize();
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, -0.04D * s), rx, ry,
                0.25F * s, 0.33F * s, 18, 0.255F, 0.188F, 0.306F, 0.90F);

        for (int t = 0; t < 4; t++) {
            float tAng = -spin * 0.9F + (float) (Math.PI * 0.5D * t);
            boolean moss = (t % 2 == 0);
            Vec3 p0 = new Vec3(Mth.cos(tAng) * 0.15D * s, Mth.sin(tAng) * 0.15D * s, -0.18D * s);
            Vec3 p1 = new Vec3(Mth.cos(tAng + 0.55F) * 0.24D * s, Mth.sin(tAng + 0.55F) * 0.24D * s, -0.68D * s);
            renderLocalSegment(mat, vc, p0, p1, 0.034F * s,
                    moss ? 0.302F : 0.255F,
                    moss ? 0.392F : 0.188F,
                    moss ? 0.325F : 0.306F,
                    0.82F);
        }
    }

    // =========================================================================
    // ARCHETYPE 42: TOMBSTONE OSSUARY BOULDER-SLUG (BARROW #38 — #773214 / #4D6453)
    // =========================================================================

    private static void renderTombstoneBoulderSlug(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float s = scale * 1.12F;
        float tumble = age * 0.24F + (seed & 15) * 0.29F;

        // 1. Heavy megalithic gravestone slab (#773214 granite brown) + necrotic moss lichen crust (#4D6453)!
        Vec3 b0 = new Vec3(-0.24D * s, -0.30D * s, -0.14D * s);
        Vec3 b1 = new Vec3(0.24D * s, -0.30D * s, -0.14D * s);
        Vec3 t1 = new Vec3(0.22D * s, 0.28D * s, 0.16D * s);
        Vec3 t0 = new Vec3(-0.22D * s, 0.28D * s, 0.16D * s);
        emitGradientDoubleSidedQuad(mat, vc, b0, b1, t1, t0,
                0.467F, 0.196F, 0.078F, 0.98F,
                0.302F, 0.392F, 0.325F, 0.96F);
        renderElongatedBipyramid(mat, vc, 0.22F * s, 0.38F * s, 0.32F * s, 4, 0.785F,
                0.467F, 0.196F, 0.078F, 0.95F);
        renderElongatedBipyramid(mat, vc, 0.26F * s, 0.28F * s, 0.26F * s, 4, 0.0F,
                0.302F, 0.392F, 0.325F, 0.78F);

        // 2. Carved petrified bone (#E6DFCF) ossuary cross-relief on the gravestone face!
        renderLocalSegment(mat, vc, new Vec3(0.0D, -0.22D * s, 0.20D * s), new Vec3(0.0D, 0.24D * s, 0.20D * s),
                0.036F * s, 0.902F, 0.875F, 0.812F, 0.98F);
        renderLocalSegment(mat, vc, new Vec3(-0.14D * s, 0.06D * s, 0.20D * s), new Vec3(0.14D * s, 0.06D * s, 0.20D * s),
                0.034F * s, 0.902F, 0.875F, 0.812F, 0.98F);

        // 3. 4 orbiting petrified bone shrapnel & mossy tomb grit fragments!
        for (int f = 0; f < 4; f++) {
            float fAng = tumble + (float) (Math.PI * 0.5D * f);
            boolean bone = (f % 2 == 0);
            Vec3 p0 = new Vec3(Mth.cos(fAng) * 0.32D * s, Mth.sin(fAng) * 0.32D * s, -0.06D * s);
            Vec3 p1 = new Vec3(Mth.cos(fAng + 0.35F) * 0.36D * s, Mth.sin(fAng + 0.35F) * 0.36D * s, -0.34D * s);
            renderLocalSegment(mat, vc, p0, p1, 0.038F * s,
                    bone ? 0.902F : 0.302F,
                    bone ? 0.875F : 0.392F,
                    bone ? 0.812F : 0.325F,
                    0.92F);
        }
    }

    // =========================================================================
    // ARCHETYPE 43: COMBUSTION HEARTH ORB (PYRE #39 — #773214 / #FF4500)
    // =========================================================================

    private static void renderCombustionHearthOrb(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float s = scale * 1.10F;
        float spin = age * 0.34F + (seed & 15) * 0.27F;
        float pulse = 0.92F + 0.12F * Mth.sin(age * 0.42F + seed);

        // 1. Incandescent hearth-gold (#FFD15C) & roaring wildfire (#FF4500) furnace heart!
        renderUndulatingFluidSphere(mat, vc, Vec3.ZERO, 0.22F * s * pulse, 1.05F,
                6, 10, age * 0.36F, 0.08F,
                1.000F, 0.271F, 0.000F, 0.98F);
        renderOctahedronAt(mat, vc, Vec3.ZERO, 0.14F * s * pulse, 0.14F * s * pulse, -spin * 0.65F,
                1.000F, 0.820F, 0.361F, 0.99F);

        // 2. Compressed volcanic coal & charred petrified cedar shell (#773214) cracked with #FF4500 fire fissures!
        renderElongatedBipyramid(mat, vc, 0.28F * s, 0.30F * s, 0.28F * s, 6, spin * 0.45F,
                0.467F, 0.196F, 0.078F, 0.88F);
        Vec3 rx = new Vec3(Mth.cos(spin), Mth.sin(spin) * 0.45D, 0.0D).normalize();
        Vec3 ry = new Vec3(-Mth.sin(spin) * 0.45D, Mth.cos(spin), 0.25D).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, rx, ry,
                0.24F * s, 0.34F * s, 18, 1.000F, 0.271F, 0.000F, 0.96F);

        // 3. 4 orbiting burning cedar chunks & blazing coal embers!
        for (int c = 0; c < 4; c++) {
            float cAng = -spin * 1.2F + (float) (Math.PI * 0.5D * c);
            boolean flame = (c % 2 == 0);
            Vec3 p0 = new Vec3(Mth.cos(cAng) * 0.31D * s, Mth.sin(cAng) * 0.31D * s, 0.04D * s);
            Vec3 p1 = new Vec3(Mth.cos(cAng + 0.42F) * 0.35D * s, Mth.sin(cAng + 0.42F) * 0.35D * s, -0.36D * s);
            renderLocalSegment(mat, vc, p0, p1, 0.040F * s,
                    flame ? 1.000F : 0.467F,
                    flame ? 0.271F : 0.196F,
                    flame ? 0.000F : 0.078F,
                    0.94F);
        }
    }

    // =========================================================================
    // ARCHETYPE 44: PENUMBRAL TWILIGHT ECLIPSE-BOLT (PENUMBRA #40 — #FFEA78 / #281E3C)
    // =========================================================================

    private static void renderPenumbralTwilightEclipseBolt(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float s = scale * 1.12F;
        float spin = age * 0.46F + (seed & 15) * 0.31F;

        // 1. Dual-core spearhead: #281E3C deep twilight indigo singularity core + #FFEA78 blazing solar corona spear!
        renderElongatedBipyramid(mat, vc, 0.14F * s, 0.48F * s, 0.34F * s, 6, -spin * 0.55F,
                0.157F, 0.118F, 0.235F, 0.98F);
        renderElongatedBipyramid(mat, vc, 0.20F * s, 0.38F * s, 0.26F * s, 4, spin * 0.65F,
                1.000F, 0.918F, 0.471F, 0.92F);

        // 2. Intersecting counter-rotational event-lensing ellipses (#FFEA78 & #281E3C)
        Vec3 u1 = new Vec3(Mth.cos(spin), Mth.sin(spin) * 0.45D, 0.15D).normalize();
        Vec3 v1 = new Vec3(-Mth.sin(spin) * 0.45D, Mth.cos(spin), 0.15D).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, u1, v1,
                0.20F * s, 0.29F * s, 20, 1.000F, 0.918F, 0.471F, 0.96F);

        Vec3 u2 = new Vec3(Mth.cos(-spin), -Mth.sin(-spin) * 0.45D, -0.15D).normalize();
        Vec3 v2 = new Vec3(Mth.sin(-spin) * 0.45D, Mth.cos(-spin), -0.15D).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, u2, v2,
                0.22F * s, 0.31F * s, 20, 0.157F, 0.118F, 0.235F, 0.94F);

        // 3. Twin spiraling corona-umbra bifurcation ribbons trailing behind the missile!
        for (int h = 0; h < 2; h++) {
            boolean corona = (h == 0);
            float baseAng = spin + h * (float) Math.PI;
            Vec3 prev = null;
            for (int step = 0; step <= 6; step++) {
                float t = step / 6.0F;
                float a = baseAng - t * 2.8F;
                double rad = (0.18D - t * 0.08D) * s;
                Vec3 pt = new Vec3(Mth.cos(a) * rad, Mth.sin(a) * rad, (0.24D - t * 0.88D) * s);
                if (prev != null) {
                    renderLocalSegment(mat, vc, prev, pt, 0.036F * s,
                            corona ? 1.000F : 0.157F,
                            corona ? 0.918F : 0.118F,
                            corona ? 0.471F : 0.235F,
                            0.94F * (1.0F - t * 0.35F));
                }
                prev = pt;
            }
        }
    }

    // =========================================================================
    // ARCHETYPE 45: HOARFROST RIME-SPIKE JAVELIN (RIME #41 — #6395B1 / #DCF0FF)
    // =========================================================================

    private static void renderHoarfrostRimeJavelin(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float s = scale * 1.15F;
        float spin = age * 0.42F + (seed & 15) * 0.29F;

        // 1. Razor-sharp compressed hoarfrost spearhead (#DCF0FF) & frostbite slate shaft (#6395B1)!
        renderElongatedBipyramid(mat, vc, 0.12F * s, 0.62F * s, 0.46F * s, 6, spin * 0.35F,
                0.863F, 0.941F, 1.000F, 0.98F);
        renderElongatedBipyramid(mat, vc, 0.18F * s, 0.36F * s, 0.32F * s, 6, -spin * 0.40F,
                0.388F, 0.584F, 0.694F, 0.90F);

        // 2. 4 angled crystalline rime-spike barbs splayed backward along the javelin!
        for (int b = 0; b < 4; b++) {
            float bAng = spin + (float) (Math.PI * 0.5D * b);
            boolean white = (b % 2 == 0);
            Vec3 root = new Vec3(Mth.cos(bAng) * 0.08D * s, Mth.sin(bAng) * 0.08D * s, 0.16D * s);
            Vec3 barb = new Vec3(Mth.cos(bAng) * 0.28D * s, Mth.sin(bAng) * 0.28D * s, -0.22D * s);
            renderLocalSegment(mat, vc, root, barb, 0.036F * s,
                    white ? 0.863F : 0.388F,
                    white ? 0.941F : 0.584F,
                    white ? 1.000F : 0.694F,
                    0.95F);
        }

        // 3. Howling chilled-air slipstream rings (#6395B1 & #DCF0FF)
        Vec3 rx = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 ry = new Vec3(0.0D, 1.0D, 0.0D);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, 0.06D * s), rx, ry,
                0.18F * s, 0.25F * s, 18, 0.863F, 0.941F, 1.000F, 0.94F);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, -0.24D * s), rx, ry,
                0.22F * s, 0.30F * s, 18, 0.388F, 0.584F, 0.694F, 0.86F);
    }

    // =========================================================================
    // ARCHETYPE 46: VERNAL BLOSSOM AQUIFER-ORB (SPRING #42 — #FF6B9D / #64C8FF)
    // =========================================================================

    private static void renderVernalBlossomAquiferOrb(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float s = scale * 1.12F;
        float spin = age * 0.40F + (seed & 15) * 0.27F;

        // 1. Pressurized revitalizing aquifer springwater orb (#64C8FF) & rose-heart core (#FF6B9D)!
        renderElongatedBipyramid(mat, vc, 0.24F * s, 0.28F * s, 0.28F * s, 8, spin * 0.35F,
                0.392F, 0.784F, 1.000F, 0.92F);
        renderElongatedBipyramid(mat, vc, 0.14F * s, 0.18F * s, 0.18F * s, 6, -spin * 0.50F,
                1.000F, 0.420F, 0.616F, 0.98F);

        // 2. 5 spiraling 3D cherry blossom petals (#FF6B9D) orbiting the springwater orb!
        for (int p = 0; p < 5; p++) {
            float pAng = spin * 1.25F + (float) (Math.PI * 2.0D * p / 5.0D);
            double zOff = 0.06D * Mth.sin(age * 0.32F + p) * s;
            Vec3 pBase = new Vec3(Mth.cos(pAng) * 0.22D * s, Mth.sin(pAng) * 0.22D * s, zOff);
            Vec3 pTip = new Vec3(Mth.cos(pAng + 0.32F) * 0.38D * s, Mth.sin(pAng + 0.32F) * 0.38D * s, zOff - 0.12D * s);
            renderLocalSegment(mat, vc, pBase, pTip, 0.046F * s, 1.000F, 0.420F, 0.616F, 0.96F);
        }

        // 3. Counter-rotating aquifer ripple & blossom dew rings (#64C8FF & #FF6B9D)
        Vec3 u1 = new Vec3(Mth.cos(spin), Mth.sin(spin) * 0.40D, 0.20D).normalize();
        Vec3 v1 = new Vec3(-Mth.sin(spin) * 0.40D, Mth.cos(spin), 0.20D).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, u1, v1,
                0.24F * s, 0.32F * s, 20, 0.392F, 0.784F, 1.000F, 0.90F);

        Vec3 u2 = new Vec3(Mth.cos(-spin), -Mth.sin(-spin) * 0.40D, -0.20D).normalize();
        Vec3 v2 = new Vec3(Mth.sin(-spin) * 0.40D, Mth.cos(-spin), -0.20D).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, u2, v2,
                0.26F * s, 0.34F * s, 20, 1.000F, 0.420F, 0.616F, 0.88F);
    }

    // =========================================================================
    // ARCHETYPE 47: DIELECTRIC BALL-LIGHTNING MORTAR (STATIC #43 — #FFE600 / #878DA2)
    // =========================================================================

    private static void renderDielectricBallLightningMortar(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float pulse = 0.92F + 0.12F * Mth.sin(age * 0.55F + (seed & 7));
        float s = scale * 1.14F * pulse;
        float spin = age * 0.52F + (seed & 15) * 0.31F;

        // 1. Dense high-voltage static plasma core (#FFE600) & outer dielectric shell (#878DA2)!
        renderElongatedBipyramid(mat, vc, 0.18F * s, 0.22F * s, 0.22F * s, 8, spin * 0.45F,
                1.000F, 0.902F, 0.000F, 0.99F);
        renderElongatedBipyramid(mat, vc, 0.26F * s, 0.30F * s, 0.30F * s, 8, -spin * 0.30F,
                0.529F, 0.553F, 0.635F, 0.64F);

        // 2. Twin orthogonal polarized galvanized slate cage rings (#878DA2 & #FFE600)
        Vec3 u1 = new Vec3(Mth.cos(spin), Mth.sin(spin) * 0.45D, 0.25D).normalize();
        Vec3 v1 = new Vec3(-Mth.sin(spin) * 0.45D, Mth.cos(spin), 0.25D).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, u1, v1,
                0.28F * s, 0.35F * s, 18, 0.529F, 0.553F, 0.635F, 0.94F);

        Vec3 u2 = new Vec3(Mth.cos(-spin * 1.2F), -Mth.sin(-spin * 1.2F) * 0.45D, -0.25D).normalize();
        Vec3 v2 = new Vec3(Mth.sin(-spin * 1.2F) * 0.45D, Mth.cos(-spin * 1.2F), -0.25D).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, u2, v2,
                0.26F * s, 0.32F * s, 18, 1.000F, 0.902F, 0.000F, 0.96F);

        // 3. 6 crackling static discharge filaments (#FFE600) snapping outward!
        for (int a = 0; a < 6; a++) {
            float aAng = spin * 1.4F + (float) (Math.PI * 2.0D * a / 6.0D);
            float jitter = 0.08F * Mth.sin(age * 1.35F + a * 2.1F);
            Vec3 p0 = new Vec3(Mth.cos(aAng) * 0.14D * s, Mth.sin(aAng) * 0.14D * s, 0.04D * s);
            Vec3 pMid = new Vec3(Mth.cos(aAng + 0.28F) * (0.28D + jitter) * s, Mth.sin(aAng + 0.28F) * (0.28D + jitter) * s, -0.06D * s);
            Vec3 p1 = new Vec3(Mth.cos(aAng - 0.18F) * 0.40D * s, Mth.sin(aAng - 0.18F) * 0.40D * s, -0.18D * s);
            renderLocalSegment(mat, vc, p0, pMid, 0.032F * s, 1.000F, 0.902F, 0.000F, 0.98F);
            renderLocalSegment(mat, vc, pMid, p1, 0.024F * s, 0.529F, 0.553F, 0.635F, 0.90F);
        }
    }

    // =========================================================================
    // ARCHETYPE 48: ELDERWOOD SUN-BOUGH JAVELIN (SYLVAN #44 — #1A5923 / #773214 / #FFEA78)
    // =========================================================================

    private static void renderElderwoodSunBoughJavelin(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float s = scale * 1.15F;
        float spin = age * 0.36F + (seed & 15) * 0.25F;

        // 1. Golden solar spearhead (#FFEA78) & heavy petrified ironwood shaft (#773214)!
        renderElongatedBipyramid(mat, vc, 0.13F * s, 0.64F * s, 0.24F * s, 6, spin * 0.25F,
                1.000F, 0.918F, 0.471F, 0.99F);
        renderElongatedBipyramid(mat, vc, 0.19F * s, 0.32F * s, 0.54F * s, 6, 0.0F,
                0.467F, 0.196F, 0.078F, 0.96F);

        // 2. 4 thorny emerald briar boughs (#1A5923) spiraling around the ironwood shaft!
        for (int b = 0; b < 4; b++) {
            float bAng = spin + (float) (Math.PI * 0.5D * b);
            boolean gold = (b % 2 == 0);
            Vec3 root = new Vec3(Mth.cos(bAng) * 0.10D * s, Mth.sin(bAng) * 0.10D * s, 0.22D * s);
            Vec3 mid = new Vec3(Mth.cos(bAng + 0.55F) * 0.24D * s, Mth.sin(bAng + 0.55F) * 0.24D * s, -0.06D * s);
            Vec3 tail = new Vec3(Mth.cos(bAng + 1.10F) * 0.18D * s, Mth.sin(bAng + 1.10F) * 0.18D * s, -0.38D * s);
            renderLocalSegment(mat, vc, root, mid, 0.038F * s, 0.102F, 0.349F, 0.137F, 0.96F);
            renderLocalSegment(mat, vc, mid, tail, 0.030F * s,
                    gold ? 1.000F : 0.102F,
                    gold ? 0.918F : 0.349F,
                    gold ? 0.471F : 0.137F,
                    0.94F);
        }

        // 3. Sun-canopy halo ring (#FFEA78) & emerald leaf collar (#1A5923)
        Vec3 rx = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 ry = new Vec3(0.0D, 1.0D, 0.0D);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, 0.10D * s), rx, ry,
                0.18F * s, 0.26F * s, 18, 1.000F, 0.918F, 0.471F, 0.95F);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, -0.22D * s), rx, ry,
                0.20F * s, 0.28F * s, 16, 0.102F, 0.349F, 0.137F, 0.92F);
    }

    // =========================================================================
    // ARCHETYPE 49: PUTRID SWAMPLAND GAS-POD (MIASMA #45 — #1A5923 / #4D6453 / #225C7C)
    // =========================================================================

    private static void renderPutridSwamplandGasPod(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float pulse = 1.0F + 0.12F * Mth.sin(age * 0.45F + (seed & 7));
        float s = scale * 1.12F * pulse;
        float spin = age * 0.32F + (seed & 15) * 0.28F;

        // 1. Pressurized stagnant toxic teal gas bladder (#225C7C) inside a necrotic olive spore-sac (#4D6453)!
        renderElongatedBipyramid(mat, vc, 0.20F * s, 0.26F * s, 0.24F * s, 8, spin,
                0.133F, 0.361F, 0.486F, 0.96F);
        renderElongatedBipyramid(mat, vc, 0.26F * s, 0.32F * s, 0.30F * s, 6, -spin * 0.65F,
                0.302F, 0.392F, 0.325F, 0.72F);

        // 2. 5 bubbling virulent green (#1A5923) & toxic teal (#225C7C) spore pustules orbiting the gas-pod!
        for (int p = 0; p < 5; p++) {
            float pAng = spin * 1.15F + (float) (Math.PI * 2.0D * p / 5.0D);
            boolean teal = (p % 2 == 0);
            Vec3 base = new Vec3(Mth.cos(pAng) * 0.16D * s, Mth.sin(pAng) * 0.16D * s, (p - 2) * 0.06D * s);
            Vec3 tip = new Vec3(Mth.cos(pAng) * 0.34D * s, Mth.sin(pAng) * 0.34D * s, (p - 2) * 0.09D * s - 0.08D * s);
            renderLocalSegment(mat, vc, base, tip, 0.048F * s,
                    teal ? 0.133F : 0.102F,
                    teal ? 0.361F : 0.349F,
                    teal ? 0.486F : 0.137F,
                    0.95F);
        }

        // 3. Swirling virulent swamp-vapor collar (#1A5923) & stagnant cyan halo (#225C7C)
        Vec3 rx = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 ry = new Vec3(0.0D, 1.0D, 0.0D);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, 0.05D * s), rx, ry,
                0.22F * s, 0.30F * s, 16, 0.102F, 0.349F, 0.137F, 0.92F);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, -0.14D * s), rx, ry,
                0.18F * s, 0.25F * s, 14, 0.133F, 0.361F, 0.486F, 0.88F);
    }

    // =========================================================================
    // ARCHETYPE 50: PRIMORDIAL DAWN-TEAR GLOBULE (GENESIS #46 — #FF6B9D / #FFEA78 / #225C7C)
    // =========================================================================

    private static void renderPrimordialDawnTearGlobule(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float pulse = 1.0F + 0.09F * Mth.sin(age * 0.42F + (seed & 7));
        float s = scale * 1.14F * pulse;
        float spin = age * 0.38F + (seed & 15) * 0.25F;

        // 1. Radiant solar dawn nucleus (#FFEA78) encased in an iridescent sacred oceanic teardrop (#225C7C)!
        renderElongatedBipyramid(mat, vc, 0.16F * s, 0.36F * s, 0.24F * s, 8, spin,
                1.000F, 0.918F, 0.471F, 0.99F);
        renderElongatedBipyramid(mat, vc, 0.24F * s, 0.44F * s, 0.34F * s, 8, -spin * 0.55F,
                0.133F, 0.361F, 0.486F, 0.72F);

        // 2. 6 pulsing cellular vitae lotus petals (#FF6B9D) & golden dawn water-bands (#FFEA78)!
        for (int p = 0; p < 6; p++) {
            float pAng = spin + (float) (Math.PI * 2.0D * p / 6.0D);
            boolean pink = (p % 2 == 0);
            Vec3 root = new Vec3(Mth.cos(pAng) * 0.14D * s, Mth.sin(pAng) * 0.14D * s, 0.12D * s);
            Vec3 tip = new Vec3(Mth.cos(pAng + 0.42F) * 0.32D * s, Mth.sin(pAng + 0.42F) * 0.32D * s, -0.24D * s);
            renderLocalSegment(mat, vc, root, tip, 0.040F * s,
                    pink ? 1.000F : 1.000F,
                    pink ? 0.420F : 0.918F,
                    pink ? 0.616F : 0.471F,
                    0.96F);
        }

        // 3. Sacred amniotic halo ring (#FFEA78) & vitae lotus corona (#FF6B9D)
        Vec3 rx = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 ry = new Vec3(0.0D, 1.0D, 0.0D);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, 0.06D * s), rx, ry,
                0.22F * s, 0.30F * s, 18, 1.000F, 0.918F, 0.471F, 0.95F);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, -0.14D * s), rx, ry,
                0.18F * s, 0.26F * s, 16, 1.000F, 0.420F, 0.616F, 0.92F);
    }

    // =========================================================================
    // ARCHETYPE 51: STYGIAN HELLFIRE ANNIHILATION SKULL (OBLIVION #47 — #B83C08 / #211A21 / #4D6453)
    // =========================================================================

    private static void renderStygianHellfireAnnihilationSkull(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float s = scale * 1.15F;
        float spin = age * 0.34F + (seed & 15) * 0.27F;
        float jawOpen = 0.075F + 0.055F * Mth.abs(Mth.sin(age * 0.48F + seed));

        // 1. Blazing magma rust (#B83C08) inner furnace core encased in a Stygian Obsidian (#211A21) & Necrotic Slate (#4D6453) cranium!
        renderElongatedBipyramid(mat, vc, 0.14F * s, 0.28F * s, 0.22F * s, 6, spin * 0.4F,
                0.722F, 0.235F, 0.031F, 0.98F);
        renderElongatedBipyramid(mat, vc, 0.22F * s, 0.38F * s, 0.30F * s, 6, 0.0F,
                0.129F, 0.102F, 0.129F, 0.97F);
        renderElongatedBipyramid(mat, vc, 0.26F * s, 0.34F * s, 0.28F * s, 6, 0.52F,
                0.302F, 0.392F, 0.325F, 0.84F);

        // 2. Screaming necrotic bone jaw (#4D6453), swept stygian horns (#211A21), & blazing magma eye sockets (#B83C08)!
        Vec3 jawL = new Vec3(-0.14D * s, (-0.12D - jawOpen) * s, 0.12D * s);
        Vec3 jawR = new Vec3(0.14D * s, (-0.12D - jawOpen) * s, 0.12D * s);
        Vec3 chin = new Vec3(0.0D, (-0.20D - jawOpen) * s, 0.30D * s);
        emitGradientDoubleSidedQuad(mat, vc, jawL, jawR, chin, chin,
                0.302F, 0.392F, 0.325F, 0.96F,
                0.722F, 0.235F, 0.031F, 0.92F);

        for (int side = -1; side <= 1; side += 2) {
            Vec3 eBase = new Vec3(side * 0.095D * s, 0.060D * s, 0.24D * s);
            Vec3 eTip = new Vec3(side * 0.110D * s, 0.075D * s, 0.38D * s);
            renderLocalSegment(mat, vc, eBase, eTip, 0.040F * s, 0.722F, 0.235F, 0.031F, 0.99F);

            Vec3 hRoot = new Vec3(side * 0.16D * s, 0.14D * s, 0.06D * s);
            Vec3 hTip = new Vec3(side * 0.30D * s, 0.26D * s, -0.34D * s);
            renderLocalSegment(mat, vc, hRoot, hTip, 0.038F * s, 0.302F, 0.392F, 0.325F, 0.95F);
        }

        // 3. Whirling Stygian Hellfire corona (#B83C08) & 6 roaring obsidian-ash + magma-rust streamers!
        Vec3 rx = new Vec3(Mth.cos(spin), Mth.sin(spin) * 0.38D, 0.0D).normalize();
        Vec3 ry = new Vec3(-Mth.sin(spin) * 0.38D, Mth.cos(spin), 0.0D).normalize();
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, -0.05D * s), rx, ry,
                0.26F * s, 0.35F * s, 18, 0.722F, 0.235F, 0.031F, 0.94F);

        for (int t = 0; t < 6; t++) {
            float tAng = -spin * 0.95F + (float) (Math.PI * 2.0D * t / 6.0D);
            boolean rust = (t % 2 == 0);
            Vec3 p0 = new Vec3(Mth.cos(tAng) * 0.17D * s, Mth.sin(tAng) * 0.17D * s, -0.16D * s);
            Vec3 p1 = new Vec3(Mth.cos(tAng + 0.52F) * 0.28D * s, Mth.sin(tAng + 0.52F) * 0.28D * s, -0.74D * s);
            renderLocalSegment(mat, vc, p0, p1, 0.038F * s,
                    rust ? 0.722F : 0.129F,
                    rust ? 0.235F : 0.102F,
                    rust ? 0.031F : 0.129F,
                    0.92F);
        }
    }

    // =========================================================================
    // ARCHETYPE 52: APEX CELESTIAL METEORITE (AETHER #48 — #A88654 / #773214 / #225C7C / #B83C08)
    // =========================================================================

    private static void renderApexCelestialMeteorite(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float pulse = 1.0F + 0.10F * Mth.sin(age * 0.44F + (seed & 7));
        float s = scale * 1.22F * pulse;
        float spin = age * 0.40F + (seed & 15) * 0.28F;

        // 1. Super-condensed firmament core (#A88654 Air Chalk Gold + white-hot center) encased in bronzed/azure crystalline facets!
        renderElongatedBipyramid(mat, vc, 0.15F * s, 0.30F * s, 0.26F * s, 8, spin,
                1.000F, 0.975F, 0.910F, 0.99F);
        renderElongatedBipyramid(mat, vc, 0.24F * s, 0.40F * s, 0.34F * s, 8, -spin * 0.65F,
                0.659F, 0.525F, 0.329F, 0.94F);
        renderElongatedBipyramid(mat, vc, 0.28F * s, 0.32F * s, 0.30F * s, 6, spin * 0.45F,
                0.133F, 0.361F, 0.486F, 0.72F);

        // 2. Twin gyroscopic luminous atmospheric halo rings (#A88654 & #225C7C)
        Vec3 u1 = new Vec3(Mth.cos(spin), 0.32D, Mth.sin(spin)).normalize();
        Vec3 v1 = new Vec3(-Mth.sin(spin), 0.88D, Mth.cos(spin)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, u1, v1, 0.28F * s, 0.38F * s, 22,
                0.659F, 0.525F, 0.329F, 0.96F);
        Vec3 u2 = new Vec3(Mth.cos(-spin * 0.82F), -0.36D, Mth.sin(-spin * 0.82F)).normalize();
        Vec3 v2 = new Vec3(-Mth.sin(-spin * 0.82F), 0.84D, Mth.cos(-spin * 0.82F)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, u2, v2, 0.25F * s, 0.34F * s, 20,
                0.133F, 0.361F, 0.486F, 0.92F);

        // 3. 4 trailing chromatic plasma ribbons & orbiting primordial spikes (Air #A88654, Earth #773214, Water #225C7C, Nether #B83C08)!
        float[][] quadRgb = {
                {0.659F, 0.525F, 0.329F}, // Air Chalk Gold
                {0.467F, 0.196F, 0.078F}, // Earth Deep Bronze
                {0.133F, 0.361F, 0.486F}, // Water Tidal Azure
                {0.722F, 0.235F, 0.031F}  // Nether Blazing Rust
        };
        for (int q = 0; q < 4; q++) {
            float qAng = spin + (float) (Math.PI * 0.5D * q);
            float[] c = quadRgb[q];
            Vec3 nose = new Vec3(Mth.cos(qAng) * 0.18D * s, Mth.sin(qAng) * 0.18D * s, 0.12D * s);
            Vec3 mid = new Vec3(Mth.cos(qAng + 0.38F) * 0.30D * s, Mth.sin(qAng + 0.38F) * 0.30D * s, -0.32D * s);
            Vec3 tail = new Vec3(Mth.cos(qAng + 0.76F) * 0.22D * s, Mth.sin(qAng + 0.76F) * 0.22D * s, -0.84D * s);
            renderLocalSegment(mat, vc, nose, mid, 0.044F * s, c[0], c[1], c[2], 0.98F);
            renderLocalSegment(mat, vc, mid, tail, 0.032F * s, c[0], c[1], c[2], 0.88F);
        }
    }

    // =========================================================================
    // ARCHETYPE 53: ENTROPIC SINGULARITY SKULL-ORB (ENTROPIC #49 — #41304E / #211A21 / #4D6453 / #8A0303)
    // =========================================================================

    private static void renderEntropicSingularitySkullOrb(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float pulse = 0.95F + 0.10F * Mth.sin(age * 0.44F + (seed & 7));
        float s = scale * 1.22F * pulse;
        float spin = age * 0.38F + (seed & 15) * 0.27F;
        float jawOpen = 0.070F + 0.050F * Mth.abs(Mth.sin(age * 0.46F + seed));

        // 1. Collapsed #211A21 / #41304E dark-matter event-horizon sphere encased in a #4D6453 necrotic skull cranium!
        renderUndulatingFluidSphere(mat, vc, Vec3.ZERO, 0.20F * s, 1.02F,
                7, 12, -age * 0.24F, 0.06F,
                0.129F, 0.102F, 0.129F, 0.99F);
        renderElongatedBipyramid(mat, vc, 0.25F * s, 0.40F * s, 0.32F * s, 6, 0.0F,
                0.255F, 0.188F, 0.306F, 0.90F);
        renderElongatedBipyramid(mat, vc, 0.28F * s, 0.36F * s, 0.28F * s, 6, 0.52F,
                0.302F, 0.392F, 0.325F, 0.82F);

        // 2. Screaming necrotic skull jaw (#4D6453) & boiling arterial blood eye sockets (#8A0303)!
        Vec3 jawL = new Vec3(-0.14D * s, (-0.12D - jawOpen) * s, 0.12D * s);
        Vec3 jawR = new Vec3(0.14D * s, (-0.12D - jawOpen) * s, 0.12D * s);
        Vec3 chin = new Vec3(0.0D, (-0.21D - jawOpen) * s, 0.30D * s);
        emitGradientDoubleSidedQuad(mat, vc, jawL, jawR, chin, chin,
                0.302F, 0.392F, 0.325F, 0.96F,
                0.541F, 0.012F, 0.012F, 0.94F);

        for (int side = -1; side <= 1; side += 2) {
            Vec3 eBase = new Vec3(side * 0.095D * s, 0.060D * s, 0.24D * s);
            Vec3 eTip = new Vec3(side * 0.112D * s, 0.075D * s, 0.39D * s);
            renderLocalSegment(mat, vc, eBase, eTip, 0.040F * s, 0.780F, 0.060F, 0.100F, 0.99F);
        }

        // 3. Void accretion disk (#41304E) & 6 writhing sanguine blood + dark-matter tendrils (#8A0303 / #211A21)!
        Vec3 u1 = new Vec3(Mth.cos(spin), 0.30D, Mth.sin(spin)).normalize();
        Vec3 v1 = new Vec3(-Mth.sin(spin), 0.88D, Mth.cos(spin)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, u1, v1, 0.29F * s, 0.40F * s, 22,
                0.255F, 0.188F, 0.306F, 0.95F);

        for (int t = 0; t < 6; t++) {
            float tAng = -spin * 0.96F + (float) (Math.PI * 2.0D * t / 6.0D);
            boolean blood = (t % 2 == 0);
            Vec3 p0 = new Vec3(Mth.cos(tAng) * 0.18D * s, Mth.sin(tAng) * 0.18D * s, -0.14D * s);
            Vec3 p1 = new Vec3(Mth.cos(tAng + 0.54F) * 0.30D * s, Mth.sin(tAng + 0.54F) * 0.30D * s, -0.78D * s);
            renderLocalSegment(mat, vc, p0, p1, 0.038F * s,
                    blood ? 0.541F : 0.255F,
                    blood ? 0.012F : 0.188F,
                    blood ? 0.012F : 0.306F,
                    0.94F);
        }
    }

    // =========================================================================
    // ARCHETYPE 54: HOLY SOLAR SINGULARITY DART (CELESTIAL #50 — #FFEA78 / #FF6B9D / #1A5923 / #A88654)
    // =========================================================================

    private static void renderHolySolarSingularityDart(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float pulse = 0.96F + 0.10F * Mth.sin(age * 0.45F + (seed & 7));
        float s = scale * 1.24F * pulse;
        float spin = age * 0.40F + (seed & 15) * 0.25F;

        // 1. Incandescent white-hole starcore (#FFFFFF) wrapped in radiant pure gold (#FFEA78) spearhead!
        renderElongatedBipyramid(mat, vc, 0.12F * s, 0.72F * s, 0.44F * s, 6, spin,
                1.000F, 1.000F, 1.000F, 0.99F);
        renderElongatedBipyramid(mat, vc, 0.22F * s, 0.86F * s, 0.54F * s, 6, -spin * 0.65F,
                1.000F, 0.918F, 0.471F, 0.88F);
        renderElongatedBipyramid(mat, vc, 0.28F * s, 0.46F * s, 0.36F * s, 6, spin * 0.40F,
                0.659F, 0.525F, 0.329F, 0.76F);

        // 2. Counter-rotating rose-prana (#FF6B9D) & forest-emerald (#1A5923) white-hole accretion halos!
        Vec3 u1 = new Vec3(Mth.cos(spin), 0.34D, Mth.sin(spin)).normalize();
        Vec3 v1 = new Vec3(-Mth.sin(spin), 0.86D, Mth.cos(spin)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, u1, v1, 0.28F * s, 0.39F * s, 22,
                1.000F, 0.420F, 0.616F, 0.96F);

        Vec3 u2 = new Vec3(Mth.cos(-spin * 0.85F), -0.34D, Mth.sin(-spin * 0.85F)).normalize();
        Vec3 v2 = new Vec3(-Mth.sin(-spin * 0.85F), 0.86D, Mth.cos(-spin * 0.85F)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, u2, v2, 0.25F * s, 0.34F * s, 20,
                0.102F, 0.349F, 0.137F, 0.92F);

        // 3. 6 streaming starlight, rose-prana, emerald & pale-gold corona plumes!
        float[][] celRgb = {
                {1.000F, 0.918F, 0.471F},
                {1.000F, 0.420F, 0.616F},
                {0.102F, 0.349F, 0.137F},
                {0.659F, 0.525F, 0.329F}
        };
        for (int p = 0; p < 6; p++) {
            float pAng = -spin * 0.92F + (float) (Math.PI * 2.0D * p / 6.0D);
            float[] c = celRgb[p & 3];
            Vec3 p0 = new Vec3(Mth.cos(pAng) * 0.16D * s, Mth.sin(pAng) * 0.16D * s, -0.14D * s);
            Vec3 p1 = new Vec3(Mth.cos(pAng + 0.48F) * 0.28D * s, Mth.sin(pAng + 0.48F) * 0.28D * s, -0.82D * s);
            renderLocalSegment(mat, vc, p0, p1, 0.038F * s, c[0], c[1], c[2], 0.95F);
        }
    }

    // =========================================================================
    // ARCHETYPE 55: WORLD-TREE SIPHONING SEED-POD (EMPYREAN #52 — #FFEA78 / #FF6B9D / #1A5923)
    // =========================================================================

    private static void renderWorldTreeSeedPod(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float pulse = 0.96F + 0.10F * Mth.sin(age * 0.40F + (seed & 7));
        float s = scale * 1.32F * pulse;
        float spin = age * 0.36F + (seed & 15) * 0.22F;

        // 1. Glowing Vitae Blossom Pink (#FF6B9D) life-seed heart encased in Radiant Pure Gold (#FFEA78) ribs
        renderElongatedBipyramid(mat, vc, 0.16F * s, 0.56F * s, 0.42F * s, 6, spin,
                1.000F, 0.420F, 0.616F, 0.98F);
        renderElongatedBipyramid(mat, vc, 0.26F * s, 0.74F * s, 0.52F * s, 6, -spin * 0.65F,
                1.000F, 0.918F, 0.471F, 0.88F);
        // Forest Emerald (#1A5923) protective rear leaf-calyx cup
        renderElongatedBipyramid(mat, vc, 0.31F * s, 0.22F * s, 0.58F * s, 6, spin * 0.50F,
                0.102F, 0.349F, 0.137F, 0.90F);

        // 2. Counter-rotating golden solar-vine & rose-lotus canopy rings
        Vec3 u1 = new Vec3(Mth.cos(spin), 0.30D, Mth.sin(spin)).normalize();
        Vec3 v1 = new Vec3(-Mth.sin(spin), 0.88D, Mth.cos(spin)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, u1, v1, 0.30F * s, 0.40F * s, 20,
                1.000F, 0.918F, 0.471F, 0.95F);

        Vec3 u2 = new Vec3(Mth.cos(-spin * 0.82F), -0.32D, Mth.sin(-spin * 0.82F)).normalize();
        Vec3 v2 = new Vec3(-Mth.sin(-spin * 0.82F), 0.86D, Mth.cos(-spin * 0.82F)).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, u2, v2, 0.26F * s, 0.35F * s, 18,
                1.000F, 0.420F, 0.616F, 0.90F);

        // 3. 6 trailing golden-root & emerald-vine tendrils spiraling behind the seed pod!
        float[][] empRgb = {
                {1.000F, 0.918F, 0.471F},
                {1.000F, 0.420F, 0.616F},
                {0.102F, 0.349F, 0.137F}
        };
        for (int t = 0; t < 6; t++) {
            float tAng = -spin * 0.88F + (float) (Math.PI * 2.0D * t / 6.0D);
            float[] c = empRgb[t % 3];
            Vec3 p0 = new Vec3(Mth.cos(tAng) * 0.18D * s, Mth.sin(tAng) * 0.18D * s, -0.16D * s);
            Vec3 p1 = new Vec3(Mth.cos(tAng + 0.56F) * 0.30D * s, Mth.sin(tAng + 0.56F) * 0.30D * s, -0.86D * s);
            renderLocalSegment(mat, vc, p0, p1, 0.042F * s, c[0], c[1], c[2], 0.96F);
        }
    }

    // =========================================================================
    // ARCHETYPE 56: CATASTROPHIC HELLFIRE RAILGUN SLUG (CATACLYSM #53 — #41304E / #211A21 / #B83C08)
    // =========================================================================

    private static void renderCatastrophicHellfireRailgunSlug(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float pulse = 0.96F + 0.09F * Mth.sin(age * 0.55F + (seed & 7));
        float s = scale * 1.38F * pulse;
        float spin = age * 0.62F + (seed & 15) * 0.25F;

        // 1. Ultra-dense Umbral Charcoal (#211A21) obsidian railgun spike core + Blazing Rust Crimson (#B83C08) molten fracture jacket!
        renderElongatedBipyramid(mat, vc, 0.14F * s, 0.88F * s, 0.52F * s, 6, spin,
                0.129F, 0.102F, 0.129F, 0.99F);
        renderElongatedBipyramid(mat, vc, 0.23F * s, 0.72F * s, 0.44F * s, 6, -spin * 0.75F,
                0.722F, 0.235F, 0.031F, 0.92F);
        // Compressed Void Deep Indigo (#41304E) dark-matter rear stabilizer fins
        renderElongatedBipyramid(mat, vc, 0.30F * s, 0.28F * s, 0.64F * s, 6, spin * 0.50F,
                0.255F, 0.188F, 0.306F, 0.90F);

        // 2. Counter-rotating railgun accelerator collars (#B83C08 hellfire front + #41304E dark-matter mid)
        Vec3 flatX = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 flatY = new Vec3(0.0D, 1.0D, 0.0D);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, 0.24D * s), flatX, flatY, 0.22F * s, 0.34F * s, 18,
                1.000F, 0.369F, 0.102F, 0.96F);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, -0.12D * s), flatX, flatY, 0.28F * s, 0.42F * s, 20,
                0.255F, 0.188F, 0.306F, 0.94F);

        // 3. 6 roaring netherfire & void-indigo mach-cone shock trails!
        float[][] catRgb = {
                {0.722F, 0.235F, 0.031F}, // #B83C08 Nether Blazing Rust Crimson
                {0.255F, 0.188F, 0.306F}, // #41304E Void Deep Indigo
                {1.000F, 0.369F, 0.102F}  // Molten Hellfire Seam
        };
        for (int t = 0; t < 6; t++) {
            float tAng = -spin * 1.15F + (float) (Math.PI * 2.0D * t / 6.0D);
            float[] c = catRgb[t % 3];
            Vec3 p0 = new Vec3(Mth.cos(tAng) * 0.15D * s, Mth.sin(tAng) * 0.15D * s, 0.10D * s);
            Vec3 p1 = new Vec3(Mth.cos(tAng + 0.42F) * 0.34D * s, Mth.sin(tAng + 0.42F) * 0.34D * s, -0.96D * s);
            renderLocalSegment(mat, vc, p0, p1, 0.044F * s, c[0], c[1], c[2], 0.96F);
        }
    }

    // =========================================================================
    // ARCHETYPE 57: ABSOLUTE-ZERO PERMAFROST LANCE (TERMINUS #54 — #A88654 / #98DCF2 / #225C7C)
    // =========================================================================

    private static void renderAbsoluteZeroPermafrostLance(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float pulse = 0.96F + 0.08F * Mth.sin(age * 0.50F + (seed & 7));
        float s = scale * 1.38F * pulse;
        float spin = age * 0.56F + (seed & 15) * 0.25F;

        // 1. Dense Water Deep Azure (#225C7C) pressurized glacial core + Frozen Cyan (#98DCF2) crystalline rime spearhead!
        renderElongatedBipyramid(mat, vc, 0.13F * s, 0.92F * s, 0.54F * s, 6, spin,
                0.133F, 0.361F, 0.486F, 0.98F);
        renderElongatedBipyramid(mat, vc, 0.22F * s, 0.78F * s, 0.46F * s, 6, -spin * 0.72F,
                0.596F, 0.863F, 0.949F, 0.92F);
        // Air Golden-Buff (#A88654) compressed vacuum-gale rear stabilizer fins
        renderElongatedBipyramid(mat, vc, 0.29F * s, 0.26F * s, 0.66F * s, 6, spin * 0.48F,
                0.659F, 0.525F, 0.329F, 0.90F);

        // 2. Counter-rotating zero-point vacuum-gale (#A88654) & frost-rime (#98DCF2) accelerator rings
        Vec3 flatX = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 flatY = new Vec3(0.0D, 1.0D, 0.0D);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, 0.26D * s), flatX, flatY, 0.20F * s, 0.32F * s, 18,
                0.596F, 0.863F, 0.949F, 0.96F);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, -0.14D * s), flatX, flatY, 0.27F * s, 0.40F * s, 20,
                0.659F, 0.525F, 0.329F, 0.93F);

        // 3. 6 spiraling sub-zero vacuum gale, frost rime & glacial azure slipstream blades!
        float[][] termRgb = {
                {0.596F, 0.863F, 0.949F}, // #98DCF2 Frozen Cyan/Frost
                {0.659F, 0.525F, 0.329F}, // #A88654 Air Golden-Buff
                {0.133F, 0.361F, 0.486F}  // #225C7C Water Deep Azure
        };
        for (int t = 0; t < 6; t++) {
            float tAng = -spin * 1.05F + (float) (Math.PI * 2.0D * t / 6.0D);
            float[] c = termRgb[t % 3];
            Vec3 p0 = new Vec3(Mth.cos(tAng) * 0.14D * s, Mth.sin(tAng) * 0.14D * s, 0.12D * s);
            Vec3 p1 = new Vec3(Mth.cos(tAng + 0.48F) * 0.33D * s, Mth.sin(tAng + 0.48F) * 0.33D * s, -0.96D * s);
            renderLocalSegment(mat, vc, p0, p1, 0.042F * s, c[0], c[1], c[2], 0.95F);
        }
    }

    // =========================================================================
    // ARCHETYPE 58: BLACK-HOLE RAILGUN DART (ESCHATON #55 — #0B0813 / #7012A5 / #D4C2FC)
    // =========================================================================

    private static void renderBlackHoleRailgunDart(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float pulse = 0.96F + 0.09F * Mth.sin(age * 0.60F + (seed & 7));
        float s = scale * 1.44F * pulse;
        float spin = age * 0.68F + (seed & 15) * 0.25F;

        // 1. Event Horizon Void Black (#0B0813) ultra-dense dark-matter needle core + Searing Violet (#7012A5) accretion fire jacket!
        renderElongatedBipyramid(mat, vc, 0.14F * s, 0.98F * s, 0.58F * s, 6, spin,
                0.043F, 0.031F, 0.075F, 0.99F);
        renderElongatedBipyramid(mat, vc, 0.24F * s, 0.80F * s, 0.48F * s, 6, -spin * 0.78F,
                0.439F, 0.071F, 0.647F, 0.93F);
        // Event Edge Chrono-Silver (#D4C2FC) spacetime distortion stabilizer fins
        renderElongatedBipyramid(mat, vc, 0.31F * s, 0.28F * s, 0.68F * s, 6, spin * 0.52F,
                0.831F, 0.761F, 0.988F, 0.92F);

        // 2. Counter-rotating Chrono-Silver (#D4C2FC) & Accretion Violet (#7012A5) distortion lensing halos
        Vec3 flatX = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 flatY = new Vec3(0.0D, 1.0D, 0.0D);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, 0.28D * s), flatX, flatY, 0.22F * s, 0.35F * s, 20,
                0.831F, 0.761F, 0.988F, 0.97F);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, -0.16D * s), flatX, flatY, 0.30F * s, 0.45F * s, 22,
                0.439F, 0.071F, 0.647F, 0.95F);

        // 3. 6 trailing mini-singularity wake filaments (#7012A5 / #D4C2FC / #0B0813)!
        float[][] eschRgb = {
                {0.439F, 0.071F, 0.647F}, // #7012A5 Accretion Disk Searing Violet
                {0.831F, 0.761F, 0.988F}, // #D4C2FC Event Edge Chrono-Silver
                {0.043F, 0.031F, 0.075F}  // #0B0813 Event Horizon Void Black
        };
        for (int t = 0; t < 6; t++) {
            float tAng = -spin * 1.18F + (float) (Math.PI * 2.0D * t / 6.0D);
            float[] c = eschRgb[t % 3];
            Vec3 p0 = new Vec3(Mth.cos(tAng) * 0.16D * s, Mth.sin(tAng) * 0.16D * s, 0.12D * s);
            Vec3 p1 = new Vec3(Mth.cos(tAng + 0.52F) * 0.36D * s, Mth.sin(tAng + 0.52F) * 0.36D * s, -1.04D * s);
            renderLocalSegment(mat, vc, p0, p1, 0.046F * s, c[0], c[1], c[2], 0.97F);
        }
    }

    // =========================================================================
    // ARCHETYPE 59: SEEKING CROWN OF DAWN (APOTHEOSIS #56 — #FFFFFF / #FFE484 / #72F6FF)
    // =========================================================================

    private static void renderSeekingCrownOfDawn(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float pulse = 0.96F + 0.09F * Mth.sin(age * 0.62F + (seed & 7));
        float s = scale * 1.46F * pulse;
        float spin = age * 0.72F + (seed & 15) * 0.25F;

        // 1. Concentrated Supernova Brilliant White (#FFFFFF) white-hole singularity kernel!
        renderElongatedBipyramid(mat, vc, 0.18F * s, 0.44F * s, 0.38F * s, 8, spin,
                1.000F, 1.000F, 1.000F, 0.99F);
        renderElongatedBipyramid(mat, vc, 0.25F * s, 0.32F * s, 0.30F * s, 8, -spin * 0.85F,
                1.000F, 0.894F, 0.518F, 0.93F);

        // 2. Spinning Corona Ring of Living Astral Gold (#FFE484) & Ascendant Prismatic Cyan (#72F6FF)!
        Vec3 crownX = new Vec3(Mth.cos(spin * 0.5F), 0.16D * Mth.sin(spin), 0.0D).normalize();
        Vec3 crownZ = new Vec3(0.0D, 0.16D * Mth.cos(spin), 1.0D).normalize();
        renderLocalRing(mat, vc, Vec3.ZERO, crownX, crownZ, 0.30F * s, 0.48F * s, 24,
                1.000F, 0.894F, 0.518F, 0.98F);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.03D * s, 0.0D), crownX, crownZ, 0.46F * s, 0.55F * s, 24,
                0.447F, 0.965F, 1.000F, 0.95F);

        // 3. 8 Sovereign Living-Gold (#FFE484) & Supernova-White (#FFFFFF) Crown Spires + Prismatic Starlight Wake!
        float[][] apoRgb = {
                {1.000F, 1.000F, 1.000F}, // #FFFFFF Supernova Brilliant White
                {1.000F, 0.894F, 0.518F}, // #FFE484 Celestial Astral Gold
                {0.447F, 0.965F, 1.000F}  // #72F6FF Ascendant Prismatic Cyan
        };
        for (int sp = 0; sp < 8; sp++) {
            float spAng = spin + (float) (Math.PI * 2.0D * sp / 8.0D);
            float[] c = apoRgb[sp % 3];
            Vec3 base = new Vec3(Mth.cos(spAng) * 0.38D * s, 0.02D * s, Mth.sin(spAng) * 0.38D * s);
            Vec3 tip = new Vec3(Mth.cos(spAng) * 0.54D * s, (0.20D + 0.06D * (sp % 2)) * s, Mth.sin(spAng) * 0.54D * s);
            renderLocalSegment(mat, vc, base, tip, 0.044F * s, c[0], c[1], c[2], 0.99F);
        }
        for (int t = 0; t < 6; t++) {
            float tAng = -spin * 1.15F + (float) (Math.PI * 2.0D * t / 6.0D);
            float[] c = apoRgb[t % 3];
            Vec3 p0 = new Vec3(Mth.cos(tAng) * 0.24D * s, Mth.sin(tAng) * 0.24D * s, 0.08D * s);
            Vec3 p1 = new Vec3(Mth.cos(tAng + 0.48F) * 0.38D * s, Mth.sin(tAng + 0.48F) * 0.38D * s, -0.98D * s);
            renderLocalSegment(mat, vc, p0, p1, 0.042F * s, c[0], c[1], c[2], 0.94F);
        }
    }

    // =========================================================================
    // ARCHETYPE 60: SINGULARITY EQUILIBRIUM LANCE (ENTROPICA #57 — #E0E5EC / #1A153B / #FAD02C)
    // =========================================================================

    private static void renderSingularityEquilibriumLance(
            Matrix4f mat, VertexConsumer vc, float scale, float age, int seed
    ) {
        float pulse = 0.96F + 0.08F * Mth.sin(age * 0.64F + (seed & 7));
        float s = scale * 1.50F * pulse;
        float spin = age * 0.74F + (seed & 15) * 0.25F;

        // 1. Ultra-dense Event-Horizon Indigo (#1A153B) core javelin encased in Shifting Chrono-Silver (#E0E5EC) & Genesis Gold (#FAD02C)!
        renderElongatedBipyramid(mat, vc, 0.14F * s, 1.04F * s, 0.60F * s, 6, spin,
                0.102F, 0.082F, 0.231F, 0.99F);
        renderElongatedBipyramid(mat, vc, 0.24F * s, 0.88F * s, 0.50F * s, 6, -spin * 0.82F,
                0.878F, 0.898F, 0.925F, 0.95F);
        renderElongatedBipyramid(mat, vc, 0.32F * s, 0.32F * s, 0.70F * s, 6, spin * 0.54F,
                0.980F, 0.816F, 0.173F, 0.94F);

        // 2. Counter-rotating Chrono-Silver (#E0E5EC) & Genesis Gold (#FAD02C) equilibrium lensing halos
        Vec3 flatX = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 flatY = new Vec3(0.0D, 1.0D, 0.0D);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, 0.30D * s), flatX, flatY, 0.22F * s, 0.36F * s, 22,
                0.878F, 0.898F, 0.925F, 0.98F);
        renderLocalRing(mat, vc, new Vec3(0.0D, 0.0D, -0.18D * s), flatX, flatY, 0.30F * s, 0.46F * s, 24,
                0.980F, 0.816F, 0.173F, 0.96F);

        // 3. Intertwining 6-strand creation/dissolution wake filaments (#E0E5EC / #FAD02C / #1A153B)!
        float[][] entRgb = {
                {0.878F, 0.898F, 0.925F}, // #E0E5EC Shifting Chrono-Silver
                {0.980F, 0.816F, 0.173F}, // #FAD02C Transcendent Genesis Gold
                {0.102F, 0.082F, 0.231F}  // #1A153B Deep Event-Horizon Indigo
        };
        for (int t = 0; t < 6; t++) {
            float tAng = -spin * 1.20F + (float) (Math.PI * 2.0D * t / 6.0D);
            float[] c = entRgb[t % 3];
            Vec3 p0 = new Vec3(Mth.cos(tAng) * 0.18D * s, Mth.sin(tAng) * 0.18D * s, 0.14D * s);
            Vec3 p1 = new Vec3(Mth.cos(tAng + 0.56F) * 0.38D * s, Mth.sin(tAng + 0.56F) * 0.38D * s, -1.06D * s);
            renderLocalSegment(mat, vc, p0, p1, 0.046F * s, c[0], c[1], c[2], 0.97F);
        }
    }

    private static float smoothStep(float t) {
        float c = Mth.clamp(t, 0.0F, 1.0F);
        return c * c * (3.0F - 2.0F * c);
    }

    private static float smoothHash01(float continuousFrame, int saltA, int saltB) {
        int f0 = Mth.floor(continuousFrame);
        float u = smoothStep(continuousFrame - f0);
        return Mth.lerp(u, hash01(f0 + saltA, saltB), hash01(f0 + 1 + saltA, saltB));
    }

    private static float hash01(int a, int b) {
        int h = a * 374761393 + b * 668265263;
        h = (h ^ (h >> 13)) * 1274126177;
        h = h ^ (h >> 16);
        return (h & 0x7FFFFFFF) / (float) 0x7FFFFFFF;
    }
}
