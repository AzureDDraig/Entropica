package ddraig.net.entropica.client.renderer.aegis_tortoise;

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
 * Exact 64x64 EntityModel for Aegis Tortoise (entropica:aegis_tortoise).
 * Uses a 100% neutral, flat-footed Y = 0 rest PartPose (0 baked rotations across all 18 bones)
 * and 23 disjoint non-overlapping box-UV nets across 35 cubes matching aegis_tortoise.png.
 */
public class AegisTortoiseModel extends EntityModel<AegisTortoiseRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_tortoise"), "main"
    );
    public static final ModelLayerLocation MODEL_LOCATION = LAYER_LOCATION;

    private final ModelPart root_grp;
    private final ModelPart body_grp;
    private final ModelPart carapace_grp;
    private final ModelPart bastion_keep_grp;
    private final ModelPart aegis_beacon_grp;
    private final ModelPart neck_grp;
    private final ModelPart head_grp;
    private final ModelPart jaw_grp;
    private final ModelPart tail_base_grp;
    private final ModelPart tail_tip_grp;
    private final ModelPart leg_fr_grp;
    private final ModelPart foot_fr_grp;
    private final ModelPart leg_fl_grp;
    private final ModelPart foot_fl_grp;
    private final ModelPart leg_br_grp;
    private final ModelPart foot_br_grp;
    private final ModelPart leg_bl_grp;
    private final ModelPart foot_bl_grp;

    private final KeyframeAnimation idleAnimation;
    private final KeyframeAnimation walkAnimation;
    private final KeyframeAnimation climbMarchAnimation;
    private final KeyframeAnimation shellRetractAnimation;
    private final KeyframeAnimation seismicStompAnimation;
    private final KeyframeAnimation hurtAnimation;
    private final KeyframeAnimation deathAnimation;

    public AegisTortoiseModel(ModelPart modelRoot) {
        super(modelRoot);
        this.root_grp = modelRoot.getChild("root_grp");
        this.body_grp = root_grp.getChild("body_grp");
        this.carapace_grp = body_grp.getChild("carapace_grp");
        this.bastion_keep_grp = carapace_grp.getChild("bastion_keep_grp");
        this.aegis_beacon_grp = bastion_keep_grp.getChild("aegis_beacon_grp");
        this.neck_grp = body_grp.getChild("neck_grp");
        this.head_grp = neck_grp.getChild("head_grp");
        this.jaw_grp = head_grp.getChild("jaw_grp");
        this.tail_base_grp = body_grp.getChild("tail_base_grp");
        this.tail_tip_grp = tail_base_grp.getChild("tail_tip_grp");
        this.leg_fr_grp = root_grp.getChild("leg_fr_grp");
        this.foot_fr_grp = leg_fr_grp.getChild("foot_fr_grp");
        this.leg_fl_grp = root_grp.getChild("leg_fl_grp");
        this.foot_fl_grp = leg_fl_grp.getChild("foot_fl_grp");
        this.leg_br_grp = root_grp.getChild("leg_br_grp");
        this.foot_br_grp = leg_br_grp.getChild("foot_br_grp");
        this.leg_bl_grp = root_grp.getChild("leg_bl_grp");
        this.foot_bl_grp = leg_bl_grp.getChild("foot_bl_grp");

        this.idleAnimation = AegisTortoiseAnimation.IDLE.bake(modelRoot);
        this.walkAnimation = AegisTortoiseAnimation.WALK.bake(modelRoot);
        this.climbMarchAnimation = AegisTortoiseAnimation.CLIMB_MARCH.bake(modelRoot);
        this.shellRetractAnimation = AegisTortoiseAnimation.SHELL_RETRACT.bake(modelRoot);
        this.seismicStompAnimation = AegisTortoiseAnimation.SEISMIC_STOMP.bake(modelRoot);
        this.hurtAnimation = AegisTortoiseAnimation.HURT.bake(modelRoot);
        this.deathAnimation = AegisTortoiseAnimation.DEATH.bake(modelRoot);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        // Neutral Y = 0 ground pivot (model Y = 24.0F) — 0 baked rotations across all 18 bones
        PartDefinition root_grp = partdefinition.addOrReplaceChild(
                "root_grp",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F)
        );

        PartDefinition body_grp = root_grp.addOrReplaceChild(
                "body_grp",
                CubeListBuilder.create()
                        .texOffs(0, 33).addBox(-4.0F, 0.0F, -5.0F, 8.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -5.0F, 0.0F)
        );

        PartDefinition carapace_grp = body_grp.addOrReplaceChild(
                "carapace_grp",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6.0F, -3.0F, -7.0F, 12.0F, 3.0F, 14.0F, new CubeDeformation(0.0F))
                        .texOffs(36, 33).addBox(6.0F, -3.0F, -4.5F, 1.0F, 3.0F, 9.0F, new CubeDeformation(0.0F))
                        .texOffs(36, 33).mirror().addBox(-7.0F, -3.0F, -4.5F, 1.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(34, 61).addBox(-3.0F, -2.6F, -8.0F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 17).addBox(-5.0F, -6.2F, -6.0F, 10.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
                        .texOffs(32, 45).addBox(5.0F, -5.5F, -3.5F, 1.0F, 3.0F, 7.0F, new CubeDeformation(0.0F))
                        .texOffs(32, 45).mirror().addBox(-6.0F, -5.5F, -3.5F, 1.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(0, 45).addBox(-4.0F, -7.8F, -4.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F)
        );

        PartDefinition bastion_keep_grp = carapace_grp.addOrReplaceChild(
                "bastion_keep_grp",
                CubeListBuilder.create()
                        .texOffs(0, 55).addBox(-2.5F, -2.2F, -2.5F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(60, 26).addBox(1.6F, -3.3F, -2.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(60, 26).mirror().addBox(-2.6F, -3.3F, -2.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(60, 26).addBox(1.6F, -3.3F, 1.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(60, 26).mirror().addBox(-2.6F, -3.3F, 1.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(0.0F, -7.8F, 0.0F)
        );

        bastion_keep_grp.addOrReplaceChild(
                "aegis_beacon_grp",
                CubeListBuilder.create()
                        .texOffs(56, 33).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -3.1F, 0.0F)
        );

        PartDefinition neck_grp = body_grp.addOrReplaceChild(
                "neck_grp",
                CubeListBuilder.create()
                        .texOffs(44, 26).addBox(-2.0F, -1.5F, -3.2F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -0.6F, -6.2F)
        );

        PartDefinition head_grp = neck_grp.addOrReplaceChild(
                "head_grp",
                CubeListBuilder.create()
                        .texOffs(44, 17).addBox(-2.5F, -2.2F, -4.5F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(52, 11).addBox(-1.5F, -0.8F, -6.2F, 3.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(56, 37).addBox(2.1F, -0.4F, -3.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(56, 37).mirror().addBox(-3.1F, -0.4F, -3.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(0.0F, -0.4F, -3.0F)
        );

        head_grp.addOrReplaceChild(
                "jaw_grp",
                CubeListBuilder.create()
                        .texOffs(52, 7).addBox(-1.5F, 0.0F, -3.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 1.3F, -2.2F)
        );

        PartDefinition tail_base_grp = body_grp.addOrReplaceChild(
                "tail_base_grp",
                CubeListBuilder.create()
                        .texOffs(34, 55).addBox(-1.5F, -0.8F, 0.0F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -0.4F, 6.4F)
        );

        tail_base_grp.addOrReplaceChild(
                "tail_tip_grp",
                CubeListBuilder.create()
                        .texOffs(48, 61).addBox(-1.0F, -0.2F, 0.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.3F, 3.6F)
        );

        PartDefinition leg_fr_grp = root_grp.addOrReplaceChild(
                "leg_fr_grp",
                CubeListBuilder.create()
                        .texOffs(52, 0).addBox(-1.3F, -0.5F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(5.2F, -6.5F, -5.0F)
        );

        leg_fr_grp.addOrReplaceChild(
                "foot_fr_grp",
                CubeListBuilder.create()
                        .texOffs(48, 45).addBox(-2.0F, 0.0F, -2.2F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(52, 15).addBox(-2.0F, 2.0F, -3.0F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.2F, 3.5F, 0.0F)
        );

        PartDefinition leg_fl_grp = root_grp.addOrReplaceChild(
                "leg_fl_grp",
                CubeListBuilder.create()
                        .texOffs(52, 0).mirror().addBox(-1.7F, -0.5F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(-5.2F, -6.5F, -5.0F)
        );

        leg_fl_grp.addOrReplaceChild(
                "foot_fl_grp",
                CubeListBuilder.create()
                        .texOffs(48, 45).mirror().addBox(-2.0F, 0.0F, -2.2F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(52, 15).mirror().addBox(-2.0F, 2.0F, -3.0F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(-0.2F, 3.5F, 0.0F)
        );

        PartDefinition leg_br_grp = root_grp.addOrReplaceChild(
                "leg_br_grp",
                CubeListBuilder.create()
                        .texOffs(20, 55).addBox(-1.3F, -0.5F, -2.0F, 3.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(5.2F, -6.5F, 5.0F)
        );

        leg_br_grp.addOrReplaceChild(
                "foot_br_grp",
                CubeListBuilder.create()
                        .texOffs(48, 52).addBox(-2.0F, 0.0F, -2.2F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(48, 59).addBox(-2.0F, 2.0F, -3.0F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.2F, 3.5F, 0.2F)
        );

        PartDefinition leg_bl_grp = root_grp.addOrReplaceChild(
                "leg_bl_grp",
                CubeListBuilder.create()
                        .texOffs(20, 55).mirror().addBox(-1.7F, -0.5F, -2.0F, 3.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(-5.2F, -6.5F, 5.0F)
        );

        leg_bl_grp.addOrReplaceChild(
                "foot_bl_grp",
                CubeListBuilder.create()
                        .texOffs(48, 52).mirror().addBox(-2.0F, 0.0F, -2.2F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(48, 59).mirror().addBox(-2.0F, 2.0F, -3.0F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(-0.2F, 3.5F, 0.2F)
        );

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(AegisTortoiseRenderState state) {
        super.setupAnim(state);

        if (state.isBaby) {
            this.head_grp.xScale = 1.15F;
            this.head_grp.yScale = 1.15F;
            this.head_grp.zScale = 1.15F;
        }

        if (state.deathAnimationState.isStarted() || state.deathTime > 0.0F) {
            if (state.deathAnimationState.isStarted()) {
                this.deathAnimation.apply(state.deathAnimationState, state.ageInTicks);
            } else {
                this.deathAnimation.apply((long) (state.deathTime * 50.0F), 1.0F);
            }
            return;
        }

        if (state.seismicStompAnimationState.isStarted()) {
            this.seismicStompAnimation.apply(state.seismicStompAnimationState, state.ageInTicks);
        } else if (state.shellRetracted || state.shellRetractAnimationState.isStarted()) {
            if (state.shellRetracted && state.shellRetractAnimationState.isStarted()) {
                long heldMs = Math.min(state.shellRetractAnimationState.getTimeInMillis(state.ageInTicks), 1200L);
                this.shellRetractAnimation.apply(heldMs, 1.0F);
            } else {
                this.shellRetractAnimation.apply(state.shellRetractAnimationState, state.ageInTicks);
            }
        } else if (state.hurtAnimationState.isStarted()) {
            this.hurtAnimation.apply(state.hurtAnimationState, state.ageInTicks);
        } else if (state.climbingScree && state.climbMarchAnimationState.isStarted()) {
            this.climbMarchAnimation.apply(state.climbMarchAnimationState, state.ageInTicks);
        } else if (state.walkAnimationSpeed > 0.02F) {
            this.walkAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 2.4F, 2.5F);
        } else if (state.walkAnimationState.isStarted()) {
            this.walkAnimation.apply(state.walkAnimationState, state.ageInTicks);
        } else {
            this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
        }

        float clampedYaw = Mth.clamp(state.yRot, -35.0F, 35.0F) * Mth.DEG_TO_RAD;
        float clampedPitch = Mth.clamp(state.xRot, -20.0F, 20.0F) * Mth.DEG_TO_RAD;
        float lookBlend = (state.shellRetracted
                || state.shellRetractAnimationState.isStarted()
                || state.seismicStompAnimationState.isStarted()
                || state.hurtAnimationState.isStarted())
                ? 0.0F
                : 1.0F;
        this.neck_grp.yRot += clampedYaw * 0.30F * lookBlend;
        this.head_grp.yRot += clampedYaw * 0.55F * lookBlend;
        this.head_grp.xRot += clampedPitch * 0.55F * lookBlend;
    }
}
