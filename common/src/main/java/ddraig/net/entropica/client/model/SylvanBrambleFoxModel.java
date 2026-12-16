package ddraig.net.entropica.client.model;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.sylvan_bramble_fox.SylvanBrambleFoxRenderState;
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
 * M1 — Sylvan Bramble-Fox ({@code entropica:sylvan_bramble_fox}, Canonical Fauna 29).
 * Exact 1-to-1 conversion of all 42 cubes, 24 bone groups, and 64x64 box-UVs from {@code sylvan_bramble_fox.bbmodel}.
 */
public class SylvanBrambleFoxModel extends EntityModel<SylvanBrambleFoxRenderState> {

	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
			ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sylvan_bramble_fox"), "main");
	public static final ModelLayerLocation MODEL_LOCATION = LAYER_LOCATION;

	private final ModelPart root;
	private final ModelPart body_root;
	private final ModelPart chest_group;
	private final ModelPart neck_group;
	private final ModelPart head_group;
	private final ModelPart snout_group;
	private final ModelPart ear_l_grp;
	private final ModelPart ear_r_grp;
	private final ModelPart leg_fl;
	private final ModelPart shin_fl;
	private final ModelPart paw_fl;
	private final ModelPart leg_fr;
	private final ModelPart shin_fr;
	private final ModelPart paw_fr;
	private final ModelPart pelvis_group;
	private final ModelPart tail_1_grp;
	private final ModelPart tail_2_grp;
	private final ModelPart tail_3_grp;
	private final ModelPart leg_bl;
	private final ModelPart shin_bl;
	private final ModelPart paw_bl;
	private final ModelPart leg_br;
	private final ModelPart shin_br;
	private final ModelPart paw_br;

	private final KeyframeAnimation idleAnimation;
	private final KeyframeAnimation walkAnimation;
	private final KeyframeAnimation runAnimation;
	private final KeyframeAnimation attackAnimation;
	private final KeyframeAnimation dodgeAnimation;

