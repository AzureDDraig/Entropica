package ddraig.net.entropica.client.model.armor;

import ddraig.net.entropica.Entropica;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

import java.util.function.BiConsumer;
import java.util.function.Supplier;

/**
 * High-detail 3D LayerDefinitions and ModelLayerLocations for all Entropica armor archetypes.
 */
public final class EntropicaArmorModels {

    private EntropicaArmorModels() {}

    public static final ModelLayerLocation MAGE_HAT = loc("armor_mage_hat");
    public static final ModelLayerLocation CIRCLET = loc("armor_circlet");
    public static final ModelLayerLocation GOGGLES = loc("armor_goggles");
    public static final ModelLayerLocation RESPIRATOR_MASK = loc("armor_respirator_mask");
    public static final ModelLayerLocation CRYO_HELMET = loc("armor_cryo_helmet");
    public static final ModelLayerLocation WADER_HOOD = loc("armor_wader_hood");

    public static final ModelLayerLocation MAGE_ROBE = loc("armor_mage_robe");
    public static final ModelLayerLocation CRYO_PARKA = loc("armor_cryo_parka");
    public static final ModelLayerLocation CAMO_CLOAK = loc("armor_camo_cloak");
    public static final ModelLayerLocation VAPOR_CLOAK = loc("armor_vapor_cloak");
    public static final ModelLayerLocation VOID_MANTLE = loc("armor_void_mantle");

    public static final ModelLayerLocation CRYO_GREAVES = loc("armor_cryo_greaves");
    public static final ModelLayerLocation BARROW_GREAVES = loc("armor_barrow_greaves");

    public static final ModelLayerLocation GRAVITON_BOOTS = loc("armor_graviton_boots");
    public static final ModelLayerLocation CRYO_BOOTS = loc("armor_cryo_boots");
    public static final ModelLayerLocation SILENT_BOOTS = loc("armor_silent_boots");
    public static final ModelLayerLocation CLOUD_CRAMPON_BOOTS = loc("armor_cloud_crampon_boots");
    public static final ModelLayerLocation RIFT_STEP_BOOTS = loc("armor_rift_step_boots");
    public static final ModelLayerLocation GALE_CRAMPON_BOOTS = loc("armor_gale_crampon_boots");
    public static final ModelLayerLocation SPORE_MOCCASIN_BOOTS = loc("armor_spore_moccasin_boots");
    public static final ModelLayerLocation MIRAGE_BOOTS = loc("armor_mirage_boots");
    public static final ModelLayerLocation RESIN_BOOTS = loc("armor_resin_boots");
    public static final ModelLayerLocation STAR_STRIDER_BOOTS = loc("armor_star_strider_boots");
    public static final ModelLayerLocation ABYSSAL_BALLAST_BOOTS = loc("armor_abyssal_ballast_boots");
    public static final ModelLayerLocation BARROW_TREAD_BOOTS = loc("armor_barrow_tread_boots");

