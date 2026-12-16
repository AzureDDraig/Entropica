package ddraig.net.entropica.client.model;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.silica_scarab.SilicaScarabRenderState;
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
 * M2 — Silica Scarab ({@code entropica:silica_scarab}, Canonical Fauna 38).
 * Exact 1-to-1 conversion of all 38 cubes, 29 bone groups, and 64x64 box-UVs from {@code silica_scarab.bbmodel}.
 */
public class SilicaScarabModel extends EntityModel<SilicaScarabRenderState> {

	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
			ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silica_scarab"), "main");
	public static final ModelLayerLocation MODEL_LOCATION = LAYER_LOCATION;

	private final ModelPart root;
	private final ModelPart body_root;
	private final ModelPart thorax_group;
	private final ModelPart head_group;
	private final ModelPart antenna_l_grp;
	private final ModelPart antenna_r_grp;
	private final ModelPart leg_fl_grp;
	private final ModelPart tibia_fl_grp;
	private final ModelPart tarsus_fl_grp;
	private final ModelPart leg_fr_grp;
	private final ModelPart tibia_fr_grp;
	private final ModelPart tarsus_fr_grp;
	private final ModelPart abdomen_group;
	private final ModelPart elytra_l_grp;
	private final ModelPart elytra_r_grp;
	private final ModelPart wing_l_grp;
	private final ModelPart wing_r_grp;
	private final ModelPart leg_ml_grp;
	private final ModelPart tibia_ml_grp;
	private final ModelPart tarsus_ml_grp;
	private final ModelPart leg_mr_grp;
	private final ModelPart tibia_mr_grp;
	private final ModelPart tarsus_mr_grp;
	private final ModelPart leg_bl_grp;
	private final ModelPart tibia_bl_grp;
	private final ModelPart tarsus_bl_grp;
	private final ModelPart leg_br_grp;
	private final ModelPart tibia_br_grp;
	private final ModelPart tarsus_br_grp;

	private final KeyframeAnimation idleAnimation;
	private final KeyframeAnimation walkAnimation;
	private final KeyframeAnimation baskAnimation;
	private final KeyframeAnimation attackAnimation;

