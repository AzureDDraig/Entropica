package ddraig.net.entropica.client.model;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.peat_compost_beast.PeatCompostBeastRenderState;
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
 * M2 — Peat Compost-Beast ({@code entropica:peat_compost_beast}, Canonical Fauna 36).
 * Exact 1-to-1 conversion of all 23 bone groups, 44 box-UV cubes, and 64x64 UVs from {@code peat_compost_beast.bbmodel}.
 */
public class PeatCompostBeastModel extends EntityModel<PeatCompostBeastRenderState> {

	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
			ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "peat_compost_beast"), "main");
	public static final ModelLayerLocation MODEL_LOCATION = LAYER_LOCATION;

	private final ModelPart root;
	private final ModelPart body_root;
	private final ModelPart pelvis_group;
	private final ModelPart shroom_row_4_grp;
	private final ModelPart mid_back_group;
	private final ModelPart shroom_row_3_grp;
	private final ModelPart chest_group;
	private final ModelPart shroom_row_1_grp;
	private final ModelPart shroom_row_2_grp;
	private final ModelPart head_group;
	private final ModelPart jaw_group;
	private final ModelPart arm_l_grp;
	private final ModelPart forearm_l_grp;
	private final ModelPart hand_l_grp;
	private final ModelPart arm_r_grp;
	private final ModelPart forearm_r_grp;
	private final ModelPart hand_r_grp;
	private final ModelPart leg_l_grp;
	private final ModelPart shin_l_grp;
	private final ModelPart foot_l_grp;
	private final ModelPart leg_r_grp;
	private final ModelPart shin_r_grp;
	private final ModelPart foot_r_grp;

	private final KeyframeAnimation idleAnimation;
	private final KeyframeAnimation walkAnimation;
	private final KeyframeAnimation attackAnimation;
	private final KeyframeAnimation fertilizeAnimation;
	private final KeyframeAnimation tauntAnimation;
	private final KeyframeAnimation beatChestAnimation;

	public PeatCompostBeastModel(ModelPart modelRoot) {
		super(modelRoot);
		this.root = modelRoot.getChild("root");
		this.body_root = this.root.getChild("body_root");
		this.pelvis_group = this.body_root.getChild("pelvis_group");
		this.shroom_row_4_grp = this.pelvis_group.getChild("shroom_row_4_grp");
		this.mid_back_group = this.pelvis_group.getChild("mid_back_group");
		this.shroom_row_3_grp = this.mid_back_group.getChild("shroom_row_3_grp");
		this.chest_group = this.mid_back_group.getChild("chest_group");
		this.shroom_row_1_grp = this.chest_group.getChild("shroom_row_1_grp");
		this.shroom_row_2_grp = this.chest_group.getChild("shroom_row_2_grp");
		this.head_group = this.chest_group.getChild("head_group");
		this.jaw_group = this.head_group.getChild("jaw_group");
		this.arm_l_grp = this.chest_group.getChild("arm_l_grp");
		this.forearm_l_grp = this.arm_l_grp.getChild("forearm_l_grp");
		this.hand_l_grp = this.forearm_l_grp.getChild("hand_l_grp");
		this.arm_r_grp = this.chest_group.getChild("arm_r_grp");
		this.forearm_r_grp = this.arm_r_grp.getChild("forearm_r_grp");
		this.hand_r_grp = this.forearm_r_grp.getChild("hand_r_grp");
		this.leg_l_grp = this.body_root.getChild("leg_l_grp");
		this.shin_l_grp = this.leg_l_grp.getChild("shin_l_grp");
		this.foot_l_grp = this.shin_l_grp.getChild("foot_l_grp");
		this.leg_r_grp = this.body_root.getChild("leg_r_grp");
		this.shin_r_grp = this.leg_r_grp.getChild("shin_r_grp");
		this.foot_r_grp = this.shin_r_grp.getChild("foot_r_grp");

		this.idleAnimation = PeatCompostBeastAnimations.IDLE.bake(modelRoot);
		this.walkAnimation = PeatCompostBeastAnimations.WALK.bake(modelRoot);
		this.attackAnimation = PeatCompostBeastAnimations.ATTACK.bake(modelRoot);
		this.fertilizeAnimation = PeatCompostBeastAnimations.FERTILIZE.bake(modelRoot);
		this.tauntAnimation = PeatCompostBeastAnimations.TAUNT.bake(modelRoot);
		this.beatChestAnimation = PeatCompostBeastAnimations.BEAT_CHEST.bake(modelRoot);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition body_root = root.addOrReplaceChild("body_root", CubeListBuilder.create(), PartPose.offset(0.0F, -9.0F, 1.0F));

		PartDefinition pelvis_group = body_root.addOrReplaceChild("pelvis_group", CubeListBuilder.create(), PartPose.offset(0.0F, 0.4F, 2.4F));
		pelvis_group.addOrReplaceChild("pelvis_main_r1", CubeListBuilder.create().texOffs(0, 30).addBox(-4.0F, -4.0F, -2.5F, 8.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.5934F, 0.0F, 0.0F));

		PartDefinition shroom_row_4_grp = pelvis_group.addOrReplaceChild("shroom_row_4_grp", CubeListBuilder.create(), PartPose.offset(0.0F, -2.0F, 1.7F));
		shroom_row_4_grp.addOrReplaceChild("shroom_stem_4_l_r1", CubeListBuilder.create().texOffs(36, 0).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, -1.117F, 0.0F, -0.0698F));
		shroom_row_4_grp.addOrReplaceChild("shroom_cap_4_l_r1", CubeListBuilder.create().texOffs(0, 26).addBox(-1.5F, -2.4F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, -1.117F, 0.0F, -0.0698F));
		shroom_row_4_grp.addOrReplaceChild("shroom_top_4_l_r1", CubeListBuilder.create().texOffs(53, 17).addBox(-1.0F, -3.3F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.02F)), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, -1.117F, 0.0F, -0.0698F));
		shroom_row_4_grp.addOrReplaceChild("shroom_stem_4_r_r1", CubeListBuilder.create().texOffs(36, 0).mirror().addBox(-0.5F, -1.5F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, -1.117F, 0.0F, 0.0698F));
		shroom_row_4_grp.addOrReplaceChild("shroom_cap_4_r_r1", CubeListBuilder.create().texOffs(0, 26).mirror().addBox(-1.5F, -2.4F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, -1.117F, 0.0F, 0.0698F));
		shroom_row_4_grp.addOrReplaceChild("shroom_top_4_r_r1", CubeListBuilder.create().texOffs(53, 17).mirror().addBox(-1.0F, -3.3F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.02F)).mirror(false), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, -1.117F, 0.0F, 0.0698F));

		PartDefinition mid_back_group = pelvis_group.addOrReplaceChild("mid_back_group", CubeListBuilder.create(), PartPose.offset(0.0F, -2.8F, -2.0F));
		mid_back_group.addOrReplaceChild("mid_back_r1", CubeListBuilder.create().texOffs(34, 0).addBox(-4.5F, -5.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.4189F, 0.0F, 0.0F));

		PartDefinition shroom_row_3_grp = mid_back_group.addOrReplaceChild("shroom_row_3_grp", CubeListBuilder.create(), PartPose.offset(0.0F, -3.0F, 2.0F));
		shroom_row_3_grp.addOrReplaceChild("shroom_stem_3_l_r1", CubeListBuilder.create().texOffs(36, 0).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.1F, 0.0F, 0.0F, -0.8029F, 0.0F, -0.0873F));
		shroom_row_3_grp.addOrReplaceChild("shroom_cap_3_l_r1", CubeListBuilder.create().texOffs(0, 26).addBox(-1.5F, -2.4F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.1F, 0.0F, 0.0F, -0.8029F, 0.0F, -0.0873F));
		shroom_row_3_grp.addOrReplaceChild("shroom_top_3_l_r1", CubeListBuilder.create().texOffs(53, 17).addBox(-1.0F, -3.3F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.02F)), PartPose.offsetAndRotation(-2.1F, 0.0F, 0.0F, -0.8029F, 0.0F, -0.0873F));
		shroom_row_3_grp.addOrReplaceChild("shroom_stem_3_r_r1", CubeListBuilder.create().texOffs(36, 0).mirror().addBox(-0.5F, -1.5F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(2.1F, 0.0F, 0.0F, -0.8029F, 0.0F, 0.0873F));
		shroom_row_3_grp.addOrReplaceChild("shroom_cap_3_r_r1", CubeListBuilder.create().texOffs(0, 26).mirror().addBox(-1.5F, -2.4F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(2.1F, 0.0F, 0.0F, -0.8029F, 0.0F, 0.0873F));
		shroom_row_3_grp.addOrReplaceChild("shroom_top_3_r_r1", CubeListBuilder.create().texOffs(53, 17).mirror().addBox(-1.0F, -3.3F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.02F)).mirror(false), PartPose.offsetAndRotation(2.1F, 0.0F, 0.0F, -0.8029F, 0.0F, 0.0873F));

		PartDefinition chest_group = mid_back_group.addOrReplaceChild("chest_group", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-5.0F, -5.0F, -4.5F, 10.0F, 8.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -3.1F, -2.6F));

		PartDefinition shroom_row_1_grp = chest_group.addOrReplaceChild("shroom_row_1_grp", CubeListBuilder.create(), PartPose.offset(0.0F, -4.8F, -1.3F));
		shroom_row_1_grp.addOrReplaceChild("shroom_stem_1_l_r1", CubeListBuilder.create().texOffs(36, 0).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.3F, 0.0F, 0.0F, 0.0F, 0.0F, -0.0524F));
		shroom_row_1_grp.addOrReplaceChild("shroom_cap_1_l_r1", CubeListBuilder.create().texOffs(0, 26).addBox(-1.5F, -2.4F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.3F, 0.0F, 0.0F, 0.0F, 0.0F, -0.0524F));
		shroom_row_1_grp.addOrReplaceChild("shroom_top_1_l_r1", CubeListBuilder.create().texOffs(53, 17).addBox(-1.0F, -3.3F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.02F)), PartPose.offsetAndRotation(-2.3F, 0.0F, 0.0F, 0.0F, 0.0F, -0.0524F));
		shroom_row_1_grp.addOrReplaceChild("shroom_stem_1_r_r1", CubeListBuilder.create().texOffs(36, 0).mirror().addBox(-0.5F, -1.5F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(2.3F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0524F));
		shroom_row_1_grp.addOrReplaceChild("shroom_cap_1_r_r1", CubeListBuilder.create().texOffs(0, 26).mirror().addBox(-1.5F, -2.4F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(2.3F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0524F));
		shroom_row_1_grp.addOrReplaceChild("shroom_top_1_r_r1", CubeListBuilder.create().texOffs(53, 17).mirror().addBox(-1.0F, -3.3F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.02F)).mirror(false), PartPose.offsetAndRotation(2.3F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0524F));

		PartDefinition shroom_row_2_grp = chest_group.addOrReplaceChild("shroom_row_2_grp", CubeListBuilder.create(), PartPose.offset(0.0F, -3.9F, 2.0F));
		shroom_row_2_grp.addOrReplaceChild("shroom_stem_2_l_r1", CubeListBuilder.create().texOffs(36, 0).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, -0.4538F, 0.0F, -0.0698F));
		shroom_row_2_grp.addOrReplaceChild("shroom_cap_2_l_r1", CubeListBuilder.create().texOffs(0, 26).addBox(-1.5F, -2.4F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, -0.4538F, 0.0F, -0.0698F));
		shroom_row_2_grp.addOrReplaceChild("shroom_top_2_l_r1", CubeListBuilder.create().texOffs(53, 17).addBox(-1.0F, -3.3F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.02F)), PartPose.offsetAndRotation(-2.2F, 0.0F, 0.0F, -0.4538F, 0.0F, -0.0698F));
		shroom_row_2_grp.addOrReplaceChild("shroom_stem_2_r_r1", CubeListBuilder.create().texOffs(36, 0).mirror().addBox(-0.5F, -1.5F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, -0.4538F, 0.0F, 0.0698F));
		shroom_row_2_grp.addOrReplaceChild("shroom_cap_2_r_r1", CubeListBuilder.create().texOffs(0, 26).mirror().addBox(-1.5F, -2.4F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, -0.4538F, 0.0F, 0.0698F));
		shroom_row_2_grp.addOrReplaceChild("shroom_top_2_r_r1", CubeListBuilder.create().texOffs(53, 17).mirror().addBox(-1.0F, -3.3F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.02F)).mirror(false), PartPose.offsetAndRotation(2.2F, 0.0F, 0.0F, -0.4538F, 0.0F, 0.0698F));

		PartDefinition head_group = chest_group.addOrReplaceChild("head_group", CubeListBuilder.create(), PartPose.offset(0.0F, -1.0F, -4.0F));
		head_group.addOrReplaceChild("head_main_r1", CubeListBuilder.create().texOffs(29, 12).addBox(-3.5F, -2.9F, -4.6F, 7.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.0524F, 0.0F, 0.0F));
		head_group.addOrReplaceChild("snout_muzzle_r1", CubeListBuilder.create().texOffs(48, 12).addBox(-2.5F, -0.1F, -6.2F, 5.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.0524F, 0.0F, 0.0F));

		PartDefinition jaw_group = head_group.addOrReplaceChild("jaw_group", CubeListBuilder.create(), PartPose.offset(0.0F, 2.7F, -3.6F));
		jaw_group.addOrReplaceChild("jaw_lower_r1", CubeListBuilder.create().texOffs(12, 15).addBox(-2.5F, -0.1F, -2.5F, 5.0F, 1.0F, 3.0F, new CubeDeformation(-0.06F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.0524F, 0.0F, 0.0F));

		PartDefinition arm_l_grp = chest_group.addOrReplaceChild("arm_l_grp", CubeListBuilder.create(), PartPose.offset(-6.8F, -2.3F, -1.0F));
		arm_l_grp.addOrReplaceChild("arm_l_upper_r1", CubeListBuilder.create().texOffs(0, 15).addBox(-2.25F, -0.7F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1745F, 0.0F, -0.1222F));

		PartDefinition forearm_l_grp = arm_l_grp.addOrReplaceChild("forearm_l_grp", CubeListBuilder.create(), PartPose.offset(-0.7F, 6.0F, 1.1F));
		forearm_l_grp.addOrReplaceChild("arm_l_forearm_r1", CubeListBuilder.create().texOffs(32, 23).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.04F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.5934F, 0.0F, 0.0F));

		PartDefinition hand_l_grp = forearm_l_grp.addOrReplaceChild("hand_l_grp", CubeListBuilder.create(), PartPose.offset(0.0F, 5.2F, -3.5F));
		hand_l_grp.addOrReplaceChild("hand_l_r1", CubeListBuilder.create().texOffs(27, 0).addBox(-1.7F, -0.1F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.5934F, 0.0F, 0.0F));
		hand_l_grp.addOrReplaceChild("thumb_l_r1", CubeListBuilder.create().texOffs(0, 0).addBox(1.38F, 0.0F, -1.2F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.5934F, 0.0F, 0.0F));

		PartDefinition arm_r_grp = chest_group.addOrReplaceChild("arm_r_grp", CubeListBuilder.create(), PartPose.offset(6.8F, -2.3F, -1.0F));
		arm_r_grp.addOrReplaceChild("arm_r_upper_r1", CubeListBuilder.create().texOffs(16, 19).addBox(-1.75F, -0.7F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1745F, 0.0F, 0.1222F));

		PartDefinition forearm_r_grp = arm_r_grp.addOrReplaceChild("forearm_r_grp", CubeListBuilder.create(), PartPose.offset(0.7F, 6.0F, 1.1F));
		forearm_r_grp.addOrReplaceChild("arm_r_forearm_r1", CubeListBuilder.create().texOffs(48, 23).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.04F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.5934F, 0.0F, 0.0F));

		PartDefinition hand_r_grp = forearm_r_grp.addOrReplaceChild("hand_r_grp", CubeListBuilder.create(), PartPose.offset(0.0F, 5.2F, -3.5F));
		hand_r_grp.addOrReplaceChild("hand_r_r1", CubeListBuilder.create().texOffs(27, 0).mirror().addBox(-1.3F, -0.1F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.5934F, 0.0F, 0.0F));
		hand_r_grp.addOrReplaceChild("thumb_r_r1", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-2.38F, 0.0F, -1.2F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.5934F, 0.0F, 0.0F));

		PartDefinition leg_l_grp = body_root.addOrReplaceChild("leg_l_grp", CubeListBuilder.create(), PartPose.offset(-3.2F, 0.2F, 2.2F));
		leg_l_grp.addOrReplaceChild("leg_l_thigh_r1", CubeListBuilder.create().texOffs(26, 34).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(-0.02F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2793F, 0.0F, 0.0F));

		PartDefinition shin_l_grp = leg_l_grp.addOrReplaceChild("shin_l_grp", CubeListBuilder.create(), PartPose.offset(0.0F, 4.0F, -1.1F));
		shin_l_grp.addOrReplaceChild("leg_l_shin_r1", CubeListBuilder.create().texOffs(42, 34).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(-0.08F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1396F, 0.0F, 0.0F));

		PartDefinition foot_l_grp = shin_l_grp.addOrReplaceChild("foot_l_grp", CubeListBuilder.create()
				.texOffs(0, 40).addBox(-2.0F, -0.4F, -3.2F, 4.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 3.2F, 0.3F));

		PartDefinition leg_r_grp = body_root.addOrReplaceChild("leg_r_grp", CubeListBuilder.create(), PartPose.offset(3.2F, 0.2F, 2.2F));
		leg_r_grp.addOrReplaceChild("leg_r_thigh_r1", CubeListBuilder.create().texOffs(26, 34).mirror().addBox(-2.0F, -0.5F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(-0.02F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2793F, 0.0F, 0.0F));

		PartDefinition shin_r_grp = leg_r_grp.addOrReplaceChild("shin_r_grp", CubeListBuilder.create(), PartPose.offset(0.0F, 4.0F, -1.1F));
		shin_r_grp.addOrReplaceChild("leg_r_shin_r1", CubeListBuilder.create().texOffs(42, 34).mirror().addBox(-2.0F, -0.5F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(-0.08F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1396F, 0.0F, 0.0F));

		PartDefinition foot_r_grp = shin_r_grp.addOrReplaceChild("foot_r_grp", CubeListBuilder.create()
				.texOffs(0, 40).mirror().addBox(-2.0F, -0.4F, -3.2F, 4.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 3.2F, 0.3F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void setupAnim(PeatCompostBeastRenderState state) {
		super.setupAnim(state);

		boolean playingAction = state.attackAnimationState.isStarted()
				|| state.fertilizeAnimationState.isStarted()
				|| state.tauntAnimationState.isStarted()
				|| state.beatChestAnimationState.isStarted();

		if (state.walkAnimationState.isStarted() && !state.fertilizeAnimationState.isStarted() && !state.beatChestAnimationState.isStarted()) {
			this.walkAnimation.apply(state.walkAnimationState, state.ageInTicks, 1.15F);
		} else if (!playingAction) {
			this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
		}

		if (state.fertilizeAnimationState.isStarted()) {
			this.fertilizeAnimation.apply(state.fertilizeAnimationState, state.ageInTicks);
		}
		if (state.tauntAnimationState.isStarted()) {
			this.tauntAnimation.apply(state.tauntAnimationState, state.ageInTicks);
		}
		if (state.beatChestAnimationState.isStarted()) {
			this.beatChestAnimation.apply(state.beatChestAnimationState, state.ageInTicks);
		}
		if (state.attackAnimationState.isStarted()) {
			this.attackAnimation.apply(state.attackAnimationState, state.ageInTicks);
		}

		if (!state.tauntAnimationState.isStarted() && !state.beatChestAnimationState.isStarted()) {
			float clampedYaw = Mth.clamp(state.yRot, -38.0F, 38.0F) * Mth.DEG_TO_RAD;
			float clampedPitch = Mth.clamp(state.xRot, -24.0F, 24.0F) * Mth.DEG_TO_RAD;
			this.head_group.yRot += clampedYaw * 0.70F;
			this.head_group.xRot += clampedPitch * 0.65F;
		}
	}
}
