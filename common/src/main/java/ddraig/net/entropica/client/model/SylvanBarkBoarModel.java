package ddraig.net.entropica.client.model;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.sylvan_bark_boar.SylvanBarkBoarRenderState;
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
 * M3 — Sylvan Bark-Boar ({@code entropica:sylvan_bark_boar}, Canonical Fauna 27).
 * Exact 1-to-1 conversion of all 44 cubes, 28 bone groups, and 64x64 box-UVs from {@code sylvan_bark_boar.bbmodel}.
 */
public class SylvanBarkBoarModel extends EntityModel<SylvanBarkBoarRenderState> {

	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
			ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sylvan_bark_boar"), "main");
	public static final ModelLayerLocation MODEL_LOCATION = LAYER_LOCATION;

	private final ModelPart root;
	private final ModelPart body_root;
	private final ModelPart torso;
	private final ModelPart frond_l;
	private final ModelPart frond_r;
	private final ModelPart sapling_1;
	private final ModelPart sapling_2;
	private final ModelPart sapling_3;
	private final ModelPart neck_group;
	private final ModelPart head_group;
	private final ModelPart ear_l_grp;
	private final ModelPart ear_r_grp;
	private final ModelPart snout_group;
	private final ModelPart tail_group;
	private final ModelPart leg_fl;
	private final ModelPart leg_fl_shin;
	private final ModelPart leg_fl_hoof;
	private final ModelPart leg_fr;
	private final ModelPart leg_fr_shin;
	private final ModelPart leg_fr_hoof;
	private final ModelPart leg_bl;
	private final ModelPart leg_bl_hock;
	private final ModelPart leg_bl_ankle;
	private final ModelPart leg_bl_hoof;
	private final ModelPart leg_br;
	private final ModelPart leg_br_hock;
	private final ModelPart leg_br_ankle;
	private final ModelPart leg_br_hoof;

	private final KeyframeAnimation idleAnimation;
	private final KeyframeAnimation walkAnimation;
	private final KeyframeAnimation chargeAnimation;
	private final KeyframeAnimation grazeAnimation;
	private final KeyframeAnimation attackAnimation;

