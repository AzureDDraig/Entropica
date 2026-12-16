package ddraig.net.entropica.client.model;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.mossy_log_owl.MossyLogOwlRenderState;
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
 * M1 — Mossy-Log Owl ({@code entropica:mossy_log_owl}, Canonical Fauna 26).
 * Exact 1-to-1 conversion of all 37 cubes, 16 bone groups, and 64x64 box-UVs from {@code mossy_log_owl.bbmodel}.
 */
public class MossyLogOwlModel extends EntityModel<MossyLogOwlRenderState> {

	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
			ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mossy_log_owl"), "main");
	public static final ModelLayerLocation MODEL_LOCATION = LAYER_LOCATION;

	private final ModelPart root;
	private final ModelPart body_root;
	private final ModelPart torso;
	private final ModelPart neck_pivot;
	private final ModelPart head_group;
	private final ModelPart tail_group;
	private final ModelPart wing_l;
	private final ModelPart wing_l_outer;
	private final ModelPart wing_r;
	private final ModelPart wing_r_outer;
	private final ModelPart leg_l;
	private final ModelPart leg_l_shin;
	private final ModelPart leg_l_foot;
	private final ModelPart leg_r;
	private final ModelPart leg_r_shin;
	private final ModelPart leg_r_foot;

	private final KeyframeAnimation idleAnimation;
	private final KeyframeAnimation walkAnimation;
	private final KeyframeAnimation flyAnimation;
	private final KeyframeAnimation attackAnimation;
	private final KeyframeAnimation ruffleAnimation;
	private final KeyframeAnimation takeoffAnimation;
	private final KeyframeAnimation landingAnimation;