	public SylvanBrambleFoxModel(ModelPart modelRoot) {
		super(modelRoot);
		this.root = modelRoot.getChild("root");
		this.body_root = this.root.getChild("body_root");
		this.chest_group = this.body_root.getChild("chest_group");
		this.neck_group = this.chest_group.getChild("neck_group");
		this.head_group = this.neck_group.getChild("head_group");
		this.snout_group = this.head_group.getChild("snout_group");
		this.ear_l_grp = this.head_group.getChild("ear_l_grp");
		this.ear_r_grp = this.head_group.getChild("ear_r_grp");
		this.leg_fl = this.chest_group.getChild("leg_fl");
		this.shin_fl = this.leg_fl.getChild("shin_fl");
		this.paw_fl = this.shin_fl.getChild("paw_fl");
		this.leg_fr = this.chest_group.getChild("leg_fr");
		this.shin_fr = this.leg_fr.getChild("shin_fr");
		this.paw_fr = this.shin_fr.getChild("paw_fr");
		this.pelvis_group = this.body_root.getChild("pelvis_group");
		this.tail_1_grp = this.pelvis_group.getChild("tail_1_grp");
		this.tail_2_grp = this.tail_1_grp.getChild("tail_2_grp");
		this.tail_3_grp = this.tail_2_grp.getChild("tail_3_grp");
		this.leg_bl = this.pelvis_group.getChild("leg_bl");
		this.shin_bl = this.leg_bl.getChild("shin_bl");
		this.paw_bl = this.shin_bl.getChild("paw_bl");
		this.leg_br = this.pelvis_group.getChild("leg_br");
		this.shin_br = this.leg_br.getChild("shin_br");
		this.paw_br = this.shin_br.getChild("paw_br");

		this.idleAnimation = SylvanBrambleFoxAnimations.IDLE.bake(modelRoot);
		this.walkAnimation = SylvanBrambleFoxAnimations.WALK.bake(modelRoot);
		this.runAnimation = SylvanBrambleFoxAnimations.RUN.bake(modelRoot);
		this.attackAnimation = SylvanBrambleFoxAnimations.ATTACK.bake(modelRoot);
		this.dodgeAnimation = SylvanBrambleFoxAnimations.DODGE.bake(modelRoot);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition body_root = root.addOrReplaceChild("body_root", CubeListBuilder.create(), PartPose.offset(0.0F, -11.5F, 0.0F));

		PartDefinition chest_group = body_root.addOrReplaceChild("chest_group", CubeListBuilder.create().texOffs(0, 17).addBox(-4.0F, -3.5F, -8.5F, 8.0F, 7.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -0.5F));
		chest_group.addOrReplaceChild("thorn_d1_r1", CubeListBuilder.create().texOffs(60, 12).addBox(-0.5F, -4.7F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -3.0F, -6.6F, 0.1396F, 0.0F, 0.0F));
		chest_group.addOrReplaceChild("thorn_d2_r1", CubeListBuilder.create().texOffs(58, 19).addBox(-0.5F, -3.7F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.8F, -3.0F, -4.0F, -0.0698F, 0.0F, -0.1396F));
		chest_group.addOrReplaceChild("thorn_d3_r1", CubeListBuilder.create().texOffs(56, 12).addBox(-0.5F, -5.7F, -0.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -3.0F, -1.4F, -0.1396F, 0.0F, 0.0524F));
		chest_group.addOrReplaceChild("thorn_ul_1_r1", CubeListBuilder.create().texOffs(60, 12).addBox(-0.5F, -4.6F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.3F, -2.7F, -6.2F, 0.1047F, 0.0F, -0.6283F));
		chest_group.addOrReplaceChild("thorn_ur_1_r1", CubeListBuilder.create().texOffs(60, 12).mirror().addBox(-0.5F, -4.6F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(3.3F, -2.7F, -6.2F, 0.1047F, 0.0F, 0.6283F));
		chest_group.addOrReplaceChild("thorn_hl_1_r1", CubeListBuilder.create().texOffs(58, 19).addBox(-0.5F, -3.6F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.5F, -0.1F, -5.6F, -0.1047F, 0.0F, -1.3265F));
		chest_group.addOrReplaceChild("thorn_hr_1_r1", CubeListBuilder.create().texOffs(58, 19).mirror().addBox(-0.5F, -3.6F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(3.5F, -0.1F, -5.6F, -0.1047F, 0.0F, 1.3265F));
		chest_group.addOrReplaceChild("thorn_ml_2_r1", CubeListBuilder.create().texOffs(60, 12).addBox(-0.5F, -4.6F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.4F, -2.1F, -1.0F, -0.2094F, 0.0F, -0.9774F));
		chest_group.addOrReplaceChild("thorn_mr_2_r1", CubeListBuilder.create().texOffs(60, 12).mirror().addBox(-0.5F, -4.6F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(3.4F, -2.1F, -1.0F, -0.2094F, 0.0F, 0.9774F));

		PartDefinition neck_group = chest_group.addOrReplaceChild("neck_group", CubeListBuilder.create(), PartPose.offset(0.0F, -0.3F, -8.0F));
		neck_group.addOrReplaceChild("neck_beam_r1", CubeListBuilder.create().texOffs(34, 19).addBox(-3.0F, -2.4F, -4.7F, 6.0F, 5.0F, 6.0F, new CubeDeformation(-0.08F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.4887F, 0.0F, 0.0F));

		PartDefinition head_group = neck_group.addOrReplaceChild("head_group", CubeListBuilder.create().texOffs(36, 0).addBox(-4.0F, -4.0F, -5.4F, 8.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -1.7F, -2.3F));

		PartDefinition snout_group = head_group.addOrReplaceChild("snout_group", CubeListBuilder.create().texOffs(0, 42).addBox(-2.0F, -1.0F, -3.6F, 4.0F, 2.0F, 4.0F, new CubeDeformation(-0.08F)), PartPose.offset(0.0F, 1.0F, -5.4F));

		PartDefinition ear_l_grp = head_group.addOrReplaceChild("ear_l_grp", CubeListBuilder.create().texOffs(36, 12).addBox(-1.0F, -2.9F, -0.5F, 2.0F, 3.0F, 1.0F, new CubeDeformation(-0.08F))
				.texOffs(42, 12).addBox(-0.5F, -3.7F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.16F)), PartPose.offset(-3.0F, -3.8F, -1.8F));

		PartDefinition ear_r_grp = head_group.addOrReplaceChild("ear_r_grp", CubeListBuilder.create().texOffs(36, 12).mirror().addBox(-1.0F, -2.9F, -0.5F, 2.0F, 3.0F, 1.0F, new CubeDeformation(-0.08F)).mirror(false)
				.texOffs(42, 12).mirror().addBox(-0.5F, -3.7F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.16F)).mirror(false), PartPose.offset(3.0F, -3.8F, -1.8F));

		PartDefinition leg_fl = chest_group.addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(16, 42).addBox(-1.5F, -0.8F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(-0.08F)), PartPose.offset(-2.5F, 3.3F, -5.3F));

		PartDefinition shin_fl = leg_fl.addOrReplaceChild("shin_fl", CubeListBuilder.create().texOffs(40, 42).addBox(-1.5F, -0.3F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(-0.2F)), PartPose.offset(0.0F, 3.8F, 0.0F));

		PartDefinition paw_fl = shin_fl.addOrReplaceChild("paw_fl", CubeListBuilder.create().texOffs(0, 50).addBox(-1.5F, -0.06F, -2.3F, 3.0F, 1.0F, 4.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 3.4F, 0.0F));

		PartDefinition leg_fr = chest_group.addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(16, 42).mirror().addBox(-1.5F, -0.8F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(-0.08F)).mirror(false), PartPose.offset(2.5F, 3.3F, -5.3F));

		PartDefinition shin_fr = leg_fr.addOrReplaceChild("shin_fr", CubeListBuilder.create().texOffs(40, 42).mirror().addBox(-1.5F, -0.3F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(-0.2F)).mirror(false), PartPose.offset(0.0F, 3.8F, 0.0F));

		PartDefinition paw_fr = shin_fr.addOrReplaceChild("paw_fr", CubeListBuilder.create().texOffs(0, 50).mirror().addBox(-1.5F, -0.06F, -2.3F, 3.0F, 1.0F, 4.0F, new CubeDeformation(0.06F)).mirror(false), PartPose.offset(0.0F, 3.4F, 0.0F));

		PartDefinition pelvis_group = body_root.addOrReplaceChild("pelvis_group", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -3.5F, -1.5F, 8.0F, 7.0F, 10.0F, new CubeDeformation(-0.08F)), PartPose.offset(0.0F, 0.0F, 0.5F));
		pelvis_group.addOrReplaceChild("thorn_d4_r1", CubeListBuilder.create().texOffs(60, 12).addBox(-0.5F, -4.7F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.7F, -3.0F, 0.4F, -0.2443F, 0.0F, -0.1222F));
		pelvis_group.addOrReplaceChild("thorn_d5_r1", CubeListBuilder.create().texOffs(60, 12).addBox(-0.5F, -4.7F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.1F, -3.0F, 3.2F, -0.384F, 0.0F, 0.1047F));
		pelvis_group.addOrReplaceChild("thorn_d6_r1", CubeListBuilder.create().texOffs(60, 12).addBox(-0.5F, -4.7F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.6F, -3.0F, 5.8F, -0.5236F, 0.0F, -0.0698F));
		pelvis_group.addOrReplaceChild("thorn_pl_3_r1", CubeListBuilder.create().texOffs(58, 19).addBox(-0.5F, -3.6F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.4F, -2.1F, 3.6F, -0.3491F, 0.0F, -0.9076F));
		pelvis_group.addOrReplaceChild("thorn_pr_3_r1", CubeListBuilder.create().texOffs(58, 19).mirror().addBox(-0.5F, -3.6F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(3.4F, -2.1F, 3.6F, -0.3491F, 0.0F, 0.9076F));

		PartDefinition tail_1_grp = pelvis_group.addOrReplaceChild("tail_1_grp", CubeListBuilder.create().texOffs(0, 33).addBox(-2.0F, -1.8F, -0.4F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.7F, 7.9F, -0.384F, 0.0F, 0.0F));
		tail_1_grp.addOrReplaceChild("tail_thorn_1_r1", CubeListBuilder.create().texOffs(58, 19).addBox(-0.5F, -3.7F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.4F, 2.3F, 0.0698F, 0.0F, 0.0F));
		tail_1_grp.addOrReplaceChild("tail_thorn_1b_r1", CubeListBuilder.create().texOffs(58, 24).addBox(-0.5F, -2.7F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.1F, -1.2F, 3.4F, -0.0349F, 0.0F, -0.4538F));

		PartDefinition tail_2_grp = tail_1_grp.addOrReplaceChild("tail_2_grp", CubeListBuilder.create().texOffs(18, 33).addBox(-2.0F, -2.0F, -0.2F, 4.0F, 4.0F, 5.0F, new CubeDeformation(-0.08F)), PartPose.offsetAndRotation(0.0F, 0.2F, 4.0F, -0.0349F, 0.0F, 0.0F));
		tail_2_grp.addOrReplaceChild("tail_thorn_2_r1", CubeListBuilder.create().texOffs(58, 19).addBox(-0.5F, -3.7F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.5F, 2.1F, 0.0F, 0.0F, 0.0698F));

		PartDefinition tail_3_grp = tail_2_grp.addOrReplaceChild("tail_3_grp", CubeListBuilder.create().texOffs(36, 33).addBox(-2.0F, -2.0F, -0.2F, 4.0F, 4.0F, 5.0F, new CubeDeformation(-0.16F)), PartPose.offsetAndRotation(0.0F, 0.0F, 4.2F, -0.0349F, 0.0F, 0.0F));
		tail_3_grp.addOrReplaceChild("tail_thorn_3_r1", CubeListBuilder.create().texOffs(60, 12).addBox(-0.5F, -4.7F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.4F, 1.4F, -0.0349F, 0.0F, 0.0F));

		PartDefinition leg_bl = pelvis_group.addOrReplaceChild("leg_bl", CubeListBuilder.create(), PartPose.offset(-2.5F, 3.05F, 4.5F));
		leg_bl.addOrReplaceChild("leg_bl_thigh_r1", CubeListBuilder.create().texOffs(28, 42).addBox(-1.5F, -0.3F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(-0.16F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2793F, 0.0F, 0.0F));

		PartDefinition shin_bl = leg_bl.addOrReplaceChild("shin_bl", CubeListBuilder.create().texOffs(40, 42).addBox(-1.5F, -0.45F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(-0.24F)), PartPose.offset(0.0F, 4.05F, 1.25F));

		PartDefinition paw_bl = shin_bl.addOrReplaceChild("paw_bl", CubeListBuilder.create().texOffs(0, 50).addBox(-1.5F, -0.06F, -2.3F, 3.0F, 1.0F, 4.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 3.4F, 0.0F));

		PartDefinition leg_br = pelvis_group.addOrReplaceChild("leg_br", CubeListBuilder.create(), PartPose.offset(2.5F, 3.05F, 4.5F));
		leg_br.addOrReplaceChild("leg_br_thigh_r1", CubeListBuilder.create().texOffs(28, 42).mirror().addBox(-1.5F, -0.3F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(-0.16F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2793F, 0.0F, 0.0F));

		PartDefinition shin_br = leg_br.addOrReplaceChild("shin_br", CubeListBuilder.create().texOffs(40, 42).mirror().addBox(-1.5F, -0.45F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(-0.24F)).mirror(false), PartPose.offset(0.0F, 4.05F, 1.25F));

		PartDefinition paw_br = shin_br.addOrReplaceChild("paw_br", CubeListBuilder.create().texOffs(0, 50).mirror().addBox(-1.5F, -0.06F, -2.3F, 3.0F, 1.0F, 4.0F, new CubeDeformation(0.06F)).mirror(false), PartPose.offset(0.0F, 3.4F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void setupAnim(SylvanBrambleFoxRenderState state) {
		super.setupAnim(state);
		if (state.dodgeAnimationState.isStarted()) {
			this.dodgeAnimation.apply(state.dodgeAnimationState, state.ageInTicks);
		} else if (state.isRunning && state.runAnimationState.isStarted()) {
			this.runAnimation.apply(state.runAnimationState, state.ageInTicks, 1.15F);
		} else if (state.walkAnimationState.isStarted()) {
			this.walkAnimation.apply(state.walkAnimationState, state.ageInTicks, 1.10F);
		} else {
			this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
		}

		if (state.attackAnimationState.isStarted()) {
			this.attackAnimation.apply(state.attackAnimationState, state.ageInTicks);
		}

		if (!state.dodgeAnimationState.isStarted()) {
			float clampedYaw = Mth.clamp(state.yRot, -42.0F, 42.0F) * Mth.DEG_TO_RAD;
			float clampedPitch = Mth.clamp(state.xRot, -25.0F, 25.0F) * Mth.DEG_TO_RAD;
			this.neck_group.yRot += clampedYaw * 0.30F;
			this.head_group.yRot += clampedYaw * 0.65F;
			this.head_group.xRot += clampedPitch * 0.60F;
		}
	}
}
