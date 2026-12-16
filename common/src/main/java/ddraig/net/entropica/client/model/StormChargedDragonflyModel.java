package ddraig.net.entropica.client.model;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.storm_charged_dragonfly.StormChargedDragonflyRenderState;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.animation.KeyframeAnimations;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * M1 — Storm-Charged Dragonfly ({@code entropica:storm_charged_dragonfly}, Fauna 12).
 * Built from proper Blockbench rectangular cubes and four {@code 0.15F}-thin translucent blue-quartz
 * rectangular wing planes on a non-overlapping {@code 64x64} UV sheet, rendered with
 * {@link RenderType#entityTranslucent}.
 */
public class StormChargedDragonflyModel extends EntityModel<StormChargedDragonflyRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "storm_charged_dragonfly"), "main");
    public static final ModelLayerLocation MODEL_LOCATION = LAYER_LOCATION;

    public static final AnimationDefinition HOVER_ANIMATION = AnimationDefinition.Builder.withLength(1.6F).looping()
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4F, KeyframeAnimations.posVec(0.0F, 0.55F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2F, KeyframeAnimations.posVec(0.0F, -0.55F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("abdomen_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(-2.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8F, KeyframeAnimations.degreeVec(2.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6F, KeyframeAnimations.degreeVec(-2.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("abdomen_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(1.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8F, KeyframeAnimations.degreeVec(-2.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6F, KeyframeAnimations.degreeVec(1.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("abdomen_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(2.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8F, KeyframeAnimations.degreeVec(-1.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6F, KeyframeAnimations.degreeVec(2.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .build();

    public static final AnimationDefinition DART_ANIMATION = AnimationDefinition.Builder.withLength(0.45F)
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.14F, KeyframeAnimations.degreeVec(8.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.45F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .build();

    public static final AnimationDefinition STING_ATTACK_ANIMATION = AnimationDefinition.Builder.withLength(0.65F)
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.18F, KeyframeAnimations.degreeVec(-14.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.34F, KeyframeAnimations.degreeVec(18.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("abdomen_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22F, KeyframeAnimations.degreeVec(24.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.36F, KeyframeAnimations.degreeVec(-22.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("abdomen_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22F, KeyframeAnimations.degreeVec(26.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.36F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("abdomen_3", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.22F, KeyframeAnimations.degreeVec(28.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.36F, KeyframeAnimations.degreeVec(-18.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.65F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .build();

    public static final AnimationDefinition SUPERCHARGE_ANIMATION = AnimationDefinition.Builder.withLength(0.9F)
            .addAnimation("abdomen_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.25F, KeyframeAnimations.degreeVec(18.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.55F, KeyframeAnimations.degreeVec(14.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("tail_spike", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.3F, KeyframeAnimations.scaleVec(1.18F, 1.22F, 1.18F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .build();

    private final ModelPart root;
    private final ModelPart body_grp;
    private final ModelPart head_grp;
    private final ModelPart wing_fl;
    private final ModelPart wing_fr;
    private final ModelPart wing_bl;
    private final ModelPart wing_br;
    private final ModelPart leg_fl;
    private final ModelPart leg_ml;
    private final ModelPart leg_bl;
    private final ModelPart leg_fr;
    private final ModelPart leg_mr;
    private final ModelPart leg_br;

    private final KeyframeAnimation hoverAnim;
    private final KeyframeAnimation dartAnim;
    private final KeyframeAnimation stingAttackAnim;
    private final KeyframeAnimation superchargeAnim;

    public StormChargedDragonflyModel(ModelPart modelRoot) {
        super(modelRoot, RenderType::entityTranslucent);
        this.root = modelRoot.getChild("root");
        this.body_grp = this.root.getChild("body_grp");
        this.head_grp = this.body_grp.getChild("head_grp");
        this.wing_fl = this.body_grp.getChild("wing_fl");
        this.wing_fr = this.body_grp.getChild("wing_fr");
        this.wing_bl = this.body_grp.getChild("wing_bl");
        this.wing_br = this.body_grp.getChild("wing_br");
        this.leg_fl = this.body_grp.getChild("leg_fl");
        this.leg_ml = this.body_grp.getChild("leg_ml");
        this.leg_bl = this.body_grp.getChild("leg_bl");
        this.leg_fr = this.body_grp.getChild("leg_fr");
        this.leg_mr = this.body_grp.getChild("leg_mr");
        this.leg_br = this.body_grp.getChild("leg_br");

        this.hoverAnim = HOVER_ANIMATION.bake(modelRoot);
        this.dartAnim = DART_ANIMATION.bake(modelRoot);
        this.stingAttackAnim = STING_ATTACK_ANIMATION.bake(modelRoot);
        this.superchargeAnim = SUPERCHARGE_ANIMATION.bake(modelRoot);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition body_grp = root.addOrReplaceChild("body_grp", CubeListBuilder.create(),
                PartPose.offset(0.0F, -7.0F, -1.0F));

        // Thorax: 5x5x7 burnished copper & patina-green segmented armored chest block
        body_grp.addOrReplaceChild("thorax", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.5F, -2.5F, -3.5F, 5.0F, 5.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        // Head group: 5x4x4 copper-brown head + 2x3x3 glowing electric-cyan compound eyes + 3x2x1 copper mandible
        PartDefinition head_grp = body_grp.addOrReplaceChild("head_grp", CubeListBuilder.create(),
                PartPose.offset(0.0F, -0.2F, -3.5F));

        head_grp.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(24, 0).addBox(-2.5F, -2.0F, -4.0F, 5.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        head_grp.addOrReplaceChild("eye_l", CubeListBuilder.create()
                        .texOffs(42, 0).addBox(1.25F, -2.35F, -3.85F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.02F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        head_grp.addOrReplaceChild("eye_r", CubeListBuilder.create()
                        .texOffs(42, 0).mirror().addBox(-3.25F, -2.35F, -3.85F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.02F)).mirror(false),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        head_grp.addOrReplaceChild("mandible", CubeListBuilder.create()
                        .texOffs(52, 0).addBox(-1.5F, -0.6F, -4.75F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        // 6 angled rectangular copper-tipped slate legs (1x4x1 cubes)
        body_grp.addOrReplaceChild("leg_fl", CubeListBuilder.create()
                        .texOffs(52, 4).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(1.9F, 2.1F, -2.2F, -0.46F, 0.0F, -0.38F));

        body_grp.addOrReplaceChild("leg_ml", CubeListBuilder.create()
                        .texOffs(52, 4).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(1.9F, 2.1F, 0.0F, -0.38F, 0.0F, -0.42F));

        body_grp.addOrReplaceChild("leg_bl", CubeListBuilder.create()
                        .texOffs(52, 4).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(1.9F, 2.1F, 2.2F, -0.30F, 0.0F, -0.36F));

        body_grp.addOrReplaceChild("leg_fr", CubeListBuilder.create()
                        .texOffs(52, 4).mirror().addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(-1.9F, 2.1F, -2.2F, -0.46F, 0.0F, 0.38F));

        body_grp.addOrReplaceChild("leg_mr", CubeListBuilder.create()
                        .texOffs(52, 4).mirror().addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(-1.9F, 2.1F, 0.0F, -0.38F, 0.0F, 0.42F));

        body_grp.addOrReplaceChild("leg_br", CubeListBuilder.create()
                        .texOffs(52, 4).mirror().addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(-1.9F, 2.1F, 2.2F, -0.30F, 0.0F, 0.36F));

        // 4-segment articulated rectangular abdomen + upright vertical Copper Lightning-Rod tail_spike
        PartDefinition abdomen_1 = body_grp.addOrReplaceChild("abdomen_1", CubeListBuilder.create()
                        .texOffs(0, 13).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -0.2F, 3.5F));

        PartDefinition abdomen_2 = abdomen_1.addOrReplaceChild("abdomen_2", CubeListBuilder.create()
                        .texOffs(15, 13).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 4.0F, new CubeDeformation(-0.01F)),
                PartPose.offset(0.0F, 0.1F, 4.0F));

        PartDefinition abdomen_3 = abdomen_2.addOrReplaceChild("abdomen_3", CubeListBuilder.create()
                        .texOffs(30, 13).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.1F, 4.0F));

        PartDefinition abdomen_4 = abdomen_3.addOrReplaceChild("abdomen_4", CubeListBuilder.create()
                        .texOffs(43, 13).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.02F)),
                PartPose.offset(0.0F, 0.0F, 4.0F));

        abdomen_4.addOrReplaceChild("tail_spike", CubeListBuilder.create()
                        .texOffs(0, 21).addBox(-0.5F, -5.0F, -0.8F, 1.0F, 5.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(8, 21).addBox(-0.5F, -7.0F, 0.2F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.01F)),
                PartPose.offset(0.0F, -1.0F, 2.6F));

        // 4 Rectangular Translucent Blue-Quartz Wing Planes (14x1x4 forewings, 12x1x4 hindwings, 0.15F thin)
        CubeDeformation quartzBladeThin = new CubeDeformation(0.0F, -0.425F, 0.0F);

        body_grp.addOrReplaceChild("wing_fl", CubeListBuilder.create()
                        .texOffs(0, 30).addBox(0.0F, -0.5F, -2.0F, 14.0F, 1.0F, 4.0F, quartzBladeThin),
                PartPose.offsetAndRotation(2.2F, -2.3F, -1.5F, 0.04F, 0.18F, -0.34F));

        body_grp.addOrReplaceChild("wing_fr", CubeListBuilder.create()
                        .texOffs(0, 30).mirror().addBox(-14.0F, -0.5F, -2.0F, 14.0F, 1.0F, 4.0F, quartzBladeThin).mirror(false),
                PartPose.offsetAndRotation(-2.2F, -2.3F, -1.5F, 0.04F, -0.18F, 0.34F));

        body_grp.addOrReplaceChild("wing_bl", CubeListBuilder.create()
                        .texOffs(0, 37).addBox(0.0F, -0.5F, -2.0F, 12.0F, 1.0F, 4.0F, quartzBladeThin),
                PartPose.offsetAndRotation(2.2F, -2.0F, 1.6F, -0.03F, -0.16F, -0.08F));

        body_grp.addOrReplaceChild("wing_br", CubeListBuilder.create()
                        .texOffs(0, 37).mirror().addBox(-12.0F, -0.5F, -2.0F, 12.0F, 1.0F, 4.0F, quartzBladeThin).mirror(false),
                PartPose.offsetAndRotation(-2.2F, -2.0F, 1.6F, -0.03F, 0.16F, 0.08F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(StormChargedDragonflyRenderState state) {
        super.setupAnim(state);

        this.hoverAnim.apply(state.hoverAnimationState, state.ageInTicks);
        if (state.dartAnimationState.isStarted()) {
            this.dartAnim.apply(state.dartAnimationState, state.ageInTicks);
        }
        if (state.superchargeAnimationState.isStarted()) {
            this.superchargeAnim.apply(state.superchargeAnimationState, state.ageInTicks);
        }
        if (state.stingAttackAnimationState.isStarted()) {
            this.stingAttackAnim.apply(state.stingAttackAnimationState, state.ageInTicks);
        }

        // High-frequency counter-phased dragonfly quartz wing buzz (forewings & hindwings beat 180 deg out of phase!)
        float buzzSpeed = state.isSupercharged ? 2.15F : 1.65F;
        float buzzAmp = state.isFlying ? (state.isSupercharged ? 0.50F : 0.42F) : 0.08F;
        float foreBeat = Mth.sin(state.ageInTicks * buzzSpeed) * buzzAmp;
        float hindBeat = Mth.sin(state.ageInTicks * buzzSpeed + Mth.PI * 0.85F) * (buzzAmp * 0.92F);

        this.wing_fl.zRot += foreBeat;
        this.wing_fr.zRot -= foreBeat;
        this.wing_bl.zRot += hindBeat;
        this.wing_br.zRot -= hindBeat;

        // Subtle leg tuck while darting
        float legSway = Mth.sin(state.ageInTicks * 0.25F) * 0.05F;
        this.leg_fl.xRot += legSway;
        this.leg_fr.xRot += legSway;
        this.leg_ml.xRot -= legSway;
        this.leg_mr.xRot -= legSway;
        this.leg_bl.xRot += legSway;
        this.leg_br.xRot += legSway;

        // Lateral darting bank roll + head look tracking
        this.body_grp.zRot += state.lateralBankRoll;
        float clampedYaw = Mth.clamp(state.yRot, -35.0F, 35.0F) * Mth.DEG_TO_RAD;
        float clampedPitch = Mth.clamp(state.xRot, -22.0F, 22.0F) * Mth.DEG_TO_RAD;
        this.head_grp.yRot += clampedYaw * 0.65F;
        this.head_grp.xRot += clampedPitch * 0.55F;
    }
}
