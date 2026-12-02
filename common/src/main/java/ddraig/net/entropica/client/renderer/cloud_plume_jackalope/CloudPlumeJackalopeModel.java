package ddraig.net.entropica.client.renderer.cloud_plume_jackalope;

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
 * Exact 64x64 Model for Cloud-Plume Jackalope (entropica:cloud_plume_jackalope).
 * 1:1 Blockbench hierarchy, flat-footed Y=0 rest rig, static rotated cube children, and UV map
 * matching cloud_plume_jackalope.png.
 */
public class CloudPlumeJackalopeModel extends EntityModel<CloudPlumeJackalopeRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cloud_plume_jackalope"), "main"
    );
    public static final ModelLayerLocation MODEL_LOCATION = LAYER_LOCATION;

    private final ModelPart root_grp;
    private final ModelPart body_grp;
    private final ModelPart head_grp;
    private final ModelPart ear_r_grp;
    private final ModelPart ear_l_grp;
    private final ModelPart antler_r_grp;
    private final ModelPart antler_l_grp;
    private final ModelPart tail_grp;
    private final ModelPart leg_br_grp;
    private final ModelPart leg_bl_grp;
    private final ModelPart leg_fr_grp;
    private final ModelPart leg_fl_grp;

    private final KeyframeAnimation idleAnimation;
    private final KeyframeAnimation walkAnimation;
    private final KeyframeAnimation sprintBoundAnimation;
    private final KeyframeAnimation cloudLeapAnimation;
    private final KeyframeAnimation alertSniffAnimation;
    private final KeyframeAnimation shedPinionAnimation;
    private final KeyframeAnimation deathAnimation;

    public CloudPlumeJackalopeModel(ModelPart modelRoot) {
        super(modelRoot);
        this.root_grp = modelRoot.getChild("root_grp");
        this.body_grp = this.root_grp.getChild("body_grp");
        this.head_grp = this.body_grp.getChild("head_grp");
        this.ear_r_grp = this.head_grp.getChild("ear_r_grp");
        this.ear_l_grp = this.head_grp.getChild("ear_l_grp");
        this.antler_r_grp = this.head_grp.getChild("antler_r_grp");
        this.antler_l_grp = this.head_grp.getChild("antler_l_grp");
        this.tail_grp = this.body_grp.getChild("tail_grp");
        this.leg_br_grp = this.root_grp.getChild("leg_br_grp");
        this.leg_bl_grp = this.root_grp.getChild("leg_bl_grp");
        this.leg_fr_grp = this.root_grp.getChild("leg_fr_grp");
        this.leg_fl_grp = this.root_grp.getChild("leg_fl_grp");

        this.idleAnimation = CloudPlumeJackalopeAnimation.IDLE.bake(modelRoot);
        this.walkAnimation = CloudPlumeJackalopeAnimation.WALK.bake(modelRoot);
        this.sprintBoundAnimation = CloudPlumeJackalopeAnimation.SPRINT_BOUND.bake(modelRoot);
        this.cloudLeapAnimation = CloudPlumeJackalopeAnimation.CLOUD_LEAP.bake(modelRoot);
        this.alertSniffAnimation = CloudPlumeJackalopeAnimation.ALERT_SNIFF.bake(modelRoot);
        this.shedPinionAnimation = CloudPlumeJackalopeAnimation.SHED_PINION.bake(modelRoot);
        this.deathAnimation = CloudPlumeJackalopeAnimation.DEATH.bake(modelRoot);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root_grp = partdefinition.addOrReplaceChild(
                "root_grp",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F)
        );

        PartDefinition body_grp = root_grp.addOrReplaceChild(
                "body_grp",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, -6.5F, 0.5F)
        );
        body_grp.addOrReplaceChild(
                "torso_r",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -2.6F, -4.5F, 6.0F, 5.0F, 9.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -0.5F, 0.0F, 0.1047F, 0.0F, 0.0F)
        );
        body_grp.addOrReplaceChild(
                "chest_ruff_r",
                CubeListBuilder.create().texOffs(30, 0).addBox(-3.5F, -2.5F, -2.0F, 7.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -1.2F, -4.1F, -0.1745F, 0.0F, 0.0F)
        );
        body_grp.addOrReplaceChild(
                "flank_plume_r_c",
                CubeListBuilder.create().texOffs(30, 34).addBox(-0.3F, -1.0F, -0.4F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(3.2F, -1.3F, -3.5F, 0.2094F, 0.1396F, 0.0F)
        );
        body_grp.addOrReplaceChild(
                "flank_plume_l_c",
                CubeListBuilder.create().texOffs(30, 34).mirror().addBox(-0.7F, -1.0F, -0.4F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(-3.2F, -1.3F, -3.5F, 0.2094F, -0.1396F, 0.0F)
        );

        PartDefinition head_grp = body_grp.addOrReplaceChild(
                "head_grp",
                CubeListBuilder.create()
                        .texOffs(0, 14).addBox(-2.5F, -3.3F, -4.0F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(20, 14).addBox(-1.5F, -1.5F, -5.6F, 3.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -3.0F, -4.7F)
        );
        head_grp.addOrReplaceChild(
                "cheek_tuft_r_c",
                CubeListBuilder.create().texOffs(20, 19).addBox(-0.5F, -0.3F, -0.1F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(2.6F, -0.2F, -2.3F, 0.0F, 0.2443F, 0.0F)
        );
        head_grp.addOrReplaceChild(
                "cheek_tuft_l_c",
                CubeListBuilder.create().texOffs(20, 19).mirror().addBox(-0.5F, -0.3F, -0.1F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(-2.6F, -0.2F, -2.3F, 0.0F, -0.2443F, 0.0F)
        );

        PartDefinition ear_r_grp = head_grp.addOrReplaceChild(
                "ear_r_grp",
                CubeListBuilder.create()
                        .texOffs(30, 10).addBox(-1.0F, -6.8F, -0.5F, 2.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(1.6F, -2.8F, 0.2F, -0.5934F, 0.2443F, 0.2793F)
        );
        ear_r_grp.addOrReplaceChild(
                "ear_plume_r_c",
                CubeListBuilder.create().texOffs(36, 10).addBox(-0.5F, -1.8F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -6.7F, 0.0F, -0.2443F, 0.0F, 0.0F)
        );

        PartDefinition ear_l_grp = head_grp.addOrReplaceChild(
                "ear_l_grp",
                CubeListBuilder.create()
                        .texOffs(30, 10).mirror().addBox(-1.0F, -6.8F, -0.5F, 2.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(-1.6F, -2.8F, 0.2F, -0.5934F, -0.2443F, -0.2793F)
        );
        ear_l_grp.addOrReplaceChild(
                "ear_plume_l_c",
                CubeListBuilder.create().texOffs(36, 10).mirror().addBox(-0.5F, -1.8F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(0.0F, -6.7F, 0.0F, -0.2443F, 0.0F, 0.0F)
        );

        PartDefinition antler_r_grp = head_grp.addOrReplaceChild(
                "antler_r_grp",
                CubeListBuilder.create()
                        .texOffs(44, 10).addBox(-0.4F, -3.9F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(1.1F, -2.8F, -1.6F, -0.2793F, 0.1396F, 0.3142F)
        );
        antler_r_grp.addOrReplaceChild(
                "antler_beam_r_c",
                CubeListBuilder.create().texOffs(48, 10).addBox(-0.5F, -4.8F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.1F, -3.7F, 0.0F, 0.4189F, 0.0F, 0.1396F)
        );
        antler_r_grp.addOrReplaceChild(
                "antler_brow_r_c",
                CubeListBuilder.create().texOffs(52, 10).addBox(-0.5F, -2.8F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.1F, -2.7F, 0.0F, 0.8727F, 0.0F, -0.1047F)
        );
        antler_r_grp.addOrReplaceChild(
                "antler_fork_r_c",
                CubeListBuilder.create().texOffs(56, 10).addBox(-0.5F, -2.7F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.1F, -6.5F, 0.0F, -0.384F, 0.0F, 0.384F)
        );

        PartDefinition antler_l_grp = head_grp.addOrReplaceChild(
                "antler_l_grp",
                CubeListBuilder.create()
                        .texOffs(44, 10).mirror().addBox(-0.6F, -3.9F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(-1.1F, -2.8F, -1.6F, -0.2793F, -0.1396F, -0.3142F)
        );
        antler_l_grp.addOrReplaceChild(
                "antler_beam_l_c",
                CubeListBuilder.create().texOffs(48, 10).mirror().addBox(-0.5F, -4.8F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(-0.1F, -3.7F, 0.0F, 0.4189F, 0.0F, -0.1396F)
        );
        antler_l_grp.addOrReplaceChild(
                "antler_brow_l_c",
                CubeListBuilder.create().texOffs(52, 10).mirror().addBox(-0.5F, -2.8F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(-0.1F, -2.7F, 0.0F, 0.8727F, 0.0F, 0.1047F)
        );
        antler_l_grp.addOrReplaceChild(
                "antler_fork_l_c",
                CubeListBuilder.create().texOffs(56, 10).mirror().addBox(-0.5F, -2.7F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(-0.1F, -6.5F, 0.0F, -0.384F, 0.0F, -0.384F)
        );

        PartDefinition tail_grp = body_grp.addOrReplaceChild(
                "tail_grp",
                CubeListBuilder.create()
                        .texOffs(0, 34).addBox(-2.0F, -3.0F, -0.2F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -0.7F, 3.9F, 0.4887F, 0.0F, 0.0F)
        );
        tail_grp.addOrReplaceChild(
                "tail_plume_c",
                CubeListBuilder.create().texOffs(16, 34).addBox(-1.5F, -2.0F, -0.3F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -1.4F, 3.1F, 0.2793F, 0.0F, 0.0F)
        );

        PartDefinition leg_br_grp = root_grp.addOrReplaceChild(
                "leg_br_grp",
                CubeListBuilder.create()
                        .texOffs(24, 24).addBox(-1.5F, 4.0F, -3.3F, 3.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offset(2.3F, -6.0F, 2.5F)
        );
        leg_br_grp.addOrReplaceChild(
                "thigh_r_c",
                CubeListBuilder.create().texOffs(0, 24).addBox(-1.5F, -2.2F, -2.3F, 3.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2443F, 0.0F, 0.0F)
        );
        leg_br_grp.addOrReplaceChild(
                "hock_r_c",
                CubeListBuilder.create().texOffs(16, 24).addBox(-1.0F, -1.5F, -0.6F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 2.5F, 1.3F, -0.384F, 0.0F, 0.0F)
        );

        PartDefinition leg_bl_grp = root_grp.addOrReplaceChild(
                "leg_bl_grp",
                CubeListBuilder.create()
                        .texOffs(24, 24).mirror().addBox(-1.5F, 4.0F, -3.3F, 3.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(-2.3F, -6.0F, 2.5F)
        );
        leg_bl_grp.addOrReplaceChild(
                "thigh_l_c",
                CubeListBuilder.create().texOffs(0, 24).mirror().addBox(-1.5F, -2.2F, -2.3F, 3.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2443F, 0.0F, 0.0F)
        );
        leg_bl_grp.addOrReplaceChild(
                "hock_l_c",
                CubeListBuilder.create().texOffs(16, 24).mirror().addBox(-1.0F, -1.5F, -0.6F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(0.0F, 2.5F, 1.3F, -0.384F, 0.0F, 0.0F)
        );

        PartDefinition leg_fr_grp = root_grp.addOrReplaceChild(
                "leg_fr_grp",
                CubeListBuilder.create()
                        .texOffs(50, 24).addBox(-1.0F, 5.2F, -1.8F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(1.9F, -6.2F, -3.2F)
        );
        leg_fr_grp.addOrReplaceChild(
                "foreleg_r_c",
                CubeListBuilder.create().texOffs(42, 24).addBox(-1.0F, -0.6F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0873F, 0.0F, 0.0F)
        );

        PartDefinition leg_fl_grp = root_grp.addOrReplaceChild(
                "leg_fl_grp",
                CubeListBuilder.create()
                        .texOffs(50, 24).mirror().addBox(-1.0F, 5.2F, -1.8F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(-1.9F, -6.2F, -3.2F)
        );
        leg_fl_grp.addOrReplaceChild(
                "foreleg_l_c",
                CubeListBuilder.create().texOffs(42, 24).mirror().addBox(-1.0F, -0.6F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0873F, 0.0F, 0.0F)
        );

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(CloudPlumeJackalopeRenderState state) {
        super.setupAnim(state);

        if (state.isBaby) {
            this.head_grp.xScale = 1.18F;
            this.head_grp.yScale = 1.18F;
            this.head_grp.zScale = 1.18F;
            this.antler_l_grp.xScale = 0.55F;
            this.antler_l_grp.yScale = 0.55F;
            this.antler_l_grp.zScale = 0.55F;
            this.antler_r_grp.xScale = 0.55F;
            this.antler_r_grp.yScale = 0.55F;
            this.antler_r_grp.zScale = 0.55F;
        }

        if (state.deathAnimationState.isStarted() || state.deathTime > 0.0F) {
            if (state.deathAnimationState.isStarted()) {
                this.deathAnimation.apply(state.deathAnimationState, state.ageInTicks);
            } else {
                this.deathAnimation.apply((long) (state.deathTime * 50.0F), 1.0F);
            }
            return;
        }

        if (state.cloudLeapAnimationState.isStarted()) {
            this.cloudLeapAnimation.apply(state.cloudLeapAnimationState, state.ageInTicks);
        } else if (state.shedPinionAnimationState.isStarted()) {
            this.shedPinionAnimation.apply(state.shedPinionAnimationState, state.ageInTicks);
        } else if (state.sprintBoundAnimationState.isStarted()) {
            this.sprintBoundAnimation.apply(state.sprintBoundAnimationState, state.ageInTicks);
        } else if (state.walkAnimationSpeed > 0.02F) {
            this.walkAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 2.5F, 2.5F);
        } else if (state.walkAnimationState.isStarted()) {
            this.walkAnimation.apply(state.walkAnimationState, state.ageInTicks);
        } else if (state.alertSniffAnimationState.isStarted()) {
            this.alertSniffAnimation.apply(state.alertSniffAnimationState, state.ageInTicks);
        } else {
            this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
        }

        float clampedYaw = Mth.clamp(state.yRot, -45.0F, 45.0F) * Mth.DEG_TO_RAD;
        float clampedPitch = Mth.clamp(state.xRot, -25.0F, 25.0F) * Mth.DEG_TO_RAD;
        float lookBlend = (state.alertSniffAnimationState.isStarted() || state.shedPinionAnimationState.isStarted())
                ? 0.35F
                : 1.0F;
        this.head_grp.yRot += clampedYaw * 0.75F * lookBlend;
        this.head_grp.xRot += clampedPitch * 0.65F * lookBlend;
    }
}
