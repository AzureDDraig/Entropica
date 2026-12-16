package ddraig.net.entropica.client.model;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.aurora_winged_zephyr.AuroraWingedZephyrRenderState;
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
 * M2 — Aurora-Winged Zephyr ({@code entropica:aurora_winged_zephyr}, Fauna 11).
 * Refined 100% proper orthogonal Minecraft rectangular cuboid blocks and clean flat rectangular
 * multi-panel wing, antenna, and tail-fin planes on a non-overlapping {@code 64x64} UV sheet —
 * zero diagonal jagged cut-out stair-steps.
 */
public class AuroraWingedZephyrModel extends EntityModel<AuroraWingedZephyrRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aurora_winged_zephyr"), "main");
    public static final ModelLayerLocation MODEL_LOCATION = LAYER_LOCATION;

    /**
     * Smooth 2-jointed soaring wing flap with secondary outer-panel lag, antenna sway, and abdomen wave.
     */
    public static final AnimationDefinition SOAR_ANIMATION = AnimationDefinition.Builder.withLength(1.6F).looping()
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.6F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8F, KeyframeAnimations.posVec(0.0F, 0.8F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6F, KeyframeAnimations.posVec(0.0F, -0.6F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("forewing_l_inner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 24.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("forewing_l_outer", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -8.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -18.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 12.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 20.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -8.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("forewing_r_inner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -24.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("forewing_r_outer", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 8.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 18.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -12.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -20.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 8.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("hindwing_l", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -16.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 18.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -16.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("hindwing_r", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 16.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.85F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -18.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 16.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("abdomen_1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(4.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8F, KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6F, KeyframeAnimations.degreeVec(4.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("abdomen_2", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(3.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.8F, KeyframeAnimations.degreeVec(-4.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.6F, KeyframeAnimations.degreeVec(3.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .build();

    /**
     * Effortless thermal &amp; Zephyr Updraft Grate glide: wings spread broad and buoyant with subtle wind-tip flex.
     */
    public static final AnimationDefinition GLIDE_ANIMATION = AnimationDefinition.Builder.withLength(2.4F).looping()
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.35F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2F, KeyframeAnimations.posVec(0.0F, 0.35F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4F, KeyframeAnimations.posVec(0.0F, -0.35F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("forewing_l_inner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(-4.0F, 4.0F, 12.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2F, KeyframeAnimations.degreeVec(-4.0F, 4.0F, 7.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4F, KeyframeAnimations.degreeVec(-4.0F, 4.0F, 12.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("forewing_l_outer", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("forewing_r_inner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(-4.0F, -4.0F, -12.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2F, KeyframeAnimations.degreeVec(-4.0F, -4.0F, -7.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4F, KeyframeAnimations.degreeVec(-4.0F, -4.0F, -12.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("forewing_r_outer", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 4.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("hindwing_l", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 4.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2F, KeyframeAnimations.degreeVec(0.0F, 4.0F, 2.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4F, KeyframeAnimations.degreeVec(0.0F, 4.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("hindwing_r", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, -4.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.2F, KeyframeAnimations.degreeVec(0.0F, -4.0F, -2.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(2.4F, KeyframeAnimations.degreeVec(0.0F, -4.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .build();

    /**
     * Perched resting breath: folds the four rectangular aurora wing-plates neatly slightly higher &amp; rearward.
     */
    public static final AnimationDefinition PERCH_ANIMATION = AnimationDefinition.Builder.withLength(3.0F).looping()
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 1.8F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, 2.1F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.0F, KeyframeAnimations.posVec(0.0F, 1.8F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("forewing_l_inner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(8.0F, -24.0F, -20.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5F, KeyframeAnimations.degreeVec(8.0F, -24.0F, -14.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.0F, KeyframeAnimations.degreeVec(8.0F, -24.0F, -20.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("forewing_r_inner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(8.0F, 24.0F, 20.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5F, KeyframeAnimations.degreeVec(8.0F, 24.0F, 14.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.0F, KeyframeAnimations.degreeVec(8.0F, 24.0F, 20.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("hindwing_l", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(6.0F, -22.0F, -10.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5F, KeyframeAnimations.degreeVec(6.0F, -22.0F, -6.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.0F, KeyframeAnimations.degreeVec(6.0F, -22.0F, -10.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("hindwing_r", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(6.0F, 22.0F, 10.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(1.5F, KeyframeAnimations.degreeVec(6.0F, 22.0F, 6.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(3.0F, KeyframeAnimations.degreeVec(6.0F, 22.0F, 10.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .build();

    /**
     * Wide 2-jointed Wing-Clap Gust retaliation attack!
     */
    public static final AnimationDefinition WING_GUST_ATTACK_ANIMATION = AnimationDefinition.Builder.withLength(0.75F)
            .addAnimation("body_grp", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.20F, KeyframeAnimations.degreeVec(-16.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.38F, KeyframeAnimations.degreeVec(14.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("forewing_l_inner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.20F, KeyframeAnimations.degreeVec(-12.0F, -28.0F, -34.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.38F, KeyframeAnimations.degreeVec(14.0F, 48.0F, 26.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("forewing_l_outer", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.20F, KeyframeAnimations.degreeVec(0.0F, -18.0F, -16.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.38F, KeyframeAnimations.degreeVec(0.0F, 34.0F, 18.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("forewing_r_inner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.20F, KeyframeAnimations.degreeVec(-12.0F, 28.0F, 34.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.38F, KeyframeAnimations.degreeVec(14.0F, -48.0F, -26.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("forewing_r_outer", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.20F, KeyframeAnimations.degreeVec(0.0F, 18.0F, 16.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.38F, KeyframeAnimations.degreeVec(0.0F, -34.0F, -18.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("hindwing_l", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.20F, KeyframeAnimations.degreeVec(0.0F, -20.0F, -22.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.38F, KeyframeAnimations.degreeVec(0.0F, 36.0F, 22.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("hindwing_r", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.20F, KeyframeAnimations.degreeVec(0.0F, 20.0F, 22.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.38F, KeyframeAnimations.degreeVec(0.0F, -36.0F, -22.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .build();

    /**
     * Gentle happy aurora flutter when harvested peacefully with Shears.
     */
    public static final AnimationDefinition SHEAR_FLUTTER_ANIMATION = AnimationDefinition.Builder.withLength(0.9F)
            .addAnimation("forewing_l_inner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.18F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -24.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.36F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 18.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.56F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -20.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .addAnimation("forewing_r_inner", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.18F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 24.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.36F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -18.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.56F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 20.0F), AnimationChannel.Interpolations.CATMULLROM),
                    new Keyframe(0.9F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            ))
            .build();

    private final ModelPart root;
    private final ModelPart body_grp;
    private final ModelPart head_grp;
    private final ModelPart antenna_l;
    private final ModelPart antenna_r;
    private final ModelPart abdomen_1;
    private final ModelPart abdomen_2;
    private final ModelPart abdomen_3;
    private final ModelPart tail_fin_l;
    private final ModelPart tail_fin_r;

    private final KeyframeAnimation soarAnim;
    private final KeyframeAnimation glideAnim;
    private final KeyframeAnimation perchAnim;
    private final KeyframeAnimation wingGustAttackAnim;
    private final KeyframeAnimation shearFlutterAnim;

    public AuroraWingedZephyrModel(ModelPart modelRoot) {
        super(modelRoot, RenderType::entityCutoutNoCull);
        this.root = modelRoot.getChild("root");
        this.body_grp = this.root.getChild("body_grp");
        this.head_grp = this.body_grp.getChild("head_grp");
        this.antenna_l = this.head_grp.getChild("antenna_l");
        this.antenna_r = this.head_grp.getChild("antenna_r");
        this.abdomen_1 = this.body_grp.getChild("abdomen_1");
        this.abdomen_2 = this.abdomen_1.getChild("abdomen_2");
        this.abdomen_3 = this.abdomen_2.getChild("abdomen_3");
        this.tail_fin_l = this.abdomen_3.getChild("tail_fin_l");
        this.tail_fin_r = this.abdomen_3.getChild("tail_fin_r");

        this.soarAnim = SOAR_ANIMATION.bake(modelRoot);
        this.glideAnim = GLIDE_ANIMATION.bake(modelRoot);
        this.perchAnim = PERCH_ANIMATION.bake(modelRoot);
        this.wingGustAttackAnim = WING_GUST_ATTACK_ANIMATION.bake(modelRoot);
        this.shearFlutterAnim = SHEAR_FLUTTER_ANIMATION.bake(modelRoot);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition body_grp = root.addOrReplaceChild("body_grp", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -8.5F, -1.0F, -0.20F, 0.0F, 0.0F));

        // Thorax: fluffy pale cloud-slate rectangular block (6x6x7) + collar_mane (7x4x5)
        body_grp.addOrReplaceChild("thorax", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0F, -3.0F, -3.5F, 6.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        body_grp.addOrReplaceChild("collar_mane", CubeListBuilder.create()
                        .texOffs(26, 0).addBox(-3.5F, -2.5F, -2.5F, 7.0F, 4.0F, 5.0F, new CubeDeformation(0.15F)),
                PartPose.offset(0.0F, -0.35F, -1.35F));

        // Head group: 5x5x5 pale silver-white block + 2 proper flat rectangular 3x6x0.05F comb-feather antenna planes
        PartDefinition head_grp = body_grp.addOrReplaceChild("head_grp", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -1.1F, -3.3F, 0.20F, 0.0F, 0.0F));

        head_grp.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 13).addBox(-2.5F, -3.2F, -4.6F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        CubeDeformation flatVerticalPlane = new CubeDeformation(0.0F, 0.0F, -0.475F);
        head_grp.addOrReplaceChild("antenna_l", CubeListBuilder.create()
                        .texOffs(50, 0).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F, flatVerticalPlane),
                PartPose.offsetAndRotation(1.2F, -3.1F, -3.1F, 0.22F, -0.14F, 0.36F));

        head_grp.addOrReplaceChild("antenna_r", CubeListBuilder.create()
                        .texOffs(50, 0).mirror().addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F, flatVerticalPlane).mirror(false),
                PartPose.offsetAndRotation(-1.2F, -3.1F, -3.1F, 0.22F, 0.14F, -0.36F));

        // 4 neat tucked rectangular 2x3x2 leg blocks
        body_grp.addOrReplaceChild("leg_fl", CubeListBuilder.create()
                        .texOffs(50, 8).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(2.1F, 2.3F, -2.0F, -0.32F, 0.0F, -0.10F));

        body_grp.addOrReplaceChild("leg_fr", CubeListBuilder.create()
                        .texOffs(50, 8).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(-2.1F, 2.3F, -2.0F, -0.32F, 0.0F, 0.10F));

        body_grp.addOrReplaceChild("leg_bl", CubeListBuilder.create()
                        .texOffs(50, 14).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(2.0F, 2.4F, 1.4F, -0.26F, 0.0F, -0.08F));

        body_grp.addOrReplaceChild("leg_br", CubeListBuilder.create()
                        .texOffs(50, 14).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(-2.0F, 2.4F, 1.4F, -0.26F, 0.0F, 0.08F));

        // 3-segment tapering rectangular abdomen + 2 proper flat rectangular 3x0.05x5 horizontal tail-streamer planes
        PartDefinition abdomen_1 = body_grp.addOrReplaceChild("abdomen_1", CubeListBuilder.create()
                        .texOffs(20, 13).addBox(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.4F, 3.2F, 0.05F, 0.0F, 0.0F));

        PartDefinition abdomen_2 = abdomen_1.addOrReplaceChild("abdomen_2", CubeListBuilder.create()
                        .texOffs(0, 23).addBox(-2.0F, -1.5F, 0.0F, 4.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.2F, 4.7F, 0.06F, 0.0F, 0.0F));

        PartDefinition abdomen_3 = abdomen_2.addOrReplaceChild("abdomen_3", CubeListBuilder.create()
                        .texOffs(18, 23).addBox(-1.5F, -1.0F, 0.0F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.15F, 4.7F, 0.06F, 0.0F, 0.0F));

        CubeDeformation flatHorizontalPlane = new CubeDeformation(0.0F, -0.475F, 0.0F);
        abdomen_3.addOrReplaceChild("tail_fin_l", CubeListBuilder.create()
                        .texOffs(32, 23).addBox(0.0F, -0.5F, 0.0F, 3.0F, 1.0F, 5.0F, flatHorizontalPlane),
                PartPose.offsetAndRotation(1.2F, 0.0F, 0.5F, 0.0F, 0.22F, -0.05F));

        abdomen_3.addOrReplaceChild("tail_fin_r", CubeListBuilder.create()
                        .texOffs(32, 23).mirror().addBox(-3.0F, -0.5F, 0.0F, 3.0F, 1.0F, 5.0F, flatHorizontalPlane).mirror(false),
                PartPose.offsetAndRotation(-1.2F, 0.0F, 0.5F, 0.0F, -0.22F, 0.05F));

        // 4 Proper Multi-Panel Rectangular Wing Planes (0.25F thin cuboids/planes hinged at thorax shoulders!)
        CubeDeformation wingPlaneInner = new CubeDeformation(0.0F, -0.375F, 0.0F);
        CubeDeformation wingPlaneOuter = new CubeDeformation(0.0F, -0.375F, -0.01F);
        CubeDeformation wingPlaneHind = new CubeDeformation(0.0F, -0.375F, -0.02F);

        PartDefinition forewing_l_inner = body_grp.addOrReplaceChild("forewing_l_inner", CubeListBuilder.create()
                        .texOffs(0, 32).addBox(0.0F, -0.5F, -3.5F, 9.0F, 1.0F, 7.0F, wingPlaneInner),
                PartPose.offsetAndRotation(2.8F, -2.3F, -0.8F, 0.14F, -0.14F, -0.36F));

        forewing_l_inner.addOrReplaceChild("forewing_l_outer", CubeListBuilder.create()
                        .texOffs(0, 41).addBox(0.0F, -0.5F, -3.0F, 9.0F, 1.0F, 6.0F, wingPlaneOuter),
                PartPose.offsetAndRotation(8.95F, 0.0F, -0.25F, 0.0F, -0.02F, -0.15F));

        PartDefinition forewing_r_inner = body_grp.addOrReplaceChild("forewing_r_inner", CubeListBuilder.create()
                        .texOffs(0, 32).mirror().addBox(-9.0F, -0.5F, -3.5F, 9.0F, 1.0F, 7.0F, wingPlaneInner).mirror(false),
                PartPose.offsetAndRotation(-2.8F, -2.3F, -0.8F, 0.14F, 0.14F, 0.36F));

        forewing_r_inner.addOrReplaceChild("forewing_r_outer", CubeListBuilder.create()
                        .texOffs(0, 41).mirror().addBox(-9.0F, -0.5F, -3.0F, 9.0F, 1.0F, 6.0F, wingPlaneOuter).mirror(false),
                PartPose.offsetAndRotation(-8.95F, 0.0F, -0.25F, 0.0F, 0.02F, 0.15F));

        body_grp.addOrReplaceChild("hindwing_l", CubeListBuilder.create()
                        .texOffs(0, 49).addBox(0.0F, -0.5F, -2.5F, 10.0F, 1.0F, 6.0F, wingPlaneHind),
                PartPose.offsetAndRotation(2.6F, -1.2F, 2.4F, 0.08F, -0.32F, 0.08F));

        body_grp.addOrReplaceChild("hindwing_r", CubeListBuilder.create()
                        .texOffs(0, 49).mirror().addBox(-10.0F, -0.5F, -2.5F, 10.0F, 1.0F, 6.0F, wingPlaneHind).mirror(false),
                PartPose.offsetAndRotation(-2.6F, -1.2F, 2.4F, 0.08F, 0.32F, -0.08F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(AuroraWingedZephyrRenderState state) {
        super.setupAnim(state);

        if (state.wingGustAttackAnimationState.isStarted()) {
            this.wingGustAttackAnim.apply(state.wingGustAttackAnimationState, state.ageInTicks);
        } else if (state.isPerched) {
            this.perchAnim.apply(state.perchAnimationState, state.ageInTicks);
        } else if (state.isGlidingThermal) {
            this.glideAnim.apply(state.glideAnimationState, state.ageInTicks);
        } else {
            this.soarAnim.apply(state.soarAnimationState, state.ageInTicks);
        }

        if (state.shearFlutterAnimationState.isStarted()) {
            this.shearFlutterAnim.apply(state.shearFlutterAnimationState, state.ageInTicks);
        }

        // Gentle wind-current antenna sway & tail-streamer ripple
        float breeze = Mth.sin(state.ageInTicks * 0.18F);
        float ripple = Mth.cos(state.ageInTicks * 0.24F);
        this.antenna_l.xRot += breeze * 0.06F;
        this.antenna_r.xRot += breeze * 0.06F;
        this.antenna_l.zRot += ripple * 0.04F;
        this.antenna_r.zRot -= ripple * 0.04F;

        this.abdomen_3.xRot += ripple * 0.05F;
        this.tail_fin_l.zRot += breeze * 0.07F;
        this.tail_fin_r.zRot -= breeze * 0.07F;

        // Smooth aerial bank roll + gentle head tracking
        this.body_grp.zRot += state.bankRoll;
        float clampedYaw = Mth.clamp(state.yRot, -36.0F, 36.0F) * Mth.DEG_TO_RAD;
        float clampedPitch = Mth.clamp(state.xRot, -22.0F, 22.0F) * Mth.DEG_TO_RAD;
        this.head_grp.yRot += clampedYaw * 0.60F;
        this.head_grp.xRot += clampedPitch * 0.55F;
    }
}
