package ddraig.net.entropica.client.model;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.mossy_bark_chameleon.MossyBarkChameleonRenderState;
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
 * M2 — Mossy Bark-Chameleon ({@code entropica:mossy_bark_chameleon}, Canonical Fauna 10).
 * 44-cube, 128x128 non-overlapping box-UV translucent chameleon model matching the approved
 * {@code biome46_fauna_models_v1.png} 3D cuboid geometry:
 * <ul>
 *   <li>3-segment mossy-and-lichen bark trunk ({@code chest}, raised {@code torso_mid}, {@code pelvis})</li>
 *   <li>Boxy lizard head, stepped snout, dark mouth interior, parted {@code lower_jaw}, and two
 *       {@code ~43 deg} outward-angled independently swiveling turret box eyes ({@code eye_l}, {@code eye_r})</li>
 *   <li>6-segment coral-red blocky spiral tongue ({@code tongue_seg_1..6}) that uncoils forward during
 *       {@code tongueExtendProgress}</li>
 *   <li>4 splayed 3-toed climbing legs and 5-segment curling/tapering tail ({@code tail_1..5})</li>
 *   <li>Uses {@code RenderType::entityTranslucent} for true glassy Mirage translucency and substrate tinting</li>
 * </ul>
 */
public class MossyBarkChameleonModel extends EntityModel<MossyBarkChameleonRenderState> {

	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
			ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mossy_bark_chameleon"), "main");
	public static final ModelLayerLocation MODEL_LOCATION = LAYER_LOCATION;

	private final ModelPart root;
	private final ModelPart chest;
	private final ModelPart torso_mid;
	private final ModelPart pelvis;
	private final ModelPart head;
	private final ModelPart lower_jaw;
	private final ModelPart eye_r;
	private final ModelPart eye_l;
	private final ModelPart tongue;
	private final ModelPart tongue_seg_1;
	private final ModelPart tongue_seg_2;
	private final ModelPart tongue_seg_3;
	private final ModelPart tongue_seg_4;
	private final ModelPart tongue_seg_5;
	private final ModelPart tongue_seg_6;
	private final ModelPart leg_fr;
	private final ModelPart leg_fl;
	private final ModelPart leg_br;
	private final ModelPart leg_bl;
	private final ModelPart tail_1;
	private final ModelPart tail_2;
	private final ModelPart tail_3;
	private final ModelPart tail_4;
	private final ModelPart tail_5;

