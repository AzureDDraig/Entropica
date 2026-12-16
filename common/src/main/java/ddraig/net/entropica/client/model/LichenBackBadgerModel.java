package ddraig.net.entropica.client.model;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.lichen_back_badger.LichenBackBadgerRenderState;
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
 * M3 — Lichen-Back Badger ({@code entropica:lichen_back_badger}, Canonical Fauna 28).
 * Exact 1-to-1 conversion of all 26 cubes, 24 bone groups, and 64x64 box-UVs from {@code lichen_back_badger.bbmodel}.
 */
public class LichenBackBadgerModel extends EntityModel<LichenBackBadgerRenderState> {

	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
			ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "lichen_back_badger"), "main");
	public static final ModelLayerLocation MODEL_LOCATION = LAYER_LOCATION;

	private final ModelPart root;
	private final ModelPart body_root;
	private final ModelPart mid_body_group;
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
	private final ModelPart leg_bl;
	private final ModelPart shin_bl;
	private final ModelPart paw_bl;
	private final ModelPart leg_br;
	private final ModelPart shin_br;
	private final ModelPart paw_br;

	private final KeyframeAnimation idleAnimation;
	private final KeyframeAnimation walkAnimation;
	private final KeyframeAnimation attackAnimation;
	private final KeyframeAnimation dig_inAnimation;
	private final KeyframeAnimation dig_holdAnimation;
	private final KeyframeAnimation dig_outAnimation;

	public LichenBackBadgerModel(ModelPart modelRoot) {
		super(modelRoot);
		this.root = modelRoot.getChild("root");
		this.body_root = this.root.getChild("body_root");
		this.mid_body_group = this.body_root.getChild("mid_body_group");
		this.chest_group = this.mid_body_group.getChild("chest_group");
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
		this.pelvis_group = this.mid_body_group.getChild("pelvis_group");
		this.tail_1_grp = this.pelvis_group.getChild("tail_1_grp");
		this.tail_2_grp = this.tail_1_grp.getChild("tail_2_grp");
		this.leg_bl = this.pelvis_group.getChild("leg_bl");
		this.shin_bl = this.leg_bl.getChild("shin_bl");
		this.paw_bl = this.shin_bl.getChild("paw_bl");
		this.leg_br = this.pelvis_group.getChild("leg_br");
		this.shin_br = this.leg_br.getChild("shin_br");
		this.paw_br = this.shin_br.getChild("paw_br");

		this.idleAnimation = LichenBackBadgerAnimations.IDLE.bake(modelRoot);
		this.walkAnimation = LichenBackBadgerAnimations.WALK.bake(modelRoot);
		this.attackAnimation = LichenBackBadgerAnimations.ATTACK.bake(modelRoot);
		this.dig_inAnimation = LichenBackBadgerAnimations.DIG_IN.bake(modelRoot);
		this.dig_holdAnimation = LichenBackBadgerAnimations.DIG_HOLD.bake(modelRoot);
		this.dig_outAnimation = LichenBackBadgerAnimations.DIG_OUT.bake(modelRoot);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition body_root = root.addOrReplaceChild("body_root", CubeListBuilder.create(), PartPose.offset(0.0F, -8.5F, 0.0F));

		PartDefinition mid_body_group = body_root.addOrReplaceChild("mid_body_group", CubeListBuilder.create().texOffs(0, 16).addBox(-6.0F, -4.0F, -4.0F, 12.0F, 8.0F, 8.0F, new CubeDeformation(-0.08F))
				.texOffs(0, 32).addBox(-5.0F, -5.0F, -4.0F, 10.0F, 2.0F, 8.0F, new CubeDeformation(-0.15F)), PartPose.offset(0.0F, -0.5F, 0.0F));

		PartDefinition chest_group = mid_body_group.addOrReplaceChild("chest_group", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -4.0F, -7.5F, 12.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
				.texOffs(0, 42).addBox(-5.0F, -5.0F, -6.5F, 10.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -3.5F));

		PartDefinition neck_group = chest_group.addOrReplaceChild("neck_group", CubeListBuilder.create().texOffs(40, 16).addBox(-4.0F, -0.8F, -1.5F, 8.0F, 4.0F, 2.0F, new CubeDeformation(-0.12F)), PartPose.offset(0.0F, -0.2F, -7.5F));

		PartDefinition head_group = neck_group.addOrReplaceChild("head_group", CubeListBuilder.create().texOffs(36, 32).addBox(-4.0F, -2.5F, -5.8F, 8.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -0.1F, -0.2F));

		PartDefinition snout_group = head_group.addOrReplaceChild("snout_group", CubeListBuilder.create().texOffs(36, 43).addBox(-2.0F, -1.55F, -2.8F, 4.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.9F, -5.8F));

		PartDefinition ear_l_grp = head_group.addOrReplaceChild("ear_l_grp", CubeListBuilder.create().texOffs(56, 8).addBox(-1.0F, -2.3F, -0.5F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.5F, -2.2F, -1.8F));

		PartDefinition ear_r_grp = head_group.addOrReplaceChild("ear_r_grp", CubeListBuilder.create().texOffs(56, 8).mirror().addBox(-1.0F, -2.3F, -0.5F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(3.5F, -2.2F, -1.8F));

		PartDefinition leg_fl = chest_group.addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(0, 50).addBox(-2.4F, -2.1F, -2.5F, 4.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.8F, 0.5F, -4.6F));

		PartDefinition shin_fl = leg_fl.addOrReplaceChild("shin_fl", CubeListBuilder.create().texOffs(40, 8).addBox(-2.0F, -0.2F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.3F, 3.7F, 0.3F));

		PartDefinition paw_fl = shin_fl.addOrReplaceChild("paw_fl", CubeListBuilder.create().texOffs(40, 22).addBox(-2.0F, 0.02F, -3.0F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.08F)), PartPose.offset(0.0F, 3.7F, 0.0F));

		PartDefinition leg_fr = chest_group.addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(0, 50).mirror().addBox(-1.6F, -2.1F, -2.5F, 4.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(4.8F, 0.5F, -4.6F));

		PartDefinition shin_fr = leg_fr.addOrReplaceChild("shin_fr", CubeListBuilder.create().texOffs(40, 8).mirror().addBox(-2.0F, -0.2F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-0.3F, 3.7F, 0.3F));

		PartDefinition paw_fr = shin_fr.addOrReplaceChild("paw_fr", CubeListBuilder.create().texOffs(40, 22).mirror().addBox(-2.0F, 0.02F, -3.0F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.08F)).mirror(false), PartPose.offset(0.0F, 3.7F, 0.0F));

		PartDefinition pelvis_group = mid_body_group.addOrReplaceChild("pelvis_group", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-6.0F, -4.0F, -0.5F, 12.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(0, 42).mirror().addBox(-5.0F, -5.0F, -0.5F, 10.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(40, 0).addBox(-5.0F, -3.0F, 6.5F, 10.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 3.5F));

		PartDefinition tail_1_grp = pelvis_group.addOrReplaceChild("tail_1_grp", CubeListBuilder.create().texOffs(18, 50).addBox(-2.0F, -1.5F, -0.3F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -0.8F, 7.7F, -0.4887F, 0.0F, 0.0F));

		PartDefinition tail_2_grp = tail_1_grp.addOrReplaceChild("tail_2_grp", CubeListBuilder.create().texOffs(18, 57).addBox(-2.0F, -1.0F, -0.4F, 4.0F, 2.0F, 4.0F, new CubeDeformation(-0.12F)), PartPose.offsetAndRotation(0.0F, 0.0F, 3.3F, -0.0698F, 0.0F, 0.0F));

		PartDefinition leg_bl = pelvis_group.addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(0, 50).addBox(-2.4F, -2.1F, -2.5F, 4.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.8F, 0.5F, 4.4F));

		PartDefinition shin_bl = leg_bl.addOrReplaceChild("shin_bl", CubeListBuilder.create().texOffs(40, 8).addBox(-2.0F, -0.2F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.3F, 3.7F, 0.3F));

		PartDefinition paw_bl = shin_bl.addOrReplaceChild("paw_bl", CubeListBuilder.create().texOffs(40, 22).addBox(-2.0F, 0.02F, -3.0F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.08F)), PartPose.offset(0.0F, 3.7F, 0.0F));

		PartDefinition leg_br = pelvis_group.addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(0, 50).mirror().addBox(-1.6F, -2.1F, -2.5F, 4.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(4.8F, 0.5F, 4.4F));

		PartDefinition shin_br = leg_br.addOrReplaceChild("shin_br", CubeListBuilder.create().texOffs(40, 8).mirror().addBox(-2.0F, -0.2F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-0.3F, 3.7F, 0.3F));

		PartDefinition paw_br = shin_br.addOrReplaceChild("paw_br", CubeListBuilder.create().texOffs(40, 22).mirror().addBox(-2.0F, 0.02F, -3.0F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.08F)).mirror(false), PartPose.offset(0.0F, 3.7F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void setupAnim(LichenBackBadgerRenderState state) {
		super.setupAnim(state);
		if (state.digInAnimationState.isStarted()) {
			this.dig_inAnimation.apply(state.digInAnimationState, state.ageInTicks);
		} else if (state.digHoldAnimationState.isStarted()) {
			this.dig_holdAnimation.apply(state.digHoldAnimationState, state.ageInTicks);
		} else if (state.digOutAnimationState.isStarted()) {
			this.dig_outAnimation.apply(state.digOutAnimationState, state.ageInTicks);
		} else if (state.walkAnimationState.isStarted()) {
			this.walkAnimation.apply(state.walkAnimationState, state.ageInTicks, 1.12F);
		} else {
			this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
		}

		if (state.attackAnimationState.isStarted()) {
			this.attackAnimation.apply(state.attackAnimationState, state.ageInTicks);
		}

		if (!state.digInAnimationState.isStarted() && !state.digHoldAnimationState.isStarted() && !state.digOutAnimationState.isStarted()) {
			float clampedYaw = Mth.clamp(state.yRot, -36.0F, 36.0F) * Mth.DEG_TO_RAD;
			float clampedPitch = Mth.clamp(state.xRot, -22.0F, 22.0F) * Mth.DEG_TO_RAD;
			this.neck_group.yRot += clampedYaw * 0.30F;
			this.head_group.yRot += clampedYaw * 0.60F;
			this.head_group.xRot += clampedPitch * 0.55F;
		}
	}
}
