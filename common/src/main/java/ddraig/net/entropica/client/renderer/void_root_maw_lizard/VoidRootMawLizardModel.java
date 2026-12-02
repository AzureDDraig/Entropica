package ddraig.net.entropica.client.renderer.void_root_maw_lizard;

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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Fauna #30 — Void-Root Maw-Lizard (entropica:void_root_maw_lizard).
 * Exact conversion of all 32 bone groups, 50 cubes, and 64x64 Box-UV layout from
 * void_root_maw_lizard.bbmodel, including the 5 original Blockbench animations
 * (IDLE, WALK, ATTACK, BLINK_OUT, BLINK_IN) plus fissure wall-climbing animations
 * (CLIMB_IDLE, CLIMB, CLIMB_DOWN, CLIMB_LEDGE) and peaceful harvest PETAL_FLARE.
 */
public class VoidRootMawLizardModel extends EntityModel<VoidRootMawLizardRenderState> {

    public static final ModelLayerLocation MODEL_LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_root_maw_lizard"), "main"
    );
    public static final ModelLayerLocation LAYER_LOCATION = MODEL_LAYER;

    private final ModelPart root;
    private final ModelPart body_root;
    private final ModelPart chest_group;
    private final ModelPart neck_group;
    private final ModelPart head_group;

    private final KeyframeAnimation idleAnimation;
    private final KeyframeAnimation walkAnimation;
    private final KeyframeAnimation attackAnimation;
    private final KeyframeAnimation blinkOutAnimation;
    private final KeyframeAnimation blinkInAnimation;
    private final KeyframeAnimation climbIdleAnimation;
    private final KeyframeAnimation climbAnimation;
    private final KeyframeAnimation climbDownAnimation;
    private final KeyframeAnimation climbLedgeAnimation;
    private final KeyframeAnimation petalFlareAnimation;

    public VoidRootMawLizardModel(ModelPart modelRoot) {
        super(modelRoot);
        this.root = modelRoot.getChild("root");
        this.body_root = this.root.getChild("body_root");
        this.chest_group = this.body_root.getChild("chest_group");
        this.neck_group = this.chest_group.getChild("neck_group");
        this.head_group = this.neck_group.getChild("head_group");

        this.idleAnimation = VoidRootMawLizardAnimation.IDLE.bake(modelRoot);
        this.walkAnimation = VoidRootMawLizardAnimation.WALK.bake(modelRoot);
        this.attackAnimation = VoidRootMawLizardAnimation.ATTACK.bake(modelRoot);
        this.blinkOutAnimation = VoidRootMawLizardAnimation.BLINK_OUT.bake(modelRoot);
        this.blinkInAnimation = VoidRootMawLizardAnimation.BLINK_IN.bake(modelRoot);
        this.climbIdleAnimation = VoidRootMawLizardAnimation.CLIMB_IDLE.bake(modelRoot);
        this.climbAnimation = VoidRootMawLizardAnimation.CLIMB.bake(modelRoot);
        this.climbDownAnimation = VoidRootMawLizardAnimation.CLIMB_DOWN.bake(modelRoot);
        this.climbLedgeAnimation = VoidRootMawLizardAnimation.CLIMB_LEDGE.bake(modelRoot);
        this.petalFlareAnimation = VoidRootMawLizardAnimation.PETAL_FLARE.bake(modelRoot);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition body_root = root.addOrReplaceChild("body_root", CubeListBuilder.create(), PartPose.offset(0.0F, -8.5F, 0.0F));
        PartDefinition chest_group = body_root.addOrReplaceChild("chest_group", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -3.5F, -6.8F, 8.0F, 7.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -0.6F, -1.0F));
        PartDefinition neck_group = chest_group.addOrReplaceChild("neck_group", CubeListBuilder.create()
                .texOffs(24, 32).addBox(-2.5F, -2.5F, -1.8F, 5.0F, 5.0F, 2.0F, new CubeDeformation(-0.08F)), PartPose.offset(0.0F, -0.2F, -6.6F));
        PartDefinition head_group = neck_group.addOrReplaceChild("head_group", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-3.0F, -3.0F, -3.8F, 6.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -1.6F));
        PartDefinition jaw_ul_mount = head_group.addOrReplaceChild("jaw_ul_mount", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -3.4F, 0.0F, 0.0F, -0.7854F));
        jaw_ul_mount.addOrReplaceChild("jaw_ul_hinge", CubeListBuilder.create()
                .texOffs(20, 23).addBox(-2.5F, -2.0F, -6.7F, 5.0F, 2.0F, 7.0F, new CubeDeformation(-0.02F))
                .texOffs(54, 4).addBox(1.45F, -0.5F, -6.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.24F))
                .texOffs(54, 4).addBox(1.45F, -0.5F, -3.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.24F))
                .texOffs(54, 4).addBox(-2.45F, -0.5F, -4.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.24F))
                .texOffs(54, 4).addBox(-2.45F, -0.5F, -2.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.24F)), PartPose.offsetAndRotation(0.0F, -1.75F, 0.0F, -0.4712F, 0.0F, 0.0F));
        PartDefinition jaw_ur_mount = head_group.addOrReplaceChild("jaw_ur_mount", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -3.4F, 0.0F, 0.0F, 0.7854F));
        jaw_ur_mount.addOrReplaceChild("jaw_ur_hinge", CubeListBuilder.create()
                .texOffs(20, 23).addBox(-2.5F, -2.0F, -6.7F, 5.0F, 2.0F, 7.0F, new CubeDeformation(-0.08F))
                .texOffs(54, 4).addBox(1.45F, -0.5F, -6.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.24F))
                .texOffs(54, 4).addBox(1.45F, -0.5F, -3.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.24F))
                .texOffs(54, 4).addBox(-2.45F, -0.5F, -4.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.24F))
                .texOffs(54, 4).addBox(-2.45F, -0.5F, -2.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.24F)), PartPose.offsetAndRotation(0.0F, -1.75F, 0.0F, -0.4712F, 0.0F, 0.0F));
        PartDefinition jaw_dl_mount = head_group.addOrReplaceChild("jaw_dl_mount", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -3.4F, 0.0F, 0.0F, -2.3562F));
        jaw_dl_mount.addOrReplaceChild("jaw_dl_hinge", CubeListBuilder.create()
                .texOffs(20, 23).addBox(-2.5F, -2.0F, -6.7F, 5.0F, 2.0F, 7.0F, new CubeDeformation(-0.08F))
                .texOffs(54, 4).addBox(1.45F, -0.5F, -6.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.24F))
                .texOffs(54, 4).addBox(1.45F, -0.5F, -3.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.24F))
                .texOffs(54, 4).addBox(-2.45F, -0.5F, -4.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.24F))
                .texOffs(54, 4).addBox(-2.45F, -0.5F, -2.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.24F)), PartPose.offsetAndRotation(0.0F, -1.75F, 0.0F, -0.4712F, 0.0F, 0.0F));
        PartDefinition jaw_dr_mount = head_group.addOrReplaceChild("jaw_dr_mount", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -3.4F, 0.0F, 0.0F, 2.3562F));
        jaw_dr_mount.addOrReplaceChild("jaw_dr_hinge", CubeListBuilder.create()
                .texOffs(20, 23).addBox(-2.5F, -2.0F, -6.7F, 5.0F, 2.0F, 7.0F, new CubeDeformation(-0.02F))
                .texOffs(54, 4).addBox(1.45F, -0.5F, -6.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.24F))
                .texOffs(54, 4).addBox(1.45F, -0.5F, -3.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.24F))
                .texOffs(54, 4).addBox(-2.45F, -0.5F, -4.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.24F))
                .texOffs(54, 4).addBox(-2.45F, -0.5F, -2.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.24F)), PartPose.offsetAndRotation(0.0F, -1.75F, 0.0F, -0.4712F, 0.0F, 0.0F));
        PartDefinition leg_fl = chest_group.addOrReplaceChild("leg_fl", CubeListBuilder.create(), PartPose.offset(-3.6F, 0.3F, -3.8F));
        leg_fl.addOrReplaceChild("leg_fl_upper_r1", CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, -0.4F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(-0.08F)), PartPose.offsetAndRotation(-0.2F, 0.0F, 0.0F, 0.384F, 0.0F, -0.2793F));
        PartDefinition shin_fl = leg_fl.addOrReplaceChild("shin_fl", CubeListBuilder.create(), PartPose.offset(-1.5F, 4.3F, 1.6F));
        shin_fl.addOrReplaceChild("leg_fl_lower_r1", CubeListBuilder.create().texOffs(12, 32).addBox(-1.5F, -0.75F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(-0.16F)), PartPose.offsetAndRotation(-0.2F, -0.1F, 0.1F, -0.4189F, 0.0F, -0.0698F));
        PartDefinition paw_fl = shin_fl.addOrReplaceChild("paw_fl", CubeListBuilder.create()
                .texOffs(38, 39).addBox(-2.2F, -0.04F, -2.3F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.04F)), PartPose.offset(-0.3F, 3.5F, -2.0F));
        paw_fl.addOrReplaceChild("toe_fl_1_r1", CubeListBuilder.create().texOffs(54, 0).addBox(-0.5F, -0.5F, -2.5F, 1.0F, 1.0F, 3.0F, new CubeDeformation(-0.04F)), PartPose.offsetAndRotation(0.9F, 0.46F, -1.8F, 0.0F, -0.1396F, 0.0F));
        paw_fl.addOrReplaceChild("toe_fl_2_r1", CubeListBuilder.create().texOffs(54, 0).addBox(-0.5F, -0.5F, -2.5F, 1.0F, 1.0F, 3.0F, new CubeDeformation(-0.04F)), PartPose.offsetAndRotation(-1.2F, 0.46F, -1.8F, 0.0F, 0.2443F, 0.0F));
        PartDefinition leg_fr = chest_group.addOrReplaceChild("leg_fr", CubeListBuilder.create(), PartPose.offset(3.6F, 0.3F, -3.8F));
        leg_fr.addOrReplaceChild("leg_fr_upper_r1", CubeListBuilder.create().texOffs(0, 32).mirror().addBox(-1.0F, -0.4F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(-0.08F)).mirror(false), PartPose.offsetAndRotation(0.2F, 0.0F, 0.0F, 0.384F, 0.0F, 0.2793F));
        PartDefinition shin_fr = leg_fr.addOrReplaceChild("shin_fr", CubeListBuilder.create(), PartPose.offset(1.5F, 4.3F, 1.6F));
        shin_fr.addOrReplaceChild("leg_fr_lower_r1", CubeListBuilder.create().texOffs(12, 32).mirror().addBox(-1.5F, -0.75F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(-0.16F)).mirror(false), PartPose.offsetAndRotation(0.2F, -0.1F, 0.1F, -0.4189F, 0.0F, 0.0698F));
        PartDefinition paw_fr = shin_fr.addOrReplaceChild("paw_fr", CubeListBuilder.create()
                .texOffs(38, 39).mirror().addBox(-1.8F, -0.04F, -2.3F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.04F)).mirror(false), PartPose.offset(0.3F, 3.5F, -2.0F));
        paw_fr.addOrReplaceChild("toe_fr_1_r1", CubeListBuilder.create().texOffs(54, 0).mirror().addBox(-0.5F, -0.5F, -2.5F, 1.0F, 1.0F, 3.0F, new CubeDeformation(-0.04F)).mirror(false), PartPose.offsetAndRotation(-0.9F, 0.46F, -1.8F, 0.0F, 0.1396F, 0.0F));
        paw_fr.addOrReplaceChild("toe_fr_2_r1", CubeListBuilder.create().texOffs(54, 0).mirror().addBox(-0.5F, -0.5F, -2.5F, 1.0F, 1.0F, 3.0F, new CubeDeformation(-0.04F)).mirror(false), PartPose.offsetAndRotation(1.2F, 0.46F, -1.8F, 0.0F, -0.2443F, 0.0F));
        PartDefinition mid_group = body_root.addOrReplaceChild("mid_group", CubeListBuilder.create()
                .texOffs(30, 12).addBox(-3.0F, -3.0F, -0.4F, 6.0F, 6.0F, 5.0F, new CubeDeformation(-0.08F)), PartPose.offset(0.0F, -0.3F, -0.8F));
        PartDefinition pelvis_group = mid_group.addOrReplaceChild("pelvis_group", CubeListBuilder.create(), PartPose.offset(0.0F, 0.2F, 4.4F));
        pelvis_group.addOrReplaceChild("torso_pelvis_r1", CubeListBuilder.create().texOffs(30, 0).addBox(-3.0F, -2.8F, -0.6F, 6.0F, 6.0F, 6.0F, new CubeDeformation(-0.16F)), PartPose.offsetAndRotation(0.0F, -0.2F, 0.2F, -0.2443F, 0.0F, 0.0F));
        PartDefinition tail_1_grp = pelvis_group.addOrReplaceChild("tail_1_grp", CubeListBuilder.create()
                .texOffs(44, 23).addBox(-2.5F, -2.5F, -0.2F, 5.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 1.0F, 5.0F, -0.3665F, 0.0F, 0.0F));
        PartDefinition tail_2_grp = tail_1_grp.addOrReplaceChild("tail_2_grp", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-2.0F, -2.0F, -0.2F, 4.0F, 4.0F, 4.0F, new CubeDeformation(-0.06F)), PartPose.offsetAndRotation(0.0F, 0.2F, 3.5F, -0.0524F, 0.0F, 0.0F));
        PartDefinition tail_3_grp = tail_2_grp.addOrReplaceChild("tail_3_grp", CubeListBuilder.create()
                .texOffs(38, 32).addBox(-1.5F, -1.5F, -0.2F, 3.0F, 3.0F, 4.0F, new CubeDeformation(-0.12F)), PartPose.offsetAndRotation(0.0F, 0.1F, 3.5F, 0.0698F, 0.0F, 0.0F));
        PartDefinition tail_4_grp = tail_3_grp.addOrReplaceChild("tail_4_grp", CubeListBuilder.create()
                .texOffs(52, 32).addBox(-1.0F, -1.0F, -0.2F, 2.0F, 2.0F, 4.0F, new CubeDeformation(-0.16F)), PartPose.offsetAndRotation(0.0F, 0.1F, 3.5F, 0.1571F, 0.0F, 0.0F));
        tail_4_grp.addOrReplaceChild("tail_5_grp", CubeListBuilder.create()
                .texOffs(24, 39).addBox(-1.0F, -0.5F, -0.2F, 2.0F, 1.0F, 5.0F, new CubeDeformation(-0.24F)), PartPose.offsetAndRotation(0.0F, 0.2F, 3.5F, 0.1047F, 0.0F, 0.0F));
        PartDefinition leg_bl = pelvis_group.addOrReplaceChild("leg_bl", CubeListBuilder.create(), PartPose.offset(-2.8F, -0.2F, 2.6F));
        leg_bl.addOrReplaceChild("leg_bl_upper_r1", CubeListBuilder.create().texOffs(52, 12).addBox(-2.0F, -0.7F, -1.5F, 3.0F, 6.0F, 3.0F, new CubeDeformation(-0.08F)), PartPose.offsetAndRotation(-0.2F, 0.0F, 0.0F, -0.4887F, 0.0F, -0.3491F));
        PartDefinition shin_bl = leg_bl.addOrReplaceChild("shin_bl", CubeListBuilder.create(), PartPose.offset(-2.0F, 4.3F, -2.2F));
        shin_bl.addOrReplaceChild("leg_bl_lower_r1", CubeListBuilder.create().texOffs(12, 32).addBox(-1.6F, -0.8F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(-0.16F)), PartPose.offsetAndRotation(-0.2F, -0.1F, 0.3F, 0.4189F, 0.0F, -0.0524F));
        PartDefinition paw_bl = shin_bl.addOrReplaceChild("paw_bl", CubeListBuilder.create()
                .texOffs(38, 39).addBox(-2.3F, -0.04F, -2.2F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.04F)), PartPose.offset(-0.3F, 3.5F, 1.8F));
        paw_bl.addOrReplaceChild("toe_bl_1_r1", CubeListBuilder.create().texOffs(54, 0).addBox(-0.5F, -0.5F, -2.4F, 1.0F, 1.0F, 3.0F, new CubeDeformation(-0.04F)), PartPose.offsetAndRotation(0.8F, 0.46F, -1.6F, 0.0F, -0.1047F, 0.0F));
        paw_bl.addOrReplaceChild("toe_bl_2_r1", CubeListBuilder.create().texOffs(54, 0).addBox(-0.5F, -0.5F, -2.4F, 1.0F, 1.0F, 3.0F, new CubeDeformation(-0.04F)), PartPose.offsetAndRotation(-1.3F, 0.46F, -1.6F, 0.0F, 0.3142F, 0.0F));
        PartDefinition leg_br = pelvis_group.addOrReplaceChild("leg_br", CubeListBuilder.create(), PartPose.offset(2.8F, -0.2F, 2.6F));
        leg_br.addOrReplaceChild("leg_br_upper_r1", CubeListBuilder.create().texOffs(52, 12).mirror().addBox(-1.0F, -0.7F, -1.5F, 3.0F, 6.0F, 3.0F, new CubeDeformation(-0.08F)).mirror(false), PartPose.offsetAndRotation(0.2F, 0.0F, 0.0F, -0.4887F, 0.0F, 0.3491F));
        PartDefinition shin_br = leg_br.addOrReplaceChild("shin_br", CubeListBuilder.create(), PartPose.offset(2.0F, 4.3F, -2.2F));
        shin_br.addOrReplaceChild("leg_br_lower_r1", CubeListBuilder.create().texOffs(12, 32).mirror().addBox(-1.4F, -0.8F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(-0.16F)).mirror(false), PartPose.offsetAndRotation(0.2F, -0.1F, 0.3F, 0.4189F, 0.0F, 0.0524F));
        PartDefinition paw_br = shin_br.addOrReplaceChild("paw_br", CubeListBuilder.create()
                .texOffs(38, 39).mirror().addBox(-1.7F, -0.04F, -2.2F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.04F)).mirror(false), PartPose.offset(0.3F, 3.5F, 1.8F));
        paw_br.addOrReplaceChild("toe_br_1_r1", CubeListBuilder.create().texOffs(54, 0).mirror().addBox(-0.5F, -0.5F, -2.4F, 1.0F, 1.0F, 3.0F, new CubeDeformation(-0.04F)).mirror(false), PartPose.offsetAndRotation(-0.8F, 0.46F, -1.6F, 0.0F, 0.1047F, 0.0F));
        paw_br.addOrReplaceChild("toe_br_2_r1", CubeListBuilder.create().texOffs(54, 0).mirror().addBox(-0.5F, -0.5F, -2.4F, 1.0F, 1.0F, 3.0F, new CubeDeformation(-0.04F)).mirror(false), PartPose.offsetAndRotation(1.3F, 0.46F, -1.6F, 0.0F, -0.3142F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(VoidRootMawLizardRenderState state) {
        super.setupAnim(state);

        if (state.isBaby) {
            this.head_group.xScale = 1.20F;
            this.head_group.yScale = 1.20F;
            this.head_group.zScale = 1.20F;
        }

        // Apply mutually exclusive full-body Blockbench keyframe animations
        if (state.blinkOutAnimationState.isStarted()) {
            this.blinkOutAnimation.apply(state.blinkOutAnimationState, state.ageInTicks);
        } else if (state.blinkInAnimationState.isStarted()) {
            this.blinkInAnimation.apply(state.blinkInAnimationState, state.ageInTicks);
        } else if (state.riftJawSnapAnimationState.isStarted()) {
            this.attackAnimation.apply(state.riftJawSnapAnimationState, state.ageInTicks);
            if (state.isClimbingWall) {
                this.body_root.xRot -= 1.35F;
                this.body_root.z += 1.9F;
            }
        } else if (state.petalFlareAnimationState.isStarted()) {
            this.petalFlareAnimation.apply(state.petalFlareAnimationState, state.ageInTicks);
        } else if (state.isClimbingWall) {
            if (state.climbMoveSpeed > 0.02F) {
                if (state.climbVerticalDir < -0.025F) {
                    this.climbDownAnimation.apply(state.climbDownAnimationState, state.ageInTicks);
                } else {
                    this.climbAnimation.apply(state.climbAnimationState, state.ageInTicks);
                }
            } else {
                this.climbIdleAnimation.apply(state.climbIdleAnimationState, state.ageInTicks);
            }
        } else if (state.climbLedgeAnimationState.isStarted()) {
            this.climbLedgeAnimation.apply(state.climbLedgeAnimationState, state.ageInTicks);
        } else if (state.walkAnimationState.isStarted()) {
            this.walkAnimation.apply(state.walkAnimationState, state.ageInTicks);
        } else if (state.walkAnimationSpeed > 0.02F) {
            this.walkAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 2.2F, 2.5F);
        } else {
            this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
        }

        // Additive neck/head look tracking when not mid-blink or mid-bite
        if (!state.blinkOutAnimationState.isStarted()
                && !state.blinkInAnimationState.isStarted()
                && !state.riftJawSnapAnimationState.isStarted()) {
            float yawLimit = state.isClimbingWall ? 26.0F : 36.0F;
            float pitchLimit = state.isClimbingWall ? 18.0F : 22.0F;
            float clampedYaw = Mth.clamp(state.yRot, -yawLimit, yawLimit) * Mth.DEG_TO_RAD;
            float clampedPitch = Mth.clamp(state.xRot, -pitchLimit, pitchLimit) * Mth.DEG_TO_RAD;
            float blend = state.petalFlareAnimationState.isStarted() ? 0.30F : 1.0F;
            this.neck_group.yRot += clampedYaw * 0.35F * blend;
            this.head_group.yRot += clampedYaw * 0.55F * blend;
            this.head_group.xRot += clampedPitch * 0.55F * blend;
        }
    }
}
