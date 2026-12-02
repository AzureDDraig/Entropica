package ddraig.net.entropica.client.renderer.vapor_mist_wolf;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.vapor_mist_wolf.VaporMistWolfEntity;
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
 * Exact 67-cube, 27-group Blockbench EntityModel for Vapor-Mist Wolf (entropica:vapor_mist_wolf),
 * using LayerDefinition.create(mesh, 64, 64) logical Box-UVs mapped onto the 128x128 (2x HD)
 * full-square texture atlas (vapor_mist_wolf.png + vapor_mist_wolf_glow.png).
 * Flat-footed Y = 0.000 rest pose in Blockbench maps cleanly to Y = 24.0F in Mojmap.
 */
public class VaporMistWolfModel extends EntityModel<VaporMistWolfRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vapor_mist_wolf"), "main"
    );
    public static final ModelLayerLocation MODEL_LOCATION = LAYER_LOCATION;

    private final ModelPart root_grp;
    private final ModelPart body_grp;
    private final ModelPart chest_grp;
    private final ModelPart chimney_fore_grp;
    private final ModelPart chimney_mid_grp;
    private final ModelPart neck_grp;
    private final ModelPart head_grp;
    private final ModelPart jaw_grp;
    private final ModelPart ear_l_grp;
    private final ModelPart ear_r_grp;
    private final ModelPart abdomen_grp;
    private final ModelPart chimney_aft_grp;
    private final ModelPart tail_1_grp;
    private final ModelPart tail_2_grp;
    private final ModelPart tail_3_grp;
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
    private final KeyframeAnimation mistBoundAnimation;
    private final KeyframeAnimation vaporPuffBarkAnimation;
    private final KeyframeAnimation chimneyVentShakeAnimation;
    private final KeyframeAnimation hurtAnimation;
    private final KeyframeAnimation deathAnimation;

    public VaporMistWolfModel(ModelPart modelRoot) {
        super(modelRoot);
        this.root_grp = modelRoot.getChild("root_grp");
        this.body_grp = this.root_grp.getChild("body_grp");
        this.chest_grp = this.body_grp.getChild("chest_grp");
        this.chimney_fore_grp = this.chest_grp.getChild("chimney_fore_grp");
        this.chimney_mid_grp = this.chest_grp.getChild("chimney_mid_grp");
        this.neck_grp = this.chest_grp.getChild("neck_grp");
        this.head_grp = this.neck_grp.getChild("head_grp");
        this.jaw_grp = this.head_grp.getChild("jaw_grp");
        this.ear_l_grp = this.head_grp.getChild("ear_l_grp");
        this.ear_r_grp = this.head_grp.getChild("ear_r_grp");
        this.abdomen_grp = this.body_grp.getChild("abdomen_grp");
        this.chimney_aft_grp = this.abdomen_grp.getChild("chimney_aft_grp");
        this.tail_1_grp = this.abdomen_grp.getChild("tail_1_grp");
        this.tail_2_grp = this.tail_1_grp.getChild("tail_2_grp");
        this.tail_3_grp = this.tail_2_grp.getChild("tail_3_grp");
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

        this.idleAnimation = VaporMistWolfAnimations.IDLE.bake(modelRoot);
        this.walkAnimation = VaporMistWolfAnimations.WALK.bake(modelRoot);
        this.mistBoundAnimation = VaporMistWolfAnimations.MIST_BOUND.bake(modelRoot);
        this.vaporPuffBarkAnimation = VaporMistWolfAnimations.VAPOR_PUFF_BARK.bake(modelRoot);
        this.chimneyVentShakeAnimation = VaporMistWolfAnimations.CHIMNEY_VENT_SHAKE.bake(modelRoot);
        this.hurtAnimation = VaporMistWolfAnimations.HURT.bake(modelRoot);
        this.deathAnimation = VaporMistWolfAnimations.DEATH.bake(modelRoot);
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
                PartPose.offset(0.0F, -12.0F, 0.0F)
        );

        PartDefinition chest_grp = body_grp.addOrReplaceChild(
                "chest_grp",
                CubeListBuilder.create()
                        .texOffs(0, 48).addBox(-4.0F, -4.5F, -7.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 12).addBox(-3.0F, -1.7F, -8.6F, 6.0F, 6.0F, 3.0F, new CubeDeformation(0.02F))
                        .texOffs(41, 0).addBox(3.5F, 1.9F, -5.5F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(16, 24).addBox(3.5F, 1.7F, -2.2F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 37).addBox(-4.5F, 1.9F, -5.5F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(16, 24).mirror().addBox(-4.5F, 1.7F, -2.2F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(0.0F, -0.5F, -1.0F)
        );
        chest_grp.addOrReplaceChild(
                "cape_shoulder_l_r1",
                CubeListBuilder.create()
                        .texOffs(0, 35).addBox(-1.0F, 0.0F, -3.5F, 2.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(3.8F, -3.3F, -3.0F, 0.0F, 0.0F, 0.1222F)
        );
        chest_grp.addOrReplaceChild(
                "cape_shoulder_r_r1",
                CubeListBuilder.create()
                        .texOffs(11, 29).addBox(-1.0F, 0.0F, -3.5F, 2.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-3.8F, -3.3F, -3.0F, 0.0F, 0.0F, -0.1222F)
        );

        chest_grp.addOrReplaceChild(
                "chimney_fore_grp",
                CubeListBuilder.create()
                        .texOffs(0, 29).addBox(-2.0F, -1.9F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(33, 38).addBox(-1.5F, -2.6F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.04F))
                        .texOffs(42, 38).addBox(-1.0F, -2.9F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.04F)),
                PartPose.offset(0.0F, -4.0F, -4.0F)
        );

        chest_grp.addOrReplaceChild(
                "chimney_mid_grp",
                CubeListBuilder.create()
                        .texOffs(28, 0).addBox(-1.5F, -2.1F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(15, 12).addBox(-1.0F, -2.8F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.05F)),
                PartPose.offset(0.0F, -3.7F, 0.0F)
        );

        PartDefinition neck_grp = chest_grp.addOrReplaceChild(
                "neck_grp",
                CubeListBuilder.create()
                        .texOffs(42, 0).addBox(-3.0F, -4.3F, -3.7F, 6.0F, 6.0F, 5.0F, new CubeDeformation(-0.04F))
                        .texOffs(46, 36).addBox(-2.0F, -5.7F, -3.3F, 4.0F, 2.0F, 5.0F, new CubeDeformation(-0.02F))
                        .texOffs(0, 21).addBox(-2.5F, -1.1F, -3.9F, 5.0F, 5.0F, 3.0F, new CubeDeformation(-0.02F)),
                PartPose.offset(0.0F, -1.0F, -6.5F)
        );

        PartDefinition head_grp = neck_grp.addOrReplaceChild(
                "head_grp",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -3.5F, -5.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(24, 15).addBox(0.5F, -2.8F, -5.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.03F))
                        .texOffs(24, 15).mirror().addBox(-3.5F, -2.8F, -5.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.03F)).mirror(false)
                        .texOffs(18, 43).addBox(2.2F, 1.8F, -2.3F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(18, 43).mirror().addBox(-4.2F, 1.8F, -2.3F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(46, 29).addBox(-2.0F, -0.2F, -9.7F, 4.0F, 2.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(35, 24).addBox(-1.0F, -0.6F, -9.5F, 2.0F, 1.0F, 5.0F, new CubeDeformation(0.03F))
                        .texOffs(24, 48).addBox(1.0F, 1.7F, -9.1F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F))
                        .texOffs(24, 19).addBox(-2.0F, 1.7F, -9.1F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)),
                PartPose.offset(0.0F, -1.5F, -3.0F)
        );
        head_grp.addOrReplaceChild(
                "ruff_cheek_l_r1",
                CubeListBuilder.create()
                        .texOffs(25, 38).addBox(-1.0F, -2.0F, 0.0F, 2.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(3.4F, 1.0F, -3.3F, 0.0F, 0.2094F, 0.0F)
        );
        head_grp.addOrReplaceChild(
                "ruff_cheek_r_r1",
                CubeListBuilder.create()
                        .texOffs(25, 38).mirror().addBox(-1.0F, -2.0F, 0.0F, 2.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offsetAndRotation(-3.4F, 1.0F, -3.3F, 0.0F, -0.2094F, 0.0F)
        );

        head_grp.addOrReplaceChild(
                "jaw_grp",
                CubeListBuilder.create()
                        .texOffs(38, 45).addBox(-1.5F, 0.1F, -5.0F, 3.0F, 1.0F, 5.0F, new CubeDeformation(-0.02F))
                        .texOffs(54, 25).addBox(-1.0F, 0.8F, -3.2F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 1.8F, -4.1F)
        );

        head_grp.addOrReplaceChild(
                "ear_l_grp",
                CubeListBuilder.create()
                        .texOffs(35, 44).addBox(-1.0F, -3.8F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(60, 11).addBox(-0.5F, -3.1F, -1.3F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(2.3F, -3.2F, -1.5F, -0.1047F, 0.0F, -0.1745F)
        );

        head_grp.addOrReplaceChild(
                "ear_r_grp",
                CubeListBuilder.create()
                        .texOffs(20, 0).addBox(-1.0F, -3.8F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 29).addBox(-0.5F, -3.1F, -1.3F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(-2.3F, -3.2F, -1.5F, -0.1047F, 0.0F, 0.1745F)
        );

        PartDefinition abdomen_grp = body_grp.addOrReplaceChild(
                "abdomen_grp",
                CubeListBuilder.create()
                        .texOffs(32, 51).addBox(-3.0F, -3.7F, -0.2F, 6.0F, 6.0F, 7.0F, new CubeDeformation(-0.02F))
                        .texOffs(42, 11).addBox(-3.5F, -3.5F, 5.2F, 7.0F, 6.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(35, 16).addBox(2.5F, 0.9F, 0.8F, 1.0F, 3.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(35, 16).mirror().addBox(-3.5F, 0.9F, 0.8F, 1.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(0.0F, -0.5F, 0.0F)
        );

        abdomen_grp.addOrReplaceChild(
                "chimney_aft_grp",
                CubeListBuilder.create()
                        .texOffs(28, 0).mirror().addBox(-1.5F, -2.1F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(51, 21).addBox(-1.0F, -2.8F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.05F)),
                PartPose.offset(0.0F, -3.0F, 3.5F)
        );

        PartDefinition tail_1_grp = abdomen_grp.addOrReplaceChild(
                "tail_1_grp",
                CubeListBuilder.create()
                        .texOffs(13, 16).addBox(-1.5F, -1.5F, -0.2F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -1.7F, 9.0F, 0.2793F, 0.0F, 0.0F)
        );

        PartDefinition tail_2_grp = tail_1_grp.addOrReplaceChild(
                "tail_2_grp",
                CubeListBuilder.create()
                        .texOffs(26, 5).addBox(-2.0F, -2.0F, -0.2F, 4.0F, 4.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(29, 31).addBox(-3.0F, -1.0F, 0.5F, 6.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 4.5F, -0.1745F, 0.0F, 0.0F)
        );

        tail_2_grp.addOrReplaceChild(
                "tail_3_grp",
                CubeListBuilder.create()
                        .texOffs(24, 19).addBox(-1.5F, -1.5F, -0.2F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.5F, -0.2094F, 0.0F, 0.0F)
        );

        PartDefinition leg_fl_grp = chest_grp.addOrReplaceChild(
                "leg_fl_grp",
                CubeListBuilder.create()
                        .texOffs(22, 27).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 0).addBox(-0.5F, 1.2F, 1.1F, 1.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(2.9F, 1.5F, -4.5F)
        );

        PartDefinition shin_fl_grp = leg_fl_grp.addOrReplaceChild(
                "shin_fl_grp",
                CubeListBuilder.create()
                        .texOffs(0, 49).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 5.0F, 0.0F)
        );

        shin_fl_grp.addOrReplaceChild(
                "paw_fl_grp",
                CubeListBuilder.create()
                        .texOffs(49, 44).addBox(-1.5F, 0.0F, -1.8F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(36, 27).addBox(-1.3F, 1.0F, -2.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F))
                        .texOffs(37, 42).addBox(0.3F, 1.0F, -2.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offset(0.0F, 4.0F, -0.2F)
        );

        PartDefinition leg_fr_grp = chest_grp.addOrReplaceChild(
                "leg_fr_grp",
                CubeListBuilder.create()
                        .texOffs(22, 27).mirror().addBox(-1.5F, -0.5F, -1.5F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(26, 5).addBox(-0.5F, 1.2F, 1.1F, 1.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-2.9F, 1.5F, -4.5F)
        );

        PartDefinition shin_fr_grp = leg_fr_grp.addOrReplaceChild(
                "shin_fr_grp",
                CubeListBuilder.create()
                        .texOffs(0, 49).mirror().addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(0.0F, 5.0F, 0.0F)
        );

        shin_fr_grp.addOrReplaceChild(
                "paw_fr_grp",
                CubeListBuilder.create()
                        .texOffs(49, 44).mirror().addBox(-1.5F, 0.0F, -1.8F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(32, 56).addBox(0.3F, 1.0F, -2.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F))
                        .texOffs(20, 24).addBox(-1.3F, 1.0F, -2.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offset(0.0F, 4.0F, -0.2F)
        );

        PartDefinition leg_bl_grp = abdomen_grp.addOrReplaceChild(
                "leg_bl_grp",
                CubeListBuilder.create()
                        .texOffs(24, 46).addBox(-1.5F, -0.5F, -2.0F, 3.0F, 6.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(58, 58).addBox(-0.5F, 1.5F, 1.6F, 1.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(2.8F, 1.5F, 6.8F)
        );

        PartDefinition shin_bl_grp = leg_bl_grp.addOrReplaceChild(
                "shin_bl_grp",
                CubeListBuilder.create()
                        .texOffs(51, 50).addBox(-1.0F, -0.5F, -1.5F, 2.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 5.0F, 0.5F)
        );

        shin_bl_grp.addOrReplaceChild(
                "paw_bl_grp",
                CubeListBuilder.create()
                        .texOffs(49, 44).mirror().addBox(-1.5F, 0.0F, -2.0F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(45, 43).addBox(-1.3F, 1.0F, -2.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F))
                        .texOffs(49, 46).addBox(0.3F, 1.0F, -2.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offset(0.0F, 4.0F, -0.4F)
        );

        PartDefinition leg_br_grp = abdomen_grp.addOrReplaceChild(
                "leg_br_grp",
                CubeListBuilder.create()
                        .texOffs(24, 46).mirror().addBox(-1.5F, -0.5F, -2.0F, 3.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(58, 58).mirror().addBox(-0.5F, 1.5F, 1.6F, 1.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false),
                PartPose.offset(-2.8F, 1.5F, 6.8F)
        );

        PartDefinition shin_br_grp = leg_br_grp.addOrReplaceChild(
                "shin_br_grp",
                CubeListBuilder.create()
                        .texOffs(44, 21).addBox(-1.0F, -0.5F, -1.5F, 2.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 5.0F, 0.5F)
        );

        shin_br_grp.addOrReplaceChild(
                "paw_br_grp",
                CubeListBuilder.create()
                        .texOffs(49, 44).mirror().addBox(-1.5F, 0.0F, -2.0F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
                        .texOffs(26, 0).addBox(0.3F, 1.0F, -2.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F))
                        .texOffs(39, 0).addBox(-1.3F, 1.0F, -2.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
                PartPose.offset(0.0F, 4.0F, -0.4F)
        );

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(VaporMistWolfRenderState state) {
        super.setupAnim(state);

        if (state.isBaby) {
            this.head_grp.xScale = 1.20F;
            this.head_grp.yScale = 1.20F;
            this.head_grp.zScale = 1.20F;
        }

        if (state.deathAnimationState.isStarted() || state.deathTime > 0.0F) {
            if (state.deathAnimationState.isStarted()) {
                this.deathAnimation.apply(state.deathAnimationState, state.ageInTicks);
            } else {
                this.deathAnimation.apply((long) (state.deathTime * 50.0F), 1.0F);
            }
            return;
        }

        if (state.vaporPuffBarkAnimationState.isStarted()) {
            this.vaporPuffBarkAnimation.apply(state.vaporPuffBarkAnimationState, state.ageInTicks);
        } else if (state.chimneyVentShakeAnimationState.isStarted()) {
            this.chimneyVentShakeAnimation.apply(state.chimneyVentShakeAnimationState, state.ageInTicks);
        } else if (state.mistBoundAnimationState.isStarted()) {
            this.mistBoundAnimation.apply(state.mistBoundAnimationState, state.ageInTicks);
        } else if (state.hurtAnimationState.isStarted()) {
            this.hurtAnimation.apply(state.hurtAnimationState, state.ageInTicks);
        } else if (state.walkAnimationSpeed > 0.02F) {
            this.walkAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 2.2F, 2.5F);
        } else if (state.walkAnimationState.isStarted()) {
            this.walkAnimation.apply(state.walkAnimationState, state.ageInTicks);
        } else {
            this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
        }

        // Real-time 2-Bone Law-of-Cosines Canine Leg IK over uneven alpine sinter terraces & slopes
        if (state.ikActive && state.ikBlend > 1.0E-3F && !state.mistBoundAnimationState.isStarted()
                && !state.isSitting && !state.isSleeping
                && state.socialPose != VaporMistWolfEntity.POSE_ROLLOVER) {
            applyTerrainLegIK(state);
        }

        if (state.isSleeping) {
            float breath = Mth.sin(state.ageInTicks * 0.08F) * 0.04F;
            this.body_grp.y += 6.8F;
            this.body_grp.zRot += 0.14F;
            this.chest_grp.xRot += 0.08F + breath;
            this.abdomen_grp.yRot += 0.28F;
            this.neck_grp.xRot += 0.28F;
            this.neck_grp.yRot += 0.48F;
            this.head_grp.xRot += 0.20F;
            this.head_grp.yRot += 0.40F;
            this.head_grp.zRot += 0.22F;
            this.ear_l_grp.zRot -= 0.18F;
            this.ear_r_grp.zRot += 0.18F;

            this.leg_fl_grp.xRot = -1.18F;
            this.shin_fl_grp.xRot = 1.95F;
            this.paw_fl_grp.xRot = -0.55F;
            this.leg_fr_grp.xRot = -1.12F;
            this.shin_fr_grp.xRot = 1.90F;
            this.paw_fr_grp.xRot = -0.55F;
            this.leg_bl_grp.xRot = -1.05F;
            this.shin_bl_grp.xRot = 1.85F;
            this.paw_bl_grp.xRot = -0.60F;
            this.leg_br_grp.xRot = -1.00F;
            this.shin_br_grp.xRot = 1.80F;
            this.paw_br_grp.xRot = -0.60F;

            this.tail_1_grp.xRot = -0.15F;
            this.tail_1_grp.yRot = 0.85F;
            this.tail_2_grp.yRot = 0.72F;
            this.tail_3_grp.yRot = 0.58F;
            return;
        }

        if (state.socialPose == VaporMistWolfEntity.POSE_ROLLOVER) {
            float rollAngle = state.socialPoseProgress * Mth.TWO_PI;
            this.body_grp.y += 4.2F;
            this.body_grp.zRot += rollAngle;
            this.leg_fl_grp.xRot = -0.75F;
            this.shin_fl_grp.xRot = 1.35F;
            this.leg_fr_grp.xRot = -0.75F;
            this.shin_fr_grp.xRot = 1.35F;
            this.leg_bl_grp.xRot = -0.70F;
            this.shin_bl_grp.xRot = 1.30F;
            this.leg_br_grp.xRot = -0.70F;
            this.shin_br_grp.xRot = 1.30F;
            this.tail_1_grp.yRot += Mth.sin(state.ageInTicks * 0.6F) * 0.30F;
            return;
        }

        if (state.isSitting) {
            this.body_grp.y += 2.8F;
            this.chest_grp.y -= 1.2F;
            this.chest_grp.xRot -= 0.24F;
            this.abdomen_grp.y += 2.2F;
            this.abdomen_grp.xRot -= 0.58F;

            this.leg_fl_grp.xRot = 0.20F;
            this.shin_fl_grp.xRot = -0.05F;
            this.paw_fl_grp.xRot = 0.08F;
            this.leg_fr_grp.xRot = 0.20F;
            this.shin_fr_grp.xRot = -0.05F;
            this.paw_fr_grp.xRot = 0.08F;

            this.leg_bl_grp.xRot = -0.88F;
            this.leg_bl_grp.yRot = -0.14F;
            this.shin_bl_grp.xRot = 1.46F;
            this.paw_bl_grp.xRot = 0.0F;
            this.leg_br_grp.xRot = -0.88F;
            this.leg_br_grp.yRot = 0.14F;
            this.shin_br_grp.xRot = 1.46F;
            this.paw_br_grp.xRot = 0.0F;

            this.neck_grp.xRot += 0.16F;
            this.tail_1_grp.xRot = 0.42F;
            float wag = state.isTame && !state.isAngry ? Mth.sin(state.ageInTicks * 0.32F) * 0.22F : 0.0F;
            this.tail_1_grp.yRot += wag;
            this.tail_2_grp.yRot += wag * 1.15F;
        } else if (state.socialPose == VaporMistWolfEntity.POSE_PLAY_BOW) {
            this.chest_grp.y += 2.6F;
            this.chest_grp.xRot += 0.36F;
            this.abdomen_grp.y -= 0.6F;
            this.abdomen_grp.xRot -= 0.26F;
            this.leg_fl_grp.xRot -= 0.62F;
            this.shin_fl_grp.xRot += 0.32F;
            this.paw_fl_grp.xRot -= 0.06F;
            this.leg_fr_grp.xRot -= 0.62F;
            this.shin_fr_grp.xRot += 0.32F;
            this.paw_fr_grp.xRot -= 0.06F;
            this.neck_grp.xRot -= 0.34F;
            this.head_grp.xRot -= 0.14F;
            float wag = Mth.sin(state.ageInTicks * 0.65F) * 0.34F;
            this.tail_1_grp.xRot += 0.25F;
            this.tail_1_grp.yRot += wag;
            this.tail_2_grp.yRot += wag * 1.25F;
            this.tail_3_grp.yRot += wag * 1.35F;
        } else if (state.isTame && !state.isAngry && state.walkAnimationSpeed <= 0.02F) {
            float gentleWag = Mth.sin(state.ageInTicks * 0.24F) * 0.16F;
            this.tail_1_grp.yRot += gentleWag;
            this.tail_2_grp.yRot += gentleWag * 1.2F;
        }

        if (state.socialPose == VaporMistWolfEntity.POSE_HOWLING) {
            float pulse = 0.5F + 0.5F * Mth.sin(state.ageInTicks * 0.35F);
            this.neck_grp.xRot -= 0.48F;
            this.head_grp.xRot -= 0.56F;
            this.jaw_grp.xRot += 0.26F + pulse * 0.14F;
            this.ear_l_grp.xRot -= 0.22F;
            this.ear_r_grp.xRot -= 0.22F;
            float chimeScale = 1.0F + pulse * 0.12F;
            this.chimney_fore_grp.yScale *= chimeScale;
            this.chimney_mid_grp.yScale *= chimeScale;
            this.chimney_aft_grp.yScale *= chimeScale;
            return;
        }

        if (state.isDetecting) {
            this.ear_l_grp.xRot += 0.20F;
            this.ear_r_grp.xRot += 0.20F;
        }

        float clampedYaw = Mth.clamp(state.yRot, -42.0F, 42.0F) * Mth.DEG_TO_RAD;
        float clampedPitch = Mth.clamp(state.xRot, -26.0F, 26.0F) * Mth.DEG_TO_RAD;
        float lookBlend = (state.vaporPuffBarkAnimationState.isStarted()
                || state.chimneyVentShakeAnimationState.isStarted()
                || state.mistBoundAnimationState.isStarted()
                || state.hurtAnimationState.isStarted())
                ? 0.18F
                : 1.0F;
        this.neck_grp.yRot += clampedYaw * 0.30F * lookBlend;
        this.head_grp.yRot += clampedYaw * 0.55F * lookBlend;
        this.head_grp.xRot += clampedPitch * 0.60F * lookBlend;
    }

    private void applyTerrainLegIK(VaporMistWolfRenderState state) {
        float fl = state.ikFootFL;
        float fr = state.ikFootFR;
        float bl = state.ikFootBL;
        float br = state.ikFootBR;

        float maxAbs = Math.max(Math.max(Math.abs(fl), Math.abs(fr)), Math.max(Math.abs(bl), Math.abs(br)));
        if (maxAbs < 1.0E-3F) {
            return;
        }

        float blend = Mth.clamp(state.ikBlend, 0.0F, 1.0F);
        float modelScale = state.isBaby ? 0.55F : 1.02F;
        float unitsPerBlock = 16.0F / modelScale;

        float slopePitch = VaporMistWolfLegIK.computeBodySlopePitch(fl, fr, bl, br) * blend;
        float slopeRoll = VaporMistWolfLegIK.computeBodySlopeRoll(fl, fr, bl, br) * blend;
        float bodyLiftBlocks = VaporMistWolfLegIK.computePelviThoracicOffsetBlocks(fl, fr, bl, br) * blend;
        float bodyLiftUnits = bodyLiftBlocks * unitsPerBlock;

        // Apply subtle terrain-conforming torso pitch, roll, and pelvi-thoracic height offset (+Y is downward in Mojmap)
        this.body_grp.y -= bodyLiftUnits;
        this.body_grp.xRot += slopePitch;
        this.body_grp.zRot += slopeRoll;

        // Gently counter-stabilize neck & gaze against steep terrain slope pitch
        this.neck_grp.xRot -= slopePitch * 0.35F;
        this.head_grp.xRot -= slopePitch * 0.30F;

        boolean walking = !state.vaporPuffBarkAnimationState.isStarted()
                && !state.chimneyVentShakeAnimationState.isStarted()
                && !state.hurtAnimationState.isStarted()
                && state.walkAnimationSpeed > 0.02F;

        float weightPairA = walking
                ? VaporMistWolfLegIK.computeWalkStanceWeight(state.walkAnimationPos, state.walkAnimationSpeed, false)
                : 1.0F;
        float weightPairB = walking
                ? VaporMistWolfLegIK.computeWalkStanceWeight(state.walkAnimationPos, state.walkAnimationSpeed, true)
                : 1.0F;

        float sinPitch = Mth.sin(slopePitch);
        float sinRoll = Mth.sin(slopeRoll);

        // Front-Left (legX = +2.9, legZ = -5.5) — Diagonal Pair A
        float hipUpFL = bodyLiftUnits + (-5.5F) * sinPitch - 2.9F * sinRoll;
        float dyFL = VaporMistWolfLegIK.REST_ANKLE_DY - blend * weightPairA * (fl * unitsPerBlock - hipUpFL);
        VaporMistWolfLegIK.LegChainSolution solFL = VaporMistWolfLegIK.solveFrontLegDelta(
                VaporMistWolfLegIK.FRONT_REST_ANKLE_DZ, dyFL, 0.0F);
        this.leg_fl_grp.xRot += solFL.legPitchRad();
        this.shin_fl_grp.xRot += solFL.shinPitchRad();
        this.paw_fl_grp.xRot += solFL.pawPitchRad();
        this.paw_fl_grp.zRot -= slopeRoll * weightPairA;

        // Front-Right (legX = -2.9, legZ = -5.5) — Diagonal Pair B
        float hipUpFR = bodyLiftUnits + (-5.5F) * sinPitch - (-2.9F) * sinRoll;
        float dyFR = VaporMistWolfLegIK.REST_ANKLE_DY - blend * weightPairB * (fr * unitsPerBlock - hipUpFR);
        VaporMistWolfLegIK.LegChainSolution solFR = VaporMistWolfLegIK.solveFrontLegDelta(
                VaporMistWolfLegIK.FRONT_REST_ANKLE_DZ, dyFR, 0.0F);
        this.leg_fr_grp.xRot += solFR.legPitchRad();
        this.shin_fr_grp.xRot += solFR.shinPitchRad();
        this.paw_fr_grp.xRot += solFR.pawPitchRad();
        this.paw_fr_grp.zRot -= slopeRoll * weightPairB;

        // Back-Left (legX = +2.8, legZ = +6.8) — Diagonal Pair B
        float hipUpBL = bodyLiftUnits + 6.8F * sinPitch - 2.8F * sinRoll;
        float dyBL = VaporMistWolfLegIK.REST_ANKLE_DY - blend * weightPairB * (bl * unitsPerBlock - hipUpBL);
        VaporMistWolfLegIK.LegChainSolution solBL = VaporMistWolfLegIK.solveHindLegDelta(
                VaporMistWolfLegIK.HIND_REST_ANKLE_DZ, dyBL, 0.0F);
        this.leg_bl_grp.xRot += solBL.legPitchRad();
        this.shin_bl_grp.xRot += solBL.shinPitchRad();
        this.paw_bl_grp.xRot += solBL.pawPitchRad();
        this.paw_bl_grp.zRot -= slopeRoll * weightPairB;

        // Back-Right (legX = -2.8, legZ = +6.8) — Diagonal Pair A
        float hipUpBR = bodyLiftUnits + 6.8F * sinPitch - (-2.8F) * sinRoll;
        float dyBR = VaporMistWolfLegIK.REST_ANKLE_DY - blend * weightPairA * (br * unitsPerBlock - hipUpBR);
        VaporMistWolfLegIK.LegChainSolution solBR = VaporMistWolfLegIK.solveHindLegDelta(
                VaporMistWolfLegIK.HIND_REST_ANKLE_DZ, dyBR, 0.0F);
        this.leg_br_grp.xRot += solBR.legPitchRad();
        this.shin_br_grp.xRot += solBR.shinPitchRad();
        this.paw_br_grp.xRot += solBR.pawPitchRad();
        this.paw_br_grp.zRot -= slopeRoll * weightPairA;
    }
}
