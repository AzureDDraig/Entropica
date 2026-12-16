package ddraig.net.entropica.client.renderer.blighted_groundskeeper;

import ddraig.net.entropica.Entropica;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * 19-box hunched caretaker EntityModel for {@code entropica:blighted_groundskeeper},
 * mapped 1:1 onto the disjoint 128x128 UV layout of {@code blighted_groundskeeper.png}
 * and {@code blighted_groundskeeper_glow.png}.
 */
public class BlightedGroundskeeperModel extends EntityModel<BlightedGroundskeeperRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "blighted_groundskeeper"), "main"
    );

    private final ModelPart rootGrp;
    private final ModelPart torso;
    private final ModelPart apron;
    private final ModelPart basket;
    private final ModelPart head;
    private final ModelPart hat;
    private final ModelPart armLeft;
    private final ModelPart armRight;
    private final ModelPart billhook;
    private final ModelPart legRight;
    private final ModelPart legLeft;

    public BlightedGroundskeeperModel(ModelPart modelRoot) {
        super(modelRoot);
        this.rootGrp = modelRoot.getChild("root_grp");
        this.torso = this.rootGrp.getChild("torso");
        this.apron = this.torso.getChild("apron");
        this.basket = this.torso.getChild("basket");
        this.head = this.torso.getChild("head");
        this.hat = this.head.getChild("hat");
        this.armLeft = this.torso.getChild("arm_left");
        this.armRight = this.torso.getChild("arm_right");
        this.billhook = this.armRight.getChild("billhook");
        this.legRight = this.rootGrp.getChild("leg_right");
        this.legLeft = this.rootGrp.getChild("leg_left");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition rootGrp = root.addOrReplaceChild("root_grp",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        rootGrp.addOrReplaceChild("leg_right",
                CubeListBuilder.create()
                        .texOffs(0, 72).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 10.0F, 4.0F),
                PartPose.offset(-2.4F, -10.0F, 0.0F));

        rootGrp.addOrReplaceChild("leg_left",
                CubeListBuilder.create()
                        .texOffs(16, 72).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 10.0F, 4.0F),
                PartPose.offset(2.4F, -10.0F, 0.0F));

        PartDefinition torso = rootGrp.addOrReplaceChild("torso",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -11.0F, -3.0F, 10.0F, 11.0F, 6.0F)
                        .texOffs(34, 0).addBox(-6.0F, -11.5F, -3.5F, 12.0F, 4.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, -10.0F, 0.5F, 0.22F, 0.0F, 0.0F));

        torso.addOrReplaceChild("apron",
                CubeListBuilder.create()
                        .texOffs(74, 0).addBox(-4.5F, 0.0F, -3.2F, 9.0F, 8.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, -0.18F, 0.0F, 0.0F));

        torso.addOrReplaceChild("basket",
                CubeListBuilder.create()
                        .texOffs(0, 52).addBox(-4.0F, 0.0F, 0.0F, 8.0F, 11.0F, 6.0F)
                        .texOffs(30, 52).addBox(-3.5F, -1.0F, 0.5F, 7.0F, 2.0F, 5.0F)
                        .texOffs(56, 52).addBox(-3.0F, -3.5F, 1.0F, 4.0F, 3.0F, 3.0F)
                        .texOffs(72, 52).addBox(0.8F, -2.5F, 2.0F, 3.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, -10.5F, 3.0F));

        PartDefinition head = torso.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-4.0F, -7.0F, -3.5F, 8.0F, 7.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, -11.0F, -1.5F, -0.16F, 0.0F, 0.0F));

        head.addOrReplaceChild("hat",
                CubeListBuilder.create()
                        .texOffs(0, 34).addBox(-7.5F, -1.0F, -7.0F, 15.0F, 2.0F, 14.0F)
                        .texOffs(60, 34).addBox(-4.5F, -5.0F, -4.0F, 9.0F, 4.0F, 8.0F)
                        .texOffs(96, 34).addBox(4.0F, -2.2F, -2.0F, 4.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -6.5F, 0.0F, -0.06F, 0.0F, 0.04F));

        torso.addOrReplaceChild("arm_left",
                CubeListBuilder.create()
                        .texOffs(32, 72).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F),
                PartPose.offsetAndRotation(6.2F, -9.5F, 0.0F, -0.18F, 0.0F, -0.08F));

        PartDefinition armRight = torso.addOrReplaceChild("arm_right",
                CubeListBuilder.create()
                        .texOffs(46, 72).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F),
                PartPose.offsetAndRotation(-6.2F, -9.5F, 0.0F, -0.65F, 0.12F, 0.08F));

        armRight.addOrReplaceChild("billhook",
                CubeListBuilder.create()
                        .texOffs(62, 72).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 18.0F, 2.0F)
                        .texOffs(72, 72).addBox(-1.0F, -18.0F, -3.5F, 2.0F, 6.0F, 5.0F)
                        .texOffs(88, 72).addBox(-1.0F, -19.5F, -6.5F, 2.0F, 3.0F, 5.0F)
                        .texOffs(104, 72).addBox(-1.0F, -16.8F, -6.0F, 2.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 9.5F, -1.0F, 1.05F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(BlightedGroundskeeperRenderState state) {
        super.setupAnim(state);
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float age = state.ageInTicks;
        float walkPos = state.walkAnimationPos;
        float walkSpd = state.walkAnimationSpeed;

        // Head look
        this.head.yRot += state.yRot * Mth.DEG_TO_RAD * 0.75F;
        this.head.xRot += state.xRot * Mth.DEG_TO_RAD * 0.65F;

        // Hunched breathing & basket sway
        float breath = Mth.sin(age * 0.08F) * 0.035F;
        this.torso.xRot += breath + (state.isAngry ? 0.08F : 0.0F);
        this.basket.xRot += Mth.sin(age * 0.08F + 0.9F) * 0.025F + Mth.abs(Mth.cos(walkPos * 0.6662F)) * 0.08F * walkSpd;
        this.hat.zRot += Mth.sin(age * 0.06F) * 0.02F;

        // Bipedal heavy shuffle gait
        this.legRight.xRot = Mth.cos(walkPos * 0.6662F) * 1.15F * walkSpd;
        this.legLeft.xRot = Mth.cos(walkPos * 0.6662F + Mth.PI) * 1.15F * walkSpd;
        this.apron.xRot += -Math.max(0.0F, Math.max(this.legRight.xRot, this.legLeft.xRot)) * 0.35F;

        this.armLeft.xRot += Mth.cos(walkPos * 0.6662F) * 0.65F * walkSpd + Mth.sin(age * 0.06F) * 0.04F;
        this.armRight.xRot += Mth.cos(walkPos * 0.6662F + Mth.PI) * 0.45F * walkSpd;

        // Peaceful bough-pruning animation
        if (state.isPruning) {
            float snip = Mth.sin(age * 0.38F);
            this.armRight.xRot = -1.35F + snip * 0.32F;
            this.armRight.yRot = -0.18F + Mth.cos(age * 0.19F) * 0.12F;
            this.billhook.xRot = 0.85F - snip * 0.22F;
            this.head.xRot -= 0.22F;
        }

        // Combat billhook cleave swing
        if (state.attackTicks > 0.0F) {
            float prog = 1.0F - (state.attackTicks / 12.0F);
            float arc = Mth.sin(prog * Mth.PI);
            this.armRight.xRot = -0.65F - arc * 1.45F;
            this.armRight.zRot = 0.08F - arc * 0.22F;
            this.torso.yRot = -arc * 0.24F;
        }
    }
}
