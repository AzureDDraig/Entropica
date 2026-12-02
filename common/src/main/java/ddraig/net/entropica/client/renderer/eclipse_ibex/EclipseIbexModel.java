package ddraig.net.entropica.client.renderer.eclipse_ibex;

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
 * Exact 64x64 EntityModel for Eclipse Crag-Ibex (entropica:eclipse_ibex), matching
 * the Round 2 Blockbench specification (eclipse_ibex_rig_spec.json) 100% identically:
 * - 18 hierarchical bones, 36 cubes (7 graduated scimitar segments per horn, 14 mirrored left-side cubes)
 * - 22 unique non-overlapping Box-UV islands on 64x64 (eclipse_ibex.png + eclipse_ibex_glow.png)
 * - 0 baked rotations across all bones, flat-footed Y = 0.000 rest PartPose on all 4 cloven hooves
 */
public class EclipseIbexModel extends EntityModel<EclipseIbexRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "eclipse_ibex"), "main"
    );
    public static final ModelLayerLocation MODEL_LOCATION = LAYER_LOCATION;

    private final ModelPart root_grp;
    private final ModelPart body_grp;
    private final ModelPart neck_grp;
    private final ModelPart head_grp;
    private final ModelPart beard_grp;
    private final ModelPart ear_r_grp;
    private final ModelPart ear_l_grp;
    private final ModelPart horn_r_grp;
    private final ModelPart horn_l_grp;
    private final ModelPart tail_grp;
    private final ModelPart leg_fr_grp;
    private final ModelPart hoof_fr_grp;
    private final ModelPart leg_fl_grp;
    private final ModelPart hoof_fl_grp;
    private final ModelPart leg_br_grp;
    private final ModelPart hock_br_grp;
    private final ModelPart leg_bl_grp;
    private final ModelPart hock_bl_grp;

    private final KeyframeAnimation idleAnimation;
    private final KeyframeAnimation walkAnimation;
    private final KeyframeAnimation cliffLeapAnimation;
    private final KeyframeAnimation hornButtRamAnimation;
    private final KeyframeAnimation coronaWardBleatAnimation;
    private final KeyframeAnimation hurtAnimation;
    private final KeyframeAnimation deathAnimation;

    public EclipseIbexModel(ModelPart modelRoot) {
        super(modelRoot);
        this.root_grp = modelRoot.getChild("root_grp");
        this.body_grp = this.root_grp.getChild("body_grp");
        this.neck_grp = this.body_grp.getChild("neck_grp");
        this.head_grp = this.neck_grp.getChild("head_grp");
        this.beard_grp = this.head_grp.getChild("beard_grp");
        this.ear_r_grp = this.head_grp.getChild("ear_r_grp");
        this.ear_l_grp = this.head_grp.getChild("ear_l_grp");
        this.horn_r_grp = this.head_grp.getChild("horn_r_grp");
        this.horn_l_grp = this.head_grp.getChild("horn_l_grp");
        this.tail_grp = this.body_grp.getChild("tail_grp");
        this.leg_fr_grp = this.root_grp.getChild("leg_fr_grp");
        this.hoof_fr_grp = this.leg_fr_grp.getChild("hoof_fr_grp");
        this.leg_fl_grp = this.root_grp.getChild("leg_fl_grp");
        this.hoof_fl_grp = this.leg_fl_grp.getChild("hoof_fl_grp");
        this.leg_br_grp = this.root_grp.getChild("leg_br_grp");
        this.hock_br_grp = this.leg_br_grp.getChild("hock_br_grp");
        this.leg_bl_grp = this.root_grp.getChild("leg_bl_grp");
        this.hock_bl_grp = this.leg_bl_grp.getChild("hock_bl_grp");

        this.idleAnimation = EclipseIbexAnimation.IDLE.bake(modelRoot);
        this.walkAnimation = EclipseIbexAnimation.WALK.bake(modelRoot);
        this.cliffLeapAnimation = EclipseIbexAnimation.CLIFF_LEAP.bake(modelRoot);
        this.hornButtRamAnimation = EclipseIbexAnimation.HORN_BUTT_RAM.bake(modelRoot);
        this.coronaWardBleatAnimation = EclipseIbexAnimation.CORONA_WARD_BLEAT.bake(modelRoot);
        this.hurtAnimation = EclipseIbexAnimation.HURT.bake(modelRoot);
        this.deathAnimation = EclipseIbexAnimation.DEATH.bake(modelRoot);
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
                        .texOffs(0, 0).addBox(-3.0F, -3.0F, -6.0F, 6.0F, 6.0F, 12.0F, new CubeDeformation(0.0F))
                        .texOffs(36, 0).addBox(-4.0F, -3.6F, -6.8F, 8.0F, 7.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(36, 13).addBox(-1.0F, -4.0F, -0.6F, 2.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -10.5F, 0.0F)
        );

        PartDefinition neck_grp = body_grp.addOrReplaceChild(
                "neck_grp",
                CubeListBuilder.create()
                        .texOffs(20, 18).addBox(-2.0F, -4.5F, -2.5F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -2.0F, -5.5F)
        );

        PartDefinition head_grp = neck_grp.addOrReplaceChild(
                "head_grp",
                CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-2.5F, -2.5F, -3.5F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 27).addBox(-1.5F, -1.1F, -6.2F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -4.0F, -1.2F)
        );

        head_grp.addOrReplaceChild(
                "beard_grp",
                CubeListBuilder.create()
                        .texOffs(12, 27).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 1.5F, -4.5F)
        );

        head_grp.addOrReplaceChild(
                "ear_r_grp",
                CubeListBuilder.create()
                        .texOffs(20, 28).addBox(0.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(2.5F, -1.4F, -1.2F)
        );

        head_grp.addOrReplaceChild(
                "ear_l_grp",
                CubeListBuilder.create()
                        .texOffs(20, 28).mirror().addBox(-2.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(-2.5F, -1.4F, -1.2F)
        );

        head_grp.addOrReplaceChild(
                "horn_r_grp",
                CubeListBuilder.create()
                        .texOffs(0, 33).addBox(-0.9F, -2.5F, -0.7F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(8, 33).addBox(-0.72F, -4.3F, 0.15F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(16, 33).addBox(-0.52F, -5.45F, 1.15F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(26, 33).addBox(-0.32F, -6.05F, 3.05F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 38).addBox(0.36F, -5.65F, 5.05F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(8, 38).addBox(0.54F, -4.65F, 7.0F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(16, 38).addBox(0.7F, -3.55F, 9.2F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(1.4F, -2.5F, -1.8F)
        );

        head_grp.addOrReplaceChild(
                "horn_l_grp",
                CubeListBuilder.create()
                        .texOffs(0, 33).mirror().addBox(-1.1F, -2.5F, -0.7F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(8, 33).mirror().addBox(-1.28F, -4.3F, 0.15F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(16, 33).mirror().addBox(-1.48F, -5.45F, 1.15F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(26, 33).mirror().addBox(-1.68F, -6.05F, 3.05F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(0, 38).mirror().addBox(-1.36F, -5.65F, 5.05F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(8, 38).mirror().addBox(-1.54F, -4.65F, 7.0F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(16, 38).mirror().addBox(-1.7F, -3.55F, 9.2F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(-1.4F, -2.5F, -1.8F)
        );

        body_grp.addOrReplaceChild(
                "tail_grp",
                CubeListBuilder.create()
                        .texOffs(54, 13).addBox(-1.0F, -1.6F, -0.2F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -2.2F, 5.8F)
        );

        PartDefinition leg_fr_grp = root_grp.addOrReplaceChild(
                "leg_fr_grp",
                CubeListBuilder.create()
                        .texOffs(36, 21).addBox(-1.4F, -1.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(2.2F, -9.0F, -4.2F)
        );

        leg_fr_grp.addOrReplaceChild(
                "hoof_fr_grp",
                CubeListBuilder.create()
                        .texOffs(36, 29).addBox(-1.0F, 0.0F, -0.8F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(36, 34).addBox(-1.0F, 3.0F, -1.5F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.1F, 4.0F, 0.0F)
        );

        PartDefinition leg_fl_grp = root_grp.addOrReplaceChild(
                "leg_fl_grp",
                CubeListBuilder.create()
                        .texOffs(36, 21).mirror().addBox(-1.6F, -1.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(-2.2F, -9.0F, -4.2F)
        );

        leg_fl_grp.addOrReplaceChild(
                "hoof_fl_grp",
                CubeListBuilder.create()
                        .texOffs(36, 29).mirror().addBox(-1.0F, 0.0F, -0.8F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(36, 34).mirror().addBox(-1.0F, 3.0F, -1.5F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(-0.1F, 4.0F, 0.0F)
        );

        PartDefinition leg_br_grp = root_grp.addOrReplaceChild(
                "leg_br_grp",
                CubeListBuilder.create()
                        .texOffs(48, 21).addBox(-1.4F, -1.5F, -2.0F, 3.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(2.2F, -9.5F, 4.0F)
        );

        leg_br_grp.addOrReplaceChild(
                "hock_br_grp",
                CubeListBuilder.create()
                        .texOffs(46, 31).addBox(-1.0F, 0.0F, -0.8F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(54, 31).addBox(-1.0F, 3.0F, -1.5F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.1F, 4.5F, 0.3F)
        );

        PartDefinition leg_bl_grp = root_grp.addOrReplaceChild(
                "leg_bl_grp",
                CubeListBuilder.create()
                        .texOffs(48, 21).mirror().addBox(-1.6F, -1.5F, -2.0F, 3.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(-2.2F, -9.5F, 4.0F)
        );

        leg_bl_grp.addOrReplaceChild(
                "hock_bl_grp",
                CubeListBuilder.create()
                        .texOffs(46, 31).mirror().addBox(-1.0F, 0.0F, -0.8F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(54, 31).mirror().addBox(-1.0F, 3.0F, -1.5F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(-0.1F, 4.5F, 0.3F)
        );

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(EclipseIbexRenderState state) {
        super.setupAnim(state);

        if (state.isBaby) {
            this.head_grp.xScale = 1.18F;
            this.head_grp.yScale = 1.18F;
            this.head_grp.zScale = 1.18F;
            this.horn_r_grp.xScale = 0.38F;
            this.horn_r_grp.yScale = 0.38F;
            this.horn_r_grp.zScale = 0.38F;
            this.horn_l_grp.xScale = 0.38F;
            this.horn_l_grp.yScale = 0.38F;
            this.horn_l_grp.zScale = 0.38F;
            this.beard_grp.xScale = 0.55F;
            this.beard_grp.yScale = 0.55F;
            this.beard_grp.zScale = 0.55F;
        }

        if (state.deathAnimationState.isStarted() || state.deathTime > 0.0F) {
            if (state.deathAnimationState.isStarted()) {
                this.deathAnimation.apply(state.deathAnimationState, state.ageInTicks);
            } else {
                this.deathAnimation.apply((long) (state.deathTime * 50.0F), 1.0F);
            }
            return;
        }

        if (state.hornButtRamAnimationState.isStarted()) {
            this.hornButtRamAnimation.apply(state.hornButtRamAnimationState, state.ageInTicks);
        } else if (state.cliffLeapAnimationState.isStarted()) {
            this.cliffLeapAnimation.apply(state.cliffLeapAnimationState, state.ageInTicks);
        } else if (state.coronaWardBleatAnimationState.isStarted()) {
            this.coronaWardBleatAnimation.apply(state.coronaWardBleatAnimationState, state.ageInTicks);
        } else if (state.hurtAnimationState.isStarted()) {
            this.hurtAnimation.apply(state.hurtAnimationState, state.ageInTicks);
        } else if (state.walkAnimationSpeed > 0.02F) {
            this.walkAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 2.2F, 2.5F);
        } else if (state.walkAnimationState.isStarted()) {
            this.walkAnimation.apply(state.walkAnimationState, state.ageInTicks);
        } else {
            this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
        }

        float clampedYaw = Mth.clamp(state.yRot, -40.0F, 40.0F) * Mth.DEG_TO_RAD;
        float clampedPitch = Mth.clamp(state.xRot, -25.0F, 25.0F) * Mth.DEG_TO_RAD;
        float lookBlend = (state.hornButtRamAnimationState.isStarted()
                || state.cliffLeapAnimationState.isStarted()
                || state.coronaWardBleatAnimationState.isStarted()
                || state.hurtAnimationState.isStarted())
                ? 0.15F
                : 1.0F;
        this.neck_grp.yRot += clampedYaw * 0.32F * lookBlend;
        this.head_grp.yRot += clampedYaw * 0.52F * lookBlend;
        this.head_grp.xRot += clampedPitch * 0.60F * lookBlend;
    }
}