	public SylvanBarkBoarModel(ModelPart modelRoot) {
		super(modelRoot);
		this.root = modelRoot.getChild("root");
		this.body_root = this.root.getChild("body_root");
		this.torso = this.body_root.getChild("torso");
		this.frond_l = this.torso.getChild("frond_l");
		this.frond_r = this.torso.getChild("frond_r");
		this.sapling_1 = this.torso.getChild("sapling_1");
		this.sapling_2 = this.torso.getChild("sapling_2");
		this.sapling_3 = this.torso.getChild("sapling_3");
		this.neck_group = this.torso.getChild("neck_group");
		this.head_group = this.neck_group.getChild("head_group");
		this.ear_l_grp = this.head_group.getChild("ear_l_grp");
		this.ear_r_grp = this.head_group.getChild("ear_r_grp");
		this.snout_group = this.head_group.getChild("snout_group");
		this.tail_group = this.torso.getChild("tail_group");
		this.leg_fl = this.body_root.getChild("leg_fl");
		this.leg_fl_shin = this.leg_fl.getChild("leg_fl_shin");
		this.leg_fl_hoof = this.leg_fl_shin.getChild("leg_fl_hoof");
		this.leg_fr = this.body_root.getChild("leg_fr");
		this.leg_fr_shin = this.leg_fr.getChild("leg_fr_shin");
		this.leg_fr_hoof = this.leg_fr_shin.getChild("leg_fr_hoof");
		this.leg_bl = this.body_root.getChild("leg_bl");
		this.leg_bl_hock = this.leg_bl.getChild("leg_bl_hock");
		this.leg_bl_ankle = this.leg_bl_hock.getChild("leg_bl_ankle");
		this.leg_bl_hoof = this.leg_bl_ankle.getChild("leg_bl_hoof");
		this.leg_br = this.body_root.getChild("leg_br");
		this.leg_br_hock = this.leg_br.getChild("leg_br_hock");
		this.leg_br_ankle = this.leg_br_hock.getChild("leg_br_ankle");
		this.leg_br_hoof = this.leg_br_ankle.getChild("leg_br_hoof");

		this.idleAnimation = SylvanBarkBoarAnimations.IDLE.bake(modelRoot);
		this.walkAnimation = SylvanBarkBoarAnimations.WALK.bake(modelRoot);
		this.chargeAnimation = SylvanBarkBoarAnimations.CHARGE.bake(modelRoot);
		this.grazeAnimation = SylvanBarkBoarAnimations.GRAZE.bake(modelRoot);
		this.attackAnimation = SylvanBarkBoarAnimations.ATTACK.bake(modelRoot);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition body_root = root.addOrReplaceChild("body_root", CubeListBuilder.create(), PartPose.offset(0.0F, -11.0F, 0.0F));

		PartDefinition torso = body_root.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -7.5F, -9.0F, 10.0F, 12.0F, 6.0F, new CubeDeformation(0.0F))
				.texOffs(32, 0).addBox(-5.0F, -6.5F, -3.0F, 10.0F, 11.0F, 6.0F, new CubeDeformation(0.0F))
				.texOffs(26, 17).addBox(-5.0F, -4.8F, 3.0F, 10.0F, 9.0F, 6.0F, new CubeDeformation(0.0F))
				.texOffs(0, 40).addBox(-4.0F, -9.5F, -9.0F, 8.0F, 2.0F, 6.0F, new CubeDeformation(0.0F))
				.texOffs(0, 40).mirror().addBox(-4.0F, -8.5F, -3.0F, 8.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(0, 40).addBox(-4.0F, -6.8F, 3.0F, 8.0F, 2.0F, 6.0F, new CubeDeformation(0.0F))
				.texOffs(36, 47).addBox(-5.7F, -7.8F, -7.8F, 1.0F, 5.0F, 4.0F, new CubeDeformation(0.02F))
				.texOffs(36, 47).mirror().addBox(4.7F, -7.8F, -7.8F, 1.0F, 5.0F, 4.0F, new CubeDeformation(0.02F)).mirror(false)
				.texOffs(36, 47).mirror().addBox(-5.7F, -6.8F, -2.5F, 1.0F, 5.0F, 4.0F, new CubeDeformation(0.01F)).mirror(false)
				.texOffs(36, 47).addBox(4.7F, -6.8F, -2.5F, 1.0F, 5.0F, 4.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition frond_l = torso.addOrReplaceChild("frond_l", CubeListBuilder.create().texOffs(26, 51).addBox(-0.5F, 0.0F, -1.5F, 1.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.2F, -6.8F, -6.5F, 0.0F, 0.0F, 0.4189F));

		PartDefinition frond_r = torso.addOrReplaceChild("frond_r", CubeListBuilder.create().texOffs(26, 51).mirror().addBox(-0.5F, 0.0F, -1.5F, 1.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(5.2F, -6.8F, -6.5F, 0.0F, 0.0F, -0.4189F));

		PartDefinition sapling_1 = torso.addOrReplaceChild("sapling_1", CubeListBuilder.create(), PartPose.offset(0.6F, -9.5F, -6.0F));
		sapling_1.addOrReplaceChild("sapling_1_a_r1", CubeListBuilder.create().texOffs(48, 32).addBox(-4.0F, -7.0F, 0.0F, 8.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 0.0F));
		sapling_1.addOrReplaceChild("sapling_1_b_r1", CubeListBuilder.create().texOffs(48, 32).mirror().addBox(-4.0F, -7.0F, 0.0F, 8.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));

		PartDefinition sapling_2 = torso.addOrReplaceChild("sapling_2", CubeListBuilder.create(), PartPose.offset(-1.0F, -8.5F, 0.2F));
		sapling_2.addOrReplaceChild("sapling_2_a_r1", CubeListBuilder.create().texOffs(26, 0).addBox(-3.0F, -6.0F, 0.0F, 6.0F, 6.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 0.0F));
		sapling_2.addOrReplaceChild("sapling_2_b_r1", CubeListBuilder.create().texOffs(26, 0).mirror().addBox(-3.0F, -6.0F, 0.0F, 6.0F, 6.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));

		PartDefinition sapling_3 = torso.addOrReplaceChild("sapling_3", CubeListBuilder.create(), PartPose.offset(0.4F, -6.8F, 6.0F));
		sapling_3.addOrReplaceChild("sapling_3_a_r1", CubeListBuilder.create().texOffs(52, 17).addBox(-3.0F, -5.0F, 0.0F, 6.0F, 5.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 0.0F));
		sapling_3.addOrReplaceChild("sapling_3_b_r1", CubeListBuilder.create().texOffs(52, 17).mirror().addBox(-3.0F, -5.0F, 0.0F, 6.0F, 5.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));

		PartDefinition neck_group = torso.addOrReplaceChild("neck_group", CubeListBuilder.create(), PartPose.offset(0.0F, -2.5F, -8.5F));

		PartDefinition head_group = neck_group.addOrReplaceChild("head_group", CubeListBuilder.create().texOffs(0, 26).addBox(-4.0F, -4.0F, -5.5F, 8.0F, 8.0F, 6.0F, new CubeDeformation(0.0F))
				.texOffs(12, 48).addBox(-1.0F, -5.3F, -4.2F, 2.0F, 2.0F, 5.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, -0.5F, 0.2443F, 0.0F, 0.0F));
		head_group.addOrReplaceChild("tusk_l_base_r1", CubeListBuilder.create().texOffs(22, 42).addBox(-1.7F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.5F, 2.85F, -7.2F, 0.0F, 0.2443F, 0.0F));
		head_group.addOrReplaceChild("tusk_l_tip_r1", CubeListBuilder.create().texOffs(34, 56).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.9F, 2.85F, -7.3F, -0.1396F, 0.2443F, -0.1047F));
		head_group.addOrReplaceChild("tusk_r_base_r1", CubeListBuilder.create().texOffs(22, 42).mirror().addBox(-0.3F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(2.5F, 2.85F, -7.2F, 0.0F, -0.2443F, 0.0F));
		head_group.addOrReplaceChild("tusk_r_tip_r1", CubeListBuilder.create().texOffs(34, 56).mirror().addBox(-1.0F, -3.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(3.9F, 2.85F, -7.3F, -0.1396F, -0.2443F, 0.1047F));

		PartDefinition ear_l_grp = head_group.addOrReplaceChild("ear_l_grp", CubeListBuilder.create().texOffs(56, 39).addBox(-1.5F, -3.0F, -0.5F, 3.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.4F, -3.3F, -2.2F, -0.1047F, 0.0F, -0.4887F));

		PartDefinition ear_r_grp = head_group.addOrReplaceChild("ear_r_grp", CubeListBuilder.create().texOffs(56, 39).mirror().addBox(-1.5F, -3.0F, -0.5F, 3.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(3.4F, -3.3F, -2.2F, -0.1047F, 0.0F, 0.4887F));

		PartDefinition snout_group = head_group.addOrReplaceChild("snout_group", CubeListBuilder.create().texOffs(0, 18).addBox(-2.5F, -2.0F, -4.0F, 5.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(18, 18).addBox(-2.5F, -1.25F, -5.9F, 5.0F, 3.0F, 2.0F, new CubeDeformation(0.08F)), PartPose.offset(0.0F, 2.0F, -5.5F));

		PartDefinition tail_group = torso.addOrReplaceChild("tail_group", CubeListBuilder.create().texOffs(46, 49).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 5.0F, new CubeDeformation(0.0F))
				.texOffs(0, 54).addBox(-1.5F, -0.9F, 4.6F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.02F)), PartPose.offsetAndRotation(0.0F, -2.6F, 8.8F, -0.733F, 0.0F, 0.0F));

		PartDefinition leg_fl = body_root.addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(43, 39).addBox(-2.2F, -1.0F, -2.5F, 4.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.2F, 1.5F, -5.8F));

		PartDefinition leg_fl_shin = leg_fl.addOrReplaceChild("leg_fl_shin", CubeListBuilder.create().texOffs(28, 44).addBox(-1.5F, -0.3F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 4.0F, 0.0F));

		PartDefinition leg_fl_hoof = leg_fl_shin.addOrReplaceChild("leg_fl_hoof", CubeListBuilder.create().texOffs(12, 55).addBox(-1.5F, -0.18F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.08F)), PartPose.offset(0.0F, 3.6F, 0.0F));

		PartDefinition leg_fr = body_root.addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(43, 39).mirror().addBox(-1.8F, -1.0F, -2.5F, 4.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(4.2F, 1.5F, -5.8F));

		PartDefinition leg_fr_shin = leg_fr.addOrReplaceChild("leg_fr_shin", CubeListBuilder.create().texOffs(28, 44).mirror().addBox(-1.5F, -0.3F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 4.0F, 0.0F));

		PartDefinition leg_fr_hoof = leg_fr_shin.addOrReplaceChild("leg_fr_hoof", CubeListBuilder.create().texOffs(12, 55).mirror().addBox(-1.5F, -0.18F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.08F)).mirror(false), PartPose.offset(0.0F, 3.6F, 0.0F));

		PartDefinition leg_bl = body_root.addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(28, 32).addBox(-2.3F, -2.0F, -3.0F, 4.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.3F, 1.0F, 5.5F));