    private static ModelLayerLocation loc(String name) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, name), "main");
    }

    public static void registerAll(BiConsumer<ModelLayerLocation, Supplier<LayerDefinition>> registrar) {
        registrar.accept(MAGE_HAT, EntropicaArmorModels::createMageHatLayer);
        registrar.accept(CIRCLET, EntropicaArmorModels::createCircletLayer);
        registrar.accept(GOGGLES, EntropicaArmorModels::createGogglesLayer);
        registrar.accept(RESPIRATOR_MASK, EntropicaArmorModels::createRespiratorMaskLayer);
        registrar.accept(CRYO_HELMET, EntropicaArmorModels::createCryoHelmetLayer);
        registrar.accept(WADER_HOOD, EntropicaArmorModels::createWaderHoodLayer);
        registrar.accept(MAGE_ROBE, EntropicaArmorModels::createMageRobeLayer);
        registrar.accept(CRYO_PARKA, EntropicaArmorModels::createCryoParkaLayer);
        registrar.accept(CAMO_CLOAK, EntropicaArmorModels::createCamoCloakLayer);
        registrar.accept(VAPOR_CLOAK, EntropicaArmorModels::createVaporCloakLayer);
        registrar.accept(VOID_MANTLE, EntropicaArmorModels::createVoidMantleLayer);
        registrar.accept(CRYO_GREAVES, EntropicaArmorModels::createCryoGreavesLayer);
        registrar.accept(BARROW_GREAVES, EntropicaArmorModels::createBarrowGreavesLayer);
        registrar.accept(GRAVITON_BOOTS, EntropicaArmorModels::createGravitonBootsLayer);
        registrar.accept(CRYO_BOOTS, EntropicaArmorModels::createCryoBootsLayer);
        registrar.accept(SILENT_BOOTS, EntropicaArmorModels::createSilentBootsLayer);
        registrar.accept(CLOUD_CRAMPON_BOOTS, EntropicaArmorModels::createCloudCramponBootsLayer);
        registrar.accept(RIFT_STEP_BOOTS, EntropicaArmorModels::createRiftStepBootsLayer);
        registrar.accept(GALE_CRAMPON_BOOTS, EntropicaArmorModels::createGaleCramponBootsLayer);
        registrar.accept(SPORE_MOCCASIN_BOOTS, EntropicaArmorModels::createSporeMoccasinBootsLayer);
        registrar.accept(MIRAGE_BOOTS, EntropicaArmorModels::createMirageBootsLayer);
        registrar.accept(RESIN_BOOTS, EntropicaArmorModels::createResinBootsLayer);
        registrar.accept(STAR_STRIDER_BOOTS, EntropicaArmorModels::createStarStriderBootsLayer);
        registrar.accept(ABYSSAL_BALLAST_BOOTS, EntropicaArmorModels::createAbyssalBallastBootsLayer);
        registrar.accept(BARROW_TREAD_BOOTS, EntropicaArmorModels::createBarrowTreadBootsLayer);
    }

    public static LayerDefinition createMageHatLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.5F, -8.5F, -7.5F, 15.0F, 1.0F, 15.0F)
                .texOffs(0, 17).addBox(-4.5F, -9.8F, -4.5F, 9.0F, 1.5F, 9.0F)
                .texOffs(0, 29).addBox(-4.0F, -13.0F, -4.0F, 8.0F, 4.0F, 8.0F, new CubeDeformation(0.25F))
                .texOffs(38, 17).addBox(-1.5F, -10.42F, -5.1F, 3.0F, 2.0F, 1.0F),
                PartPose.ZERO);
        PartDefinition mid = head.addOrReplaceChild("hat_mid", CubeListBuilder.create()
                .texOffs(32, 29).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 4.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, -12.6F, 0.2F, -0.16F, 0.0F, 0.05F));
        PartDefinition upper = mid.addOrReplaceChild("hat_upper", CubeListBuilder.create()
                .texOffs(0, 42).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -3.8F, 0.4F, -0.28F, 0.0F, 0.07F));
        upper.addOrReplaceChild("hat_tip", CubeListBuilder.create()
                .texOffs(18, 42).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -3.6F, 0.4F, -0.38F, 0.0F, 0.10F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createCircletLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, -7.2F, -4.5F, 9.0F, 2.0F, 9.0F)
                .texOffs(0, 14).addBox(-2.5F, -9.2F, -5.1F, 5.0F, 3.0F, 1.0F)
                .texOffs(14, 14).addBox(-1.0F, -8.8F, -5.7F, 2.0F, 2.5F, 1.0F),
                PartPose.ZERO);
        PartDefinition hr = head.addOrReplaceChild("horn_r", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-0.5F, -3.5F, -1.0F, 1.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(-4.6F, -6.5F, -1.5F, -0.30F, 0.0F, -0.25F));
        hr.addOrReplaceChild("horn_r_tip", CubeListBuilder.create()
                .texOffs(8, 20).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(0.0F, -3.2F, 0.2F, -0.38F, 0.0F, 0.15F));
        PartDefinition hl = head.addOrReplaceChild("horn_l", CubeListBuilder.create()
                .texOffs(16, 20).addBox(-0.5F, -3.5F, -1.0F, 1.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(4.6F, -6.5F, -1.5F, -0.30F, 0.0F, 0.25F));
        hl.addOrReplaceChild("horn_l_tip", CubeListBuilder.create()
                .texOffs(24, 20).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.12F)),
                PartPose.offsetAndRotation(0.0F, -3.2F, 0.2F, -0.38F, 0.0F, -0.15F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createGogglesLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, -5.5F, -4.5F, 9.0F, 2.0F, 9.0F)
                .texOffs(0, 14).addBox(-3.8F, -6.0F, -5.3F, 3.0F, 3.0F, 1.0F)
                .texOffs(10, 14).addBox(0.8F, -6.0F, -5.3F, 3.0F, 3.0F, 1.0F)
                .texOffs(20, 14).addBox(-3.3F, -5.5F, -5.6F, 2.0F, 2.0F, 1.0F)
                .texOffs(28, 14).addBox(1.3F, -5.5F, -5.6F, 2.0F, 2.0F, 1.0F)
                .texOffs(36, 14).addBox(-0.8F, -5.2F, -5.2F, 1.6F, 1.2F, 1.0F),
                PartPose.ZERO);
        head.addOrReplaceChild("veil_back", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-4.5F, 0.0F, 0.0F, 9.0F, 6.0F, 1.0F, new CubeDeformation(-0.14F)),
                PartPose.offsetAndRotation(0.0F, -4.0F, 4.1F, 0.16F, 0.0F, 0.0F));
        head.addOrReplaceChild("veil_r", CubeListBuilder.create()
                .texOffs(22, 20).addBox(-0.5F, 0.0F, -2.5F, 1.0F, 4.0F, 5.0F),
                PartPose.offsetAndRotation(-4.5F, -3.5F, 1.0F, 0.0F, 0.0F, 0.08F));
        head.addOrReplaceChild("veil_l", CubeListBuilder.create()
                .texOffs(36, 20).addBox(-0.5F, 0.0F, -2.5F, 1.0F, 4.0F, 5.0F),
                PartPose.offsetAndRotation(4.5F, -3.5F, 1.0F, 0.0F, 0.0F, -0.08F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createRespiratorMaskLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, -5.8F, -4.4F, 9.0F, 2.0F, 9.0F)
                .texOffs(0, 14).addBox(-3.8F, -6.2F, -5.2F, 7.6F, 3.0F, 1.0F)
                .texOffs(20, 14).addBox(-3.2F, -5.7F, -5.5F, 2.5F, 2.0F, 1.0F)
                .texOffs(28, 14).addBox(0.7F, -5.7F, -5.5F, 2.5F, 2.0F, 1.0F)
                .texOffs(0, 20).addBox(-2.0F, -3.2F, -5.5F, 4.0F, 3.0F, 2.0F)
                .texOffs(14, 20).addBox(-1.2F, -2.8F, -5.9F, 2.4F, 2.2F, 1.0F),
                PartPose.ZERO);
        head.addOrReplaceChild("canister_r", CubeListBuilder.create()
                .texOffs(24, 20).addBox(-1.2F, -1.2F, -1.5F, 2.4F, 2.4F, 3.0F),
                PartPose.offsetAndRotation(-3.6F, -1.8F, -4.4F, 0.12F, 0.35F, 0.0F));
        head.addOrReplaceChild("canister_l", CubeListBuilder.create()
                .texOffs(38, 20).addBox(-1.2F, -1.2F, -1.5F, 2.4F, 2.4F, 3.0F),
                PartPose.offsetAndRotation(3.6F, -1.8F, -4.4F, 0.12F, -0.35F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createCryoHelmetLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, -8.6F, -4.5F, 9.0F, 3.0F, 9.0F)
                .texOffs(0, 13).addBox(-4.6F, -6.2F, -5.1F, 9.2F, 1.5F, 1.5F)
                .texOffs(24, 13).addBox(-1.5F, -8.8F, -5.0F, 3.0F, 2.5F, 1.0F)
                .texOffs(0, 18).addBox(-4.75F, -5.8F, -2.50F, 1.2F, 5.5F, 7.0F, new CubeDeformation(-0.08F))
                .texOffs(18, 18).addBox(3.55F, -5.8F, -2.50F, 1.2F, 5.5F, 7.0F, new CubeDeformation(-0.08F))
                .texOffs(36, 18).addBox(-3.5F, -5.8F, 3.5F, 7.0F, 5.5F, 1.2F),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createWaderHoodLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, -8.5F, -4.5F, 9.0F, 3.2F, 9.0F)
                .texOffs(0, 13).addBox(-3.8F, -6.2F, -5.2F, 7.6F, 2.8F, 1.0F)
                .texOffs(20, 13).addBox(-3.2F, -5.7F, -5.5F, 2.4F, 1.8F, 1.0F)
                .texOffs(28, 13).addBox(0.8F, -5.7F, -5.5F, 2.4F, 1.8F, 1.0F)
                .texOffs(36, 13).addBox(-1.0F, -10.2F, -3.5F, 2.0F, 2.0F, 7.5F)
                .texOffs(0, 20).addBox(-4.75F, -5.5F, -2.42F, 1.2F, 5.0F, 6.8F)
                .texOffs(18, 20).addBox(3.55F, -5.5F, -2.42F, 1.2F, 5.0F, 6.8F)
                .texOffs(36, 20).addBox(-3.5F, -5.5F, 3.5F, 7.0F, 5.0F, 1.2F),
                PartPose.ZERO);
        head.addOrReplaceChild("gill_r", CubeListBuilder.create()
                .texOffs(0, 34).addBox(-0.5F, -2.0F, 0.0F, 1.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(-4.8F, -4.8F, -1.0F, 0.12F, -0.40F, 0.0F));
        head.addOrReplaceChild("gill_l", CubeListBuilder.create()
                .texOffs(12, 34).addBox(-0.5F, -2.0F, 0.0F, 1.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(4.8F, -4.8F, -1.0F, 0.12F, 0.40F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createMageRobeLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("torso_0", CubeListBuilder.create().texOffs(0, 0).addBox(-4.00F, 0.00F, -2.00F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.52F)), PartPose.ZERO);
        body.addOrReplaceChild("collar_back_1", CubeListBuilder.create().texOffs(26, 0).addBox(-4.50F, -2.50F, 0.00F, 9.0F, 3.0F, 1.0F, new CubeDeformation(-0.16F)), PartPose.offsetAndRotation(0.00F, 0.00F, 2.15F, -0.120F, 0.000F, 0.000F));
        body.addOrReplaceChild("collar_r_2", CubeListBuilder.create().texOffs(48, 0).addBox(-1.00F, -2.60F, -2.00F, 2.0F, 3.0F, 4.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(-3.45F, 0.00F, 0.00F, 0.000F, 0.000F, -0.180F));
        body.addOrReplaceChild("collar_l_3", CubeListBuilder.create().texOffs(62, 0).addBox(-1.00F, -2.60F, -2.00F, 2.0F, 3.0F, 4.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(3.45F, 0.00F, 0.00F, 0.000F, 0.000F, 0.180F));
        body.addOrReplaceChild("lapel_r_4", CubeListBuilder.create().texOffs(76, 0).addBox(-1.00F, 0.00F, -0.50F, 2.0F, 8.0F, 1.0F), PartPose.offsetAndRotation(-1.60F, 0.20F, -2.68F, 0.000F, 0.100F, -0.180F));
        body.addOrReplaceChild("lapel_l_5", CubeListBuilder.create().texOffs(84, 0).addBox(-1.00F, 0.00F, -0.50F, 2.0F, 8.0F, 1.0F), PartPose.offsetAndRotation(1.60F, 0.20F, -2.68F, 0.000F, -0.100F, 0.180F));
        body.addOrReplaceChild("sash_6", CubeListBuilder.create().texOffs(92, 0).addBox(-4.50F, 8.00F, -2.50F, 9.0F, 2.0F, 5.0F, new CubeDeformation(0.16F)), PartPose.ZERO);
        body.addOrReplaceChild("buckle_frame_7", CubeListBuilder.create().texOffs(0, 18).addBox(-2.00F, 7.60F, -3.25F, 4.0F, 3.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("buckle_gem_8", CubeListBuilder.create().texOffs(12, 18).addBox(-1.00F, 7.85F, -3.65F, 2.0F, 2.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("stole_top_9", CubeListBuilder.create().texOffs(20, 18).addBox(-2.00F, 0.00F, -0.50F, 4.0F, 4.0F, 1.0F, new CubeDeformation(-0.14F)), PartPose.offsetAndRotation(0.00F, 10.20F, -2.80F, -0.080F, 0.000F, 0.000F));
        body.addOrReplaceChild("stole_bot_10", CubeListBuilder.create().texOffs(32, 18).addBox(-1.50F, 0.00F, -0.50F, 3.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.00F, 14.10F, -3.12F, -0.040F, 0.000F, 0.000F));
        body.addOrReplaceChild("tail_r_11", CubeListBuilder.create().texOffs(42, 18).addBox(-4.20F, 0.00F, 0.00F, 4.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(0.00F, 10.40F, 2.75F, 0.220F, 0.000F, 0.060F));
        body.addOrReplaceChild("tail_l_12", CubeListBuilder.create().texOffs(54, 18).addBox(0.20F, 0.00F, 0.00F, 4.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(0.00F, 10.40F, 2.75F, 0.220F, 0.000F, -0.060F));
        right_arm.addOrReplaceChild("sleeve_r_13", CubeListBuilder.create().texOffs(66, 18).addBox(-3.12F, -2.15F, -2.00F, 4.0F, 9.0F, 4.0F, new CubeDeformation(0.22F)), PartPose.ZERO);
        right_arm.addOrReplaceChild("pauldron_top_r_14", CubeListBuilder.create().texOffs(84, 18).addBox(-2.50F, -1.00F, -2.50F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.18F)), PartPose.offsetAndRotation(-1.45F, -2.10F, 0.00F, 0.000F, 0.000F, -0.180F));
        right_arm.addOrReplaceChild("pauldron_sub_r_15", CubeListBuilder.create().texOffs(106, 18).addBox(-2.50F, -1.00F, -2.50F, 5.0F, 2.0F, 5.0F, new CubeDeformation(-0.14F)), PartPose.offsetAndRotation(-1.45F, -0.30F, 0.00F, 0.000F, 0.000F, -0.080F));
        right_arm.addOrReplaceChild("cuff_mid_r_16", CubeListBuilder.create().texOffs(0, 33).addBox(-3.55F, 6.20F, -2.50F, 5.0F, 2.0F, 5.0F, new CubeDeformation(-0.12F)), PartPose.ZERO);
        right_arm.addOrReplaceChild("cuff_flare_r_17", CubeListBuilder.create().texOffs(22, 33).addBox(-3.80F, 8.00F, -2.50F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.28F)), PartPose.ZERO);
        left_arm.addOrReplaceChild("sleeve_l_18", CubeListBuilder.create().texOffs(44, 33).addBox(-0.88F, -2.15F, -2.00F, 4.0F, 9.0F, 4.0F, new CubeDeformation(0.22F)), PartPose.ZERO);
        left_arm.addOrReplaceChild("pauldron_top_l_19", CubeListBuilder.create().texOffs(62, 33).addBox(-2.50F, -1.00F, -2.50F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.18F)), PartPose.offsetAndRotation(1.45F, -2.10F, 0.00F, 0.000F, 0.000F, 0.180F));
        left_arm.addOrReplaceChild("pauldron_sub_l_20", CubeListBuilder.create().texOffs(84, 33).addBox(-2.50F, -1.00F, -2.50F, 5.0F, 2.0F, 5.0F, new CubeDeformation(-0.14F)), PartPose.offsetAndRotation(1.45F, -0.30F, 0.00F, 0.000F, 0.000F, 0.080F));
        left_arm.addOrReplaceChild("cuff_mid_l_21", CubeListBuilder.create().texOffs(106, 33).addBox(-1.45F, 6.20F, -2.50F, 5.0F, 2.0F, 5.0F, new CubeDeformation(-0.12F)), PartPose.ZERO);
        left_arm.addOrReplaceChild("cuff_flare_l_22", CubeListBuilder.create().texOffs(0, 48).addBox(-1.20F, 8.00F, -2.50F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.28F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createCryoParkaLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("torso_0", CubeListBuilder.create().texOffs(0, 0).addBox(-4.00F, 0.00F, -2.00F, 8.0F, 11.0F, 4.0F, new CubeDeformation(0.52F)), PartPose.ZERO);
        body.addOrReplaceChild("plate_r_1", CubeListBuilder.create().texOffs(26, 0).addBox(-3.90F, 1.35F, -2.95F, 3.0F, 5.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("plate_l_2", CubeListBuilder.create().texOffs(36, 0).addBox(0.90F, 1.35F, -2.95F, 3.0F, 5.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("core_bezel_3", CubeListBuilder.create().texOffs(46, 0).addBox(-1.50F, 1.80F, -3.15F, 3.0F, 4.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("core_gem_4", CubeListBuilder.create().texOffs(56, 0).addBox(-1.00F, 2.30F, -3.55F, 2.0F, 3.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("collar_r_5", CubeListBuilder.create().texOffs(64, 0).addBox(-4.80F, -1.80F, -2.95F, 2.0F, 3.0F, 5.0F), PartPose.ZERO);
        body.addOrReplaceChild("collar_l_6", CubeListBuilder.create().texOffs(80, 0).addBox(2.80F, -1.80F, -2.95F, 2.0F, 3.0F, 5.0F), PartPose.ZERO);
        body.addOrReplaceChild("collar_b_7", CubeListBuilder.create().texOffs(96, 0).addBox(-3.50F, -2.20F, 1.40F, 7.0F, 3.0F, 2.0F), PartPose.ZERO);
        body.addOrReplaceChild("hood_1_8", CubeListBuilder.create().texOffs(0, 17).addBox(-3.80F, 0.00F, 0.00F, 8.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.00F, 0.40F, 2.65F, 0.200F, 0.000F, 0.000F));
        body.addOrReplaceChild("hood_2_9", CubeListBuilder.create().texOffs(24, 17).addBox(-3.00F, 0.00F, 0.00F, 6.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0.00F, 3.60F, 3.35F, 0.100F, 0.000F, 0.000F));
        body.addOrReplaceChild("belt_10", CubeListBuilder.create().texOffs(42, 17).addBox(-4.50F, 8.00F, -2.50F, 9.0F, 2.0F, 5.0F, new CubeDeformation(0.16F)), PartPose.ZERO);
        body.addOrReplaceChild("buckle_11", CubeListBuilder.create().texOffs(72, 17).addBox(-1.50F, 7.60F, -3.25F, 3.0F, 2.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("pouch_r_12", CubeListBuilder.create().texOffs(82, 17).addBox(-4.30F, 7.60F, -3.45F, 2.0F, 3.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("pouch_l_13", CubeListBuilder.create().texOffs(90, 17).addBox(2.30F, 7.60F, -3.45F, 2.0F, 3.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("hem_fur_14", CubeListBuilder.create().texOffs(98, 17).addBox(-4.50F, 10.30F, -2.50F, 9.0F, 2.0F, 5.0F, new CubeDeformation(0.24F)), PartPose.ZERO);
        right_arm.addOrReplaceChild("sleeve_r_15", CubeListBuilder.create().texOffs(0, 26).addBox(-3.12F, -2.15F, -2.00F, 4.0F, 10.0F, 4.0F, new CubeDeformation(0.22F)), PartPose.ZERO);
        right_arm.addOrReplaceChild("pad_top_r_16", CubeListBuilder.create().texOffs(18, 26).addBox(-2.50F, -1.00F, -2.50F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.18F)), PartPose.offsetAndRotation(-1.45F, -1.90F, 0.00F, 0.000F, 0.000F, -0.140F));
        right_arm.addOrReplaceChild("pad_rim_r_17", CubeListBuilder.create().texOffs(40, 26).addBox(-3.55F, 0.55F, -2.50F, 5.0F, 1.0F, 5.0F, new CubeDeformation(-0.12F)), PartPose.ZERO);
        right_arm.addOrReplaceChild("cuff_r_18", CubeListBuilder.create().texOffs(62, 26).addBox(-3.65F, 7.00F, -2.50F, 5.0F, 3.0F, 5.0F, new CubeDeformation(-0.10F)), PartPose.ZERO);
        left_arm.addOrReplaceChild("sleeve_l_19", CubeListBuilder.create().texOffs(84, 26).addBox(-0.88F, -2.15F, -2.00F, 4.0F, 10.0F, 4.0F, new CubeDeformation(0.22F)), PartPose.ZERO);
        left_arm.addOrReplaceChild("pad_top_l_20", CubeListBuilder.create().texOffs(102, 26).addBox(-2.50F, -1.00F, -2.50F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.18F)), PartPose.offsetAndRotation(1.45F, -1.90F, 0.00F, 0.000F, 0.000F, 0.140F));
        left_arm.addOrReplaceChild("pad_rim_l_21", CubeListBuilder.create().texOffs(0, 42).addBox(-1.45F, 0.55F, -2.50F, 5.0F, 1.0F, 5.0F, new CubeDeformation(-0.12F)), PartPose.ZERO);
        left_arm.addOrReplaceChild("cuff_l_22", CubeListBuilder.create().texOffs(22, 42).addBox(-1.35F, 7.00F, -2.50F, 5.0F, 3.0F, 5.0F, new CubeDeformation(-0.10F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createCamoCloakLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("tunic_0", CubeListBuilder.create().texOffs(0, 0).addBox(-4.00F, 0.00F, -2.00F, 8.0F, 11.0F, 4.0F, new CubeDeformation(0.42F)), PartPose.ZERO);
        body.addOrReplaceChild("bandolier_1", CubeListBuilder.create().texOffs(26, 0).addBox(-1.00F, -5.50F, -0.50F, 2.0F, 11.0F, 1.0F), PartPose.offsetAndRotation(0.00F, 5.20F, -2.62F, 0.000F, 0.000F, -0.520F));
        body.addOrReplaceChild("belt_2", CubeListBuilder.create().texOffs(34, 0).addBox(-4.50F, 8.20F, -2.50F, 9.0F, 2.0F, 5.0F, new CubeDeformation(0.12F)), PartPose.ZERO);
        body.addOrReplaceChild("satchel_3", CubeListBuilder.create().texOffs(64, 0).addBox(1.80F, 7.50F, -3.30F, 3.0F, 3.0F, 2.0F), PartPose.ZERO);
        body.addOrReplaceChild("cowl_r_4", CubeListBuilder.create().texOffs(76, 0).addBox(-2.50F, -1.50F, -2.80F, 5.0F, 3.0F, 6.0F), PartPose.offsetAndRotation(-2.85F, -0.50F, 0.00F, 0.000F, 0.000F, -0.100F));
        body.addOrReplaceChild("cowl_l_5", CubeListBuilder.create().texOffs(100, 0).addBox(-2.50F, -1.50F, -2.80F, 5.0F, 3.0F, 6.0F), PartPose.offsetAndRotation(2.85F, -0.50F, 0.00F, 0.000F, 0.000F, 0.100F));
        body.addOrReplaceChild("cowl_back_6", CubeListBuilder.create().texOffs(0, 17).addBox(-4.00F, -2.20F, 1.40F, 8.0F, 3.0F, 2.0F, new CubeDeformation(0.22F)), PartPose.ZERO);
        body.addOrReplaceChild("brooch_frame_7", CubeListBuilder.create().texOffs(22, 17).addBox(-1.50F, 0.60F, -3.20F, 3.0F, 2.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("brooch_leaf_8", CubeListBuilder.create().texOffs(32, 17).addBox(-1.00F, 0.90F, -3.60F, 2.0F, 2.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("cape_top_9", CubeListBuilder.create().texOffs(40, 17).addBox(-4.00F, 0.00F, 0.00F, 8.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(0.00F, 0.50F, 2.75F, 0.140F, 0.000F, 0.000F));
        body.addOrReplaceChild("cape_mid_10", CubeListBuilder.create().texOffs(60, 17).addBox(-4.50F, 0.00F, 0.00F, 9.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(0.00F, 5.65F, 3.50F, 0.200F, 0.000F, 0.000F));
        body.addOrReplaceChild("frond_r_11", CubeListBuilder.create().texOffs(82, 17).addBox(-1.50F, 0.00F, 0.00F, 3.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(-2.70F, 10.75F, 4.55F, 0.240F, -0.060F, 0.100F));
        body.addOrReplaceChild("frond_c_12", CubeListBuilder.create().texOffs(92, 17).addBox(-1.50F, 0.00F, 0.00F, 3.0F, 7.0F, 1.0F), PartPose.offsetAndRotation(0.00F, 10.75F, 4.75F, 0.280F, 0.000F, 0.000F));
        body.addOrReplaceChild("frond_l_13", CubeListBuilder.create().texOffs(102, 17).addBox(-1.50F, 0.00F, 0.00F, 3.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(2.70F, 10.75F, 4.55F, 0.240F, 0.060F, -0.100F));
        right_arm.addOrReplaceChild("drape_top_r_14", CubeListBuilder.create().texOffs(0, 27).addBox(-2.50F, -1.50F, -2.50F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.18F)), PartPose.offsetAndRotation(-1.40F, -1.35F, 0.00F, 0.000F, 0.000F, -0.120F));
        right_arm.addOrReplaceChild("drape_sub_r_15", CubeListBuilder.create().texOffs(22, 27).addBox(-3.65F, 0.30F, -2.50F, 5.0F, 3.0F, 5.0F, new CubeDeformation(-0.16F)), PartPose.ZERO);
        left_arm.addOrReplaceChild("drape_top_l_16", CubeListBuilder.create().texOffs(44, 27).addBox(-2.50F, -1.50F, -2.50F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.18F)), PartPose.offsetAndRotation(1.40F, -1.35F, 0.00F, 0.000F, 0.000F, 0.120F));
        left_arm.addOrReplaceChild("drape_sub_l_17", CubeListBuilder.create().texOffs(66, 27).addBox(-1.35F, 0.30F, -2.50F, 5.0F, 3.0F, 5.0F, new CubeDeformation(-0.16F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createVaporCloakLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("harness_0", CubeListBuilder.create().texOffs(0, 0).addBox(-4.00F, 0.00F, -2.00F, 8.0F, 11.0F, 4.0F, new CubeDeformation(0.44F)), PartPose.ZERO);
        body.addOrReplaceChild("rib_r_1", CubeListBuilder.create().texOffs(26, 0).addBox(-3.40F, 1.50F, -2.80F, 2.0F, 7.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("rib_l_2", CubeListBuilder.create().texOffs(34, 0).addBox(1.40F, 1.50F, -2.80F, 2.0F, 7.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("belt_3", CubeListBuilder.create().texOffs(42, 0).addBox(-4.50F, 8.20F, -2.50F, 9.0F, 2.0F, 5.0F, new CubeDeformation(0.14F)), PartPose.ZERO);
        body.addOrReplaceChild("clasp_frame_4", CubeListBuilder.create().texOffs(72, 0).addBox(-2.00F, 0.80F, -3.10F, 4.0F, 2.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("clasp_gem_5", CubeListBuilder.create().texOffs(84, 0).addBox(-1.00F, 1.10F, -3.50F, 2.0F, 2.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("collar_b_6", CubeListBuilder.create().texOffs(92, 0).addBox(-4.50F, -2.60F, 0.00F, 9.0F, 3.0F, 1.0F, new CubeDeformation(-0.18F)), PartPose.offsetAndRotation(0.00F, 0.00F, 2.05F, -0.100F, 0.000F, 0.000F));
        body.addOrReplaceChild("collar_r_7", CubeListBuilder.create().texOffs(114, 0).addBox(-1.00F, -2.50F, -2.00F, 2.0F, 3.0F, 4.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(-3.30F, 0.00F, 0.00F, 0.000F, 0.000F, -0.160F));
        body.addOrReplaceChild("collar_l_8", CubeListBuilder.create().texOffs(0, 17).addBox(-1.00F, -2.50F, -2.00F, 2.0F, 3.0F, 4.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(3.30F, 0.00F, 0.00F, 0.000F, 0.000F, 0.160F));
        body.addOrReplaceChild("pipe_r_9", CubeListBuilder.create().texOffs(14, 17).addBox(-1.00F, -2.50F, -1.00F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(-2.15F, 0.20F, 2.85F, -0.240F, 0.000F, -0.160F));
        body.addOrReplaceChild("pipe_l_10", CubeListBuilder.create().texOffs(24, 17).addBox(-1.00F, -2.50F, -1.00F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(2.15F, 0.20F, 2.85F, -0.240F, 0.000F, 0.160F));
        body.addOrReplaceChild("cape_top_11", CubeListBuilder.create().texOffs(34, 17).addBox(-4.00F, 0.00F, 0.00F, 8.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(0.00F, 0.60F, 2.78F, 0.140F, 0.000F, 0.000F));
        body.addOrReplaceChild("pleat_r_12", CubeListBuilder.create().texOffs(54, 17).addBox(-1.50F, 0.00F, 0.00F, 3.0F, 10.0F, 1.0F), PartPose.offsetAndRotation(-2.80F, 5.75F, 3.55F, 0.200F, -0.080F, 0.060F));
        body.addOrReplaceChild("pleat_c_13", CubeListBuilder.create().texOffs(64, 17).addBox(-2.00F, 0.00F, 0.00F, 4.0F, 11.0F, 1.0F), PartPose.offsetAndRotation(0.00F, 5.75F, 3.80F, 0.240F, 0.000F, 0.000F));
        body.addOrReplaceChild("pleat_l_14", CubeListBuilder.create().texOffs(76, 17).addBox(-1.50F, 0.00F, 0.00F, 3.0F, 10.0F, 1.0F), PartPose.offsetAndRotation(2.80F, 5.75F, 3.55F, 0.200F, 0.080F, -0.060F));
        right_arm.addOrReplaceChild("pauldron_r_15", CubeListBuilder.create().texOffs(86, 17).addBox(-2.50F, -1.50F, -2.50F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.18F)), PartPose.offsetAndRotation(-1.40F, -1.40F, 0.00F, 0.000F, 0.000F, -0.150F));
        right_arm.addOrReplaceChild("louvre_r_16", CubeListBuilder.create().texOffs(0, 31).addBox(-3.70F, 0.20F, -2.50F, 5.0F, 2.0F, 5.0F, new CubeDeformation(-0.16F)), PartPose.ZERO);
        left_arm.addOrReplaceChild("pauldron_l_17", CubeListBuilder.create().texOffs(22, 31).addBox(-2.50F, -1.50F, -2.50F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.18F)), PartPose.offsetAndRotation(1.40F, -1.40F, 0.00F, 0.000F, 0.000F, 0.150F));
        left_arm.addOrReplaceChild("louvre_l_18", CubeListBuilder.create().texOffs(44, 31).addBox(-1.30F, 0.20F, -2.50F, 5.0F, 2.0F, 5.0F, new CubeDeformation(-0.16F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createVoidMantleLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("torso_0", CubeListBuilder.create().texOffs(0, 0).addBox(-4.00F, 0.00F, -2.00F, 8.0F, 11.0F, 4.0F, new CubeDeformation(0.35F)), PartPose.ZERO);
        body.addOrReplaceChild("scarf_top_1", CubeListBuilder.create().texOffs(26, 0).addBox(-2.00F, 2.60F, -2.80F, 4.0F, 4.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("scarf_bot_2", CubeListBuilder.create().texOffs(38, 0).addBox(-1.50F, 6.70F, -2.95F, 3.0F, 5.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("collar_b_3", CubeListBuilder.create().texOffs(48, 0).addBox(-4.20F, -2.80F, 0.00F, 8.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.00F, 0.00F, 1.75F, -0.180F, 0.000F, 0.000F));
        body.addOrReplaceChild("collar_r_4", CubeListBuilder.create().texOffs(68, 0).addBox(-1.00F, -2.60F, -2.00F, 2.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(-3.50F, 0.00F, 0.00F, 0.000F, 0.000F, -0.180F));
        body.addOrReplaceChild("collar_l_5", CubeListBuilder.create().texOffs(82, 0).addBox(-1.00F, -2.60F, -2.00F, 2.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(3.50F, 0.00F, 0.00F, 0.000F, 0.000F, 0.180F));
        body.addOrReplaceChild("clasp_frame_6", CubeListBuilder.create().texOffs(96, 0).addBox(-2.00F, 0.40F, -3.05F, 4.0F, 2.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("clasp_gem_7", CubeListBuilder.create().texOffs(108, 0).addBox(-1.00F, 0.70F, -3.45F, 2.0F, 2.0F, 1.0F), PartPose.ZERO);
        body.addOrReplaceChild("cape_top_8", CubeListBuilder.create().texOffs(0, 17).addBox(-4.00F, 0.00F, 0.00F, 8.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(0.00F, 0.60F, 2.75F, 0.140F, 0.000F, 0.000F));
        body.addOrReplaceChild("cape_mid_9", CubeListBuilder.create().texOffs(20, 17).addBox(-4.50F, 0.00F, 0.00F, 9.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(0.00F, 5.75F, 3.55F, 0.200F, 0.000F, 0.000F));
        body.addOrReplaceChild("tail_r_10", CubeListBuilder.create().texOffs(42, 17).addBox(-4.20F, 0.00F, 0.00F, 4.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(0.00F, 10.90F, 4.65F, 0.240F, 0.000F, 0.060F));
        body.addOrReplaceChild("tail_l_11", CubeListBuilder.create().texOffs(54, 17).addBox(0.20F, 0.00F, 0.00F, 4.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(0.00F, 10.90F, 4.65F, 0.240F, 0.000F, -0.060F));
        body.addOrReplaceChild("tip_gem_r_12", CubeListBuilder.create().texOffs(66, 17).addBox(-3.70F, 0.00F, 0.00F, 3.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.00F, 16.80F, 6.15F, 0.260F, 0.000F, 0.060F));
        body.addOrReplaceChild("tip_gem_l_13", CubeListBuilder.create().texOffs(76, 17).addBox(0.70F, 0.00F, 0.00F, 3.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.00F, 16.80F, 6.15F, 0.260F, 0.000F, -0.060F));
        right_arm.addOrReplaceChild("drape_r_14", CubeListBuilder.create().texOffs(86, 17).addBox(-2.50F, -1.50F, -2.50F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.18F)), PartPose.offsetAndRotation(-1.50F, -1.35F, 0.00F, 0.000F, 0.000F, -0.140F));
        right_arm.addOrReplaceChild("rim_r_15", CubeListBuilder.create().texOffs(108, 17).addBox(-3.32F, 0.95F, -2.00F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.48F)), PartPose.ZERO);
        right_arm.addOrReplaceChild("shard1_r_16", CubeListBuilder.create().texOffs(0, 27).addBox(-1.00F, -3.50F, -1.00F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(-4.10F, -2.10F, -0.80F, 0.120F, 0.000F, -0.480F));
        right_arm.addOrReplaceChild("shard2_r_17", CubeListBuilder.create().texOffs(10, 27).addBox(-0.50F, -2.50F, -0.50F, 1.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(-3.60F, -2.50F, 1.30F, -0.220F, 0.000F, -0.320F));
        left_arm.addOrReplaceChild("drape_l_18", CubeListBuilder.create().texOffs(18, 27).addBox(-2.50F, -1.50F, -2.50F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.18F)), PartPose.offsetAndRotation(1.50F, -1.35F, 0.00F, 0.000F, 0.000F, 0.140F));
        left_arm.addOrReplaceChild("rim_l_19", CubeListBuilder.create().texOffs(40, 27).addBox(-0.68F, 0.95F, -2.00F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.48F)), PartPose.ZERO);
        left_arm.addOrReplaceChild("shard1_l_20", CubeListBuilder.create().texOffs(58, 27).addBox(-1.00F, -3.50F, -1.00F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(4.10F, -2.10F, -0.80F, 0.120F, 0.000F, 0.480F));
        left_arm.addOrReplaceChild("shard2_l_21", CubeListBuilder.create().texOffs(68, 27).addBox(-0.50F, -2.50F, -0.50F, 1.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(3.60F, -2.50F, 1.30F, -0.220F, 0.000F, 0.320F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createCryoGreavesLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("waist_fur_0", CubeListBuilder.create().texOffs(0, 0).addBox(-4.00F, 9.10F, -2.00F, 8.0F, 3.0F, 4.0F, new CubeDeformation(0.34F)), PartPose.ZERO);
        body.addOrReplaceChild("buckle_1", CubeListBuilder.create().texOffs(26, 0).addBox(-1.50F, 9.20F, -2.95F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.12F)), PartPose.ZERO);
        body.addOrReplaceChild("pelvis_ice_2", CubeListBuilder.create().texOffs(36, 0).addBox(-2.00F, 10.20F, -2.55F, 4.0F, 2.0F, 1.0F, new CubeDeformation(-0.08F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("hip_pouch_l_3", CubeListBuilder.create().texOffs(48, 0).addBox(2.48F, 1.50F, -1.50F, 2.0F, 3.0F, 3.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("pouch_flap_l_4", CubeListBuilder.create().texOffs(60, 0).addBox(2.48F, 0.60F, -1.70F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.14F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("gear_loop_r_5", CubeListBuilder.create().texOffs(72, 0).addBox(-3.62F, 0.90F, -1.20F, 1.0F, 3.0F, 3.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("thigh_r_6", CubeListBuilder.create().texOffs(82, 0).addBox(-2.11F, 0.45F, -2.00F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.16F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("conduit_r_7", CubeListBuilder.create().texOffs(100, 0).addBox(-1.20F, 0.80F, -2.58F, 2.0F, 3.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("pad_r_8", CubeListBuilder.create().texOffs(108, 0).addBox(-3.40F, 3.30F, -1.60F, 1.0F, 3.0F, 3.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("knee_fur_r_9", CubeListBuilder.create().texOffs(0, 14).addBox(-2.48F, 2.85F, -2.00F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.22F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("shin_r_10", CubeListBuilder.create().texOffs(18, 14).addBox(-1.60F, 5.15F, -2.50F, 3.0F, 2.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("cuff_r_11", CubeListBuilder.create().texOffs(28, 14).addBox(-2.48F, 7.20F, -2.00F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.22F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("thigh_l_12", CubeListBuilder.create().texOffs(46, 14).addBox(-1.96F, 0.60F, -2.00F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.10F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("conduit_l_13", CubeListBuilder.create().texOffs(64, 14).addBox(-0.80F, 0.80F, -2.58F, 2.0F, 3.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("pad_l_14", CubeListBuilder.create().texOffs(72, 14).addBox(2.40F, 3.90F, -1.60F, 1.0F, 3.0F, 3.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("knee_fur_l_15", CubeListBuilder.create().texOffs(82, 14).addBox(-1.52F, 2.85F, -2.00F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.22F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("shin_l_16", CubeListBuilder.create().texOffs(100, 14).addBox(-1.40F, 5.15F, -2.50F, 3.0F, 2.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("cuff_l_17", CubeListBuilder.create().texOffs(110, 14).addBox(-1.52F, 7.20F, -2.00F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.22F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createBarrowGreavesLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("girdle_0", CubeListBuilder.create().texOffs(0, 0).addBox(-4.00F, 9.10F, -2.00F, 8.0F, 3.0F, 4.0F, new CubeDeformation(0.34F)), PartPose.ZERO);
        body.addOrReplaceChild("girdle_skull_1", CubeListBuilder.create().texOffs(26, 0).addBox(-1.50F, 9.20F, -2.95F, 3.0F, 2.0F, 1.0F, new CubeDeformation(-0.08F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("leg_r_2", CubeListBuilder.create().texOffs(36, 0).addBox(-2.11F, 0.45F, -2.00F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.16F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("tasset1_r_3", CubeListBuilder.create().texOffs(54, 0).addBox(-0.50F, -1.20F, -2.00F, 1.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(-2.95F, 1.75F, 0.00F, 0.000F, 0.000F, -0.180F));
        right_leg.addOrReplaceChild("tasset2_r_4", CubeListBuilder.create().texOffs(66, 0).addBox(-0.50F, -1.20F, -1.50F, 1.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-2.95F, 4.15F, 0.00F, 0.000F, 0.000F, -0.140F));
        right_leg.addOrReplaceChild("rune_band_r_5", CubeListBuilder.create().texOffs(76, 0).addBox(-2.48F, 2.75F, -2.00F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.22F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("skull_main_r_6", CubeListBuilder.create().texOffs(94, 0).addBox(-1.70F, 3.75F, -2.85F, 3.0F, 2.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("skull_brow_r_7", CubeListBuilder.create().texOffs(104, 0).addBox(-1.70F, 3.30F, -3.20F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.12F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("skull_jaw_r_8", CubeListBuilder.create().texOffs(114, 0).addBox(-1.20F, 5.85F, -2.95F, 2.0F, 1.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("shin_ridge_r_9", CubeListBuilder.create().texOffs(0, 14).addBox(-1.20F, 6.85F, -2.55F, 2.0F, 1.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("bone_rim_r_10", CubeListBuilder.create().texOffs(8, 14).addBox(-2.48F, 7.20F, -2.00F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.22F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("leg_l_11", CubeListBuilder.create().texOffs(26, 14).addBox(-1.96F, 0.60F, -2.00F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.10F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("tasset1_l_12", CubeListBuilder.create().texOffs(44, 14).addBox(-0.50F, -1.20F, -2.00F, 1.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(2.95F, 1.75F, 0.00F, 0.000F, 0.000F, 0.180F));
        left_leg.addOrReplaceChild("tasset2_l_13", CubeListBuilder.create().texOffs(56, 14).addBox(-0.50F, -1.20F, -1.50F, 1.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(2.95F, 4.15F, 0.00F, 0.000F, 0.000F, 0.140F));
        left_leg.addOrReplaceChild("rune_band_l_14", CubeListBuilder.create().texOffs(66, 14).addBox(-1.52F, 2.75F, -2.00F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.22F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("skull_main_l_15", CubeListBuilder.create().texOffs(84, 14).addBox(-1.30F, 3.75F, -2.85F, 3.0F, 2.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("skull_brow_l_16", CubeListBuilder.create().texOffs(94, 14).addBox(-1.30F, 3.30F, -3.20F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.12F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("skull_jaw_l_17", CubeListBuilder.create().texOffs(104, 14).addBox(-0.80F, 5.85F, -2.95F, 2.0F, 1.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("shin_ridge_l_18", CubeListBuilder.create().texOffs(112, 14).addBox(-0.80F, 6.85F, -2.55F, 2.0F, 1.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("bone_rim_l_19", CubeListBuilder.create().texOffs(0, 28).addBox(-1.52F, 7.20F, -2.00F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.22F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createGravitonBootsLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
        right_leg.addOrReplaceChild("chassis_r_0", CubeListBuilder.create().texOffs(0, 0).addBox(-2.22F, 5.92F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.28F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("collar_r_1", CubeListBuilder.create().texOffs(18, 0).addBox(-2.52F, 4.75F, -2.00F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.38F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("shin_strut_r_2", CubeListBuilder.create().texOffs(36, 0).addBox(-1.70F, 6.50F, -2.75F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("shin_core_r_3", CubeListBuilder.create().texOffs(46, 0).addBox(-0.70F, 6.90F, -3.10F, 1.0F, 2.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("toe_cap_r_4", CubeListBuilder.create().texOffs(52, 0).addBox(-2.35F, 9.00F, -3.45F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.04F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("heel_cap_r_5", CubeListBuilder.create().texOffs(66, 0).addBox(-1.70F, 8.20F, 2.40F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("sole_frame_r_6", CubeListBuilder.create().texOffs(76, 0).addBox(-2.50F, 11.05F, -3.55F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.32F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("repulsor_r_7", CubeListBuilder.create().texOffs(98, 0).addBox(-2.32F, 12.00F, -3.30F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("pod_r_8", CubeListBuilder.create().texOffs(118, 0).addBox(-0.50F, -2.00F, -1.50F, 1.0F, 4.0F, 3.0F), PartPose.offsetAndRotation(-3.25F, 8.20F, 0.00F, 0.120F, 0.000F, -0.200F));
        right_leg.addOrReplaceChild("coil_r_9", CubeListBuilder.create().texOffs(0, 11).addBox(-0.50F, -1.50F, -1.00F, 1.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(-4.05F, 8.30F, 0.00F, 0.120F, 0.000F, -0.200F));
        right_leg.addOrReplaceChild("rear_vane_r_10", CubeListBuilder.create().texOffs(8, 11).addBox(-1.20F, -1.50F, 0.00F, 2.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0.00F, 7.60F, 2.60F, 0.300F, 0.000F, 0.000F));
        left_leg.addOrReplaceChild("chassis_l_11", CubeListBuilder.create().texOffs(18, 11).addBox(-1.88F, 6.08F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.20F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("collar_l_12", CubeListBuilder.create().texOffs(36, 11).addBox(-1.48F, 4.75F, -2.00F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.38F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("shin_strut_l_13", CubeListBuilder.create().texOffs(54, 11).addBox(-1.30F, 6.50F, -2.75F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("shin_core_l_14", CubeListBuilder.create().texOffs(64, 11).addBox(-0.30F, 6.90F, -3.10F, 1.0F, 2.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("toe_cap_l_15", CubeListBuilder.create().texOffs(70, 11).addBox(-1.65F, 9.00F, -3.45F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.04F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("heel_cap_l_16", CubeListBuilder.create().texOffs(84, 11).addBox(-1.30F, 8.20F, 2.40F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("sole_frame_l_17", CubeListBuilder.create().texOffs(94, 11).addBox(-1.50F, 11.05F, -3.55F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.32F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("repulsor_l_18", CubeListBuilder.create().texOffs(0, 22).addBox(-1.68F, 12.00F, -3.30F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("pod_l_19", CubeListBuilder.create().texOffs(20, 22).addBox(-0.50F, -2.00F, -1.50F, 1.0F, 4.0F, 3.0F), PartPose.offsetAndRotation(3.25F, 8.20F, 0.00F, 0.120F, 0.000F, 0.200F));
        left_leg.addOrReplaceChild("coil_l_20", CubeListBuilder.create().texOffs(30, 22).addBox(-0.50F, -1.50F, -1.00F, 1.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(4.05F, 8.30F, 0.00F, 0.120F, 0.000F, 0.200F));
        left_leg.addOrReplaceChild("rear_vane_l_21", CubeListBuilder.create().texOffs(38, 22).addBox(-0.80F, -1.50F, 0.00F, 2.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0.00F, 7.60F, 2.60F, 0.300F, 0.000F, 0.000F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createCryoBootsLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
        right_leg.addOrReplaceChild("chassis_r_0", CubeListBuilder.create().texOffs(0, 0).addBox(-2.20F, 5.92F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.36F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("fur_cuff_r_1", CubeListBuilder.create().texOffs(18, 0).addBox(-2.58F, 4.55F, -2.00F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.44F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("conduit_r_2", CubeListBuilder.create().texOffs(36, 0).addBox(-1.10F, 6.60F, -2.72F, 2.0F, 3.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("toe_cap_r_3", CubeListBuilder.create().texOffs(44, 0).addBox(-2.35F, 8.95F, -3.50F, 4.0F, 2.0F, 2.0F, new CubeDeformation(-0.04F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("heel_guard_r_4", CubeListBuilder.create().texOffs(58, 0).addBox(-1.70F, 8.40F, 2.38F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("ankle_pad_r_5", CubeListBuilder.create().texOffs(68, 0).addBox(-3.65F, 6.90F, -1.50F, 1.0F, 3.0F, 3.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("buckle_strap_r_6", CubeListBuilder.create().texOffs(78, 0).addBox(-0.50F, -1.00F, -2.54F, 1.0F, 2.0F, 5.0F), PartPose.offsetAndRotation(-3.22F, 8.35F, 0.00F, 0.000F, 0.000F, -0.140F));
        right_leg.addOrReplaceChild("sole_welt_r_7", CubeListBuilder.create().texOffs(92, 0).addBox(-2.56F, 11.05F, -3.60F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.32F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("tread_front_r_8", CubeListBuilder.create().texOffs(114, 0).addBox(-2.25F, 12.02F, -3.40F, 4.0F, 1.0F, 2.0F, new CubeDeformation(-0.08F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("tread_heel_r_9", CubeListBuilder.create().texOffs(0, 11).addBox(-2.25F, 12.02F, 0.40F, 4.0F, 1.0F, 2.0F, new CubeDeformation(-0.08F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("chassis_l_10", CubeListBuilder.create().texOffs(14, 11).addBox(-1.90F, 6.08F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.29F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("fur_cuff_l_11", CubeListBuilder.create().texOffs(32, 11).addBox(-1.42F, 4.55F, -2.00F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.44F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("conduit_l_12", CubeListBuilder.create().texOffs(50, 11).addBox(-0.90F, 6.60F, -2.72F, 2.0F, 3.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("toe_cap_l_13", CubeListBuilder.create().texOffs(58, 11).addBox(-1.65F, 8.95F, -3.50F, 4.0F, 2.0F, 2.0F, new CubeDeformation(-0.04F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("heel_guard_l_14", CubeListBuilder.create().texOffs(72, 11).addBox(-1.30F, 8.40F, 2.38F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("ankle_pad_l_15", CubeListBuilder.create().texOffs(82, 11).addBox(2.65F, 6.90F, -1.50F, 1.0F, 3.0F, 3.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("buckle_strap_l_16", CubeListBuilder.create().texOffs(92, 11).addBox(-0.50F, -1.00F, -2.54F, 1.0F, 2.0F, 5.0F), PartPose.offsetAndRotation(3.22F, 8.35F, 0.00F, 0.000F, 0.000F, 0.140F));
        left_leg.addOrReplaceChild("sole_welt_l_17", CubeListBuilder.create().texOffs(106, 11).addBox(-1.44F, 11.05F, -3.60F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.32F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("tread_front_l_18", CubeListBuilder.create().texOffs(0, 22).addBox(-1.75F, 12.02F, -3.40F, 4.0F, 1.0F, 2.0F, new CubeDeformation(-0.08F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("tread_heel_l_19", CubeListBuilder.create().texOffs(14, 22).addBox(-1.75F, 12.02F, 0.40F, 4.0F, 1.0F, 2.0F, new CubeDeformation(-0.08F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createSilentBootsLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
        right_leg.addOrReplaceChild("shaft_r_0", CubeListBuilder.create().texOffs(0, 0).addBox(-2.22F, 5.92F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.28F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("eclipse_cuff_r_1", CubeListBuilder.create().texOffs(18, 0).addBox(-2.50F, 4.35F, -2.00F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.35F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("cuff_rim_r_2", CubeListBuilder.create().texOffs(36, 0).addBox(-2.52F, 2.45F, -2.00F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.40F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("wrap_hi_r_3", CubeListBuilder.create().texOffs(54, 0).addBox(-2.00F, -0.50F, -2.50F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.38F)), PartPose.offsetAndRotation(-0.68F, 8.20F, 0.00F, 0.000F, 0.000F, -0.160F));
        right_leg.addOrReplaceChild("wrap_lo_r_4", CubeListBuilder.create().texOffs(74, 0).addBox(-2.00F, -0.50F, -2.50F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.32F)), PartPose.offsetAndRotation(-0.68F, 9.40F, 0.00F, 0.000F, 0.000F, 0.140F));
        right_leg.addOrReplaceChild("toe_soft_r_5", CubeListBuilder.create().texOffs(94, 0).addBox(-2.30F, 9.15F, -3.40F, 4.0F, 2.0F, 2.0F, new CubeDeformation(-0.25F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("shadow_tab_r_6", CubeListBuilder.create().texOffs(108, 0).addBox(-1.20F, -1.50F, 0.00F, 2.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.00F, 6.20F, 2.55F, 0.240F, 0.000F, 0.000F));
        right_leg.addOrReplaceChild("moss_sole_r_7", CubeListBuilder.create().texOffs(0, 11).addBox(-2.48F, 11.08F, -3.50F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.30F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("hush_front_r_8", CubeListBuilder.create().texOffs(22, 11).addBox(-2.25F, 12.00F, -3.30F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("hush_heel_r_9", CubeListBuilder.create().texOffs(36, 11).addBox(-2.25F, 12.00F, 0.35F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("shaft_l_10", CubeListBuilder.create().texOffs(50, 11).addBox(-1.88F, 6.08F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.20F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("eclipse_cuff_l_11", CubeListBuilder.create().texOffs(68, 11).addBox(-1.50F, 4.35F, -2.00F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.35F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("cuff_rim_l_12", CubeListBuilder.create().texOffs(86, 11).addBox(-1.48F, 2.45F, -2.00F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.40F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("wrap_hi_l_13", CubeListBuilder.create().texOffs(104, 11).addBox(-2.00F, -0.50F, -2.50F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.38F)), PartPose.offsetAndRotation(0.68F, 8.20F, 0.00F, 0.000F, 0.000F, 0.160F));
        left_leg.addOrReplaceChild("wrap_lo_l_14", CubeListBuilder.create().texOffs(0, 22).addBox(-2.00F, -0.50F, -2.50F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.32F)), PartPose.offsetAndRotation(0.68F, 9.40F, 0.00F, 0.000F, 0.000F, -0.140F));
        left_leg.addOrReplaceChild("toe_soft_l_15", CubeListBuilder.create().texOffs(20, 22).addBox(-1.70F, 9.15F, -3.40F, 4.0F, 2.0F, 2.0F, new CubeDeformation(-0.25F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("shadow_tab_l_16", CubeListBuilder.create().texOffs(34, 22).addBox(-0.80F, -1.50F, 0.00F, 2.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.00F, 6.20F, 2.55F, 0.240F, 0.000F, 0.000F));
        left_leg.addOrReplaceChild("moss_sole_l_17", CubeListBuilder.create().texOffs(42, 22).addBox(-1.52F, 11.08F, -3.50F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.30F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("hush_front_l_18", CubeListBuilder.create().texOffs(64, 22).addBox(-1.75F, 12.00F, -3.30F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("hush_heel_l_19", CubeListBuilder.create().texOffs(78, 22).addBox(-1.75F, 12.00F, 0.35F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createCloudCramponBootsLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
        right_leg.addOrReplaceChild("boot_body_r_0", CubeListBuilder.create().texOffs(0, 0).addBox(-2.22F, 5.92F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.28F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("cloud_cuff_r_1", CubeListBuilder.create().texOffs(18, 0).addBox(-2.52F, 4.45F, -2.00F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.40F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("lacing_r_2", CubeListBuilder.create().texOffs(36, 0).addBox(-1.60F, 6.55F, -2.68F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("toe_box_r_3", CubeListBuilder.create().texOffs(46, 0).addBox(-2.35F, 8.90F, -3.45F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.04F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("gold_frame_r_4", CubeListBuilder.create().texOffs(60, 0).addBox(-2.52F, 10.95F, -3.60F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.34F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("spike_front_r_5", CubeListBuilder.create().texOffs(82, 0).addBox(-2.20F, 11.95F, -3.55F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.04F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("spike_mid_r_6", CubeListBuilder.create().texOffs(94, 0).addBox(-2.20F, 11.95F, -1.35F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.04F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("spike_heel_r_7", CubeListBuilder.create().texOffs(106, 0).addBox(-2.20F, 11.95F, 0.95F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.04F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("pinion_mount_r_8", CubeListBuilder.create().texOffs(118, 0).addBox(-3.55F, 6.20F, -1.20F, 1.0F, 2.0F, 2.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("pinion_top_r_9", CubeListBuilder.create().texOffs(0, 11).addBox(-0.50F, -1.50F, 0.00F, 1.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(-3.35F, 6.30F, 0.30F, 0.380F, -0.280F, 0.000F));
        right_leg.addOrReplaceChild("pinion_sub_r_10", CubeListBuilder.create().texOffs(12, 11).addBox(-0.50F, -1.00F, 0.00F, 1.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(-3.45F, 8.20F, 0.65F, 0.160F, -0.220F, 0.000F));
        left_leg.addOrReplaceChild("boot_body_l_11", CubeListBuilder.create().texOffs(22, 11).addBox(-1.88F, 6.08F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.20F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("cloud_cuff_l_12", CubeListBuilder.create().texOffs(40, 11).addBox(-1.48F, 4.45F, -2.00F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.40F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("lacing_l_13", CubeListBuilder.create().texOffs(58, 11).addBox(-1.40F, 6.55F, -2.68F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("toe_box_l_14", CubeListBuilder.create().texOffs(68, 11).addBox(-1.65F, 8.90F, -3.45F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.04F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("gold_frame_l_15", CubeListBuilder.create().texOffs(82, 11).addBox(-1.48F, 10.95F, -3.60F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.34F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("spike_front_l_16", CubeListBuilder.create().texOffs(104, 11).addBox(-1.80F, 11.95F, -3.55F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.04F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("spike_mid_l_17", CubeListBuilder.create().texOffs(116, 11).addBox(-1.80F, 11.95F, -1.35F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.04F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("spike_heel_l_18", CubeListBuilder.create().texOffs(0, 22).addBox(-1.80F, 11.95F, 0.95F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.04F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("pinion_mount_l_19", CubeListBuilder.create().texOffs(12, 22).addBox(2.55F, 6.20F, -1.20F, 1.0F, 2.0F, 2.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("pinion_top_l_20", CubeListBuilder.create().texOffs(20, 22).addBox(-0.50F, -1.50F, 0.00F, 1.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(3.35F, 6.30F, 0.30F, 0.380F, 0.280F, 0.000F));
        left_leg.addOrReplaceChild("pinion_sub_l_21", CubeListBuilder.create().texOffs(32, 22).addBox(-0.50F, -1.00F, 0.00F, 1.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(3.45F, 8.20F, 0.65F, 0.160F, 0.220F, 0.000F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createRiftStepBootsLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
        right_leg.addOrReplaceChild("obsidian_body_r_0", CubeListBuilder.create().texOffs(0, 0).addBox(-2.22F, 5.92F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.28F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("aegis_collar_r_1", CubeListBuilder.create().texOffs(18, 0).addBox(-2.52F, 4.65F, -2.00F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.40F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("shin_plate_r_2", CubeListBuilder.create().texOffs(36, 0).addBox(-1.65F, 6.45F, -2.72F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("rift_core_r_3", CubeListBuilder.create().texOffs(46, 0).addBox(-0.65F, 6.95F, -3.08F, 1.0F, 2.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("toe_plate_r_4", CubeListBuilder.create().texOffs(52, 0).addBox(-2.35F, 9.10F, -3.48F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.04F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("heel_spur_r_5", CubeListBuilder.create().texOffs(66, 0).addBox(-1.70F, 8.35F, 2.38F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("cord_strap_r_6", CubeListBuilder.create().texOffs(76, 0).addBox(-0.50F, -1.00F, -2.20F, 1.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(-3.15F, 8.10F, 0.00F, 0.000F, 0.000F, -0.140F));
        right_leg.addOrReplaceChild("void_sole_r_7", CubeListBuilder.create().texOffs(88, 0).addBox(-2.50F, 11.05F, -3.55F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.32F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("rift_pad_r_8", CubeListBuilder.create().texOffs(0, 11).addBox(-2.30F, 12.00F, -3.30F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("wing_main_r_9", CubeListBuilder.create().texOffs(20, 11).addBox(-0.50F, -1.80F, 0.00F, 1.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(-3.35F, 6.90F, 0.25F, 0.340F, -0.260F, 0.000F));
        right_leg.addOrReplaceChild("wing_tip_r_10", CubeListBuilder.create().texOffs(32, 11).addBox(-0.50F, -1.20F, 0.00F, 1.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(-3.45F, 8.85F, 0.70F, 0.140F, -0.200F, 0.000F));
        left_leg.addOrReplaceChild("obsidian_body_l_11", CubeListBuilder.create().texOffs(42, 11).addBox(-1.88F, 6.08F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.20F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("aegis_collar_l_12", CubeListBuilder.create().texOffs(60, 11).addBox(-1.48F, 4.65F, -2.00F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.40F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("shin_plate_l_13", CubeListBuilder.create().texOffs(78, 11).addBox(-1.35F, 6.45F, -2.72F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("rift_core_l_14", CubeListBuilder.create().texOffs(88, 11).addBox(-0.35F, 6.95F, -3.08F, 1.0F, 2.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("toe_plate_l_15", CubeListBuilder.create().texOffs(94, 11).addBox(-1.65F, 9.10F, -3.48F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.04F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("heel_spur_l_16", CubeListBuilder.create().texOffs(108, 11).addBox(-1.30F, 8.35F, 2.38F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("cord_strap_l_17", CubeListBuilder.create().texOffs(0, 22).addBox(-0.50F, -1.00F, -2.20F, 1.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(3.15F, 8.10F, 0.00F, 0.000F, 0.000F, 0.140F));
        left_leg.addOrReplaceChild("void_sole_l_18", CubeListBuilder.create().texOffs(12, 22).addBox(-1.50F, 11.05F, -3.55F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.32F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("rift_pad_l_19", CubeListBuilder.create().texOffs(34, 22).addBox(-1.70F, 12.00F, -3.30F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("wing_main_l_20", CubeListBuilder.create().texOffs(54, 22).addBox(-0.50F, -1.80F, 0.00F, 1.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(3.35F, 6.90F, 0.25F, 0.340F, 0.260F, 0.000F));
        left_leg.addOrReplaceChild("wing_tip_l_21", CubeListBuilder.create().texOffs(66, 22).addBox(-0.50F, -1.20F, 0.00F, 1.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(3.45F, 8.85F, 0.70F, 0.140F, 0.200F, 0.000F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createGaleCramponBootsLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
        right_leg.addOrReplaceChild("aegis_shaft_r_0", CubeListBuilder.create().texOffs(0, 0).addBox(-2.22F, 5.92F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.28F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("storm_collar_r_1", CubeListBuilder.create().texOffs(18, 0).addBox(-2.52F, 4.55F, -2.00F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.40F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("fulgurite_band_r_2", CubeListBuilder.create().texOffs(36, 0).addBox(-1.65F, 6.85F, -2.72F, 3.0F, 2.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("shin_flange_r_3", CubeListBuilder.create().texOffs(46, 0).addBox(-1.15F, 5.75F, -3.05F, 2.0F, 1.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("toe_anchor_r_4", CubeListBuilder.create().texOffs(54, 0).addBox(-2.35F, 8.90F, -3.50F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.04F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("heel_anchor_r_5", CubeListBuilder.create().texOffs(68, 0).addBox(-1.70F, 8.35F, 2.38F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("sole_plate_r_6", CubeListBuilder.create().texOffs(78, 0).addBox(-2.52F, 10.95F, -3.60F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.34F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("spike_front_r_7", CubeListBuilder.create().texOffs(100, 0).addBox(-2.20F, 11.95F, -3.55F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.04F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("spike_mid_r_8", CubeListBuilder.create().texOffs(112, 0).addBox(-2.20F, 11.95F, -1.35F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.04F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("spike_heel_r_9", CubeListBuilder.create().texOffs(0, 11).addBox(-2.20F, 11.95F, 0.95F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.04F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("rod_top_r_10", CubeListBuilder.create().texOffs(12, 11).addBox(-0.50F, -2.00F, 0.00F, 1.0F, 4.0F, 3.0F), PartPose.offsetAndRotation(-3.35F, 6.75F, 0.25F, 0.360F, -0.240F, 0.000F));
        right_leg.addOrReplaceChild("rod_sub_r_11", CubeListBuilder.create().texOffs(22, 11).addBox(-0.50F, -1.20F, 0.00F, 1.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(-3.45F, 8.85F, 0.70F, 0.140F, -0.180F, 0.000F));
        left_leg.addOrReplaceChild("aegis_shaft_l_12", CubeListBuilder.create().texOffs(32, 11).addBox(-1.88F, 6.08F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.20F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("storm_collar_l_13", CubeListBuilder.create().texOffs(50, 11).addBox(-1.48F, 4.55F, -2.00F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.40F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("fulgurite_band_l_14", CubeListBuilder.create().texOffs(68, 11).addBox(-1.35F, 6.85F, -2.72F, 3.0F, 2.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("shin_flange_l_15", CubeListBuilder.create().texOffs(78, 11).addBox(-0.85F, 5.75F, -3.05F, 2.0F, 1.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("toe_anchor_l_16", CubeListBuilder.create().texOffs(86, 11).addBox(-1.65F, 8.90F, -3.50F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.04F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("heel_anchor_l_17", CubeListBuilder.create().texOffs(100, 11).addBox(-1.30F, 8.35F, 2.38F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("sole_plate_l_18", CubeListBuilder.create().texOffs(0, 22).addBox(-1.48F, 10.95F, -3.60F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.34F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("spike_front_l_19", CubeListBuilder.create().texOffs(22, 22).addBox(-1.80F, 11.95F, -3.55F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.04F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("spike_mid_l_20", CubeListBuilder.create().texOffs(34, 22).addBox(-1.80F, 11.95F, -1.35F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.04F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("spike_heel_l_21", CubeListBuilder.create().texOffs(46, 22).addBox(-1.80F, 11.95F, 0.95F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.04F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("rod_top_l_22", CubeListBuilder.create().texOffs(58, 22).addBox(-0.50F, -2.00F, 0.00F, 1.0F, 4.0F, 3.0F), PartPose.offsetAndRotation(3.35F, 6.75F, 0.25F, 0.360F, 0.240F, 0.000F));
        left_leg.addOrReplaceChild("rod_sub_l_23", CubeListBuilder.create().texOffs(68, 22).addBox(-0.50F, -1.20F, 0.00F, 1.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(3.45F, 8.85F, 0.70F, 0.140F, 0.180F, 0.000F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createSporeMoccasinBootsLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
        right_leg.addOrReplaceChild("buckskin_r_0", CubeListBuilder.create().texOffs(0, 0).addBox(-2.22F, 5.92F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.28F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("tundra_cuff_r_1", CubeListBuilder.create().texOffs(18, 0).addBox(-2.52F, 4.70F, -2.00F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.40F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("top_binding_r_2", CubeListBuilder.create().texOffs(36, 0).addBox(-2.50F, 3.45F, -2.00F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.32F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("rawhide_tie_r_3", CubeListBuilder.create().texOffs(54, 0).addBox(-1.10F, 7.05F, -2.72F, 2.0F, 2.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("moccasin_vamp_r_4", CubeListBuilder.create().texOffs(62, 0).addBox(-2.35F, 8.95F, -3.45F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.04F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("heel_patch_r_5", CubeListBuilder.create().texOffs(76, 0).addBox(-1.70F, 8.45F, 2.38F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("fringe_r_6", CubeListBuilder.create().texOffs(86, 0).addBox(-0.50F, -1.50F, -1.80F, 1.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(-3.20F, 8.15F, 0.00F, 0.000F, 0.000F, -0.180F));
        right_leg.addOrReplaceChild("welt_sole_r_7", CubeListBuilder.create().texOffs(98, 0).addBox(-2.48F, 11.08F, -3.50F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.30F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("polypore_front_r_8", CubeListBuilder.create().texOffs(0, 11).addBox(-2.25F, 12.00F, -3.35F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("polypore_heel_r_9", CubeListBuilder.create().texOffs(14, 11).addBox(-2.25F, 12.00F, 0.35F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("buckskin_l_10", CubeListBuilder.create().texOffs(28, 11).addBox(-1.88F, 6.08F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.20F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("tundra_cuff_l_11", CubeListBuilder.create().texOffs(46, 11).addBox(-1.48F, 4.70F, -2.00F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.40F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("top_binding_l_12", CubeListBuilder.create().texOffs(64, 11).addBox(-1.50F, 3.45F, -2.00F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.32F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("rawhide_tie_l_13", CubeListBuilder.create().texOffs(82, 11).addBox(-0.90F, 7.05F, -2.72F, 2.0F, 2.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("moccasin_vamp_l_14", CubeListBuilder.create().texOffs(90, 11).addBox(-1.65F, 8.95F, -3.45F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.04F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("heel_patch_l_15", CubeListBuilder.create().texOffs(104, 11).addBox(-1.30F, 8.45F, 2.38F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("fringe_l_16", CubeListBuilder.create().texOffs(114, 11).addBox(-0.50F, -1.50F, -1.80F, 1.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(3.20F, 8.15F, 0.00F, 0.000F, 0.000F, 0.180F));
        left_leg.addOrReplaceChild("welt_sole_l_17", CubeListBuilder.create().texOffs(0, 22).addBox(-1.52F, 11.08F, -3.50F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.30F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("polypore_front_l_18", CubeListBuilder.create().texOffs(22, 22).addBox(-1.75F, 12.00F, -3.35F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("polypore_heel_l_19", CubeListBuilder.create().texOffs(36, 22).addBox(-1.75F, 12.00F, 0.35F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createMirageBootsLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
        right_leg.addOrReplaceChild("ranger_boot_r_0", CubeListBuilder.create().texOffs(0, 0).addBox(-2.22F, 5.92F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.28F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("snow_cuff_r_1", CubeListBuilder.create().texOffs(18, 0).addBox(-2.52F, 4.15F, -2.00F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.38F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("vitreous_guard_r_2", CubeListBuilder.create().texOffs(36, 0).addBox(-1.65F, 7.15F, -2.72F, 3.0F, 2.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("toe_cap_r_3", CubeListBuilder.create().texOffs(46, 0).addBox(-2.35F, 8.95F, -3.48F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.04F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("heel_cap_r_4", CubeListBuilder.create().texOffs(60, 0).addBox(-1.70F, 8.40F, 2.38F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("pollen_buckle_r_5", CubeListBuilder.create().texOffs(70, 0).addBox(-3.58F, 7.10F, -1.20F, 1.0F, 2.0F, 2.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("glass_fin_r_6", CubeListBuilder.create().texOffs(78, 0).addBox(-0.50F, -1.50F, 0.00F, 1.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-3.30F, 7.80F, 0.45F, 0.260F, -0.200F, 0.000F));
        right_leg.addOrReplaceChild("sole_frame_r_7", CubeListBuilder.create().texOffs(88, 0).addBox(-2.50F, 11.05F, -3.55F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.32F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("lug_front_r_8", CubeListBuilder.create().texOffs(110, 0).addBox(-2.25F, 12.00F, -3.35F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("lug_heel_r_9", CubeListBuilder.create().texOffs(0, 11).addBox(-2.25F, 12.00F, 0.35F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("ranger_boot_l_10", CubeListBuilder.create().texOffs(14, 11).addBox(-1.88F, 6.08F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.20F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("snow_cuff_l_11", CubeListBuilder.create().texOffs(32, 11).addBox(-1.48F, 4.15F, -2.00F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.38F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("vitreous_guard_l_12", CubeListBuilder.create().texOffs(50, 11).addBox(-1.35F, 7.15F, -2.72F, 3.0F, 2.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("toe_cap_l_13", CubeListBuilder.create().texOffs(60, 11).addBox(-1.65F, 8.95F, -3.48F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.04F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("heel_cap_l_14", CubeListBuilder.create().texOffs(74, 11).addBox(-1.30F, 8.40F, 2.38F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("pollen_buckle_l_15", CubeListBuilder.create().texOffs(84, 11).addBox(2.58F, 7.10F, -1.20F, 1.0F, 2.0F, 2.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("glass_fin_l_16", CubeListBuilder.create().texOffs(92, 11).addBox(-0.50F, -1.50F, 0.00F, 1.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(3.30F, 7.80F, 0.45F, 0.260F, 0.200F, 0.000F));
        left_leg.addOrReplaceChild("sole_frame_l_17", CubeListBuilder.create().texOffs(102, 11).addBox(-1.50F, 11.05F, -3.55F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.32F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("lug_front_l_18", CubeListBuilder.create().texOffs(0, 22).addBox(-1.75F, 12.00F, -3.35F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("lug_heel_l_19", CubeListBuilder.create().texOffs(14, 22).addBox(-1.75F, 12.00F, 0.35F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createResinBootsLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
        right_leg.addOrReplaceChild("russet_body_r_0", CubeListBuilder.create().texOffs(0, 0).addBox(-2.22F, 5.92F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.28F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("pine_wrap_r_1", CubeListBuilder.create().texOffs(18, 0).addBox(-2.52F, 4.70F, -2.00F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.38F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("bark_collar_r_2", CubeListBuilder.create().texOffs(36, 0).addBox(-2.50F, 2.95F, -2.00F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.32F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("amber_gem_r_3", CubeListBuilder.create().texOffs(54, 0).addBox(-1.10F, 7.05F, -2.72F, 2.0F, 2.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("toe_russet_r_4", CubeListBuilder.create().texOffs(62, 0).addBox(-2.35F, 8.95F, -3.48F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.04F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("heel_bark_r_5", CubeListBuilder.create().texOffs(76, 0).addBox(-1.70F, 8.40F, 2.38F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("pine_guard_r_6", CubeListBuilder.create().texOffs(86, 0).addBox(-0.50F, -1.50F, -1.80F, 1.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(-3.20F, 8.15F, 0.00F, 0.000F, 0.000F, -0.160F));
        right_leg.addOrReplaceChild("resin_welt_r_7", CubeListBuilder.create().texOffs(98, 0).addBox(-2.50F, 11.05F, -3.55F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.32F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("amber_front_r_8", CubeListBuilder.create().texOffs(0, 11).addBox(-2.25F, 12.00F, -3.35F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("amber_heel_r_9", CubeListBuilder.create().texOffs(14, 11).addBox(-2.25F, 12.00F, 0.35F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("russet_body_l_10", CubeListBuilder.create().texOffs(28, 11).addBox(-1.88F, 6.08F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.20F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("pine_wrap_l_11", CubeListBuilder.create().texOffs(46, 11).addBox(-1.48F, 4.70F, -2.00F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.38F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("bark_collar_l_12", CubeListBuilder.create().texOffs(64, 11).addBox(-1.50F, 2.95F, -2.00F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.32F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("amber_gem_l_13", CubeListBuilder.create().texOffs(82, 11).addBox(-0.90F, 7.05F, -2.72F, 2.0F, 2.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("toe_russet_l_14", CubeListBuilder.create().texOffs(90, 11).addBox(-1.65F, 8.95F, -3.48F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.04F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("heel_bark_l_15", CubeListBuilder.create().texOffs(104, 11).addBox(-1.30F, 8.40F, 2.38F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("pine_guard_l_16", CubeListBuilder.create().texOffs(114, 11).addBox(-0.50F, -1.50F, -1.80F, 1.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(3.20F, 8.15F, 0.00F, 0.000F, 0.000F, 0.160F));
        left_leg.addOrReplaceChild("resin_welt_l_17", CubeListBuilder.create().texOffs(0, 22).addBox(-1.50F, 11.05F, -3.55F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.32F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("amber_front_l_18", CubeListBuilder.create().texOffs(22, 22).addBox(-1.75F, 12.00F, -3.35F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("amber_heel_l_19", CubeListBuilder.create().texOffs(36, 22).addBox(-1.75F, 12.00F, 0.35F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createStarStriderBootsLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
        right_leg.addOrReplaceChild("cloth_shaft_r_0", CubeListBuilder.create().texOffs(0, 0).addBox(-2.22F, 5.92F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.28F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("lilac_cuff_r_1", CubeListBuilder.create().texOffs(18, 0).addBox(-2.52F, 4.45F, -2.00F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.38F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("stardust_crest_r_2", CubeListBuilder.create().texOffs(36, 0).addBox(-2.55F, 3.35F, -2.20F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.12F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("gold_clasp_r_3", CubeListBuilder.create().texOffs(50, 0).addBox(-1.65F, 6.75F, -2.72F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.06F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("stardust_toe_r_4", CubeListBuilder.create().texOffs(60, 0).addBox(-2.35F, 8.95F, -3.50F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.04F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("heel_guard_r_5", CubeListBuilder.create().texOffs(74, 0).addBox(-1.70F, 8.40F, 2.38F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("astral_sole_r_6", CubeListBuilder.create().texOffs(84, 0).addBox(-2.50F, 11.05F, -3.55F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.32F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("hush_front_r_7", CubeListBuilder.create().texOffs(106, 0).addBox(-2.25F, 12.00F, -3.35F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("hush_heel_r_8", CubeListBuilder.create().texOffs(0, 11).addBox(-2.25F, 12.00F, 0.35F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("star_wing_top_r_9", CubeListBuilder.create().texOffs(14, 11).addBox(-0.50F, -1.80F, 0.00F, 1.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(-3.35F, 6.70F, 0.25F, 0.360F, -0.260F, 0.000F));
        right_leg.addOrReplaceChild("star_wing_sub_r_10", CubeListBuilder.create().texOffs(26, 11).addBox(-0.50F, -1.20F, 0.00F, 1.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(-3.45F, 8.70F, 0.70F, 0.160F, -0.200F, 0.000F));
        left_leg.addOrReplaceChild("cloth_shaft_l_11", CubeListBuilder.create().texOffs(36, 11).addBox(-1.88F, 6.08F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.20F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("lilac_cuff_l_12", CubeListBuilder.create().texOffs(54, 11).addBox(-1.48F, 4.45F, -2.00F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.38F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("stardust_crest_l_13", CubeListBuilder.create().texOffs(72, 11).addBox(0.55F, 3.35F, -2.20F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.12F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("gold_clasp_l_14", CubeListBuilder.create().texOffs(86, 11).addBox(-1.35F, 6.75F, -2.72F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.06F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("stardust_toe_l_15", CubeListBuilder.create().texOffs(96, 11).addBox(-1.65F, 8.95F, -3.50F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.04F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("heel_guard_l_16", CubeListBuilder.create().texOffs(110, 11).addBox(-1.30F, 8.40F, 2.38F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("astral_sole_l_17", CubeListBuilder.create().texOffs(0, 22).addBox(-1.50F, 11.05F, -3.55F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.32F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("hush_front_l_18", CubeListBuilder.create().texOffs(22, 22).addBox(-1.75F, 12.00F, -3.35F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("hush_heel_l_19", CubeListBuilder.create().texOffs(36, 22).addBox(-1.75F, 12.00F, 0.35F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("star_wing_top_l_20", CubeListBuilder.create().texOffs(50, 22).addBox(-0.50F, -1.80F, 0.00F, 1.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(3.35F, 6.70F, 0.25F, 0.360F, 0.260F, 0.000F));
        left_leg.addOrReplaceChild("star_wing_sub_l_21", CubeListBuilder.create().texOffs(62, 22).addBox(-0.50F, -1.20F, 0.00F, 1.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(3.45F, 8.70F, 0.70F, 0.160F, 0.200F, 0.000F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createAbyssalBallastBootsLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
        right_leg.addOrReplaceChild("slate_chassis_r_0", CubeListBuilder.create().texOffs(0, 0).addBox(-2.22F, 5.92F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.28F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("brass_collar_r_1", CubeListBuilder.create().texOffs(18, 0).addBox(-2.52F, 4.45F, -2.00F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.40F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("shin_plate_r_2", CubeListBuilder.create().texOffs(36, 0).addBox(-1.65F, 6.55F, -2.72F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("brass_clamp_r_3", CubeListBuilder.create().texOffs(46, 0).addBox(-1.10F, 8.20F, -3.15F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.06F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("ballast_toe_r_4", CubeListBuilder.create().texOffs(54, 0).addBox(-2.35F, 8.95F, -3.52F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.04F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("heel_weight_r_5", CubeListBuilder.create().texOffs(68, 0).addBox(-1.70F, 8.30F, 2.38F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("pressure_valve_r_6", CubeListBuilder.create().texOffs(78, 0).addBox(-3.60F, 6.85F, -1.20F, 1.0F, 3.0F, 2.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("hydro_fin_r_7", CubeListBuilder.create().texOffs(86, 0).addBox(-0.50F, -1.50F, 0.00F, 1.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-3.25F, 8.35F, 0.65F, 0.240F, -0.200F, 0.000F));
        right_leg.addOrReplaceChild("sole_frame_r_8", CubeListBuilder.create().texOffs(96, 0).addBox(-2.52F, 11.00F, -3.60F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.34F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("ballast_front_r_9", CubeListBuilder.create().texOffs(0, 11).addBox(-2.30F, 12.00F, -3.45F, 4.0F, 1.0F, 3.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("ballast_heel_r_10", CubeListBuilder.create().texOffs(16, 11).addBox(-2.30F, 12.00F, 0.15F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("slate_chassis_l_11", CubeListBuilder.create().texOffs(30, 11).addBox(-1.88F, 6.08F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.20F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("brass_collar_l_12", CubeListBuilder.create().texOffs(48, 11).addBox(-1.48F, 4.45F, -2.00F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.40F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("shin_plate_l_13", CubeListBuilder.create().texOffs(66, 11).addBox(-1.35F, 6.55F, -2.72F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("brass_clamp_l_14", CubeListBuilder.create().texOffs(76, 11).addBox(-0.90F, 8.20F, -3.15F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.06F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("ballast_toe_l_15", CubeListBuilder.create().texOffs(84, 11).addBox(-1.65F, 8.95F, -3.52F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.04F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("heel_weight_l_16", CubeListBuilder.create().texOffs(98, 11).addBox(-1.30F, 8.30F, 2.38F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("pressure_valve_l_17", CubeListBuilder.create().texOffs(108, 11).addBox(2.60F, 6.85F, -1.20F, 1.0F, 3.0F, 2.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("hydro_fin_l_18", CubeListBuilder.create().texOffs(116, 11).addBox(-0.50F, -1.50F, 0.00F, 1.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(3.25F, 8.35F, 0.65F, 0.240F, 0.200F, 0.000F));
        left_leg.addOrReplaceChild("sole_frame_l_19", CubeListBuilder.create().texOffs(0, 22).addBox(-1.48F, 11.00F, -3.60F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.34F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("ballast_front_l_20", CubeListBuilder.create().texOffs(22, 22).addBox(-1.70F, 12.00F, -3.45F, 4.0F, 1.0F, 3.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("ballast_heel_l_21", CubeListBuilder.create().texOffs(38, 22).addBox(-1.70F, 12.00F, 0.15F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createBarrowTreadBootsLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);
        right_leg.addOrReplaceChild("slate_shaft_r_0", CubeListBuilder.create().texOffs(0, 0).addBox(-2.20F, 5.88F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.36F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("moss_cuff_r_1", CubeListBuilder.create().texOffs(18, 0).addBox(-2.62F, 3.82F, -2.00F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.46F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("bronze_collar_r_2", CubeListBuilder.create().texOffs(36, 0).addBox(-2.56F, 5.78F, -2.00F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.42F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("megalith_rib_r_3", CubeListBuilder.create().texOffs(54, 0).addBox(-1.60F, 7.12F, -2.72F, 3.0F, 2.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("moss_anklet_r_4", CubeListBuilder.create().texOffs(64, 0).addBox(-2.58F, 8.35F, -2.00F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.43F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("slate_toe_r_5", CubeListBuilder.create().texOffs(82, 0).addBox(-2.35F, 8.95F, -3.50F, 4.0F, 2.0F, 2.0F, new CubeDeformation(-0.06F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("heel_kerb_r_6", CubeListBuilder.create().texOffs(96, 0).addBox(-1.70F, 8.40F, 2.45F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        right_leg.addOrReplaceChild("tomb_plate_r_7", CubeListBuilder.create().texOffs(106, 0).addBox(-0.50F, -1.50F, -1.60F, 1.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-3.28F, 7.35F, 0.00F, 0.000F, 0.000F, -0.160F));
        right_leg.addOrReplaceChild("bronze_welt_r_8", CubeListBuilder.create().texOffs(0, 11).addBox(-2.56F, 11.28F, -3.58F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.38F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("tread_front_r_9", CubeListBuilder.create().texOffs(22, 11).addBox(-2.28F, 12.05F, -3.40F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        right_leg.addOrReplaceChild("tread_heel_r_10", CubeListBuilder.create().texOffs(36, 11).addBox(-2.28F, 12.05F, 0.35F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("slate_shaft_l_11", CubeListBuilder.create().texOffs(50, 11).addBox(-1.90F, 6.06F, -2.00F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.29F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("moss_cuff_l_12", CubeListBuilder.create().texOffs(68, 11).addBox(-1.38F, 3.82F, -2.00F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.46F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("bronze_collar_l_13", CubeListBuilder.create().texOffs(86, 11).addBox(-1.44F, 5.78F, -2.00F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.42F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("megalith_rib_l_14", CubeListBuilder.create().texOffs(104, 11).addBox(-1.40F, 7.12F, -2.72F, 3.0F, 2.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("moss_anklet_l_15", CubeListBuilder.create().texOffs(0, 22).addBox(-1.42F, 8.35F, -2.00F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.43F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("slate_toe_l_16", CubeListBuilder.create().texOffs(18, 22).addBox(-1.65F, 8.95F, -3.50F, 4.0F, 2.0F, 2.0F, new CubeDeformation(-0.06F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("heel_kerb_l_17", CubeListBuilder.create().texOffs(32, 22).addBox(-1.30F, 8.40F, 2.45F, 3.0F, 3.0F, 1.0F), PartPose.ZERO);
        left_leg.addOrReplaceChild("tomb_plate_l_18", CubeListBuilder.create().texOffs(42, 22).addBox(-0.50F, -1.50F, -1.60F, 1.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(3.28F, 7.35F, 0.00F, 0.000F, 0.000F, 0.160F));
        left_leg.addOrReplaceChild("bronze_welt_l_19", CubeListBuilder.create().texOffs(52, 22).addBox(-1.44F, 11.28F, -3.58F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.38F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("tread_front_l_20", CubeListBuilder.create().texOffs(74, 22).addBox(-1.72F, 12.05F, -3.40F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        left_leg.addOrReplaceChild("tread_heel_l_21", CubeListBuilder.create().texOffs(88, 22).addBox(-1.72F, 12.05F, 0.35F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }
}
