package ddraig.net.entropica.client.model;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.fungal_mud_sow.FungalMudSowRenderState;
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
 * M1 — Fungal Mud-Sow ({@code entropica:fungal_mud_sow}, Canonical Fauna 16).
 * {@code 128x128} non-overlapping box-UV cuboid model matching {@code fauna_16.png}:
 * stocky peat-soil wild sow torso, draped mossy leaf-cape + side moss fringes, wild sow head with
 * muddy snout, two small curved bone tusks, floppy ears, short mud-tufted tail, 4 stocky mud-caked legs,
 * and 3 stemmed red-and-white dorsal mushrooms ({@code shroom1}, {@code shroom2}, {@code shroom3})
 * toggled by {@link FungalMudSowRenderState#hasMushrooms}.
 */
public class FungalMudSowModel extends EntityModel<FungalMudSowRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fungal_mud_sow"), "main");
    public static final ModelLayerLocation MODEL_LOCATION = LAYER_LOCATION;

    private final ModelPart root;
    private final ModelPart body_root;
    private final ModelPart moss_fringe_l;
    private final ModelPart moss_fringe_r;
    private final ModelPart head_grp;
    private final ModelPart ear_l;
    private final ModelPart ear_r;
    private final ModelPart tail_grp;
    private final ModelPart shroom1;
    private final ModelPart shroom2;
    private final ModelPart shroom3;
    private final ModelPart leg_fl;
    private final ModelPart leg_fr;
    private final ModelPart leg_bl;
    private final ModelPart leg_br;

    public FungalMudSowModel(ModelPart modelRoot) {
        super(modelRoot, RenderType::entityCutoutNoCull);
        this.root = modelRoot.getChild("root");
        this.body_root = this.root.getChild("body_root");
        this.moss_fringe_l = this.body_root.getChild("moss_fringe_l");
        this.moss_fringe_r = this.body_root.getChild("moss_fringe_r");
        this.head_grp = this.body_root.getChild("head_grp");
        this.ear_l = this.head_grp.getChild("ear_l");
        this.ear_r = this.head_grp.getChild("ear_r");
        this.tail_grp = this.body_root.getChild("tail_grp");
        this.shroom1 = this.body_root.getChild("shroom1");
        this.shroom2 = this.body_root.getChild("shroom2");
        this.shroom3 = this.body_root.getChild("shroom3");
        this.leg_fl = this.body_root.getChild("leg_fl");
        this.leg_fr = this.body_root.getChild("leg_fr");
        this.leg_bl = this.body_root.getChild("leg_bl");
        this.leg_br = this.body_root.getChild("leg_br");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition body_root = root.addOrReplaceChild("body_root", CubeListBuilder.create()
                        // Stocky peat-soil wild sow torso (12x9x16)
                        .texOffs(0, 0).addBox(-6.0F, -5.0F, -7.0F, 12.0F, 9.0F, 16.0F, new CubeDeformation(0.0F))
                        // Draped mossy leaf-cape (12x6x16 with ragged hanging moss border)
                        .texOffs(0, 26).addBox(-6.0F, -5.15F, -7.0F, 12.0F, 6.0F, 16.0F, new CubeDeformation(0.28F))
                        // Raised mossy spine turf crest (8x1x12)
                        .texOffs(0, 50).addBox(-4.0F, -5.8F, -5.0F, 8.0F, 1.0F, 12.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -9.0F, 0.0F));

        // 3D Draped side moss fringes along left & right flanks
        body_root.addOrReplaceChild("moss_fringe_l", CubeListBuilder.create()
                        .texOffs(58, 0).addBox(-0.8F, 0.0F, -7.0F, 1.0F, 4.0F, 14.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-6.0F, -3.8F, 1.0F, 0.0F, 0.0F, 0.14F));

        body_root.addOrReplaceChild("moss_fringe_r", CubeListBuilder.create()
                        .texOffs(58, 20).addBox(-0.2F, 0.0F, -7.0F, 1.0F, 4.0F, 14.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(6.0F, -3.8F, 1.0F, 0.0F, 0.0F, -0.14F));

        // Wild boar / sow head with muddy snout, two small curved bone tusks, and floppy ears
        PartDefinition head_grp = body_root.addOrReplaceChild("head_grp", CubeListBuilder.create()
                        .texOffs(0, 65).addBox(-4.5F, -4.2F, -5.5F, 9.0F, 8.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(32, 65).addBox(-2.5F, -0.5F, -7.5F, 5.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -0.5F, -7.0F));

        head_grp.addOrReplaceChild("tusk_l", CubeListBuilder.create()
                        .texOffs(48, 65).addBox(-0.5F, -1.8F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-2.6F, 1.8F, -6.4F, 0.38F, -0.18F, -0.22F));

        head_grp.addOrReplaceChild("tusk_r", CubeListBuilder.create()
                        .texOffs(54, 65).addBox(-0.5F, -1.8F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(2.6F, 1.8F, -6.4F, 0.38F, 0.18F, 0.22F));

        head_grp.addOrReplaceChild("ear_l", CubeListBuilder.create()
                        .texOffs(32, 72).addBox(-3.0F, -0.5F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-3.8F, -3.7F, -2.8F, 0.18F, 0.16F, -0.68F));

        head_grp.addOrReplaceChild("ear_r", CubeListBuilder.create()
                        .texOffs(46, 72).addBox(0.0F, -0.5F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(3.8F, -3.7F, -2.8F, 0.18F, -0.16F, 0.68F));

        // Short mud-tufted tail
        body_root.addOrReplaceChild("tail_grp", CubeListBuilder.create()
                        .texOffs(60, 65).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(68, 65).addBox(-1.0F, 0.8F, 1.2F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -0.5F, 9.0F, 0.28F, 0.0F, 0.0F));

        // 3 Stemmed red-and-white dorsal mushrooms (shroom1, shroom2, shroom3)
        body_root.addOrReplaceChild("shroom1", CubeListBuilder.create()
                        .texOffs(0, 82).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(10, 82).addBox(-2.5F, -4.6F, -2.5F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(32, 82).addBox(-1.5F, -5.5F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-2.1F, -5.5F, -3.0F, 0.14F, 0.52F, -0.16F));

        body_root.addOrReplaceChild("shroom2", CubeListBuilder.create()
                        .texOffs(0, 91).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(10, 91).addBox(-2.5F, -5.6F, -2.5F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(32, 91).addBox(-1.5F, -6.5F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(1.4F, -5.6F, 0.8F, -0.08F, -0.68F, 0.10F));

        body_root.addOrReplaceChild("shroom3", CubeListBuilder.create()
                        .texOffs(0, 100).addBox(-1.0F, -2.6F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(10, 100).addBox(-2.0F, -4.2F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(28, 100).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(2.2F, -5.4F, 4.8F, -0.15F, 0.28F, 0.18F));

        // 4 Stocky mud-caked legs with flared upper shoulder/haunch cuffs
        body_root.addOrReplaceChild("leg_fl", CubeListBuilder.create()
                        .texOffs(90, 0).addBox(-2.1F, -1.5F, -2.5F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.12F))
                        .texOffs(90, 40).addBox(-2.0F, 2.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-4.1F, 2.0F, -4.5F));

        body_root.addOrReplaceChild("leg_fr", CubeListBuilder.create()
                        .texOffs(90, 10).addBox(-1.9F, -1.5F, -2.5F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.12F))
                        .texOffs(90, 50).addBox(-2.0F, 2.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(4.1F, 2.0F, -4.5F));

        body_root.addOrReplaceChild("leg_bl", CubeListBuilder.create()
                        .texOffs(90, 20).addBox(-2.1F, -1.5F, -2.5F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.12F))
                        .texOffs(90, 60).addBox(-2.0F, 2.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-4.1F, 2.0F, 6.0F));

        body_root.addOrReplaceChild("leg_br", CubeListBuilder.create()
                        .texOffs(90, 30).addBox(-1.9F, -1.5F, -2.5F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.12F))
                        .texOffs(90, 70).addBox(-2.0F, 2.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(4.1F, 2.0F, 6.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(FungalMudSowRenderState state) {
        super.setupAnim(state);

        // Toggle dorsal mushrooms visibility when sheared/regrown
        this.shroom1.visible = state.hasMushrooms;
        this.shroom2.visible = state.hasMushrooms;
        this.shroom3.visible = state.hasMushrooms;

        float age = state.ageInTicks;
        float walkPos = state.walkAnimationPos;
        float walkSpeed = state.walkAnimationSpeed;

        // Head look tracking
        float clampedYaw = Mth.clamp(state.yRot, -35.0F, 35.0F) * Mth.DEG_TO_RAD;
        float clampedPitch = Mth.clamp(state.xRot, -22.0F, 22.0F) * Mth.DEG_TO_RAD;
        this.head_grp.yRot += clampedYaw * 0.70F;
        this.head_grp.xRot += clampedPitch * 0.65F;

        // Smooth quadruped walk cycle
        float strideA = Mth.cos(walkPos * 0.6662F) * 1.15F * walkSpeed;
        float strideB = Mth.cos(walkPos * 0.6662F + Mth.PI) * 1.15F * walkSpeed;
        this.leg_fl.xRot += strideA;
        this.leg_br.xRot += strideA;
        this.leg_fr.xRot += strideB;
        this.leg_bl.xRot += strideB;

        float walkBounce = Math.abs(Mth.sin(walkPos * 0.6662F)) * 0.55F * walkSpeed;
        this.body_root.y -= walkBounce;
        this.body_root.zRot += Mth.sin(walkPos * 0.6662F) * 0.04F * walkSpeed;

        // Subtle moss fringe & dorsal mushroom sway
        float fringeSway = Mth.sin(age * 0.09F) * 0.04F + Math.abs(strideA) * 0.08F;
        this.moss_fringe_l.zRot += fringeSway;
        this.moss_fringe_r.zRot -= fringeSway;
        if (state.hasMushrooms) {
            float shroomBob = Mth.sin(age * 0.11F) * 0.03F + Mth.sin(walkPos * 0.6662F) * 0.05F * walkSpeed;
            this.shroom1.zRot += shroomBob;
            this.shroom2.xRot -= shroomBob * 0.8F;
            this.shroom3.zRot -= shroomBob;
        }

        // Idle floppy ear twitch & mud-tufted tail wag
        float earTwitchL = Mth.sin(age * 0.12F) * 0.05F + Math.max(0.0F, Mth.sin(age * 0.37F)) * 0.07F;
        float earTwitchR = Mth.sin(age * 0.12F + 1.1F) * 0.05F + Math.max(0.0F, Mth.sin(age * 0.31F + 2.0F)) * 0.07F;
        this.ear_l.zRot -= earTwitchL + walkBounce * 0.14F;
        this.ear_r.zRot += earTwitchR + walkBounce * 0.14F;
        this.tail_grp.yRot += Mth.sin(age * 0.18F) * 0.18F + Mth.sin(walkPos * 0.6662F) * 0.25F * walkSpeed;
        this.tail_grp.xRot += Mth.cos(age * 0.11F) * 0.06F;

        // Playful mud / moss wallow body roll (state.wallowProgress in [0..1])
        if (state.wallowProgress > 0.001F) {
            float p = state.wallowProgress;
            float env = Mth.sin(p * Mth.PI);
            float rollWave = Mth.sin(p * Mth.TWO_PI * 1.5F);
            this.body_root.y += env * 2.4F;
            this.body_root.zRot += env * rollWave * 0.82F;
            this.head_grp.zRot -= env * rollWave * 0.22F;
            this.head_grp.xRot += env * 0.15F;
            this.ear_l.zRot -= env * 0.30F;
            this.ear_r.zRot += env * 0.30F;

            float kick = Mth.sin(p * Mth.TWO_PI * 3.0F) * 0.45F * env;
            this.leg_fl.xRot += kick;
            this.leg_br.xRot -= kick;
            this.leg_fr.xRot -= kick;
            this.leg_bl.xRot += kick;
        }

        // Defensive Poison Headbutt pitch & tusk toss (state.headbuttAnim in [0..1])
        if (state.headbuttAnim > 0.001F) {
            float h = state.headbuttAnim;
            float headPitch;
            if (h < 0.35F) {
                // Quick downward dip wind-up
                headPitch = (h / 0.35F) * 0.45F;
            } else {
                // Sharp upward tusk-toss follow-through
                float t = (h - 0.35F) / 0.65F;
                headPitch = Mth.lerp(t, -0.62F, 0.0F);
            }
            this.head_grp.xRot += headPitch;
            this.head_grp.z -= Mth.sin(h * Mth.PI) * 1.35F;
            this.body_root.xRot += headPitch * 0.22F;
        }
    }
}
