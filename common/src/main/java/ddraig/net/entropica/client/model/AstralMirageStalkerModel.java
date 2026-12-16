package ddraig.net.entropica.client.model;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.astral_mirage_stalker.AstralMirageStalkerRenderState;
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
 * M1 — Astral Mirage Stalker ({@code entropica:astral_mirage_stalker}, Canonical 4.50 Fauna 6).
 * Bespoke sleek twin-tailed stardust panther rig with 100% zero-overlap {@code 128x64} Box-UVs
 * matching {@code astral_mirage_stalker_indigo.png}, {@code _eclipse.png}, and {@code _nova.png}.
 */
public class AstralMirageStalkerModel extends EntityModel<AstralMirageStalkerRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "astral_mirage_stalker"), "main");
    public static final ModelLayerLocation MODEL_LOCATION = LAYER_LOCATION;

    private final ModelPart root;
    private final ModelPart body_root;
    private final ModelPart chest_group;
    private final ModelPart abdomen_group;
    private final ModelPart neck_group;
    private final ModelPart head_group;
    private final ModelPart jaw_group;
    private final ModelPart ear_l_grp;
    private final ModelPart ear_r_grp;
    private final ModelPart tail_l1_grp;
    private final ModelPart tail_l2_grp;
    private final ModelPart tail_l3_grp;
    private final ModelPart tail_r1_grp;
    private final ModelPart tail_r2_grp;
    private final ModelPart tail_r3_grp;
    private final ModelPart leg_fl_grp;
    private final ModelPart forearm_fl_grp;
    private final ModelPart paw_fl_grp;
    private final ModelPart leg_fr_grp;
    private final ModelPart forearm_fr_grp;
    private final ModelPart paw_fr_grp;
    private final ModelPart leg_bl_grp;
    private final ModelPart hock_bl_grp;
    private final ModelPart ankle_bl_grp;
    private final ModelPart paw_bl_grp;
    private final ModelPart leg_br_grp;
    private final ModelPart hock_br_grp;
    private final ModelPart ankle_br_grp;
    private final ModelPart paw_br_grp;

    private final KeyframeAnimation idleAnimation;
    private final KeyframeAnimation walkAnimation;
    private final KeyframeAnimation pounceAnimation;
    private final KeyframeAnimation tailSpinAnimation;

    public AstralMirageStalkerModel(ModelPart modelRoot) {
        super(modelRoot);
        this.root = modelRoot.getChild("root");
        this.body_root = this.root.getChild("body_root");
        this.chest_group = this.body_root.getChild("chest_group");
        this.abdomen_group = this.chest_group.getChild("abdomen_group");
        this.neck_group = this.chest_group.getChild("neck_group");
        this.head_group = this.neck_group.getChild("head_group");
        this.jaw_group = this.head_group.getChild("jaw_group");
        this.ear_l_grp = this.head_group.getChild("ear_l_grp");
        this.ear_r_grp = this.head_group.getChild("ear_r_grp");
        this.tail_l1_grp = this.abdomen_group.getChild("tail_l1_grp");
        this.tail_l2_grp = this.tail_l1_grp.getChild("tail_l2_grp");
        this.tail_l3_grp = this.tail_l2_grp.getChild("tail_l3_grp");
        this.tail_r1_grp = this.abdomen_group.getChild("tail_r1_grp");
        this.tail_r2_grp = this.tail_r1_grp.getChild("tail_r2_grp");
        this.tail_r3_grp = this.tail_r2_grp.getChild("tail_r3_grp");
        this.leg_fl_grp = this.body_root.getChild("leg_fl_grp");
        this.forearm_fl_grp = this.leg_fl_grp.getChild("forearm_fl_grp");
        this.paw_fl_grp = this.forearm_fl_grp.getChild("paw_fl_grp");
        this.leg_fr_grp = this.body_root.getChild("leg_fr_grp");
        this.forearm_fr_grp = this.leg_fr_grp.getChild("forearm_fr_grp");
        this.paw_fr_grp = this.forearm_fr_grp.getChild("paw_fr_grp");
        this.leg_bl_grp = this.body_root.getChild("leg_bl_grp");
        this.hock_bl_grp = this.leg_bl_grp.getChild("hock_bl_grp");
        this.ankle_bl_grp = this.hock_bl_grp.getChild("ankle_bl_grp");
        this.paw_bl_grp = this.ankle_bl_grp.getChild("paw_bl_grp");
        this.leg_br_grp = this.body_root.getChild("leg_br_grp");
        this.hock_br_grp = this.leg_br_grp.getChild("hock_br_grp");
        this.ankle_br_grp = this.hock_br_grp.getChild("ankle_br_grp");
        this.paw_br_grp = this.ankle_br_grp.getChild("paw_br_grp");

        this.idleAnimation = AstralMirageStalkerAnimations.IDLE.bake(modelRoot);
        this.walkAnimation = AstralMirageStalkerAnimations.WALK.bake(modelRoot);
        this.pounceAnimation = AstralMirageStalkerAnimations.POUNCE.bake(modelRoot);
        this.tailSpinAnimation = AstralMirageStalkerAnimations.TAIL_SPIN.bake(modelRoot);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition body_root = root.addOrReplaceChild("body_root", CubeListBuilder.create(),
                PartPose.offset(0.0F, -12.4F, 0.0F));

        // Sleek muscular big-cat ribcage + raised panther shoulder blades
        PartDefinition chest_group = body_root.addOrReplaceChild("chest_group",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -3.5F, -8.5F, 7.0F, 7.0F, 9.0F, new CubeDeformation(0.0F))
                        .texOffs(33, 0).addBox(-3.8F, -3.9F, -7.6F, 2.0F, 4.0F, 5.0F, new CubeDeformation(-0.05F))
                        .texOffs(48, 0).addBox(1.8F, -3.9F, -7.6F, 2.0F, 4.0F, 5.0F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, -1.2F, -0.03F, 0.0F, 0.0F));

        // Tucked lean panther waist & muscular rear haunches
        PartDefinition abdomen_group = chest_group.addOrReplaceChild("abdomen_group",
                CubeListBuilder.create()
                        .texOffs(63, 0).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 10.0F, new CubeDeformation(-0.04F))
                        .texOffs(96, 0).addBox(-3.4F, -2.8F, 5.5F, 2.0F, 5.0F, 4.0F, new CubeDeformation(-0.06F))
                        .texOffs(109, 0).addBox(1.4F, -2.8F, 5.5F, 2.0F, 5.0F, 4.0F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(0.0F, -0.5F, 0.3F, 0.04F, 0.0F, 0.0F));

        // Forward stalking panther neck + angular head + broad muzzle + jaw + swept tufted ears
        PartDefinition neck_group = chest_group.addOrReplaceChild("neck_group",
                CubeListBuilder.create()
                        .texOffs(0, 17).addBox(-2.5F, -2.5F, -5.5F, 5.0F, 5.0F, 6.0F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0.0F, -1.2F, -7.6F, -0.38F, 0.0F, 0.0F));

        PartDefinition head_group = neck_group.addOrReplaceChild("head_group",
                CubeListBuilder.create()
                        .texOffs(23, 17).addBox(-3.0F, -3.0F, -5.0F, 6.0F, 5.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(48, 17).addBox(-3.3F, -1.2F, -3.8F, 1.0F, 3.0F, 4.0F, new CubeDeformation(-0.06F))
                        .texOffs(59, 17).addBox(2.3F, -1.2F, -3.8F, 1.0F, 3.0F, 4.0F, new CubeDeformation(-0.06F))
                        .texOffs(70, 17).addBox(-2.0F, -1.1F, -7.8F, 4.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -1.6F, -4.4F, 0.40F, 0.0F, 0.0F));

        head_group.addOrReplaceChild("jaw_group",
                CubeListBuilder.create()
                        .texOffs(85, 17).addBox(-1.5F, -0.1F, -3.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(-0.02F)),
                PartPose.offsetAndRotation(0.0F, 1.0F, -4.6F, 0.04F, 0.0F, 0.0F));

        head_group.addOrReplaceChild("ear_l_grp",
                CubeListBuilder.create()
                        .texOffs(98, 17).addBox(-1.0F, -2.8F, -0.5F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(105, 17).addBox(-0.5F, -3.6F, -0.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(-2.2F, -2.8F, -1.2F, -0.26F, -0.20F, -0.22F));

        head_group.addOrReplaceChild("ear_r_grp",
                CubeListBuilder.create()
                        .texOffs(110, 17).addBox(-1.0F, -2.8F, -0.5F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(117, 17).addBox(-0.5F, -3.6F, -0.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(2.2F, -2.8F, -1.2F, -0.26F, 0.20F, 0.22F));

        // Left Twin Whip-Tail (3 hinged segments + seamlessly centered glowing star-lantern tip!)
        PartDefinition tail_l1_grp = abdomen_group.addOrReplaceChild("tail_l1_grp",
                CubeListBuilder.create()
                        .texOffs(0, 29).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(-1.5F, -1.6F, 9.6F, -0.62F, -0.26F, 0.0F));
        PartDefinition tail_l2_grp = tail_l1_grp.addOrReplaceChild("tail_l2_grp",
                CubeListBuilder.create()
                        .texOffs(17, 29).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F, new CubeDeformation(-0.14F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.8F, 0.32F, -0.08F, 0.0F));
        tail_l2_grp.addOrReplaceChild("tail_l3_grp",
                CubeListBuilder.create()
                        .texOffs(34, 29).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 5.0F, new CubeDeformation(-0.24F))
                        .texOffs(49, 29).addBox(-1.0F, -1.0F, 4.7F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.6F, 0.36F, -0.05F, 0.0F));

        // Right Twin Whip-Tail (3 hinged segments + seamlessly centered glowing star-lantern tip!)
        PartDefinition tail_r1_grp = abdomen_group.addOrReplaceChild("tail_r1_grp",
                CubeListBuilder.create()
                        .texOffs(58, 29).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(1.5F, -1.6F, 9.6F, -0.62F, 0.26F, 0.0F));
        PartDefinition tail_r2_grp = tail_r1_grp.addOrReplaceChild("tail_r2_grp",
                CubeListBuilder.create()
                        .texOffs(75, 29).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F, new CubeDeformation(-0.14F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.8F, 0.32F, 0.08F, 0.0F));
        tail_r2_grp.addOrReplaceChild("tail_r3_grp",
                CubeListBuilder.create()
                        .texOffs(92, 29).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 5.0F, new CubeDeformation(-0.24F))
                        .texOffs(107, 29).addBox(-1.0F, -1.0F, 4.7F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.6F, 0.36F, 0.05F, 0.0F));

        // Front Left Panther Leg
        PartDefinition leg_fl_grp = body_root.addOrReplaceChild("leg_fl_grp",
                CubeListBuilder.create()
                        .texOffs(0, 38).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 7.0F, 3.0F, new CubeDeformation(-0.08F)),
                PartPose.offsetAndRotation(-2.7F, -0.4F, -6.8F, 0.16F, 0.0F, 0.0F));
        PartDefinition forearm_fl_grp = leg_fl_grp.addOrReplaceChild("forearm_fl_grp",
                CubeListBuilder.create()
                        .texOffs(13, 38).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 6.0F, 3.0F, new CubeDeformation(0.06F)),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.2F, -0.18F, 0.0F, 0.0F));
        forearm_fl_grp.addOrReplaceChild("paw_fl_grp",
                CubeListBuilder.create()
                        .texOffs(24, 38).addBox(-1.5F, -0.5F, -2.2F, 3.0F, 2.0F, 4.0F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0.0F, 5.8F, -0.4F, 0.02F, 0.0F, 0.0F));

        // Front Right Panther Leg
        PartDefinition leg_fr_grp = body_root.addOrReplaceChild("leg_fr_grp",
                CubeListBuilder.create()
                        .texOffs(39, 38).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 7.0F, 3.0F, new CubeDeformation(-0.08F)),
                PartPose.offsetAndRotation(2.7F, -0.4F, -6.8F, -0.08F, 0.0F, 0.0F));
        PartDefinition forearm_fr_grp = leg_fr_grp.addOrReplaceChild("forearm_fr_grp",
                CubeListBuilder.create()
                        .texOffs(52, 38).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 6.0F, 3.0F, new CubeDeformation(0.06F)),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.2F, 0.06F, 0.0F, 0.0F));
        forearm_fr_grp.addOrReplaceChild("paw_fr_grp",
                CubeListBuilder.create()
                        .texOffs(63, 38).addBox(-1.5F, -0.5F, -2.2F, 3.0F, 2.0F, 4.0F, new CubeDeformation(-0.04F)),
                PartPose.offsetAndRotation(0.0F, 5.8F, -0.4F, 0.02F, 0.0F, 0.0F));

        // Back Left Digitigrade Panther Leg
        PartDefinition leg_bl_grp = body_root.addOrReplaceChild("leg_bl_grp",
                CubeListBuilder.create()
                        .texOffs(78, 38).addBox(-1.5F, -0.5F, -2.0F, 3.0F, 6.0F, 4.0F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(-2.6F, -0.2F, 6.8F, -0.28F, 0.0F, 0.0F));
        PartDefinition hock_bl_grp = leg_bl_grp.addOrReplaceChild("hock_bl_grp",
                CubeListBuilder.create()
                        .texOffs(93, 38).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 5.0F, 3.0F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(0.0F, 4.9F, -0.8F, 0.58F, 0.0F, 0.0F));
        PartDefinition ankle_bl_grp = hock_bl_grp.addOrReplaceChild("ankle_bl_grp",
                CubeListBuilder.create()
                        .texOffs(104, 38).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 4.5F, 0.6F, -0.30F, 0.0F, 0.0F));
        ankle_bl_grp.addOrReplaceChild("paw_bl_grp",
                CubeListBuilder.create()
                        .texOffs(113, 38).addBox(-1.5F, -0.5F, -2.2F, 3.0F, 2.0F, 4.0F, new CubeDeformation(-0.04F)),
                PartPose.offset(0.0F, 3.6F, -0.4F));

        // Back Right Digitigrade Panther Leg
        PartDefinition leg_br_grp = body_root.addOrReplaceChild("leg_br_grp",
                CubeListBuilder.create()
                        .texOffs(0, 49).addBox(-1.5F, -0.5F, -2.0F, 3.0F, 6.0F, 4.0F, new CubeDeformation(-0.06F)),
                PartPose.offsetAndRotation(2.6F, -0.2F, 6.8F, -0.14F, 0.0F, 0.0F));
        PartDefinition hock_br_grp = leg_br_grp.addOrReplaceChild("hock_br_grp",
                CubeListBuilder.create()
                        .texOffs(15, 49).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 5.0F, 3.0F, new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(0.0F, 4.9F, -0.8F, 0.44F, 0.0F, 0.0F));
        PartDefinition ankle_br_grp = hock_br_grp.addOrReplaceChild("ankle_br_grp",
                CubeListBuilder.create()
                        .texOffs(26, 49).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 4.5F, 0.6F, -0.30F, 0.0F, 0.0F));
        ankle_br_grp.addOrReplaceChild("paw_br_grp",
                CubeListBuilder.create()
                        .texOffs(35, 49).addBox(-1.5F, -0.5F, -2.2F, 3.0F, 2.0F, 4.0F, new CubeDeformation(-0.04F)),
                PartPose.offset(0.0F, 3.6F, -0.4F));

        return LayerDefinition.create(meshdefinition, 128, 64);
    }

    @Override
    public void setupAnim(AstralMirageStalkerRenderState state) {
        super.setupAnim(state);
        if (state.walkAnimationState.isStarted()) {
            this.walkAnimation.apply(state.walkAnimationState, state.ageInTicks, 1.15F);
        } else {
            this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
        }

        if (state.pounceAnimationState.isStarted()) {
            this.pounceAnimation.apply(state.pounceAnimationState, state.ageInTicks);
        }
        if (state.tailSpinAnimationState.isStarted()) {
            this.tailSpinAnimation.apply(state.tailSpinAnimationState, state.ageInTicks);
        }

        float clampedYaw = Mth.clamp(state.yRot, -42.0F, 42.0F) * Mth.DEG_TO_RAD;
        float clampedPitch = Mth.clamp(state.xRot, -25.0F, 25.0F) * Mth.DEG_TO_RAD;
        this.neck_group.yRot += clampedYaw * 0.32F;
        this.head_group.yRot += clampedYaw * 0.65F;
        this.head_group.xRot += clampedPitch * 0.55F;
    }
}