		PartDefinition leg_bl_hock = leg_bl.addOrReplaceChild("leg_bl_hock", CubeListBuilder.create(), PartPose.offset(0.0F, 3.5F, -0.5F));
		leg_bl_hock.addOrReplaceChild("leg_bl_hock_r1", CubeListBuilder.create().texOffs(28, 44).addBox(-1.5F, -0.5F, -1.4F, 3.0F, 4.0F, 3.0F, new CubeDeformation(-0.12F)), PartPose.offsetAndRotation(0.0F, -0.3F, 0.2F, 0.5585F, 0.0F, 0.0F));

		PartDefinition leg_bl_ankle = leg_bl_hock.addOrReplaceChild("leg_bl_ankle", CubeListBuilder.create().texOffs(0, 48).addBox(-1.5F, -0.6F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 2.3F, 2.1F));

		PartDefinition leg_bl_hoof = leg_bl_ankle.addOrReplaceChild("leg_bl_hoof", CubeListBuilder.create().texOffs(12, 55).addBox(-1.5F, -0.18F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.08F)), PartPose.offset(0.0F, 2.3F, 0.0F));

		PartDefinition leg_br = body_root.addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(28, 32).mirror().addBox(-1.7F, -2.0F, -3.0F, 4.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(4.3F, 1.0F, 5.5F));

		PartDefinition leg_br_hock = leg_br.addOrReplaceChild("leg_br_hock", CubeListBuilder.create(), PartPose.offset(0.0F, 3.5F, -0.5F));
		leg_br_hock.addOrReplaceChild("leg_br_hock_r1", CubeListBuilder.create().texOffs(28, 44).mirror().addBox(-1.5F, -0.5F, -1.4F, 3.0F, 4.0F, 3.0F, new CubeDeformation(-0.12F)).mirror(false), PartPose.offsetAndRotation(0.0F, -0.3F, 0.2F, 0.5585F, 0.0F, 0.0F));

		PartDefinition leg_br_ankle = leg_br_hock.addOrReplaceChild("leg_br_ankle", CubeListBuilder.create().texOffs(0, 48).mirror().addBox(-1.5F, -0.6F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 2.3F, 2.1F));

		PartDefinition leg_br_hoof = leg_br_ankle.addOrReplaceChild("leg_br_hoof", CubeListBuilder.create().texOffs(12, 55).mirror().addBox(-1.5F, -0.18F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.08F)).mirror(false), PartPose.offset(0.0F, 2.3F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void setupAnim(SylvanBarkBoarRenderState state) {
		super.setupAnim(state);
		this.sapling_1.visible = state.hasSaplings;
		this.sapling_2.visible = state.hasSaplings;
		this.sapling_3.visible = state.hasSaplings;

		if (state.grazeAnimationState.isStarted()) {
			this.grazeAnimation.apply(state.grazeAnimationState, state.ageInTicks);
		} else if (state.isCharging && state.chargeAnimationState.isStarted()) {
			this.chargeAnimation.apply(state.chargeAnimationState, state.ageInTicks);
		} else if (state.walkAnimationState.isStarted()) {
			this.walkAnimation.apply(state.walkAnimationState, state.ageInTicks, 1.10F);
		} else {
			this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
		}

		if (state.attackAnimationState.isStarted()) {
			this.attackAnimation.apply(state.attackAnimationState, state.ageInTicks);
		}

		if (!state.grazeAnimationState.isStarted()) {
			float clampedYaw = Mth.clamp(state.yRot, -36.0F, 36.0F) * Mth.DEG_TO_RAD;
			float clampedPitch = Mth.clamp(state.xRot, -22.0F, 22.0F) * Mth.DEG_TO_RAD;
			this.neck_group.yRot += clampedYaw * 0.30F;
			this.head_group.yRot += clampedYaw * 0.60F;
			this.head_group.xRot += clampedPitch * 0.55F;
		}
	}
}