	public SilicaScarabModel(ModelPart modelRoot) {
		super(modelRoot);
		this.root = modelRoot.getChild("root");
		this.body_root = this.root.getChild("body_root");
		this.thorax_group = this.body_root.getChild("thorax_group");
		this.head_group = this.thorax_group.getChild("head_group");
		this.antenna_l_grp = this.head_group.getChild("antenna_l_grp");
		this.antenna_r_grp = this.head_group.getChild("antenna_r_grp");
		this.leg_fl_grp = this.thorax_group.getChild("leg_fl_grp");
		this.tibia_fl_grp = this.leg_fl_grp.getChild("tibia_fl_grp");
		this.tarsus_fl_grp = this.tibia_fl_grp.getChild("tarsus_fl_grp");
		this.leg_fr_grp = this.thorax_group.getChild("leg_fr_grp");
		this.tibia_fr_grp = this.leg_fr_grp.getChild("tibia_fr_grp");
		this.tarsus_fr_grp = this.tibia_fr_grp.getChild("tarsus_fr_grp");
		this.abdomen_group = this.body_root.getChild("abdomen_group");
		this.elytra_l_grp = this.abdomen_group.getChild("elytra_l_grp");
		this.elytra_r_grp = this.abdomen_group.getChild("elytra_r_grp");
		this.wing_l_grp = this.abdomen_group.getChild("wing_l_grp");
		this.wing_r_grp = this.abdomen_group.getChild("wing_r_grp");
		this.leg_ml_grp = this.abdomen_group.getChild("leg_ml_grp");
		this.tibia_ml_grp = this.leg_ml_grp.getChild("tibia_ml_grp");
		this.tarsus_ml_grp = this.tibia_ml_grp.getChild("tarsus_ml_grp");
		this.leg_mr_grp = this.abdomen_group.getChild("leg_mr_grp");
		this.tibia_mr_grp = this.leg_mr_grp.getChild("tibia_mr_grp");
		this.tarsus_mr_grp = this.tibia_mr_grp.getChild("tarsus_mr_grp");
		this.leg_bl_grp = this.abdomen_group.getChild("leg_bl_grp");
		this.tibia_bl_grp = this.leg_bl_grp.getChild("tibia_bl_grp");
		this.tarsus_bl_grp = this.tibia_bl_grp.getChild("tarsus_bl_grp");
		this.leg_br_grp = this.abdomen_group.getChild("leg_br_grp");
		this.tibia_br_grp = this.leg_br_grp.getChild("tibia_br_grp");
		this.tarsus_br_grp = this.tibia_br_grp.getChild("tarsus_br_grp");

		this.idleAnimation = SilicaScarabAnimations.IDLE.bake(modelRoot);
		this.walkAnimation = SilicaScarabAnimations.WALK.bake(modelRoot);
		this.baskAnimation = SilicaScarabAnimations.BASK.bake(modelRoot);
		this.attackAnimation = SilicaScarabAnimations.ATTACK.bake(modelRoot);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition body_root = root.addOrReplaceChild("body_root", CubeListBuilder.create(), PartPose.offset(0.0F, -4.8F, 1.2F));

		PartDefinition thorax_group = body_root.addOrReplaceChild("thorax_group", CubeListBuilder.create().texOffs(28, 16).addBox(-4.0F, -3.4F, -3.8F, 8.0F, 6.0F, 5.0F, new CubeDeformation(0.0F))
				.texOffs(38, 39).addBox(-3.0F, -4.0F, -3.3F, 6.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(48, 0).addBox(-4.65F, -2.4F, -3.3F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(54, 4).addBox(3.65F, -2.4F, -3.3F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -1.0F, -2.4F));

		PartDefinition head_group = thorax_group.addOrReplaceChild("head_group", CubeListBuilder.create().texOffs(20, 36).addBox(-2.5F, -2.0F, -3.0F, 5.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 1.0F, -3.8F));

		PartDefinition antenna_l_grp = head_group.addOrReplaceChild("antenna_l_grp", CubeListBuilder.create().texOffs(48, 8).addBox(-1.45F, -0.6F, -2.25F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)), PartPose.offset(-2.4F, 1.3F, -1.9F));
		antenna_l_grp.addOrReplaceChild("ant_base_l_r1", CubeListBuilder.create().texOffs(29, 6).addBox(-0.5F, -0.5F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.02F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

		PartDefinition antenna_r_grp = head_group.addOrReplaceChild("antenna_r_grp", CubeListBuilder.create().texOffs(48, 8).mirror().addBox(0.45F, -0.6F, -2.25F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)).mirror(false), PartPose.offset(2.4F, 1.3F, -1.9F));
		antenna_r_grp.addOrReplaceChild("ant_base_r_r1", CubeListBuilder.create().texOffs(29, 6).mirror().addBox(-0.5F, -0.5F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.02F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

		PartDefinition leg_fl_grp = thorax_group.addOrReplaceChild("leg_fl_grp", CubeListBuilder.create(), PartPose.offset(-3.5F, 1.4326F, -1.6F));
		leg_fl_grp.addOrReplaceChild("femur_fl_r1", CubeListBuilder.create().texOffs(37, 0).addBox(-2.7F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F, new CubeDeformation(-0.02F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.5934F, -0.2094F));

		PartDefinition tibia_fl_grp = leg_fl_grp.addOrReplaceChild("tibia_fl_grp", CubeListBuilder.create(), PartPose.offset(-2.2F, 0.5F, -1.5F));
		tibia_fl_grp.addOrReplaceChild("tibia_fl_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -0.3F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.04F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6632F, 0.0F, -0.2094F));

		PartDefinition tarsus_fl_grp = tibia_fl_grp.addOrReplaceChild("tarsus_fl_grp", CubeListBuilder.create(), PartPose.offset(0.7F, 2.6F, -2.2F));
		tarsus_fl_grp.addOrReplaceChild("tarsus_fl_r1", CubeListBuilder.create().texOffs(0, 6).addBox(-1.0F, -0.45F, -1.6F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.06F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.5934F, -0.1745F, 0.0F));

		PartDefinition leg_fr_grp = thorax_group.addOrReplaceChild("leg_fr_grp", CubeListBuilder.create(), PartPose.offset(3.5F, 1.4326F, -1.6F));
		leg_fr_grp.addOrReplaceChild("femur_fr_r1", CubeListBuilder.create().texOffs(37, 0).mirror().addBox(-0.3F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F, new CubeDeformation(-0.02F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.5934F, 0.2094F));

		PartDefinition tibia_fr_grp = leg_fr_grp.addOrReplaceChild("tibia_fr_grp", CubeListBuilder.create(), PartPose.offset(2.2F, 0.5F, -1.5F));
		tibia_fr_grp.addOrReplaceChild("tibia_fr_r1", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1.0F, -0.3F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.04F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.6632F, 0.0F, 0.2094F));

		PartDefinition tarsus_fr_grp = tibia_fr_grp.addOrReplaceChild("tarsus_fr_grp", CubeListBuilder.create(), PartPose.offset(-0.7F, 2.6F, -2.2F));
		tarsus_fr_grp.addOrReplaceChild("tarsus_fr_r1", CubeListBuilder.create().texOffs(0, 6).mirror().addBox(-1.0F, -0.45F, -1.6F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.06F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.5934F, 0.1745F, 0.0F));

		PartDefinition abdomen_group = body_root.addOrReplaceChild("abdomen_group", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -1.35F, -0.25F, 10.0F, 4.0F, 9.0F, new CubeDeformation(-0.06F)), PartPose.offset(0.0F, -1.0F, -1.2F));

		PartDefinition elytra_l_grp = abdomen_group.addOrReplaceChild("elytra_l_grp", CubeListBuilder.create().texOffs(29, 4).addBox(-3.43F, -0.4F, -0.25F, 5.0F, 3.0F, 9.0F, new CubeDeformation(0.0F))
				.texOffs(18, 27).addBox(-3.05F, -1.05F, 0.25F, 4.0F, 1.0F, 8.0F, new CubeDeformation(0.0F))
				.texOffs(46, 19).addBox(-4.08F, -0.55F, 0.25F, 1.0F, 3.0F, 8.0F, new CubeDeformation(-0.03F))
				.texOffs(56, 15).addBox(-2.55F, -0.5F, 8.35F, 3.0F, 3.0F, 1.0F, new CubeDeformation(-0.05F)), PartPose.offset(-1.6F, -3.6F, 0.0F));

		PartDefinition elytra_r_grp = abdomen_group.addOrReplaceChild("elytra_r_grp", CubeListBuilder.create().texOffs(0, 13).addBox(-1.57F, -0.4F, -0.25F, 5.0F, 3.0F, 9.0F, new CubeDeformation(0.0F))
				.texOffs(34, 30).addBox(-0.95F, -1.05F, 0.25F, 4.0F, 1.0F, 8.0F, new CubeDeformation(0.0F))
				.texOffs(0, 25).addBox(3.08F, -0.55F, 0.25F, 1.0F, 3.0F, 8.0F, new CubeDeformation(-0.03F))
				.texOffs(56, 15).mirror().addBox(-0.45F, -0.5F, 8.35F, 3.0F, 3.0F, 1.0F, new CubeDeformation(-0.05F)).mirror(false), PartPose.offset(1.6F, -3.6F, 0.0F));

		PartDefinition wing_l_grp = abdomen_group.addOrReplaceChild("wing_l_grp", CubeListBuilder.create().texOffs(0, 36).addBox(-2.2F, -0.65F, -0.1F, 3.0F, 1.0F, 7.0F, new CubeDeformation(-0.15F)), PartPose.offset(-1.4F, -1.8F, 0.6F));

		PartDefinition wing_r_grp = abdomen_group.addOrReplaceChild("wing_r_grp", CubeListBuilder.create().texOffs(0, 36).mirror().addBox(-0.8F, -0.65F, -0.1F, 3.0F, 1.0F, 7.0F, new CubeDeformation(-0.15F)).mirror(false), PartPose.offset(1.4F, -1.8F, 0.6F));

		PartDefinition leg_ml_grp = abdomen_group.addOrReplaceChild("leg_ml_grp", CubeListBuilder.create(), PartPose.offset(-4.3F, 1.5383F, 1.5F));
		leg_ml_grp.addOrReplaceChild("femur_ml_r1", CubeListBuilder.create().texOffs(54, 0).addBox(-2.7F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F, new CubeDeformation(-0.02F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1745F));

		PartDefinition tibia_ml_grp = leg_ml_grp.addOrReplaceChild("tibia_ml_grp", CubeListBuilder.create(), PartPose.offset(-2.4F, 0.5F, 0.0F));
		tibia_ml_grp.addOrReplaceChild("tibia_ml_r1", CubeListBuilder.create().texOffs(29, 0).addBox(-1.0F, -0.3F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.04F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.4189F));

		PartDefinition tarsus_ml_grp = tibia_ml_grp.addOrReplaceChild("tarsus_ml_grp", CubeListBuilder.create(), PartPose.offset(-1.4F, 2.7F, 0.0F));
		tarsus_ml_grp.addOrReplaceChild("tarsus_ml_r1", CubeListBuilder.create().texOffs(0, 6).addBox(-1.4F, -0.45F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.06F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.4887F));

		PartDefinition leg_mr_grp = abdomen_group.addOrReplaceChild("leg_mr_grp", CubeListBuilder.create(), PartPose.offset(4.3F, 1.5383F, 1.5F));
		leg_mr_grp.addOrReplaceChild("femur_mr_r1", CubeListBuilder.create().texOffs(54, 0).mirror().addBox(-0.3F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F, new CubeDeformation(-0.02F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1745F));

		PartDefinition tibia_mr_grp = leg_mr_grp.addOrReplaceChild("tibia_mr_grp", CubeListBuilder.create(), PartPose.offset(2.4F, 0.5F, 0.0F));
		tibia_mr_grp.addOrReplaceChild("tibia_mr_r1", CubeListBuilder.create().texOffs(29, 0).mirror().addBox(-1.0F, -0.3F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.04F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.4189F));

		PartDefinition tarsus_mr_grp = tibia_mr_grp.addOrReplaceChild("tarsus_mr_grp", CubeListBuilder.create(), PartPose.offset(1.4F, 2.7F, 0.0F));
		tarsus_mr_grp.addOrReplaceChild("tarsus_mr_r1", CubeListBuilder.create().texOffs(0, 6).mirror().addBox(-0.6F, -0.45F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.06F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.4887F));

		PartDefinition leg_bl_grp = abdomen_group.addOrReplaceChild("leg_bl_grp", CubeListBuilder.create(), PartPose.offset(-4.2F, 1.4326F, 5.2F));
		leg_bl_grp.addOrReplaceChild("femur_bl_r1", CubeListBuilder.create().texOffs(19, 13).addBox(-2.7F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F, new CubeDeformation(-0.02F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.5934F, -0.2094F));

		PartDefinition tibia_bl_grp = leg_bl_grp.addOrReplaceChild("tibia_bl_grp", CubeListBuilder.create(), PartPose.offset(-2.1F, 0.5F, 1.4F));
		tibia_bl_grp.addOrReplaceChild("tibia_bl_r1", CubeListBuilder.create().texOffs(0, 13).addBox(-1.0F, -0.3F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.04F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6981F, 0.0F, 0.1396F));

		PartDefinition tarsus_bl_grp = tibia_bl_grp.addOrReplaceChild("tarsus_bl_grp", CubeListBuilder.create(), PartPose.offset(-0.3F, 2.6F, 2.2F));
		tarsus_bl_grp.addOrReplaceChild("tarsus_bl_r1", CubeListBuilder.create().texOffs(0, 6).addBox(-1.0F, -0.45F, -0.4F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.06F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.5934F, 0.0F, 0.0F));

		PartDefinition leg_br_grp = abdomen_group.addOrReplaceChild("leg_br_grp", CubeListBuilder.create(), PartPose.offset(4.2F, 1.4326F, 5.2F));
		leg_br_grp.addOrReplaceChild("femur_br_r1", CubeListBuilder.create().texOffs(19, 13).mirror().addBox(-0.3F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F, new CubeDeformation(-0.02F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.5934F, 0.2094F));

		PartDefinition tibia_br_grp = leg_br_grp.addOrReplaceChild("tibia_br_grp", CubeListBuilder.create(), PartPose.offset(2.1F, 0.5F, 1.4F));
		tibia_br_grp.addOrReplaceChild("tibia_br_r1", CubeListBuilder.create().texOffs(0, 13).mirror().addBox(-1.0F, -0.3F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.04F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6981F, 0.0F, -0.1396F));

		PartDefinition tarsus_br_grp = tibia_br_grp.addOrReplaceChild("tarsus_br_grp", CubeListBuilder.create(), PartPose.offset(0.3F, 2.6F, 2.2F));
		tarsus_br_grp.addOrReplaceChild("tarsus_br_r1", CubeListBuilder.create().texOffs(0, 6).mirror().addBox(-1.0F, -0.45F, -0.4F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.06F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.5934F, 0.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void setupAnim(SilicaScarabRenderState state) {
		super.setupAnim(state);
		if (state.baskAnimationState.isStarted()) {
			this.baskAnimation.apply(state.baskAnimationState, state.ageInTicks);
		} else if (state.walkAnimationState.isStarted()) {
			this.walkAnimation.apply(state.walkAnimationState, state.ageInTicks, 1.15F);
		} else {
			this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
		}

		if (state.attackAnimationState.isStarted()) {
			this.attackAnimation.apply(state.attackAnimationState, state.ageInTicks);
		}

		if (!state.baskAnimationState.isStarted()) {
			float clampedYaw = Mth.clamp(state.yRot, -30.0F, 30.0F) * Mth.DEG_TO_RAD;
			float clampedPitch = Mth.clamp(state.xRot, -18.0F, 18.0F) * Mth.DEG_TO_RAD;
			this.head_group.yRot += clampedYaw * 0.55F;
			this.head_group.xRot += clampedPitch * 0.45F;
		}
	}
}
