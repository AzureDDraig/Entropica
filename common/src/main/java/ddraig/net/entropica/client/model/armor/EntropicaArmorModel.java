package ddraig.net.entropica.client.model.armor;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.jetbrains.annotations.Nullable;

/**
 * Base 3D armor model that mirrors the animated pose of a parent {@link HumanoidModel}.
 */
public class EntropicaArmorModel extends EntityModel<HumanoidRenderState> {

    @Nullable private final ModelPart head;
    @Nullable private final ModelPart body;
    @Nullable private final ModelPart rightArm;
    @Nullable private final ModelPart leftArm;
    @Nullable private final ModelPart rightLeg;
    @Nullable private final ModelPart leftLeg;

    public EntropicaArmorModel(ModelPart root) {
        super(root);
        this.head = root.hasChild("head") ? root.getChild("head") : null;
        this.body = root.hasChild("body") ? root.getChild("body") : null;
        this.rightArm = root.hasChild("right_arm") ? root.getChild("right_arm") : null;
        this.leftArm = root.hasChild("left_arm") ? root.getChild("left_arm") : null;
        this.rightLeg = root.hasChild("right_leg") ? root.getChild("right_leg") : null;
        this.leftLeg = root.hasChild("left_leg") ? root.getChild("left_leg") : null;
    }

    public void copyPoseFrom(HumanoidModel<?> parent) {
        copyPart(this.head, parent.head);
        copyPart(this.body, parent.body);
        copyPart(this.rightArm, parent.rightArm);
        copyPart(this.leftArm, parent.leftArm);
        copyPart(this.rightLeg, parent.rightLeg);
        copyPart(this.leftLeg, parent.leftLeg);
    }

    private static void copyPart(@Nullable ModelPart dst, ModelPart src) {
        if (dst == null) {
            return;
        }
        dst.x = src.x;
        dst.y = src.y;
        dst.z = src.z;
        dst.xRot = src.xRot;
        dst.yRot = src.yRot;
        dst.zRot = src.zRot;
        dst.xScale = src.xScale;
        dst.yScale = src.yScale;
        dst.zScale = src.zScale;
    }
}
