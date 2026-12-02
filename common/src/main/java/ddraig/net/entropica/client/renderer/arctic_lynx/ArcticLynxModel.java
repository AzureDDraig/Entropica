package ddraig.net.entropica.client.renderer.arctic_lynx;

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
 * Exact 64x64 EntityModel for Arctic Lynx (entropica:arctic_lynx).
 * Uses a 100% neutral, flat-footed Y = 0 rest PartPose (0 baked rotations across all 15 bones)
 * and 20 non-overlapping UV nets matching arctic_lynx.png.
 */
public class ArcticLynxModel extends EntityModel<ArcticLynxRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "arctic_lynx"), "main"
    );
    public static final ModelLayerLocation MODEL_LOCATION = LAYER_LOCATION;

    private final ModelPart root_grp;
    private final ModelPart body_grp;
    private final ModelPart neck_grp;
    private final ModelPart head_grp;
    private final ModelPart cheek_r_grp;
    private final ModelPart cheek_l_grp;
    private final ModelPart ear_r_grp;
    private final ModelPart ear_l_grp;
    private final ModelPart tail_grp;
    private final ModelPart leg_fr_grp;
    private final ModelPart forepaw_fr_grp;
    private final ModelPart leg_fl_grp;
    private final ModelPart forepaw_fl_grp;
    private final ModelPart leg_br_grp;
    private final ModelPart hock_br_grp;
    private final ModelPart leg_bl_grp;
    private final ModelPart hock_bl_grp;

    private final KeyframeAnimation idleAnimation;
    private final KeyframeAnimation walkAnimation;
    private final KeyframeAnimation sprintAnimation;
    private final KeyframeAnimation groomShakeAnimation;
    private final KeyframeAnimation pounceSwipeAnimation;
    private final KeyframeAnimation alertHissAnimation;
    private final KeyframeAnimation deathAnimation;

    public ArcticLynxModel(ModelPart modelRoot) {
        super(modelRoot);
        this.root_grp = modelRoot.getChild("root_grp");
        this.body_grp = this.root_grp.getChild("body_grp");
        this.neck_grp = this.body_grp.getChild("neck_grp");
        this.head_grp = this.neck_grp.getChild("head_grp");
        this.cheek_r_grp = this.head_grp.getChild("cheek_r_grp");
        this.cheek_l_grp = this.head_grp.getChild("cheek_l_grp");
        this.ear_r_grp = this.head_grp.getChild("ear_r_grp");
        this.ear_l_grp = this.head_grp.getChild("ear_l_grp");
        this.tail_grp = this.body_grp.getChild("tail_grp");
        this.leg_fr_grp = this.root_grp.getChild("leg_fr_grp");
        this.forepaw_fr_grp = this.leg_fr_grp.getChild("forepaw_fr_grp");
        this.leg_fl_grp = this.root_grp.getChild("leg_fl_grp");
        this.forepaw_fl_grp = this.leg_fl_grp.getChild("forepaw_fl_grp");
        this.leg_br_grp = this.root_grp.getChild("leg_br_grp");
        this.hock_br_grp = this.leg_br_grp.getChild("hock_br_grp");
        this.leg_bl_grp = this.root_grp.getChild("leg_bl_grp");
        this.hock_bl_grp = this.leg_bl_grp.getChild("hock_bl_grp");

        this.idleAnimation = ArcticLynxAnimation.IDLE.bake(modelRoot);
        this.walkAnimation = ArcticLynxAnimation.WALK.bake(modelRoot);
        this.sprintAnimation = ArcticLynxAnimation.SPRINT.bake(modelRoot);
        this.groomShakeAnimation = ArcticLynxAnimation.GROOM_SHAKE.bake(modelRoot);
        this.pounceSwipeAnimation = ArcticLynxAnimation.POUNCE_SWIPE.bake(modelRoot);
        this.alertHissAnimation = ArcticLynxAnimation.ALERT_HISS.bake(modelRoot);
        this.deathAnimation = ArcticLynxAnimation.DEATH.bake(modelRoot);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        // Neutral Y = 0 ground pivot (model Y = 24.0F) — 0 baked rotations across all bones
        PartDefinition root_grp = partdefinition.addOrReplaceChild(
                "root_grp",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F)
        );

        PartDefinition body_grp = root_grp.addOrReplaceChild(
                "body_grp",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0F, -3.5F, -5.5F, 6.0F, 6.0F, 11.0F, new CubeDeformation(0.0F))
                        .texOffs(36, 0).addBox(-3.5F, -3.0F, -6.5F, 7.0F, 6.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(36, 11).addBox(-2.5F, 2.5F, -1.5F, 5.0F, 1.0F, 7.0F, new CubeDeformation(0.0F))
                        .texOffs(40, 19).addBox(-1.0F, -4.5F, -4.5F, 2.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -9.0F, 0.0F)
        );

        PartDefinition neck_grp = body_grp.addOrReplaceChild(
                "neck_grp",
                CubeListBuilder.create()
                        .texOffs(22, 19).addBox(-2.5F, -3.0F, -2.5F, 5.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -1.5F, -5.5F)
        );

        PartDefinition head_grp = neck_grp.addOrReplaceChild(
                "head_grp",
                CubeListBuilder.create()
                        .texOffs(0, 17).addBox(-3.0F, -2.5F, -4.0F, 6.0F, 5.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 27).addBox(-2.0F, 0.5F, -6.0F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(12, 27).addBox(-1.0F, 2.5F, -5.5F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -1.5F, -2.0F)
        );

        head_grp.addOrReplaceChild(
                "cheek_r_grp",
                CubeListBuilder.create()
                        .texOffs(0, 31).addBox(-0.5F, -0.5F, -1.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(10, 31).addBox(0.0F, 2.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(3.0F, 0.5F, -1.5F)
        );

        head_grp.addOrReplaceChild(
                "cheek_l_grp",
                CubeListBuilder.create()
                        .texOffs(0, 31).mirror().addBox(-1.5F, -0.5F, -1.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(10, 31).mirror().addBox(-1.0F, 2.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(-3.0F, 0.5F, -1.5F)
        );

        head_grp.addOrReplaceChild(
                "ear_r_grp",
                CubeListBuilder.create()
                        .texOffs(16, 31).addBox(-1.0F, -2.5F, -0.5F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(22, 31).addBox(-0.2F, -5.3F, -0.3F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(2.0F, -2.5F, -1.0F)
        );

        head_grp.addOrReplaceChild(
                "ear_l_grp",
                CubeListBuilder.create()
                        .texOffs(16, 31).mirror().addBox(-1.0F, -2.5F, -0.5F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(22, 31).mirror().addBox(-0.8F, -5.3F, -0.3F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(-2.0F, -2.5F, -1.0F)
        );

        body_grp.addOrReplaceChild(
                "tail_grp",
                CubeListBuilder.create()
                        .texOffs(26, 28).addBox(-1.5F, -1.5F, -0.4F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(38, 28).addBox(-1.0F, -0.8F, 2.3F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -2.0F, 5.2F)
        );

        PartDefinition leg_fr_grp = root_grp.addOrReplaceChild(
                "leg_fr_grp",
                CubeListBuilder.create()
                        .texOffs(0, 37).addBox(-1.4F, -1.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(2.1F, -8.0F, -4.0F)
        );
        leg_fr_grp.addOrReplaceChild(
                "forepaw_fr_grp",
                CubeListBuilder.create()
                        .texOffs(12, 37).addBox(-1.0F, -0.3F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(20, 37).addBox(-1.5F, 2.2F, -2.2F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.1F, 3.8F, 0.0F)
        );

        PartDefinition leg_fl_grp = root_grp.addOrReplaceChild(
                "leg_fl_grp",
                CubeListBuilder.create()
                        .texOffs(0, 37).mirror().addBox(-1.6F, -1.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(-2.1F, -8.0F, -4.0F)
        );
        leg_fl_grp.addOrReplaceChild(
                "forepaw_fl_grp",
                CubeListBuilder.create()
                        .texOffs(12, 37).mirror().addBox(-1.0F, -0.3F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(20, 37).mirror().addBox(-1.5F, 2.2F, -2.2F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(-0.1F, 3.8F, 0.0F)
        );

        PartDefinition leg_br_grp = root_grp.addOrReplaceChild(
                "leg_br_grp",
                CubeListBuilder.create()
                        .texOffs(0, 45).addBox(-1.5F, -1.5F, -2.0F, 3.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(2.1F, -8.5F, 3.6F)
        );
        leg_br_grp.addOrReplaceChild(
                "hock_br_grp",
                CubeListBuilder.create()
                        .texOffs(14, 45).addBox(-1.0F, -0.3F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(22, 45).addBox(-1.5F, 2.2F, -2.4F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 4.3F, 0.4F)
        );

        PartDefinition leg_bl_grp = root_grp.addOrReplaceChild(
                "leg_bl_grp",
                CubeListBuilder.create()
                        .texOffs(0, 45).mirror().addBox(-1.5F, -1.5F, -2.0F, 3.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(-2.1F, -8.5F, 3.6F)
        );
        leg_bl_grp.addOrReplaceChild(
                "hock_bl_grp",
                CubeListBuilder.create()
                        .texOffs(14, 45).mirror().addBox(-1.0F, -0.3F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(22, 45).mirror().addBox(-1.5F, 2.2F, -2.4F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(0.0F, 4.3F, 0.4F)
        );

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(ArcticLynxRenderState state) {
        super.setupAnim(state);

        if (state.isBaby) {
            this.head_grp.xScale = 1.16F;
            this.head_grp.yScale = 1.16F;
            this.head_grp.zScale = 1.16F;
            this.ear_l_grp.xScale = 0.85F;
            this.ear_l_grp.yScale = 0.85F;
            this.ear_l_grp.zScale = 0.85F;
            this.ear_r_grp.xScale = 0.85F;
            this.ear_r_grp.yScale = 0.85F;
            this.ear_r_grp.zScale = 0.85F;
        }

        if (state.deathAnimationState.isStarted() || state.deathTime > 0.0F) {
            if (state.deathAnimationState.isStarted()) {
                this.deathAnimation.apply(state.deathAnimationState, state.ageInTicks);
            } else {
                this.deathAnimation.apply((long) (state.deathTime * 50.0F), 1.0F);
            }
            return;
        }

        if (state.pounceSwipeAnimationState.isStarted()) {
            this.pounceSwipeAnimation.apply(state.pounceSwipeAnimationState, state.ageInTicks);
        } else if (state.alertHissAnimationState.isStarted()) {
            this.alertHissAnimation.apply(state.alertHissAnimationState, state.ageInTicks);
        } else if (state.groomShakeAnimationState.isStarted()) {
            this.groomShakeAnimation.apply(state.groomShakeAnimationState, state.ageInTicks);
        } else if (state.sprintAnimationState.isStarted()) {
            this.sprintAnimation.apply(state.sprintAnimationState, state.ageInTicks);
        } else if (state.walkAnimationSpeed > 0.02F) {
            this.walkAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 2.2F, 2.5F);
        } else if (state.walkAnimationState.isStarted()) {
            this.walkAnimation.apply(state.walkAnimationState, state.ageInTicks);
        } else {
            this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
        }

        float clampedYaw = Mth.clamp(state.yRot, -45.0F, 45.0F) * Mth.DEG_TO_RAD;
        float clampedPitch = Mth.clamp(state.xRot, -25.0F, 25.0F) * Mth.DEG_TO_RAD;
        float lookBlend = (state.groomShakeAnimationState.isStarted()
                || state.alertHissAnimationState.isStarted()
                || state.pounceSwipeAnimationState.isStarted())
                ? 0.25F
                : 1.0F;
        this.neck_grp.yRot += clampedYaw * 0.30F * lookBlend;
        this.head_grp.yRot += clampedYaw * 0.55F * lookBlend;
        this.head_grp.xRot += clampedPitch * 0.65F * lookBlend;
    }
}