	public MossyLogOwlModel(ModelPart modelRoot) {
		super(modelRoot);
		this.root = modelRoot.getChild("root");
		this.body_root = this.root.getChild("body_root");
		this.torso = this.body_root.getChild("torso");
		this.neck_pivot = this.torso.getChild("neck_pivot");
		this.head_group = this.neck_pivot.getChild("head_group");
		this.tail_group = this.torso.getChild("tail_group");
		this.wing_l = this.torso.getChild("wing_l");
		this.wing_l_outer = this.wing_l.getChild("wing_l_outer");
		this.wing_r = this.torso.getChild("wing_r");
		this.wing_r_outer = this.wing_r.getChild("wing_r_outer");
		this.leg_l = this.body_root.getChild("leg_l");
		this.leg_l_shin = this.leg_l.getChild("leg_l_shin");
		this.leg_l_foot = this.leg_l_shin.getChild("leg_l_foot");
		this.leg_r = this.body_root.getChild("leg_r");
		this.leg_r_shin = this.leg_r.getChild("leg_r_shin");
		this.leg_r_foot = this.leg_r_shin.getChild("leg_r_foot");

		this.idleAnimation = MossyLogOwlAnimations.IDLE.bake(modelRoot);
		this.walkAnimation = MossyLogOwlAnimations.WALK.bake(modelRoot);
		this.flyAnimation = MossyLogOwlAnimations.FLY.bake(modelRoot);
		this.attackAnimation = MossyLogOwlAnimations.ATTACK.bake(modelRoot);
		this.ruffleAnimation = MossyLogOwlAnimations.RUFFLE.bake(modelRoot);
		this.takeoffAnimation = MossyLogOwlAnimations.TAKEOFF.bake(modelRoot);
		this.landingAnimation = MossyLogOwlAnimations.LANDING.bake(modelRoot);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition body_root = root.addOrReplaceChild("body_root", CubeListBuilder.create(), PartPose.offset(0.0F, -4.5F, 0.0F));

		PartDefinition torso = body_root.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -6.5F, -5.0F, 14.0F, 12.0F, 10.0F, new CubeDeformation(0.0F))
				.texOffs(40, 22).addBox(-5.0F, -3.7F, -5.22F, 10.0F, 8.0F, 1.0F, new CubeDeformation(0.01F))
				.texOffs(38, 0).addBox(-5.0F, -5.0F, 4.22F, 10.0F, 9.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, -5.0F, 0.5F));

		PartDefinition neck_pivot = torso.addOrReplaceChild("neck_pivot", CubeListBuilder.create(), PartPose.offset(0.0F, -6.4F, -1.0F));

		PartDefinition head_group = neck_pivot.addOrReplaceChild("head_group", CubeListBuilder.create().texOffs(0, 22).addBox(-6.0F, -8.0F, -4.0F, 12.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
				.texOffs(20, 44).addBox(-6.8F, -9.8F, -1.5F, 3.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(20, 44).mirror().addBox(3.8F, -9.8F, -1.5F, 3.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(0, 0).addBox(-1.0F, -3.8F, -5.3F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -0.1F, 0.0F));

		PartDefinition tail_group = torso.addOrReplaceChild("tail_group", CubeListBuilder.create().texOffs(28, 39).addBox(-3.0F, -0.8F, -0.2F, 6.0F, 1.0F, 3.0F, new CubeDeformation(0.02F))
				.texOffs(0, 38).addBox(-2.0F, -0.5F, 0.0F, 4.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.3F, 4.3F, -0.8029F, 0.0F, 0.0F));
		tail_group.addOrReplaceChild("tail_side_l_r1", CubeListBuilder.create().texOffs(48, 10).addBox(-1.0F, -0.5F, 0.0F, 2.0F, 1.0F, 6.0F, new CubeDeformation(-0.02F)), PartPose.offsetAndRotation(-2.4F, -0.1F, 0.0F, 0.0F, -0.1745F, 0.0F));
		tail_group.addOrReplaceChild("tail_side_r_r1", CubeListBuilder.create().texOffs(48, 10).mirror().addBox(-1.0F, -0.5F, 0.0F, 2.0F, 1.0F, 6.0F, new CubeDeformation(-0.02F)).mirror(false), PartPose.offsetAndRotation(2.4F, -0.1F, 0.0F, 0.0F, 0.1745F, 0.0F));

		PartDefinition wing_l = torso.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(40, 31).addBox(-6.0F, -1.0F, -2.5F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.0F))
				.texOffs(15, 38).addBox(-4.0F, -1.3F, -2.2F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.02F))
				.texOffs(0, 46).addBox(-6.0F, -0.2F, 1.5F, 4.0F, 1.0F, 2.0F, new CubeDeformation(-0.02F)), PartPose.offsetAndRotation(-7.1F, -4.7F, -1.7F, 0.0F, 0.5934F, -1.4835F));

		PartDefinition wing_l_outer = wing_l.addOrReplaceChild("wing_l_outer", CubeListBuilder.create().texOffs(28, 46).addBox(-4.0F, -0.6F, -2.5F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(47, 43).addBox(-5.0F, -0.5F, -0.5F, 5.0F, 1.0F, 2.0F, new CubeDeformation(-0.02F))
				.texOffs(31, 43).addBox(-6.0F, -0.4F, 1.5F, 6.0F, 1.0F, 2.0F, new CubeDeformation(-0.04F)), PartPose.offset(-6.0F, 0.0F, 0.0F));

		PartDefinition wing_r = torso.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(40, 31).mirror().addBox(0.0F, -1.0F, -2.5F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(15, 38).mirror().addBox(0.0F, -1.3F, -2.2F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.02F)).mirror(false)
				.texOffs(0, 46).mirror().addBox(2.0F, -0.2F, 1.5F, 4.0F, 1.0F, 2.0F, new CubeDeformation(-0.02F)).mirror(false), PartPose.offsetAndRotation(7.1F, -4.7F, -1.7F, 0.0F, -0.5934F, 1.4835F));

		PartDefinition wing_r_outer = wing_r.addOrReplaceChild("wing_r_outer", CubeListBuilder.create().texOffs(28, 46).mirror().addBox(0.0F, -0.6F, -2.5F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(47, 43).mirror().addBox(0.0F, -0.5F, -0.5F, 5.0F, 1.0F, 2.0F, new CubeDeformation(-0.02F)).mirror(false)
				.texOffs(31, 43).mirror().addBox(0.0F, -0.4F, 1.5F, 6.0F, 1.0F, 2.0F, new CubeDeformation(-0.04F)).mirror(false), PartPose.offset(6.0F, 0.0F, 0.0F));

		PartDefinition leg_l = body_root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(48, 17).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.2F, 0.0F, 0.0F));

		PartDefinition leg_l_shin = leg_l.addOrReplaceChild("leg_l_shin", CubeListBuilder.create().texOffs(0, 5).addBox(-1.0F, -0.3F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 1.0F, 0.0F));

		PartDefinition leg_l_foot = leg_l_shin.addOrReplaceChild("leg_l_foot", CubeListBuilder.create().texOffs(46, 39).addBox(-2.0F, -0.3F, -1.5F, 4.0F, 1.0F, 3.0F, new CubeDeformation(-0.02F))
				.texOffs(0, 22).addBox(0.9F, 0.0F, -3.5F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
				.texOffs(0, 22).addBox(-0.5F, 0.0F, -3.8F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
				.texOffs(0, 22).addBox(-1.9F, 0.0F, -3.5F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
				.texOffs(32, 22).addBox(-1.0F, 0.0F, 1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 2.5F, 0.0F));

		PartDefinition leg_r = body_root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(48, 17).mirror().addBox(-1.5F, -0.5F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(3.2F, 0.0F, 0.0F));

		PartDefinition leg_r_shin = leg_r.addOrReplaceChild("leg_r_shin", CubeListBuilder.create().texOffs(0, 5).mirror().addBox(-1.0F, -0.3F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 1.0F, 0.0F));

		PartDefinition leg_r_foot = leg_r_shin.addOrReplaceChild("leg_r_foot", CubeListBuilder.create().texOffs(46, 39).mirror().addBox(-2.0F, -0.3F, -1.5F, 4.0F, 1.0F, 3.0F, new CubeDeformation(-0.02F)).mirror(false)
				.texOffs(0, 22).mirror().addBox(-1.9F, 0.0F, -3.5F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(0, 22).mirror().addBox(-0.5F, 0.0F, -3.8F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(0, 22).mirror().addBox(0.9F, 0.0F, -3.5F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(32, 22).mirror().addBox(-1.0F, 0.0F, 1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 2.5F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void setupAnim(MossyLogOwlRenderState state) {
		super.setupAnim(state);
		if (state.takeoffAnimationState.isStarted()) {
			this.takeoffAnimation.apply(state.takeoffAnimationState, state.ageInTicks);
		} else if (state.landingAnimationState.isStarted()) {
			this.landingAnimation.apply(state.landingAnimationState, state.ageInTicks);
		} else if (state.isFlying) {
			this.flyAnimation.apply(state.flyAnimationState, state.ageInTicks);
		} else if (state.walkAnimationState.isStarted()) {
			this.walkAnimation.apply(state.walkAnimationState, state.ageInTicks);
		} else {
			this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
		}

		if (state.ruffleAnimationState.isStarted()) {
			this.ruffleAnimation.apply(state.ruffleAnimationState, state.ageInTicks);
		}
		if (state.attackAnimationState.isStarted()) {
			this.attackAnimation.apply(state.attackAnimationState, state.ageInTicks);
		}

		float clampedYaw = Mth.clamp(state.yRot, -75.0F, 75.0F) * Mth.DEG_TO_RAD;
		float clampedPitch = Mth.clamp(state.xRot, -32.0F, 32.0F) * Mth.DEG_TO_RAD;
		this.neck_pivot.yRot += clampedYaw * 0.30F;
		this.head_group.yRot += clampedYaw * 0.70F;
		this.head_group.xRot += clampedPitch * 0.75F;
	}
}
