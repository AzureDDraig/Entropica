package ddraig.net.entropica.client.renderer.boreal_mire_badger;

import ddraig.net.entropica.Entropica;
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
 * Exact 56-cube, 26-group Blockbench EntityModel for Boreal Mire-Badger (entropica:boreal_mire_badger),
 * using LayerDefinition.create(mesh, 64, 64) logical Box-UVs mapped onto the 128x128 (32x HD)
 * full-square texture atlas (boreal_mire_badger.png + boreal_mire_badger_glow.png).
 * Flat-footed Y = 0.000 rest pose in Blockbench maps cleanly to Y = 24.0F in Mojmap.
 */
public class BorealMireBadgerModel extends EntityModel<BorealMireBadgerRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "boreal_mire_badger"), "main"
    );
    public static final ModelLayerLocation MODEL_LOCATION = LAYER_LOCATION;

    private final ModelPart root_grp;
    private final ModelPart body_grp;
    private final ModelPart chest_grp;
    private final ModelPart spore_fore_grp;
    private final ModelPart neck_grp;
    private final ModelPart head_grp;
    private final ModelPart jaw_grp;
    private final ModelPart ear_l_grp;
    private final ModelPart ear_r_grp;
    private final ModelPart abdomen_grp;
    private final ModelPart spore_mid_grp;
    private final ModelPart spore_aft_grp;
    private final ModelPart tail_1_grp;
    private final ModelPart tail_2_grp;
    private final ModelPart leg_fl_grp;
    private final ModelPart shin_fl_grp;
    private final ModelPart paw_fl_grp;
    private final ModelPart leg_fr_grp;
    private final ModelPart shin_fr_grp;
    private final ModelPart paw_fr_grp;
    private final ModelPart leg_bl_grp;
    private final ModelPart shin_bl_grp;
    private final ModelPart paw_bl_grp;
    private final ModelPart leg_br_grp;
    private final ModelPart shin_br_grp;
    private final ModelPart paw_br_grp;

    private final KeyframeAnimation idleAnimation;
    private final KeyframeAnimation walkAnimation;
    private final KeyframeAnimation peatDigForageAnimation;
    private final KeyframeAnimation clawSwipeSnortAnimation;
    private final KeyframeAnimation sporeCoatShakeAnimation;
    private final KeyframeAnimation hurtAnimation;
    private final KeyframeAnimation deathAnimation;

    public BorealMireBadgerModel(ModelPart modelRoot) {
        super(modelRoot);
        this.root_grp = modelRoot.getChild("root_grp");
        this.body_grp = this.root_grp.getChild("body_grp");
        this.chest_grp = this.body_grp.getChild("chest_grp");
        this.spore_fore_grp = this.chest_grp.getChild("spore_fore_grp");
        this.neck_grp = this.chest_grp.getChild("neck_grp");
        this.head_grp = this.neck_grp.getChild("head_grp");
        this.jaw_grp = this.head_grp.getChild("jaw_grp");
        this.ear_l_grp = this.head_grp.getChild("ear_l_grp");
        this.ear_r_grp = this.head_grp.getChild("ear_r_grp");
        this.abdomen_grp = this.body_grp.getChild("abdomen_grp");
        this.spore_mid_grp = this.abdomen_grp.getChild("spore_mid_grp");
        this.spore_aft_grp = this.abdomen_grp.getChild("spore_aft_grp");
        this.tail_1_grp = this.abdomen_grp.getChild("tail_1_grp");
        this.tail_2_grp = this.tail_1_grp.getChild("tail_2_grp");
        this.leg_fl_grp = this.chest_grp.getChild("leg_fl_grp");
        this.shin_fl_grp = this.leg_fl_grp.getChild("shin_fl_grp");
        this.paw_fl_grp = this.shin_fl_grp.getChild("paw_fl_grp");
        this.leg_fr_grp = this.chest_grp.getChild("leg_fr_grp");
        this.shin_fr_grp = this.leg_fr_grp.getChild("shin_fr_grp");
        this.paw_fr_grp = this.shin_fr_grp.getChild("paw_fr_grp");
        this.leg_bl_grp = this.abdomen_grp.getChild("leg_bl_grp");
        this.shin_bl_grp = this.leg_bl_grp.getChild("shin_bl_grp");
        this.paw_bl_grp = this.shin_bl_grp.getChild("paw_bl_grp");
        this.leg_br_grp = this.abdomen_grp.getChild("leg_br_grp");
        this.shin_br_grp = this.leg_br_grp.getChild("shin_br_grp");
        this.paw_br_grp = this.shin_br_grp.getChild("paw_br_grp");

        this.idleAnimation = BorealMireBadgerAnimations.IDLE.bake(modelRoot);
        this.walkAnimation = BorealMireBadgerAnimations.WALK.bake(modelRoot);
        this.peatDigForageAnimation = BorealMireBadgerAnimations.PEAT_DIG_FORAGE.bake(modelRoot);
        this.clawSwipeSnortAnimation = BorealMireBadgerAnimations.CLAW_SWIPE_SNORT.bake(modelRoot);
        this.sporeCoatShakeAnimation = BorealMireBadgerAnimations.SPORE_COAT_SHAKE.bake(modelRoot);
        this.hurtAnimation = BorealMireBadgerAnimations.HURT.bake(modelRoot);
        this.deathAnimation = BorealMireBadgerAnimations.DEATH.bake(modelRoot);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root_grp = partdefinition.addOrReplaceChild(
                "root_grp",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F)
        );

        PartDefinition body_grp = root_grp.addOrReplaceChild(
                "body_grp",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, -8.5F, 0.0F)
        );

        PartDefinition chest_grp = body_grp.addOrReplaceChild(
                "chest_grp",
                CubeListBuilder.create()
                        .texOffs(0, 33).addBox(-4.5F, -3.7F, -6.0F, 9.0F, 7.0F, 7.0F, new CubeDeformation(0.0F))
                        .texOffs(38, 57).addBox(-3.5F, -4.2F, -5.3F, 7.0F, 1.0F, 6.0F, new CubeDeformation(0.04F)),
                PartPose.offset(0.0F, -0.3F, -1.5F)
        );
        chest_grp.addOrReplaceChild(
                "shoulder_cape_l_r1",
                CubeListBuilder.create()
                        .texOffs(29, 44).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(4.3F, -2.4F, -2.5F, 0.0F, 0.0F, 0.1396F)
        );
        chest_grp.addOrReplaceChild(
                "shoulder_cape_r_r1",
                CubeListBuilder.create()
                        .texOffs(23, 20).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-4.3F, -2.4F, -2.5F, 0.0F, 0.0F, -0.1396F)
        );

        chest_grp.addOrReplaceChild(
                "spore_fore_grp",
                CubeListBuilder.create()
                        .texOffs(25, 0).addBox(-1.0F, -1.8F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(38, 8).addBox(-2.0F, -2.5F, -1.5F, 4.0F, 1.0F, 3.0F, new CubeDeformation(0.04F))
                        .texOffs(0, 52).addBox(1.2F, -1.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -4.0F, -3.0F)
        );

        PartDefinition neck_grp = chest_grp.addOrReplaceChild(
                "neck_grp",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -3.6F, -3.0F, 7.0F, 6.0F, 4.0F, new CubeDeformation(-0.04F))
                        .texOffs(28, 0).addBox(-2.5F, 0.6F, -3.1F, 5.0F, 3.0F, 3.0F, new CubeDeformation(-0.02F)),
                PartPose.offset(0.0F, -0.4F, -6.0F)
        );

        PartDefinition head_grp = neck_grp.addOrReplaceChild(
                "head_grp",
                CubeListBuilder.create()
                        .texOffs(0, 15).addBox(-3.5F, -2.8F, -4.0F, 7.0F, 5.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(36, 14).addBox(0.8F, -3.0F, -4.3F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.03F))
                        .texOffs(18, 0).addBox(-2.8F, -3.0F, -4.3F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.03F))
                        .texOffs(48, 8).addBox(-2.0F, -0.2F, -8.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(17, 7).addBox(-1.0F, -0.7F, -7.8F, 2.0F, 1.0F, 5.0F, new CubeDeformation(0.03F)),
                PartPose.offset(0.0F, -0.2F, -2.7F)
        );
        head_grp.addOrReplaceChild(
                "cheek_tuft_l_r1",
                CubeListBuilder.create()
                        .texOffs(52, 26).addBox(-1.0F, -1.5F, 0.0F, 2.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(3.8F, 1.1F, -3.2F, 0.0F, 0.1745F, 0.0F)
        );
        head_grp.addOrReplaceChild(
                "cheek_tuft_r_r1",
                CubeListBuilder.create()
                        .texOffs(42, 14).addBox(-1.0F, -1.5F, 0.0F, 2.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-3.8F, 1.1F, -3.2F, 0.0F, -0.1745F, 0.0F)
        );

        head_grp.addOrReplaceChild(
                "jaw_grp",
                CubeListBuilder.create()
                        .texOffs(26, 6).addBox(-1.5F, 0.0F, -4.0F, 3.0F, 1.0F, 4.0F, new CubeDeformation(-0.02F))
                        .texOffs(49, 35).addBox(0.8F, -0.7F, -3.7F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.14F))
                        .texOffs(49, 41).addBox(-1.8F, -0.7F, -3.7F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.14F)),
                PartPose.offset(0.0F, 1.8F, -3.6F)
        );

        head_grp.addOrReplaceChild(
                "ear_l_grp",
                CubeListBuilder.create()
                        .texOffs(31, 13).addBox(-0.8F, -1.6F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(3.0F, -2.2F, -1.6F, 0.0F, 0.0F, -0.2094F)
        );

        head_grp.addOrReplaceChild(
                "ear_r_grp",
                CubeListBuilder.create()
                        .texOffs(32, 40).addBox(-1.2F, -1.6F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-3.0F, -2.2F, -1.6F, 0.0F, 0.0F, 0.2094F)
        );

        PartDefinition leg_fl_grp = chest_grp.addOrReplaceChild(
                "leg_fl_grp",
                CubeListBuilder.create()
                        .texOffs(33, 18).addBox(-1.5F, -1.3F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(3.6F, 1.3F, -3.7F)
        );

        PartDefinition shin_fl_grp = leg_fl_grp.addOrReplaceChild(
                "shin_fl_grp",
                CubeListBuilder.create()
                        .texOffs(40, 29).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.12F)),
                PartPose.offset(0.0F, 3.5F, 0.2F)
        );

        shin_fl_grp.addOrReplaceChild(
                "paw_fl_grp",
                CubeListBuilder.create()
                        .texOffs(25, 34).addBox(-1.5F, -0.2F, -2.2F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(23, 23).addBox(-1.5F, 0.8F, -3.9F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F))
                        .texOffs(38, 60).addBox(-0.5F, 0.8F, -4.1F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F))
                        .texOffs(58, 60).addBox(0.5F, 0.8F, -3.9F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F)),
                PartPose.offset(0.0F, 2.2F, -0.3F)
        );

        PartDefinition leg_fr_grp = chest_grp.addOrReplaceChild(
                "leg_fr_grp",
                CubeListBuilder.create()
                        .texOffs(52, 18).addBox(-1.5F, -1.3F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-3.6F, 1.3F, -3.7F)
        );

        PartDefinition shin_fr_grp = leg_fr_grp.addOrReplaceChild(
                "shin_fr_grp",
                CubeListBuilder.create()
                        .texOffs(40, 29).mirror().addBox(-1.5F, -0.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.12F)).mirror(false),
                PartPose.offset(0.0F, 3.5F, 0.2F)
        );

        shin_fr_grp.addOrReplaceChild(
                "paw_fr_grp",
                CubeListBuilder.create()
                        .texOffs(39, 35).addBox(-1.5F, -0.2F, -2.2F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 29).addBox(0.5F, 0.8F, -3.9F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F))
                        .texOffs(0, 37).addBox(-0.5F, 0.8F, -4.1F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F))
                        .texOffs(57, 49).addBox(-1.5F, 0.8F, -3.9F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F)),
                PartPose.offset(0.0F, 2.2F, -0.3F)
        );

        PartDefinition abdomen_grp = body_grp.addOrReplaceChild(
                "abdomen_grp",
                CubeListBuilder.create()
                        .texOffs(0, 47).addBox(-5.0F, -4.5F, -0.5F, 10.0F, 8.0F, 9.0F, new CubeDeformation(-0.02F))
                        .texOffs(0, 25).addBox(-4.0F, -5.0F, 0.1F, 8.0F, 1.0F, 7.0F, new CubeDeformation(0.04F))
                        .texOffs(44, 0).addBox(-3.5F, -3.2F, 7.3F, 7.0F, 5.0F, 3.0F, new CubeDeformation(-0.03F)),
                PartPose.offset(0.0F, -0.5F, -0.5F)
        );
        abdomen_grp.addOrReplaceChild(
                "flank_skirt_l_r1",
                CubeListBuilder.create()
                        .texOffs(46, 45).addBox(-1.0F, 0.0F, -3.5F, 2.0F, 5.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(4.8F, -0.6F, 3.8F, 0.0F, 0.0F, 0.1222F)
        );
        abdomen_grp.addOrReplaceChild(
                "flank_skirt_r_r1",
                CubeListBuilder.create()
                        .texOffs(46, 45).mirror().addBox(-1.0F, 0.0F, -3.5F, 2.0F, 5.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(-4.8F, -0.6F, 3.8F, 0.0F, 0.0F, -0.1222F)
        );

        abdomen_grp.addOrReplaceChild(
                "spore_mid_grp",
                CubeListBuilder.create()
                        .texOffs(41, 0).addBox(-1.0F, -2.0F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(3, 10).addBox(-2.0F, -2.7F, -2.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.04F))
                        .texOffs(22, 4).addBox(1.7F, -1.2F, -0.7F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-1.2F, -4.4F, 2.0F, 0.0F, 0.0F, 0.0873F)
        );

        abdomen_grp.addOrReplaceChild(
                "spore_aft_grp",
                CubeListBuilder.create()
                        .texOffs(29, 47).addBox(-1.0F, -2.2F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(50, 14).addBox(-2.0F, -2.9F, -1.5F, 4.0F, 1.0F, 3.0F, new CubeDeformation(0.04F))
                        .texOffs(0, 47).addBox(-4.1F, -1.4F, -1.4F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(1.3F, -4.0F, 5.7F, 0.0F, 0.0F, -0.1047F)
        );

        PartDefinition tail_1_grp = abdomen_grp.addOrReplaceChild(
                "tail_1_grp",
                CubeListBuilder.create()
                        .texOffs(19, 13).addBox(-2.0F, -1.5F, 0.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -0.5F, 9.0F, 0.3142F, 0.0F, 0.0F)
        );

        tail_1_grp.addOrReplaceChild(
                "tail_2_grp",
                CubeListBuilder.create()
                        .texOffs(49, 39).addBox(-1.5F, -0.8F, -0.3F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 4.0F, -0.1745F, 0.0F, 0.0F)
        );

        PartDefinition leg_bl_grp = abdomen_grp.addOrReplaceChild(
                "leg_bl_grp",
                CubeListBuilder.create()
                        .texOffs(39, 41).addBox(-1.5F, -1.0F, -1.7F, 3.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(3.7F, 1.0F, 6.0F)
        );

        PartDefinition shin_bl_grp = leg_bl_grp.addOrReplaceChild(
                "shin_bl_grp",
                CubeListBuilder.create()
                        .texOffs(42, 23).addBox(-1.5F, -0.3F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.12F)),
                PartPose.offset(0.0F, 3.8F, 0.4F)
        );

        shin_bl_grp.addOrReplaceChild(
                "paw_bl_grp",
                CubeListBuilder.create()
                        .texOffs(49, 33).addBox(-1.5F, -0.2F, -2.0F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(18, 10).addBox(-1.3F, 0.8F, -3.1F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F))
                        .texOffs(45, 21).addBox(0.3F, 0.8F, -3.1F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offset(0.0F, 2.4F, -0.3F)
        );

        PartDefinition leg_br_grp = abdomen_grp.addOrReplaceChild(
                "leg_br_grp",
                CubeListBuilder.create()
                        .texOffs(39, 41).mirror().addBox(-1.5F, -1.0F, -1.7F, 3.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(-3.7F, 1.0F, 6.0F)
        );

        PartDefinition shin_br_grp = leg_br_grp.addOrReplaceChild(
                "shin_br_grp",
                CubeListBuilder.create()
                        .texOffs(42, 23).mirror().addBox(-1.5F, -0.3F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.12F)).mirror(false),
                PartPose.offset(0.0F, 3.8F, 0.4F)
        );

        shin_br_grp.addOrReplaceChild(
                "paw_br_grp",
                CubeListBuilder.create()
                        .texOffs(49, 33).mirror().addBox(-1.5F, -0.2F, -2.0F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(49, 50).addBox(0.3F, 0.8F, -3.1F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F))
                        .texOffs(45, 50).addBox(-1.3F, 0.8F, -3.1F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offset(0.0F, 2.4F, -0.3F)
        );

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(BorealMireBadgerRenderState state) {
        super.setupAnim(state);

        if (state.isBaby) {
            this.head_grp.xScale = 1.22F;
            this.head_grp.yScale = 1.22F;
            this.head_grp.zScale = 1.22F;
        }

        if (state.deathAnimationState.isStarted() || state.deathTime > 0.0F) {
            if (state.deathAnimationState.isStarted()) {
                this.deathAnimation.apply(state.deathAnimationState, state.ageInTicks);
            } else {
                this.deathAnimation.apply((long) (state.deathTime * 50.0F), 1.0F);
            }
            return;
        }

        if (state.clawSwipeSnortAnimationState.isStarted()) {
            this.clawSwipeSnortAnimation.apply(state.clawSwipeSnortAnimationState, state.ageInTicks);
        } else if (state.peatDigForageAnimationState.isStarted()) {
            this.peatDigForageAnimation.apply(state.peatDigForageAnimationState, state.ageInTicks);
        } else if (state.sporeCoatShakeAnimationState.isStarted()) {
            this.sporeCoatShakeAnimation.apply(state.sporeCoatShakeAnimationState, state.ageInTicks);
        } else if (state.hurtAnimationState.isStarted()) {
            this.hurtAnimation.apply(state.hurtAnimationState, state.ageInTicks);
        } else if (state.walkAnimationSpeed > 0.02F) {
            this.walkAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 2.4F, 2.5F);
        } else if (state.walkAnimationState.isStarted()) {
            this.walkAnimation.apply(state.walkAnimationState, state.ageInTicks);
        } else {
            this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
        }

        // Real-time 2-Bone Law-of-Cosines Mustelid Leg IK over uneven Boreal Heath hummocks & peat cuttings
        if (state.ikActive
                && state.ikBlend > 1.0E-3F
                && !state.peatDigForageAnimationState.isStarted()
                && !state.clawSwipeSnortAnimationState.isStarted()) {
            applyTerrainLegIK(state);
        }

        float clampedYaw = Mth.clamp(state.yRot, -40.0F, 40.0F) * Mth.DEG_TO_RAD;
        float clampedPitch = Mth.clamp(state.xRot, -24.0F, 24.0F) * Mth.DEG_TO_RAD;
        float lookBlend = (state.peatDigForageAnimationState.isStarted()
                || state.clawSwipeSnortAnimationState.isStarted()
                || state.sporeCoatShakeAnimationState.isStarted()
                || state.hurtAnimationState.isStarted())
                ? 0.16F
                : 1.0F;
        this.neck_grp.yRot += clampedYaw * 0.32F * lookBlend;
        this.head_grp.yRot += clampedYaw * 0.52F * lookBlend;
        this.head_grp.xRot += clampedPitch * 0.58F * lookBlend;
    }

    private void applyTerrainLegIK(BorealMireBadgerRenderState state) {
        float fl = state.ikFootFL;
        float fr = state.ikFootFR;
        float bl = state.ikFootBL;
        float br = state.ikFootBR;

        float maxAbs = Math.max(Math.max(Math.abs(fl), Math.abs(fr)), Math.max(Math.abs(bl), Math.abs(br)));
        if (maxAbs < 1.0E-3F) {
            return;
        }

        float blend = Mth.clamp(state.ikBlend, 0.0F, 1.0F);
        float modelScale = state.isBaby ? 0.55F : 1.05F;
        float unitsPerBlock = 16.0F / modelScale;

        float slopePitch = BorealMireBadgerLegIK.computeBodySlopePitch(fl, fr, bl, br) * blend;
        float slopeRoll = BorealMireBadgerLegIK.computeBodySlopeRoll(fl, fr, bl, br) * blend;
        float bodyLiftBlocks = BorealMireBadgerLegIK.computePelviThoracicOffsetBlocks(fl, fr, bl, br) * blend;
        float bodyLiftUnits = bodyLiftBlocks * unitsPerBlock;

        this.body_grp.y -= bodyLiftUnits;
        this.body_grp.xRot += slopePitch;
        this.body_grp.zRot += slopeRoll;

        this.neck_grp.xRot -= slopePitch * 0.35F;
        this.head_grp.xRot -= slopePitch * 0.30F;

        boolean walking = !state.sporeCoatShakeAnimationState.isStarted()
                && !state.hurtAnimationState.isStarted()
                && state.walkAnimationSpeed > 0.02F;

        float weightPairA = walking
                ? BorealMireBadgerLegIK.computeWalkStanceWeight(state.walkAnimationPos, state.walkAnimationSpeed, false)
                : 1.0F;
        float weightPairB = walking
                ? BorealMireBadgerLegIK.computeWalkStanceWeight(state.walkAnimationPos, state.walkAnimationSpeed, true)
                : 1.0F;

        float sinPitch = Mth.sin(slopePitch);
        float sinRoll = Mth.sin(slopeRoll);

        // Front-Left (legX = +3.6, legZ = -5.2) — Diagonal Pair A
        float hipUpFL = bodyLiftUnits + (-5.2F) * sinPitch - 3.6F * sinRoll;
        float dyFL = BorealMireBadgerLegIK.FRONT_REST_ANKLE_DY - blend * weightPairA * (fl * unitsPerBlock - hipUpFL);
        BorealMireBadgerLegIK.LegChainSolution solFL = BorealMireBadgerLegIK.solveFrontLegDelta(
                BorealMireBadgerLegIK.FRONT_REST_ANKLE_DZ, dyFL, 0.0F);
        this.leg_fl_grp.xRot += solFL.legPitchRad();
        this.shin_fl_grp.xRot += solFL.shinPitchRad();
        this.paw_fl_grp.xRot += solFL.pawPitchRad();
        this.paw_fl_grp.zRot -= slopeRoll * weightPairA;

        // Front-Right (legX = -3.6, legZ = -5.2) — Diagonal Pair B
        float hipUpFR = bodyLiftUnits + (-5.2F) * sinPitch - (-3.6F) * sinRoll;
        float dyFR = BorealMireBadgerLegIK.FRONT_REST_ANKLE_DY - blend * weightPairB * (fr * unitsPerBlock - hipUpFR);
        BorealMireBadgerLegIK.LegChainSolution solFR = BorealMireBadgerLegIK.solveFrontLegDelta(
                BorealMireBadgerLegIK.FRONT_REST_ANKLE_DZ, dyFR, 0.0F);
        this.leg_fr_grp.xRot += solFR.legPitchRad();
        this.shin_fr_grp.xRot += solFR.shinPitchRad();
        this.paw_fr_grp.xRot += solFR.pawPitchRad();
        this.paw_fr_grp.zRot -= slopeRoll * weightPairB;

        // Back-Left (legX = +3.7, legZ = +5.5) — Diagonal Pair B
        float hipUpBL = bodyLiftUnits + 5.5F * sinPitch - 3.7F * sinRoll;
        float dyBL = BorealMireBadgerLegIK.HIND_REST_ANKLE_DY - blend * weightPairB * (bl * unitsPerBlock - hipUpBL);
        BorealMireBadgerLegIK.LegChainSolution solBL = BorealMireBadgerLegIK.solveHindLegDelta(
                BorealMireBadgerLegIK.HIND_REST_ANKLE_DZ, dyBL, 0.0F);
        this.leg_bl_grp.xRot += solBL.legPitchRad();
        this.shin_bl_grp.xRot += solBL.shinPitchRad();
        this.paw_bl_grp.xRot += solBL.pawPitchRad();
        this.paw_bl_grp.zRot -= slopeRoll * weightPairB;

        // Back-Right (legX = -3.7, legZ = +5.5) — Diagonal Pair A
        float hipUpBR = bodyLiftUnits + 5.5F * sinPitch - (-3.7F) * sinRoll;
        float dyBR = BorealMireBadgerLegIK.HIND_REST_ANKLE_DY - blend * weightPairA * (br * unitsPerBlock - hipUpBR);
        BorealMireBadgerLegIK.LegChainSolution solBR = BorealMireBadgerLegIK.solveHindLegDelta(
                BorealMireBadgerLegIK.HIND_REST_ANKLE_DZ, dyBR, 0.0F);
        this.leg_br_grp.xRot += solBR.legPitchRad();
        this.shin_br_grp.xRot += solBR.shinPitchRad();
        this.paw_br_grp.xRot += solBR.pawPitchRad();
        this.paw_br_grp.zRot -= slopeRoll * weightPairA;
    }
}