	public MossyBarkChameleonModel(ModelPart modelRoot) {
		super(modelRoot, RenderType::entityTranslucent);
		this.root = modelRoot.getChild("root");
		this.chest = this.root.getChild("chest");
		this.torso_mid = this.root.getChild("torso_mid");
		this.pelvis = this.root.getChild("pelvis");
		this.head = this.root.getChild("head");
		this.lower_jaw = this.head.getChild("lower_jaw");
		this.eye_r = this.head.getChild("eye_r");
		this.eye_l = this.head.getChild("eye_l");
		this.tongue = this.head.getChild("tongue");
		this.tongue_seg_1 = this.tongue.getChild("tongue_seg_1");
		this.tongue_seg_2 = this.tongue.getChild("tongue_seg_2");
		this.tongue_seg_3 = this.tongue.getChild("tongue_seg_3");
		this.tongue_seg_4 = this.tongue.getChild("tongue_seg_4");
		this.tongue_seg_5 = this.tongue.getChild("tongue_seg_5");
		this.tongue_seg_6 = this.tongue.getChild("tongue_seg_6");
		this.leg_fr = this.root.getChild("leg_fr");
		this.leg_fl = this.root.getChild("leg_fl");
		this.leg_br = this.root.getChild("leg_br");
		this.leg_bl = this.root.getChild("leg_bl");
		this.tail_1 = this.root.getChild("tail_1");
		this.tail_2 = this.tail_1.getChild("tail_2");
		this.tail_3 = this.tail_2.getChild("tail_3");
		this.tail_4 = this.tail_3.getChild("tail_4");
		this.tail_5 = this.tail_4.getChild("tail_5");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		root.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(28, 0).addBox(-3.0F, -2.5F, -2.5F, 6.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 18.6F, -5.0F));
		root.addOrReplaceChild("torso_mid", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -3.0F, -3.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 18.2F, 0.5F));
		root.addOrReplaceChild("pelvis", CubeListBuilder.create().texOffs(28, 12).addBox(-3.0F, -2.5F, -2.5F, 6.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 18.6F, 6.0F));

		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 24).addBox(-3.0F, -2.6F, -4.0F, 6.0F, 5.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(22, 24).addBox(-2.5F, -2.2F, -8.0F, 5.0F, 3.0F, 4.0F, new CubeDeformation(0.0F))
				.texOffs(42, 24).addBox(-2.0F, 0.7F, -7.85F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.0F, 0.0F, -0.25F)), PartPose.offset(0.0F, 18.2F, -7.5F));

		head.addOrReplaceChild("lower_jaw", CubeListBuilder.create().texOffs(0, 35).addBox(-2.5F, -0.1F, -4.1F, 5.0F, 2.0F, 4.0F, new CubeDeformation(-0.1F, -0.1F, 0.1F)), PartPose.offsetAndRotation(0.0F, 1.4F, -3.8F, 0.14F, 0.0F, 0.0F));

		head.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(0, 44).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.4F, -2.7F, -4.2F, 0.06F, 0.75F, -0.06F));
		head.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(14, 44).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.4F, -2.7F, -4.2F, 0.06F, -0.75F, 0.06F));

		PartDefinition tongue = head.addOrReplaceChild("tongue", CubeListBuilder.create(), PartPose.offset(0.0F, 1.1F, -7.8F));
		tongue.addOrReplaceChild("tongue_seg_1", CubeListBuilder.create().texOffs(0, 54).addBox(-0.5F, -0.5F, -1.5F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.1F, 0.0F, 0.0F)), PartPose.offset(0.0F, 0.0F, -1.1F));
		tongue.addOrReplaceChild("tongue_seg_2", CubeListBuilder.create().texOffs(10, 54).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.1F, 0.1F, 0.0F)), PartPose.offset(0.0F, 1.8F, -2.7F));
		tongue.addOrReplaceChild("tongue_seg_3", CubeListBuilder.create().texOffs(16, 54).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.1F, 0.0F, -0.1F)), PartPose.offset(0.0F, 3.5F, -4.5F));
		tongue.addOrReplaceChild("tongue_seg_4", CubeListBuilder.create().texOffs(28, 54).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.1F, 0.1F, 0.0F)), PartPose.offset(0.0F, 1.8F, -6.3F));
		tongue.addOrReplaceChild("tongue_seg_5", CubeListBuilder.create().texOffs(34, 54).addBox(-0.5F, -0.5F, -1.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.1F, 0.0F, 0.2F)), PartPose.offset(0.0F, 0.5F, -5.0F));
		tongue.addOrReplaceChild("tongue_seg_6", CubeListBuilder.create().texOffs(42, 54).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F, 0.2F, 0.0F)), PartPose.offset(0.0F, 1.5F, -4.1F));

		PartDefinition leg_fr = root.addOrReplaceChild("leg_fr", CubeListBuilder.create(), PartPose.offset(-2.8F, 19.2F, -5.0F));
		PartDefinition hip_fr = leg_fr.addOrReplaceChild("hip_fr", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.22F, 0.0F));
		hip_fr.addOrReplaceChild("thigh_fr", CubeListBuilder.create().texOffs(60, 0).addBox(-1.0F, -0.2F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.1F, -0.2F, 0.1F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.12F));
		hip_fr.addOrReplaceChild("shin_fr", CubeListBuilder.create().texOffs(70, 0).addBox(-1.0F, -0.2F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F, -0.2F, 0.0F)), PartPose.offsetAndRotation(-2.9F, -0.5F, 0.0F, 0.0F, 0.0F, 0.18F));
		PartDefinition foot_fr = leg_fr.addOrReplaceChild("foot_fr", CubeListBuilder.create().texOffs(80, 0).addBox(-1.0F, 0.0F, -1.6F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.2F, 0.0F, -0.2F)), PartPose.offset(-3.2F, 3.8F, -0.4F));
		foot_fr.addOrReplaceChild("toe_fr_0", CubeListBuilder.create().texOffs(92, 0).addBox(-0.5F, -0.05F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.05F, -0.05F, 0.0F)), PartPose.offsetAndRotation(0.2F, 0.1F, -1.0F, 0.0F, -0.24F, 0.0F));
		foot_fr.addOrReplaceChild("toe_fr_1", CubeListBuilder.create().texOffs(100, 0).addBox(-0.5F, -0.05F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.05F, -0.05F, 0.0F)), PartPose.offsetAndRotation(0.0F, 0.1F, -1.0F, 0.0F, 0.22F, 0.0F));
		foot_fr.addOrReplaceChild("toe_fr_2", CubeListBuilder.create().texOffs(108, 0).addBox(-0.5F, -0.05F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.05F, -0.05F, 0.0F)), PartPose.offsetAndRotation(-0.2F, 0.1F, -1.0F, 0.0F, 0.68F, 0.0F));

		PartDefinition leg_fl = root.addOrReplaceChild("leg_fl", CubeListBuilder.create(), PartPose.offset(2.8F, 19.2F, -5.0F));
		PartDefinition hip_fl = leg_fl.addOrReplaceChild("hip_fl", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.22F, 0.0F));
		hip_fl.addOrReplaceChild("thigh_fl", CubeListBuilder.create().texOffs(60, 16).addBox(-1.0F, -0.2F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.1F, -0.2F, 0.1F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.12F));
		hip_fl.addOrReplaceChild("shin_fl", CubeListBuilder.create().texOffs(70, 16).addBox(-1.0F, -0.2F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F, -0.2F, 0.0F)), PartPose.offsetAndRotation(2.9F, -0.5F, 0.0F, 0.0F, 0.0F, -0.18F));
		PartDefinition foot_fl = leg_fl.addOrReplaceChild("foot_fl", CubeListBuilder.create().texOffs(80, 16).addBox(-1.0F, 0.0F, -1.6F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.2F, 0.0F, -0.2F)), PartPose.offset(3.2F, 3.8F, -0.4F));
		foot_fl.addOrReplaceChild("toe_fl_0", CubeListBuilder.create().texOffs(92, 16).addBox(-0.5F, -0.05F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.05F, -0.05F, 0.0F)), PartPose.offsetAndRotation(-0.2F, 0.1F, -1.0F, 0.0F, -0.68F, 0.0F));
		foot_fl.addOrReplaceChild("toe_fl_1", CubeListBuilder.create().texOffs(100, 16).addBox(-0.5F, -0.05F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.05F, -0.05F, 0.0F)), PartPose.offsetAndRotation(0.0F, 0.1F, -1.0F, 0.0F, -0.22F, 0.0F));
		foot_fl.addOrReplaceChild("toe_fl_2", CubeListBuilder.create().texOffs(108, 16).addBox(-0.5F, -0.05F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.05F, -0.05F, 0.0F)), PartPose.offsetAndRotation(0.2F, 0.1F, -1.0F, 0.0F, 0.24F, 0.0F));

		PartDefinition leg_br = root.addOrReplaceChild("leg_br", CubeListBuilder.create(), PartPose.offset(-2.8F, 19.2F, 5.8F));
		PartDefinition hip_br = leg_br.addOrReplaceChild("hip_br", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.2F, 0.0F));
		hip_br.addOrReplaceChild("thigh_br", CubeListBuilder.create().texOffs(60, 32).addBox(-1.0F, -0.2F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.1F, -0.2F, 0.1F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.12F));
		hip_br.addOrReplaceChild("shin_br", CubeListBuilder.create().texOffs(70, 32).addBox(-1.0F, -0.2F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F, -0.2F, 0.0F)), PartPose.offsetAndRotation(-2.9F, -0.5F, 0.0F, 0.0F, 0.0F, 0.18F));
		PartDefinition foot_br = leg_br.addOrReplaceChild("foot_br", CubeListBuilder.create().texOffs(80, 32).addBox(-1.0F, 0.0F, -1.6F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.2F, 0.0F, -0.2F)), PartPose.offset(-3.2F, 3.8F, 0.3F));
		foot_br.addOrReplaceChild("toe_br_0", CubeListBuilder.create().texOffs(92, 32).addBox(-0.5F, -0.05F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.05F, -0.05F, 0.0F)), PartPose.offsetAndRotation(0.2F, 0.1F, -1.0F, 0.0F, -0.24F, 0.0F));
		foot_br.addOrReplaceChild("toe_br_1", CubeListBuilder.create().texOffs(100, 32).addBox(-0.5F, -0.05F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.05F, -0.05F, 0.0F)), PartPose.offsetAndRotation(0.0F, 0.1F, -1.0F, 0.0F, 0.22F, 0.0F));
		foot_br.addOrReplaceChild("toe_br_2", CubeListBuilder.create().texOffs(108, 32).addBox(-0.5F, -0.05F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.05F, -0.05F, 0.0F)), PartPose.offsetAndRotation(-0.2F, 0.1F, -1.0F, 0.0F, 0.68F, 0.0F));

		PartDefinition leg_bl = root.addOrReplaceChild("leg_bl", CubeListBuilder.create(), PartPose.offset(2.8F, 19.2F, 5.8F));
		PartDefinition hip_bl = leg_bl.addOrReplaceChild("hip_bl", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.2F, 0.0F));
		hip_bl.addOrReplaceChild("thigh_bl", CubeListBuilder.create().texOffs(60, 48).addBox(-1.0F, -0.2F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.1F, -0.2F, 0.1F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.12F));
		hip_bl.addOrReplaceChild("shin_bl", CubeListBuilder.create().texOffs(70, 48).addBox(-1.0F, -0.2F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F, -0.2F, 0.0F)), PartPose.offsetAndRotation(2.9F, -0.5F, 0.0F, 0.0F, 0.0F, -0.18F));
		PartDefinition foot_bl = leg_bl.addOrReplaceChild("foot_bl", CubeListBuilder.create().texOffs(80, 48).addBox(-1.0F, 0.0F, -1.6F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.2F, 0.0F, -0.2F)), PartPose.offset(3.2F, 3.8F, 0.3F));
		foot_bl.addOrReplaceChild("toe_bl_0", CubeListBuilder.create().texOffs(92, 48).addBox(-0.5F, -0.05F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.05F, -0.05F, 0.0F)), PartPose.offsetAndRotation(-0.2F, 0.1F, -1.0F, 0.0F, -0.68F, 0.0F));
		foot_bl.addOrReplaceChild("toe_bl_1", CubeListBuilder.create().texOffs(100, 48).addBox(-0.5F, -0.05F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.05F, -0.05F, 0.0F)), PartPose.offsetAndRotation(0.0F, 0.1F, -1.0F, 0.0F, -0.22F, 0.0F));
		foot_bl.addOrReplaceChild("toe_bl_2", CubeListBuilder.create().texOffs(108, 48).addBox(-0.5F, -0.05F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.05F, -0.05F, 0.0F)), PartPose.offsetAndRotation(0.2F, 0.1F, -1.0F, 0.0F, 0.24F, 0.0F));

		PartDefinition tail_1 = root.addOrReplaceChild("tail_1", CubeListBuilder.create().texOffs(0, 68).addBox(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 4.0F, new CubeDeformation(-0.1F, 0.0F, 0.0F)), PartPose.offsetAndRotation(0.0F, 18.8F, 8.5F, -0.05F, 0.0F, 0.0F));
		PartDefinition tail_2 = tail_1.addOrReplaceChild("tail_2", CubeListBuilder.create().texOffs(20, 68).addBox(-2.0F, -1.5F, -0.25F, 4.0F, 3.0F, 4.0F, new CubeDeformation(-0.1F, 0.2F, -0.25F)), PartPose.offsetAndRotation(0.0F, 0.2F, 4.0F, -0.04F, 0.0F, 0.0F));
		PartDefinition tail_3 = tail_2.addOrReplaceChild("tail_3", CubeListBuilder.create().texOffs(38, 68).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F, -0.1F, 0.0F)), PartPose.offsetAndRotation(0.0F, 0.2F, 3.5F, -0.03F, 0.0F, 0.0F));
		PartDefinition tail_4 = tail_3.addOrReplaceChild("tail_4", CubeListBuilder.create().texOffs(52, 68).addBox(-1.0F, -1.0F, 0.25F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.1F, 0.1F, 0.25F)), PartPose.offsetAndRotation(0.0F, 0.15F, 3.0F, 0.02F, 0.0F, 0.0F));
		PartDefinition tail_5 = tail_4.addOrReplaceChild("tail_5", CubeListBuilder.create().texOffs(64, 68).addBox(-1.0F, -1.0F, 0.1F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.2F, -0.2F, 0.1F)), PartPose.offsetAndRotation(0.0F, 0.1F, 2.5F, 0.03F, 0.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	@Override
	public void setupAnim(MossyBarkChameleonRenderState state) {
		super.setupAnim(state);

		float age = state.ageInTicks;
		float walkPos = state.walkAnimationPos;
		float walkSpd = Math.min(1.0F, state.walkAnimationSpeed);

		// Subtle slow chameleon breathing & swaying leaf-rock motion while perched or creeping
		float breath = Mth.sin(age * 0.08F) * 0.12F;
		float leafSway = Mth.sin(age * 0.055F) * 0.18F * (1.0F - walkSpd * 0.6F);
		this.torso_mid.y += breath;
		this.chest.y += breath * 0.7F;
		this.pelvis.y += breath * 0.7F;
		this.torso_mid.x += leafSway;
		this.chest.x += leafSway * 0.85F;
		this.pelvis.x += leafSway * 0.85F;
		this.head.x += leafSway * 0.70F;

		// Head tracking
		float headYaw = Mth.clamp(state.yRot, -38.0F, 38.0F) * Mth.DEG_TO_RAD;
		float headPitch = Mth.clamp(state.xRot, -24.0F, 24.0F) * Mth.DEG_TO_RAD;
		this.head.yRot += headYaw;
		this.head.xRot += headPitch;

		// Independent 43-degree turret box eyes scanning two separate directions!
		this.eye_l.yRot += state.leftEyeYaw * Mth.DEG_TO_RAD;
		this.eye_l.xRot += state.leftEyePitch * Mth.DEG_TO_RAD;
		this.eye_r.yRot += state.rightEyeYaw * Mth.DEG_TO_RAD;
		this.eye_r.xRot += state.rightEyePitch * Mth.DEG_TO_RAD;

		// Splayed diagonal lizard crawl gait
		float strideA = Mth.cos(walkPos * 0.6662F) * 0.52F * walkSpd;
		float strideB = Mth.cos(walkPos * 0.6662F + Mth.PI) * 0.52F * walkSpd;
		float liftA = Math.max(0.0F, Mth.sin(walkPos * 0.6662F)) * 0.24F * walkSpd;
		float liftB = Math.max(0.0F, Mth.sin(walkPos * 0.6662F + Mth.PI)) * 0.24F * walkSpd;

		this.leg_fr.yRot += strideA;
		this.leg_fr.zRot += liftA;
		this.leg_bl.yRot -= strideA;
		this.leg_bl.zRot -= liftA;

		this.leg_fl.yRot -= strideB;
		this.leg_fl.zRot -= liftB;
		this.leg_br.yRot += strideB;
		this.leg_br.zRot += liftB;

		// Gentle 5-segment tail curl when perched, undulation while walking
		float perchFactor = 1.0F - walkSpd;
		float curlPulse = (0.10F + 0.04F * Mth.sin(age * 0.06F)) * perchFactor;
		float tailWave = 0.16F * walkSpd + 0.04F * perchFactor;
		this.tail_1.xRot += -curlPulse * 0.45F;
		this.tail_2.xRot += -curlPulse * 0.75F;
		this.tail_3.xRot += -curlPulse * 1.15F;
		this.tail_4.xRot += -curlPulse * 1.55F;
		this.tail_5.xRot += -curlPulse * 1.85F;

		this.tail_1.yRot += Mth.sin(age * 0.09F + walkPos * 0.45F) * tailWave;
		this.tail_2.yRot += Mth.sin(age * 0.09F + walkPos * 0.45F - 0.5F) * tailWave * 1.15F;
		this.tail_3.yRot += Mth.sin(age * 0.09F + walkPos * 0.45F - 1.0F) * tailWave * 1.30F;
		this.tail_4.yRot += Mth.sin(age * 0.09F + walkPos * 0.45F - 1.5F) * tailWave * 1.45F;
		this.tail_5.yRot += Mth.sin(age * 0.09F + walkPos * 0.45F - 2.0F) * tailWave * 1.60F;

		// Articulated 6-segment coral-red spiral tongue uncoiling into a seamless connected beam!
		float ext = Mth.clamp(state.tongueExtendProgress, 0.0F, 1.0F);
		if (ext > 0.001F) {
			float whip = Mth.sin(ext * Mth.PI);
			this.lower_jaw.xRot += 0.34F * whip;

			this.tongue_seg_1.y = Mth.lerp(whip, 0.0F, 0.0F);
			this.tongue_seg_1.z = Mth.lerp(whip, -1.1F, -1.6F);
			this.tongue_seg_1.zScale = Mth.lerp(whip, 1.0F, 1.2F);

			this.tongue_seg_2.y = Mth.lerp(whip, 1.8F, 0.0F);
			this.tongue_seg_2.z = Mth.lerp(whip, -2.7F, -4.8F);
			this.tongue_seg_2.yScale = Mth.lerp(whip, 1.0F, 0.32F);
			this.tongue_seg_2.zScale = Mth.lerp(whip, 1.0F, 3.0F);

			this.tongue_seg_3.y = Mth.lerp(whip, 3.5F, 0.0F);
			this.tongue_seg_3.z = Mth.lerp(whip, -4.5F, -8.1F);
			this.tongue_seg_3.zScale = Mth.lerp(whip, 1.0F, 1.0F);

			this.tongue_seg_4.y = Mth.lerp(whip, 1.8F, 0.0F);
			this.tongue_seg_4.z = Mth.lerp(whip, -6.3F, -11.4F);
			this.tongue_seg_4.yScale = Mth.lerp(whip, 1.0F, 0.32F);
			this.tongue_seg_4.zScale = Mth.lerp(whip, 1.0F, 3.0F);

			this.tongue_seg_5.y = Mth.lerp(whip, 0.5F, 0.0F);
			this.tongue_seg_5.z = Mth.lerp(whip, -5.0F, -14.1F);
			this.tongue_seg_5.zScale = Mth.lerp(whip, 1.0F, 1.15F);

			this.tongue_seg_6.y = Mth.lerp(whip, 1.5F, 0.0F);
			this.tongue_seg_6.z = Mth.lerp(whip, -4.1F, -16.4F);
			this.tongue_seg_6.xScale = Mth.lerp(whip, 1.0F, 1.55F);
			this.tongue_seg_6.yScale = Mth.lerp(whip, 1.0F, 1.10F);
			this.tongue_seg_6.zScale = Mth.lerp(whip, 1.0F, 2.20F);
		} else {
			// Subtle idle spiral tongue twitch
			this.tongue.xRot += Mth.sin(age * 0.11F) * 0.035F;
		}
	}
}
