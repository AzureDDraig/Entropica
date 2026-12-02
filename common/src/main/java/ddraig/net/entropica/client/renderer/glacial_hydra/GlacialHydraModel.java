package ddraig.net.entropica.client.renderer.glacial_hydra;

import ddraig.net.entropica.Entropica;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

import java.util.EnumSet;
import java.util.Set;

/**
 * Authentic 256x256 three-headed serpentine Glacial Hydra model.
 * Preserves all 24 articulated body/tail/neck/head/jaw bones, 2x high-detail skull/snout/jaw UVs,
 * translucent dorsal & neck fins, scalloped head frills, dorsal ice spikes, and caudal rudder fin.
 */
public class GlacialHydraModel extends EntityModel<GlacialHydraRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "glacial_hydra"), "main");

    private static final float TEX_WIDTH = 256.0F;
    private static final float TEX_HEIGHT = 256.0F;
    private static final Set<Direction> TWO_SIDED_FIN_FACES = EnumSet.of(Direction.WEST, Direction.EAST);

    private final ModelPart body1;
    private final ModelPart headLeft;
    private final ModelPart headCenter;
    private final ModelPart headRight;

    private final KeyframeAnimation idleAnimation;
    private final KeyframeAnimation walkAnimation;
    private final KeyframeAnimation swimAnimation;
    private final KeyframeAnimation attackAnimation;
    private final KeyframeAnimation rangedAttackAnimation;

    public GlacialHydraModel(ModelPart root) {
        super(root, RenderType::entityTranslucent);
        this.body1 = root.getChild("body1");
        this.headLeft = this.body1.getChild("neck_left_1").getChild("neck_left_2").getChild("neck_left_3").getChild("head_left");
        this.headCenter = this.body1.getChild("neck_center_1").getChild("neck_center_2").getChild("neck_center_3").getChild("head_center");
        this.headRight = this.body1.getChild("neck_right_1").getChild("neck_right_2").getChild("neck_right_3").getChild("head_right");

        applyCustomPerFaceUVs(root);

        this.idleAnimation = GlacialHydraAnimation.IDLE.bake(root);
        this.walkAnimation = GlacialHydraAnimation.WALK.bake(root);
        this.swimAnimation = GlacialHydraAnimation.SWIM.bake(root);
        this.attackAnimation = GlacialHydraAnimation.ATTACK.bake(root);
        this.rangedAttackAnimation = GlacialHydraAnimation.ATTACK_RANGED.bake(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body1 = partdefinition.addOrReplaceChild("body1", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-12.0F, -6.0F, -8.0F, 24.0F, 12.0F, 16.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 16.0F, -16.0F));
        body1.addOrReplaceChild("body1_fin", CubeListBuilder.create().texOffs(0, 0).addBox(-0.1F, -14.0F, -4.0F, 0.2F, 8.0F, 8.0F, TWO_SIDED_FIN_FACES), PartPose.ZERO);
        body1.addOrReplaceChild("body1_spike1_r1", CubeListBuilder.create().texOffs(208, 188).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -6.0F, -6.0F, -0.4363F, 0.0F, 0.0F));
        body1.addOrReplaceChild("body1_spike2_r1", CubeListBuilder.create().texOffs(224, 188).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -6.0F, 6.0F, 0.4363F, 0.0F, 0.0F));
        PartDefinition neck_left_1 = body1.addOrReplaceChild("neck_left_1", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-4.25F, -4.49F, -10.01F, 8.5F, 9.0F, 10.02F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(8.0F, -0.5F, -8.0F, -0.1745F, 0.0F, 0.0F));
        neck_left_1.addOrReplaceChild("neck_left_1_fin", CubeListBuilder.create().texOffs(0, 0).addBox(-0.1F, -10.49F, -6.0F, 0.2F, 6.0F, 6.01F, TWO_SIDED_FIN_FACES), PartPose.ZERO);
        PartDefinition neck_left_2 = neck_left_1.addOrReplaceChild("neck_left_2", CubeListBuilder.create()
                .texOffs(80, 19).addBox(-3.75F, -3.99F, -10.01F, 7.5F, 8.0F, 10.02F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, -0.2618F, 0.0F, 0.0F));
        neck_left_2.addOrReplaceChild("neck_left_2_fin", CubeListBuilder.create().texOffs(0, 0).addBox(-0.1F, -9.99F, -6.0F, 0.2F, 6.0F, 6.01F, TWO_SIDED_FIN_FACES), PartPose.ZERO);
        PartDefinition neck_left_3 = neck_left_2.addOrReplaceChild("neck_left_3", CubeListBuilder.create()
                .texOffs(80, 37).addBox(-3.5F, -3.5F, -10.0F, 7.0F, 7.0F, 10.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, -0.1745F, 0.0F, 0.0F));
        neck_left_3.addOrReplaceChild("neck_left_3_fin", CubeListBuilder.create().texOffs(0, 0).addBox(-0.1F, -9.5F, -6.0F, 0.2F, 6.0F, 6.0F, TWO_SIDED_FIN_FACES), PartPose.ZERO);
        PartDefinition head_left = neck_left_3.addOrReplaceChild("head_left", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.6109F, 0.0F, 0.0F));
        head_left.addOrReplaceChild("frill_left_left_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.01F, -14.0F, -10.0F, 0.02F, 14.0F, 14.0F, TWO_SIDED_FIN_FACES), PartPose.offsetAndRotation(3.75F, 0.5F, 0.0F, 0.0F, 0.4363F, 0.4363F));
        head_left.addOrReplaceChild("frill_left_right_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.01F, -14.0F, -10.0F, 0.02F, 14.0F, 14.0F, TWO_SIDED_FIN_FACES), PartPose.offsetAndRotation(-3.75F, 0.5F, 0.0F, 0.0F, -0.4363F, -0.4363F));
        head_left.addOrReplaceChild("head_left_skull", CubeListBuilder.create().texOffs(0, 0).addBox(-3.75F, -5.5F, -7.0F, 7.5F, 10.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        head_left.addOrReplaceChild("head_left_snout", CubeListBuilder.create().texOffs(0, 0).addBox(-2.75F, -3.5F, -14.0F, 5.5F, 8.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        PartDefinition head_left_jaw = head_left.addOrReplaceChild("head_left_jaw", CubeListBuilder.create(),
                PartPose.offset(0.0F, 4.5F, 0.0F));
        head_left_jaw.addOrReplaceChild("head_left_front_jaw", CubeListBuilder.create().texOffs(0, 0).addBox(-2.75F, 0.0F, -14.0F, 5.5F, 3.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        head_left_jaw.addOrReplaceChild("head_left_back_jaw", CubeListBuilder.create().texOffs(0, 0).addBox(-3.75F, 0.0F, -7.0F, 7.5F, 3.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        PartDefinition neck_center_1 = body1.addOrReplaceChild("neck_center_1", CubeListBuilder.create()
                .texOffs(120, 0).addBox(-4.25F, -4.5F, -10.0F, 8.5F, 9.0F, 10.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -0.5F, -8.0F, -0.2618F, 0.0F, 0.0F));
        neck_center_1.addOrReplaceChild("neck_center_1_fin", CubeListBuilder.create().texOffs(0, 0).addBox(-0.1F, -10.5F, -6.0F, 0.2F, 6.0F, 6.0F, TWO_SIDED_FIN_FACES), PartPose.ZERO);
        PartDefinition neck_center_2 = neck_center_1.addOrReplaceChild("neck_center_2", CubeListBuilder.create()
                .texOffs(120, 19).addBox(-3.75F, -4.0F, -10.0F, 7.5F, 8.0F, 10.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, -0.3491F, 0.0F, 0.0F));
        neck_center_2.addOrReplaceChild("neck_center_2_fin", CubeListBuilder.create().texOffs(0, 0).addBox(-0.1F, -10.0F, -6.0F, 0.2F, 6.0F, 6.0F, TWO_SIDED_FIN_FACES), PartPose.ZERO);
        PartDefinition neck_center_3 = neck_center_2.addOrReplaceChild("neck_center_3", CubeListBuilder.create()
                .texOffs(120, 37).addBox(-3.5F, -3.51F, -9.99F, 7.0F, 7.0F, 10.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, -0.2618F, 0.0F, 0.0F));
        neck_center_3.addOrReplaceChild("neck_center_3_fin", CubeListBuilder.create().texOffs(0, 0).addBox(-0.1F, -9.51F, -6.0F, 0.2F, 6.0F, 6.01F, TWO_SIDED_FIN_FACES), PartPose.ZERO);
        PartDefinition head_center = neck_center_3.addOrReplaceChild("head_center", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 1.0472F, 0.0F, 0.0F));
        head_center.addOrReplaceChild("frill_center_left_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.01F, -10.0F, -8.0F, 0.02F, 10.0F, 12.0F, TWO_SIDED_FIN_FACES), PartPose.offsetAndRotation(3.75F, 0.5F, 0.0F, 0.0F, 0.3491F, 0.3491F));
        head_center.addOrReplaceChild("frill_center_right_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.01F, -10.0F, -8.0F, 0.02F, 10.0F, 12.0F, TWO_SIDED_FIN_FACES), PartPose.offsetAndRotation(-3.75F, 0.5F, 0.0F, 0.0F, -0.3491F, -0.3491F));
        head_center.addOrReplaceChild("head_center_skull", CubeListBuilder.create().texOffs(0, 0).addBox(-3.75F, -4.5F, -6.0F, 7.5F, 8.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        head_center.addOrReplaceChild("head_center_snout", CubeListBuilder.create().texOffs(0, 0).addBox(-2.75F, -1.5F, -12.0F, 5.5F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        PartDefinition head_center_jaw = head_center.addOrReplaceChild("head_center_jaw", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 3.5F, 0.0F, 0.0873F, 0.0F, 0.0F));
        head_center_jaw.addOrReplaceChild("head_center_front_jaw", CubeListBuilder.create().texOffs(0, 0).addBox(-2.75F, 0.0F, -12.0F, 5.5F, 3.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        head_center_jaw.addOrReplaceChild("head_center_back_jaw", CubeListBuilder.create().texOffs(0, 0).addBox(-3.75F, 0.0F, -6.0F, 7.5F, 3.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        PartDefinition neck_right_1 = body1.addOrReplaceChild("neck_right_1", CubeListBuilder.create()
                .texOffs(160, 0).addBox(-4.25F, -4.51F, -9.99F, 8.5F, 9.0F, 9.98F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-8.0F, -0.5F, -8.0F, -0.0873F, 0.0F, 0.0F));
        neck_right_1.addOrReplaceChild("neck_right_1_fin", CubeListBuilder.create().texOffs(0, 0).addBox(-0.1F, -10.51F, -6.0F, 0.2F, 6.0F, 5.99F, TWO_SIDED_FIN_FACES), PartPose.ZERO);
        PartDefinition neck_right_2 = neck_right_1.addOrReplaceChild("neck_right_2", CubeListBuilder.create()
                .texOffs(160, 19).addBox(-3.75F, -4.01F, -9.99F, 7.5F, 8.0F, 9.98F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, -0.1745F, 0.0F, 0.0F));
        neck_right_2.addOrReplaceChild("neck_right_2_fin", CubeListBuilder.create().texOffs(0, 0).addBox(-0.1F, -10.01F, -6.0F, 0.2F, 6.0F, 5.99F, TWO_SIDED_FIN_FACES), PartPose.ZERO);
        PartDefinition neck_right_3 = neck_right_2.addOrReplaceChild("neck_right_3", CubeListBuilder.create()
                .texOffs(160, 37).addBox(-3.5F, -3.52F, -10.01F, 7.0F, 7.0F, 10.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, -0.0873F, 0.0F, 0.0F));
        neck_right_3.addOrReplaceChild("neck_right_3_fin", CubeListBuilder.create().texOffs(0, 0).addBox(-0.1F, -9.52F, -6.0F, 0.2F, 6.0F, 5.99F, TWO_SIDED_FIN_FACES), PartPose.ZERO);
        PartDefinition head_right = neck_right_3.addOrReplaceChild("head_right", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.3491F, 0.0F, 0.0F));
        head_right.addOrReplaceChild("frill_right_left_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.01F, -10.0F, -8.0F, 0.02F, 12.0F, 12.0F, TWO_SIDED_FIN_FACES), PartPose.offsetAndRotation(3.75F, 0.5F, 0.0F, 0.0F, 0.2618F, 0.2618F));
        head_right.addOrReplaceChild("frill_right_right_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.01F, -10.0F, -8.0F, 0.02F, 12.0F, 12.0F, TWO_SIDED_FIN_FACES), PartPose.offsetAndRotation(-3.75F, 0.5F, 0.0F, 0.0F, -0.2618F, -0.2618F));
        head_right.addOrReplaceChild("head_right_skull", CubeListBuilder.create().texOffs(0, 0).addBox(-3.75F, -2.5F, -6.0F, 7.5F, 7.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        head_right.addOrReplaceChild("head_right_snout", CubeListBuilder.create().texOffs(0, 0).addBox(-2.75F, -0.5F, -12.0F, 5.5F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        PartDefinition head_right_jaw = head_right.addOrReplaceChild("head_right_jaw", CubeListBuilder.create(),
                PartPose.offset(0.0F, 4.5F, 0.0F));
        head_right_jaw.addOrReplaceChild("head_right_front_jaw", CubeListBuilder.create().texOffs(0, 0).addBox(-2.75F, 0.0F, -12.0F, 5.5F, 3.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        head_right_jaw.addOrReplaceChild("head_right_back_jaw", CubeListBuilder.create().texOffs(0, 0).addBox(-3.75F, 0.0F, -6.0F, 7.5F, 3.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        PartDefinition body2 = body1.addOrReplaceChild("body2", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-10.0F, -6.0F, 0.0F, 20.0F, 12.0F, 16.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 8.0F));
        body2.addOrReplaceChild("body2_fin", CubeListBuilder.create().texOffs(0, 0).addBox(-0.1F, -14.0F, 4.0F, 0.2F, 8.0F, 8.0F, TWO_SIDED_FIN_FACES), PartPose.ZERO);
        PartDefinition body3 = body2.addOrReplaceChild("body3", CubeListBuilder.create()
                .texOffs(0, 56).addBox(-8.0F, -5.0F, 0.0F, 16.0F, 11.0F, 16.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 16.0F));
        body3.addOrReplaceChild("body3_fin", CubeListBuilder.create().texOffs(0, 0).addBox(-0.1F, -13.0F, 4.0F, 0.2F, 8.0F, 8.0F, TWO_SIDED_FIN_FACES), PartPose.ZERO);
        PartDefinition body4 = body3.addOrReplaceChild("body4", CubeListBuilder.create()
                .texOffs(0, 83).addBox(-7.0F, -4.0F, 0.0F, 14.0F, 10.0F, 16.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 16.0F));
        body4.addOrReplaceChild("body4_fin", CubeListBuilder.create().texOffs(0, 0).addBox(-0.1F, -12.0F, 4.0F, 0.2F, 8.0F, 8.0F, TWO_SIDED_FIN_FACES), PartPose.ZERO);
        PartDefinition tail1 = body4.addOrReplaceChild("tail1", CubeListBuilder.create()
                .texOffs(0, 109).addBox(-6.0F, -3.0F, 0.0F, 12.0F, 9.0F, 16.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 16.0F));
        tail1.addOrReplaceChild("tail1_fin", CubeListBuilder.create().texOffs(0, 0).addBox(-0.1F, -11.0F, 4.0F, 0.2F, 8.0F, 8.0F, TWO_SIDED_FIN_FACES), PartPose.ZERO);
        PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create()
                .texOffs(0, 134).addBox(-5.0F, -2.0F, 0.0F, 10.0F, 8.0F, 16.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 16.0F));
        tail2.addOrReplaceChild("tail2_fin", CubeListBuilder.create().texOffs(0, 0).addBox(-0.1F, -10.0F, 4.0F, 0.2F, 8.0F, 8.0F, TWO_SIDED_FIN_FACES), PartPose.ZERO);
        PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create()
                .texOffs(0, 158).addBox(-4.0F, -1.0F, 0.0F, 8.0F, 7.0F, 16.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 16.0F));
        tail3.addOrReplaceChild("tail3_fin", CubeListBuilder.create().texOffs(0, 0).addBox(-0.1F, -9.0F, 4.0F, 0.2F, 8.0F, 8.0F, TWO_SIDED_FIN_FACES), PartPose.ZERO);
        PartDefinition tail4 = tail3.addOrReplaceChild("tail4", CubeListBuilder.create()
                .texOffs(0, 181).addBox(-3.0F, 0.0F, 0.0F, 6.0F, 6.0F, 16.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 16.0F));
        tail4.addOrReplaceChild("tail4_fin", CubeListBuilder.create().texOffs(0, 0).addBox(-0.1F, -8.0F, 4.0F, 0.2F, 8.0F, 8.0F, TWO_SIDED_FIN_FACES), PartPose.ZERO);
        PartDefinition tail_fin = tail4.addOrReplaceChild("tail_fin", CubeListBuilder.create(),
                PartPose.offset(0.0F, 3.0F, 16.0F));
        tail_fin.addOrReplaceChild("tail_fin_cube", CubeListBuilder.create().texOffs(0, 0).addBox(-0.1F, -12.0F, 0.0F, 0.2F, 24.0F, 16.0F, TWO_SIDED_FIN_FACES), PartPose.ZERO);

        return LayerDefinition.create(meshdefinition, 256, 256);
    }

    private static void applyCustomPerFaceUVs(ModelPart root) {
        remapTwoSidedFin(root.getChild("body1").getChild("body1_fin"), 80.0F, 188.0F, 88.0F, 196.0F, 88.0F, 188.0F, 96.0F, 196.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("neck_left_1").getChild("neck_left_1_fin"), 80.0F, 198.0F, 86.0F, 204.0F, 86.0F, 198.0F, 92.0F, 204.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("neck_left_1").getChild("neck_left_2").getChild("neck_left_2_fin"), 92.0F, 198.0F, 98.0F, 204.0F, 98.0F, 198.0F, 104.0F, 204.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("neck_left_1").getChild("neck_left_2").getChild("neck_left_3").getChild("neck_left_3_fin"), 104.0F, 198.0F, 110.0F, 204.0F, 110.0F, 198.0F, 116.0F, 204.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("neck_left_1").getChild("neck_left_2").getChild("neck_left_3").getChild("head_left").getChild("frill_left_left_r1"), 80.0F, 158.0F, 108.0F, 186.0F, 108.0F, 158.0F, 136.0F, 186.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("neck_left_1").getChild("neck_left_2").getChild("neck_left_3").getChild("head_left").getChild("frill_left_right_r1"), 80.0F, 158.0F, 108.0F, 186.0F, 108.0F, 158.0F, 136.0F, 186.0F);
        remapSixFaceCube(root.getChild("body1").getChild("neck_left_1").getChild("neck_left_2").getChild("neck_left_3").getChild("head_left").getChild("head_left_skull"), 94.0F, 54.0F, 110.0F, 68.0F, 110.0F, 68.0F, 126.0F, 54.0F, 80.0F, 68.0F, 94.0F, 88.0F, 94.0F, 68.0F, 110.0F, 88.0F, 110.0F, 68.0F, 124.0F, 88.0F, 124.0F, 68.0F, 140.0F, 88.0F);
        remapSixFaceCube(root.getChild("body1").getChild("neck_left_1").getChild("neck_left_2").getChild("neck_left_3").getChild("head_left").getChild("head_left_snout"), 94.0F, 88.0F, 106.0F, 102.0F, 106.0F, 102.0F, 118.0F, 88.0F, 80.0F, 102.0F, 94.0F, 118.0F, 94.0F, 102.0F, 106.0F, 118.0F, 106.0F, 102.0F, 120.0F, 118.0F, 120.0F, 102.0F, 132.0F, 118.0F);
        remapSixFaceCube(root.getChild("body1").getChild("neck_left_1").getChild("neck_left_2").getChild("neck_left_3").getChild("head_left").getChild("head_left_jaw").getChild("head_left_front_jaw"), 94.0F, 118.0F, 106.0F, 132.0F, 106.0F, 132.0F, 118.0F, 118.0F, 80.0F, 132.0F, 94.0F, 138.0F, 94.0F, 132.0F, 106.0F, 138.0F, 106.0F, 132.0F, 120.0F, 138.0F, 120.0F, 132.0F, 132.0F, 138.0F);
        remapSixFaceCube(root.getChild("body1").getChild("neck_left_1").getChild("neck_left_2").getChild("neck_left_3").getChild("head_left").getChild("head_left_jaw").getChild("head_left_back_jaw"), 94.0F, 138.0F, 110.0F, 152.0F, 110.0F, 152.0F, 126.0F, 138.0F, 80.0F, 152.0F, 94.0F, 158.0F, 94.0F, 152.0F, 110.0F, 158.0F, 110.0F, 152.0F, 124.0F, 158.0F, 124.0F, 152.0F, 140.0F, 158.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("neck_center_1").getChild("neck_center_1_fin"), 116.0F, 198.0F, 122.0F, 204.0F, 122.0F, 198.0F, 128.0F, 204.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("neck_center_1").getChild("neck_center_2").getChild("neck_center_2_fin"), 128.0F, 198.0F, 134.0F, 204.0F, 134.0F, 198.0F, 140.0F, 204.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("neck_center_1").getChild("neck_center_2").getChild("neck_center_3").getChild("neck_center_3_fin"), 140.0F, 198.0F, 146.0F, 204.0F, 146.0F, 198.0F, 152.0F, 204.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("neck_center_1").getChild("neck_center_2").getChild("neck_center_3").getChild("head_center").getChild("frill_center_left_r1"), 136.0F, 158.0F, 160.0F, 178.0F, 160.0F, 158.0F, 184.0F, 178.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("neck_center_1").getChild("neck_center_2").getChild("neck_center_3").getChild("head_center").getChild("frill_center_right_r1"), 136.0F, 158.0F, 160.0F, 178.0F, 160.0F, 158.0F, 184.0F, 178.0F);
        remapSixFaceCube(root.getChild("body1").getChild("neck_center_1").getChild("neck_center_2").getChild("neck_center_3").getChild("head_center").getChild("head_center_skull"), 152.0F, 54.0F, 168.0F, 66.0F, 168.0F, 66.0F, 184.0F, 54.0F, 140.0F, 66.0F, 152.0F, 82.0F, 152.0F, 66.0F, 168.0F, 82.0F, 168.0F, 66.0F, 180.0F, 82.0F, 180.0F, 66.0F, 196.0F, 82.0F);
        remapSixFaceCube(root.getChild("body1").getChild("neck_center_1").getChild("neck_center_2").getChild("neck_center_3").getChild("head_center").getChild("head_center_snout"), 152.0F, 88.0F, 164.0F, 100.0F, 164.0F, 100.0F, 176.0F, 88.0F, 140.0F, 100.0F, 152.0F, 110.0F, 152.0F, 100.0F, 164.0F, 110.0F, 164.0F, 100.0F, 176.0F, 110.0F, 176.0F, 100.0F, 188.0F, 110.0F);
        remapSixFaceCube(root.getChild("body1").getChild("neck_center_1").getChild("neck_center_2").getChild("neck_center_3").getChild("head_center").getChild("head_center_jaw").getChild("head_center_front_jaw"), 152.0F, 118.0F, 164.0F, 130.0F, 164.0F, 130.0F, 176.0F, 118.0F, 140.0F, 130.0F, 152.0F, 136.0F, 152.0F, 130.0F, 164.0F, 136.0F, 164.0F, 130.0F, 176.0F, 136.0F, 176.0F, 130.0F, 188.0F, 136.0F);
        remapSixFaceCube(root.getChild("body1").getChild("neck_center_1").getChild("neck_center_2").getChild("neck_center_3").getChild("head_center").getChild("head_center_jaw").getChild("head_center_back_jaw"), 152.0F, 138.0F, 168.0F, 150.0F, 168.0F, 150.0F, 184.0F, 138.0F, 140.0F, 150.0F, 152.0F, 156.0F, 152.0F, 150.0F, 168.0F, 156.0F, 168.0F, 150.0F, 180.0F, 156.0F, 180.0F, 150.0F, 196.0F, 156.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("neck_right_1").getChild("neck_right_1_fin"), 152.0F, 198.0F, 158.0F, 204.0F, 158.0F, 198.0F, 164.0F, 204.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("neck_right_1").getChild("neck_right_2").getChild("neck_right_2_fin"), 164.0F, 198.0F, 170.0F, 204.0F, 170.0F, 198.0F, 176.0F, 204.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("neck_right_1").getChild("neck_right_2").getChild("neck_right_3").getChild("neck_right_3_fin"), 176.0F, 198.0F, 182.0F, 204.0F, 182.0F, 198.0F, 188.0F, 204.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("neck_right_1").getChild("neck_right_2").getChild("neck_right_3").getChild("head_right").getChild("frill_right_left_r1"), 184.0F, 158.0F, 208.0F, 182.0F, 208.0F, 158.0F, 232.0F, 182.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("neck_right_1").getChild("neck_right_2").getChild("neck_right_3").getChild("head_right").getChild("frill_right_right_r1"), 184.0F, 158.0F, 208.0F, 182.0F, 208.0F, 158.0F, 232.0F, 182.0F);
        remapSixFaceCube(root.getChild("body1").getChild("neck_right_1").getChild("neck_right_2").getChild("neck_right_3").getChild("head_right").getChild("head_right_skull"), 208.0F, 54.0F, 224.0F, 66.0F, 224.0F, 66.0F, 240.0F, 54.0F, 196.0F, 66.0F, 208.0F, 80.0F, 208.0F, 66.0F, 224.0F, 80.0F, 224.0F, 66.0F, 236.0F, 80.0F, 236.0F, 66.0F, 252.0F, 80.0F);
        remapSixFaceCube(root.getChild("body1").getChild("neck_right_1").getChild("neck_right_2").getChild("neck_right_3").getChild("head_right").getChild("head_right_snout"), 208.0F, 88.0F, 220.0F, 100.0F, 220.0F, 100.0F, 232.0F, 88.0F, 196.0F, 100.0F, 208.0F, 110.0F, 208.0F, 100.0F, 220.0F, 110.0F, 220.0F, 100.0F, 232.0F, 110.0F, 232.0F, 100.0F, 244.0F, 110.0F);
        remapSixFaceCube(root.getChild("body1").getChild("neck_right_1").getChild("neck_right_2").getChild("neck_right_3").getChild("head_right").getChild("head_right_jaw").getChild("head_right_front_jaw"), 208.0F, 118.0F, 220.0F, 130.0F, 220.0F, 130.0F, 232.0F, 118.0F, 196.0F, 130.0F, 208.0F, 136.0F, 208.0F, 130.0F, 220.0F, 136.0F, 220.0F, 130.0F, 232.0F, 136.0F, 232.0F, 130.0F, 244.0F, 136.0F);
        remapSixFaceCube(root.getChild("body1").getChild("neck_right_1").getChild("neck_right_2").getChild("neck_right_3").getChild("head_right").getChild("head_right_jaw").getChild("head_right_back_jaw"), 208.0F, 138.0F, 224.0F, 150.0F, 224.0F, 150.0F, 240.0F, 138.0F, 196.0F, 150.0F, 208.0F, 156.0F, 208.0F, 150.0F, 224.0F, 156.0F, 224.0F, 150.0F, 236.0F, 156.0F, 236.0F, 150.0F, 252.0F, 156.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("body2").getChild("body2_fin"), 96.0F, 188.0F, 104.0F, 196.0F, 104.0F, 188.0F, 112.0F, 196.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("body2").getChild("body3").getChild("body3_fin"), 112.0F, 188.0F, 120.0F, 196.0F, 120.0F, 188.0F, 128.0F, 196.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("body2").getChild("body3").getChild("body4").getChild("body4_fin"), 128.0F, 188.0F, 136.0F, 196.0F, 136.0F, 188.0F, 144.0F, 196.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("body2").getChild("body3").getChild("body4").getChild("tail1").getChild("tail1_fin"), 144.0F, 188.0F, 152.0F, 196.0F, 152.0F, 188.0F, 160.0F, 196.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("body2").getChild("body3").getChild("body4").getChild("tail1").getChild("tail2").getChild("tail2_fin"), 160.0F, 188.0F, 168.0F, 196.0F, 168.0F, 188.0F, 176.0F, 196.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("body2").getChild("body3").getChild("body4").getChild("tail1").getChild("tail2").getChild("tail3").getChild("tail3_fin"), 176.0F, 188.0F, 184.0F, 196.0F, 184.0F, 188.0F, 192.0F, 196.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("body2").getChild("body3").getChild("body4").getChild("tail1").getChild("tail2").getChild("tail3").getChild("tail4").getChild("tail4_fin"), 192.0F, 188.0F, 200.0F, 196.0F, 200.0F, 188.0F, 208.0F, 196.0F);
        remapTwoSidedFin(root.getChild("body1").getChild("body2").getChild("body3").getChild("body4").getChild("tail1").getChild("tail2").getChild("tail3").getChild("tail4").getChild("tail_fin").getChild("tail_fin_cube"), 0.0F, 208.0F, 32.0F, 256.0F, 32.0F, 208.0F, 64.0F, 256.0F);
    }

    private static void remapTwoSidedFin(ModelPart part,
                                         float eastU0, float eastV0, float eastU1, float eastV1,
                                         float westU0, float westV0, float westU1, float westV1) {
        ModelPart.Cube cube = part.getRandomCube(RandomSource.create(0L));
        if (cube.polygons.length >= 2) {
            cube.polygons[0] = new ModelPart.Polygon(
                    cube.polygons[0].vertices().clone(),
                    eastU0, eastV0, eastU1, eastV1,
                    TEX_WIDTH, TEX_HEIGHT, false, Direction.WEST);
            cube.polygons[1] = new ModelPart.Polygon(
                    cube.polygons[1].vertices().clone(),
                    westU0, westV0, westU1, westV1,
                    TEX_WIDTH, TEX_HEIGHT, false, Direction.EAST);
        }
    }

    private static void remapSixFaceCube(ModelPart part,
                                         float downU0, float downV0, float downU1, float downV1,
                                         float upU0, float upV0, float upU1, float upV1,
                                         float westU0, float westV0, float westU1, float westV1,
                                         float northU0, float northV0, float northU1, float northV1,
                                         float eastU0, float eastV0, float eastU1, float eastV1,
                                         float southU0, float southV0, float southU1, float southV1) {
        ModelPart.Cube cube = part.getRandomCube(RandomSource.create(0L));
        if (cube.polygons.length >= 6) {
            cube.polygons[0] = new ModelPart.Polygon(cube.polygons[0].vertices().clone(), downU0, downV0, downU1, downV1, TEX_WIDTH, TEX_HEIGHT, false, Direction.DOWN);
            cube.polygons[1] = new ModelPart.Polygon(cube.polygons[1].vertices().clone(), upU0, upV0, upU1, upV1, TEX_WIDTH, TEX_HEIGHT, false, Direction.UP);
            cube.polygons[2] = new ModelPart.Polygon(cube.polygons[2].vertices().clone(), westU0, westV0, westU1, westV1, TEX_WIDTH, TEX_HEIGHT, false, Direction.WEST);
            cube.polygons[3] = new ModelPart.Polygon(cube.polygons[3].vertices().clone(), northU0, northV0, northU1, northV1, TEX_WIDTH, TEX_HEIGHT, false, Direction.NORTH);
            cube.polygons[4] = new ModelPart.Polygon(cube.polygons[4].vertices().clone(), eastU0, eastV0, eastU1, eastV1, TEX_WIDTH, TEX_HEIGHT, false, Direction.EAST);
            cube.polygons[5] = new ModelPart.Polygon(cube.polygons[5].vertices().clone(), southU0, southV0, southU1, southV1, TEX_WIDTH, TEX_HEIGHT, false, Direction.SOUTH);
        }
    }

    @Override
    public void setupAnim(GlacialHydraRenderState state) {
        super.setupAnim(state);

        boolean attacking = state.rangedAttackAnimationState.isStarted() || state.attackAnimationState.isStarted();
        if (state.rangedAttackAnimationState.isStarted()) {
            this.rangedAttackAnimation.apply(state.rangedAttackAnimationState, state.ageInTicks);
        } else if (state.attackAnimationState.isStarted()) {
            this.attackAnimation.apply(state.attackAnimationState, state.ageInTicks);
        } else if (state.swimAnimationState.isStarted()) {
            this.swimAnimation.apply(state.swimAnimationState, state.ageInTicks);
        } else if (state.walkAnimationState.isStarted()) {
            this.walkAnimation.apply(state.walkAnimationState, state.ageInTicks);
        } else {
            this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
        }

        if (!attacking) {
            float yawRad = Mth.clamp(state.yRot, -35.0F, 35.0F) * Mth.DEG_TO_RAD * 0.45F;
            float pitchRad = Mth.clamp(state.xRot, -25.0F, 25.0F) * Mth.DEG_TO_RAD * 0.35F;
            this.headCenter.yRot += yawRad;
            this.headCenter.xRot += pitchRad;
            this.headLeft.yRot += yawRad * 0.85F;
            this.headLeft.xRot += pitchRad * 0.85F;
            this.headRight.yRot += yawRad * 0.85F;
            this.headRight.xRot += pitchRad * 0.85F;
        }
    }
}
