package ddraig.net.entropica.client.model;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.moss_core_ironroot_golem.MossCoreIronrootGolemRenderState;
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
 * M2 — Moss-Core Ironroot Golem ({@code entropica:moss_core_ironroot_golem}, Canonical Fauna 24).
 * Exact 1-to-1 conversion of all 44 cubes, 22 bone groups, and 128x128 box-UVs from {@code moss_core_ironroot_golem.bbmodel}.
 */
public class MossCoreIronrootGolemModel extends EntityModel<MossCoreIronrootGolemRenderState> {

	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
			ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "moss_core_ironroot_golem"), "main");
	public static final ModelLayerLocation MODEL_LOCATION = LAYER_LOCATION;

	private final ModelPart root;
	private final ModelPart body_root;
	private final ModelPart chest_frame;
	private final ModelPart jade_core;
	private final ModelPart neck_joint;
	private final ModelPart head_block;
	private final ModelPart hind_body;
	private final ModelPart tail_stump;
	private final ModelPart moss_vine_l;
	private final ModelPart moss_vine_r;
	private final ModelPart leg_fl;
	private final ModelPart leg_fl_lower;
	private final ModelPart leg_fl_foot;
	private final ModelPart leg_fr;
	private final ModelPart leg_fr_lower;
	private final ModelPart leg_fr_foot;
	private final ModelPart leg_bl;
	private final ModelPart leg_bl_lower;
	private final ModelPart leg_bl_foot;
	private final ModelPart leg_br;
	private final ModelPart leg_br_lower;
	private final ModelPart leg_br_foot;

	private final KeyframeAnimation idleAnimation;
	private final KeyframeAnimation walkAnimation;
	private final KeyframeAnimation attackAnimation;
	private final KeyframeAnimation core_pulseAnimation;
	private final KeyframeAnimation stomp_slamAnimation;

	public MossCoreIronrootGolemModel(ModelPart modelRoot) {
		super(modelRoot);
		this.root = modelRoot.getChild("root");
		this.body_root = this.root.getChild("body_root");
		this.chest_frame = this.body_root.getChild("chest_frame");
		this.jade_core = this.chest_frame.getChild("jade_core");
		this.neck_joint = this.chest_frame.getChild("neck_joint");
		this.head_block = this.neck_joint.getChild("head_block");
		this.hind_body = this.body_root.getChild("hind_body");
		this.tail_stump = this.hind_body.getChild("tail_stump");
		this.moss_vine_l = this.hind_body.getChild("moss_vine_l");
		this.moss_vine_r = this.hind_body.getChild("moss_vine_r");
		this.leg_fl = this.body_root.getChild("leg_fl");
		this.leg_fl_lower = this.leg_fl.getChild("leg_fl_lower");
		this.leg_fl_foot = this.leg_fl_lower.getChild("leg_fl_foot");
		this.leg_fr = this.body_root.getChild("leg_fr");
		this.leg_fr_lower = this.leg_fr.getChild("leg_fr_lower");
		this.leg_fr_foot = this.leg_fr_lower.getChild("leg_fr_foot");
		this.leg_bl = this.body_root.getChild("leg_bl");
		this.leg_bl_lower = this.leg_bl.getChild("leg_bl_lower");
		this.leg_bl_foot = this.leg_bl_lower.getChild("leg_bl_foot");
		this.leg_br = this.body_root.getChild("leg_br");
		this.leg_br_lower = this.leg_br.getChild("leg_br_lower");
		this.leg_br_foot = this.leg_br_lower.getChild("leg_br_foot");

		this.idleAnimation = MossCoreIronrootGolemAnimations.IDLE.bake(modelRoot);
		this.walkAnimation = MossCoreIronrootGolemAnimations.WALK.bake(modelRoot);
		this.attackAnimation = MossCoreIronrootGolemAnimations.ATTACK.bake(modelRoot);
		this.core_pulseAnimation = MossCoreIronrootGolemAnimations.CORE_PULSE.bake(modelRoot);
		this.stomp_slamAnimation = MossCoreIronrootGolemAnimations.STOMP_SLAM.bake(modelRoot);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition body_root = root.addOrReplaceChild("body_root", CubeListBuilder.create(), PartPose.offset(0.0F, -12.0F, 0.0F));

		PartDefinition chest_frame = body_root.addOrReplaceChild("chest_frame", CubeListBuilder.create().texOffs(35, 1).addBox(-6.0F, -7.0F, -6.0F, 12.0F, 3.0F, 11.0F, new CubeDeformation(0.0F))
				.texOffs(83, 15).addBox(-5.0F, 4.0F, -5.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.0F))
				.texOffs(33, 39).addBox(-3.0F, 5.5F, -4.0F, 6.0F, 2.0F, 8.0F, new CubeDeformation(-0.02F))
				.texOffs(115, 1).addBox(-6.0F, -4.0F, -6.0F, 2.0F, 8.0F, 3.0F, new CubeDeformation(0.0F))
				.texOffs(21, 16).addBox(4.0F, -4.0F, -6.0F, 2.0F, 8.0F, 3.0F, new CubeDeformation(0.0F))
				.texOffs(119, 27).addBox(-6.0F, -4.0F, 3.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(71, 28).addBox(4.0F, -4.0F, 3.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(33, 49).addBox(-4.0F, -4.0F, 4.0F, 8.0F, 8.0F, 2.0F, new CubeDeformation(-0.02F))
				.texOffs(35, 15).addBox(-7.0F, -9.5F, -5.5F, 14.0F, 3.0F, 10.0F, new CubeDeformation(0.04F))
				.texOffs(1, 59).addBox(-5.0F, -11.0F, -3.5F, 10.0F, 2.0F, 7.0F, new CubeDeformation(0.02F))
				.texOffs(35, 68).addBox(-1.0F, -4.3F, -1.5F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.03F))
				.texOffs(35, 72).addBox(-1.0F, 2.5F, -1.5F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.03F)), PartPose.offset(0.0F, -2.0F, -3.5F));

		PartDefinition jade_core = chest_frame.addOrReplaceChild("jade_core", CubeListBuilder.create().texOffs(91, 59).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
				.texOffs(53, 49).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F))
				.texOffs(35, 59).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.03F))
				.texOffs(1, 68).addBox(-3.0F, -1.5F, -1.5F, 6.0F, 3.0F, 3.0F, new CubeDeformation(0.02F)), PartPose.offset(0.0F, 0.4F, -0.5F));

		PartDefinition neck_joint = chest_frame.addOrReplaceChild("neck_joint", CubeListBuilder.create().texOffs(19, 68).addBox(-3.0F, -2.2F, -1.2F, 6.0F, 4.0F, 2.0F, new CubeDeformation(-0.06F)), PartPose.offset(0.0F, -5.0F, -5.5F));

		PartDefinition head_block = neck_joint.addOrReplaceChild("head_block", CubeListBuilder.create().texOffs(81, 1).addBox(-5.0F, -3.7F, -5.7F, 10.0F, 7.0F, 7.0F, new CubeDeformation(0.0F))
				.texOffs(101, 73).addBox(-5.0F, -3.0F, -6.5F, 10.0F, 2.0F, 2.0F, new CubeDeformation(0.04F))
				.texOffs(101, 67).addBox(-4.0F, -4.5F, -4.7F, 8.0F, 1.0F, 5.0F, new CubeDeformation(0.04F)), PartPose.offset(0.0F, -0.5F, -0.5F));

		PartDefinition hind_body = body_root.addOrReplaceChild("hind_body", CubeListBuilder.create().texOffs(1, 1).addBox(-4.5F, -3.5F, 0.0F, 9.0F, 7.0F, 8.0F, new CubeDeformation(-0.04F))
				.texOffs(17, 28).addBox(-5.5F, -6.0F, 0.0F, 11.0F, 3.0F, 8.0F, new CubeDeformation(0.04F))
				.texOffs(1, 50).addBox(-3.5F, 3.0F, 1.5F, 7.0F, 2.0F, 6.0F, new CubeDeformation(-0.06F)), PartPose.offset(0.0F, -2.0F, 1.5F));

		PartDefinition tail_stump = hind_body.addOrReplaceChild("tail_stump", CubeListBuilder.create().texOffs(47, 67).addBox(-2.5F, -2.0F, -0.5F, 5.0F, 4.0F, 4.0F, new CubeDeformation(-0.05F)), PartPose.offsetAndRotation(0.0F, -0.5F, 8.0F, 0.2443F, 0.0F, 0.0F));

		PartDefinition moss_vine_l = hind_body.addOrReplaceChild("moss_vine_l", CubeListBuilder.create().texOffs(113, 39).addBox(-0.9F, 0.0F, -2.5F, 1.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.5F, -3.5F, 4.0F, 0.0F, 0.0F, -0.0698F));

		PartDefinition moss_vine_r = hind_body.addOrReplaceChild("moss_vine_r", CubeListBuilder.create().texOffs(1, 40).addBox(-0.1F, 0.0F, -2.5F, 1.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.5F, -3.5F, 4.0F, 0.0F, 0.0F, 0.0698F));

		PartDefinition leg_fl = body_root.addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(105, 49).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.06F))
				.texOffs(103, 27).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-8.4F, -4.5F, -8.8F));

		PartDefinition leg_fl_lower = leg_fl.addOrReplaceChild("leg_fl_lower", CubeListBuilder.create().texOffs(1, 16).addBox(-2.5F, -0.3F, -2.5F, 5.0F, 7.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 7.0F, 0.0F));

		PartDefinition leg_fl_foot = leg_fl_lower.addOrReplaceChild("leg_fl_foot", CubeListBuilder.create().texOffs(61, 39).addBox(-3.0F, -0.2F, -3.5F, 6.0F, 3.0F, 7.0F, new CubeDeformation(0.0F))
				.texOffs(1, 74).addBox(-2.0F, 0.8F, -5.5F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 6.7F, 0.0F));

		PartDefinition leg_fr = body_root.addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(105, 58).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.06F))
				.texOffs(1, 28).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(8.4F, -4.5F, -8.8F));

		PartDefinition leg_fr_lower = leg_fr.addOrReplaceChild("leg_fr_lower", CubeListBuilder.create().texOffs(83, 27).addBox(-2.5F, -0.3F, -2.5F, 5.0F, 7.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 7.0F, 0.0F));

		PartDefinition leg_fr_foot = leg_fr_lower.addOrReplaceChild("leg_fr_foot", CubeListBuilder.create().texOffs(87, 39).addBox(-3.0F, -0.2F, -3.5F, 6.0F, 3.0F, 7.0F, new CubeDeformation(0.0F))
				.texOffs(13, 74).addBox(-2.0F, 0.8F, -5.5F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 6.7F, 0.0F));

		PartDefinition leg_bl = body_root.addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(65, 67).addBox(-2.0F, -1.5F, -2.5F, 4.0F, 3.0F, 5.0F, new CubeDeformation(0.05F))
				.texOffs(55, 28).addBox(-2.0F, -0.3F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-6.2F, -2.5F, 6.4F));

		PartDefinition leg_bl_lower = leg_bl.addOrReplaceChild("leg_bl_lower", CubeListBuilder.create().texOffs(73, 49).addBox(-2.0F, -0.2F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(-0.03F)), PartPose.offset(0.0F, 6.7F, 0.0F));

		PartDefinition leg_bl_foot = leg_bl_lower.addOrReplaceChild("leg_bl_foot", CubeListBuilder.create().texOffs(47, 59).addBox(-2.5F, 0.0F, -3.5F, 5.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 5.8F, 0.0F));

		PartDefinition leg_br = body_root.addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(83, 67).addBox(-2.0F, -1.5F, -2.5F, 4.0F, 3.0F, 5.0F, new CubeDeformation(0.05F))
				.texOffs(17, 39).addBox(-2.0F, -0.3F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(6.2F, -2.5F, 6.4F));

		PartDefinition leg_br_lower = leg_br.addOrReplaceChild("leg_br_lower", CubeListBuilder.create().texOffs(89, 49).addBox(-2.0F, -0.2F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(-0.03F)), PartPose.offset(0.0F, 6.7F, 0.0F));

		PartDefinition leg_br_foot = leg_br_lower.addOrReplaceChild("leg_br_foot", CubeListBuilder.create().texOffs(69, 59).addBox(-2.5F, 0.0F, -3.5F, 5.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 5.8F, 0.0F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	@Override
	public void setupAnim(MossCoreIronrootGolemRenderState state) {
		super.setupAnim(state);
		if (state.stompSlamAnimationState.isStarted()) {
			this.stomp_slamAnimation.apply(state.stompSlamAnimationState, state.ageInTicks);
		} else if (state.walkAnimationState.isStarted()) {
			this.walkAnimation.apply(state.walkAnimationState, state.ageInTicks, 1.05F);
		} else {
			this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
		}

		if (state.corePulseAnimationState.isStarted()) {
			this.core_pulseAnimation.apply(state.corePulseAnimationState, state.ageInTicks);
		}
		if (state.attackAnimationState.isStarted()) {
			this.attackAnimation.apply(state.attackAnimationState, state.ageInTicks);
		}

		if (!state.stompSlamAnimationState.isStarted()) {
			float clampedYaw = Mth.clamp(state.yRot, -32.0F, 32.0F) * Mth.DEG_TO_RAD;
			float clampedPitch = Mth.clamp(state.xRot, -20.0F, 20.0F) * Mth.DEG_TO_RAD;
			this.neck_joint.yRot += clampedYaw * 0.25F;
			this.head_block.yRot += clampedYaw * 0.55F;
			this.head_block.xRot += clampedPitch * 0.50F;
		}
	}
}
