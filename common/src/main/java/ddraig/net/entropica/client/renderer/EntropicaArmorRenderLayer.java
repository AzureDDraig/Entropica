package ddraig.net.entropica.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.client.model.armor.EntropicaArmorModel;
import ddraig.net.entropica.client.model.armor.EntropicaArmorModels;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * Renders bespoke 3D armor models and textures for all wearable Entropica armors.
 */
public class EntropicaArmorRenderLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {

    private record ArmorVisual(ModelLayerLocation layer, ResourceLocation texture) {}

    private enum Archetype {
        MAGE_HAT(EntropicaArmorModels.MAGE_HAT),
        CIRCLET(EntropicaArmorModels.CIRCLET),
        GOGGLES(EntropicaArmorModels.GOGGLES),
        RESPIRATOR_MASK(EntropicaArmorModels.RESPIRATOR_MASK),
        CRYO_HELMET(EntropicaArmorModels.CRYO_HELMET),
        WADER_HOOD(EntropicaArmorModels.WADER_HOOD),
        MAGE_ROBE(EntropicaArmorModels.MAGE_ROBE),
        CRYO_PARKA(EntropicaArmorModels.CRYO_PARKA),
        CAMO_CLOAK(EntropicaArmorModels.CAMO_CLOAK),
        VAPOR_CLOAK(EntropicaArmorModels.VAPOR_CLOAK),
        VOID_MANTLE(EntropicaArmorModels.VOID_MANTLE),
        CRYO_GREAVES(EntropicaArmorModels.CRYO_GREAVES),
        BARROW_GREAVES(EntropicaArmorModels.BARROW_GREAVES),
        GRAVITON_BOOTS(EntropicaArmorModels.GRAVITON_BOOTS),
        CRYO_BOOTS(EntropicaArmorModels.CRYO_BOOTS),
        SILENT_BOOTS(EntropicaArmorModels.SILENT_BOOTS),
        CLOUD_CRAMPON_BOOTS(EntropicaArmorModels.CLOUD_CRAMPON_BOOTS),
        RIFT_STEP_BOOTS(EntropicaArmorModels.RIFT_STEP_BOOTS),
        GALE_CRAMPON_BOOTS(EntropicaArmorModels.GALE_CRAMPON_BOOTS),
        SPORE_MOCCASIN_BOOTS(EntropicaArmorModels.SPORE_MOCCASIN_BOOTS),
        MIRAGE_BOOTS(EntropicaArmorModels.MIRAGE_BOOTS),
        RESIN_BOOTS(EntropicaArmorModels.RESIN_BOOTS),
        STAR_STRIDER_BOOTS(EntropicaArmorModels.STAR_STRIDER_BOOTS),
        ABYSSAL_BALLAST_BOOTS(EntropicaArmorModels.ABYSSAL_BALLAST_BOOTS),
        BARROW_TREAD_BOOTS(EntropicaArmorModels.BARROW_TREAD_BOOTS);

        final ModelLayerLocation layer;

        Archetype(ModelLayerLocation layer) {
            this.layer = layer;
        }
    }

    private record Entry(Archetype archetype, ResourceLocation texture) {}

    private final Map<Archetype, EntropicaArmorModel> models = new EnumMap<>(Archetype.class);
    @Nullable
    private Map<Item, Entry> itemRegistry;

    public EntropicaArmorRenderLayer(RenderLayerParent<S, M> renderer, EntityModelSet modelSet) {
        super(renderer);
        for (Archetype arch : Archetype.values()) {
            this.models.put(arch, new EntropicaArmorModel(modelSet.bakeLayer(arch.layer)));
        }
    }

    private Map<Item, Entry> getItemRegistry() {
        if (this.itemRegistry != null) {
            return this.itemRegistry;
        }
        Map<Item, Entry> map = new HashMap<>();
        // Head
        reg(map, ModItems.EQUINOX_MAGE_HAT.get(), Archetype.MAGE_HAT, "equinox_mage_hat");
        reg(map, ModItems.QILIN_PRISM_CIRCLET.get(), Archetype.CIRCLET, "qilin_prism_circlet");
        reg(map, ModItems.MIRAGE_VEIL_GOGGLES.get(), Archetype.GOGGLES, "mirage_veil_goggles");
        reg(map, ModItems.SPORE_FILTER_MASK.get(), Archetype.RESPIRATOR_MASK, "spore_filter_mask");
        reg(map, ModItems.CRYO_INSULATED_HELMET.get(), Archetype.CRYO_HELMET, "cryo_insulated_helmet");
        reg(map, ModItems.SALAMANDER_WADER_HOOD.get(), Archetype.WADER_HOOD, "salamander_wader_hood");

        // Chest
        reg(map, ModItems.EQUINOX_MAGE_ROBE.get(), Archetype.MAGE_ROBE, "equinox_mage_robe");
        reg(map, ModItems.CRYO_INSULATED_CHESTPLATE.get(), Archetype.CRYO_PARKA, "cryo_insulated_chestplate");
        reg(map, ModItems.CAMOUFLAGE_CLOAK.get(), Archetype.CAMO_CLOAK, "camouflage_cloak");
        reg(map, ModItems.VAPOR_SHROUD_CLOAK.get(), Archetype.VAPOR_CLOAK, "vapor_shroud_cloak");
        reg(map, ModItems.NULL_WEAVE_MANTLE.get(), Archetype.VOID_MANTLE, "null_weave_mantle");

        // Legs
        reg(map, ModItems.CRYO_INSULATED_LEGGINGS.get(), Archetype.CRYO_GREAVES, "cryo_insulated_leggings");
        reg(map, ModItems.BARROW_SLATE_GREAVES.get(), Archetype.BARROW_GREAVES, "barrow_slate_greaves");

        // Feet
        reg(map, ModItems.GRAVITON_SOLES.get(), Archetype.GRAVITON_BOOTS, "graviton_soles");
        reg(map, ModItems.CRYO_INSULATED_BOOTS.get(), Archetype.CRYO_BOOTS, "cryo_insulated_boots");
        reg(map, ModItems.SILENT_STRIDERS.get(), Archetype.SILENT_BOOTS, "silent_striders");
        reg(map, ModItems.CLOUD_STEP_CRAMPONS.get(), Archetype.CLOUD_CRAMPON_BOOTS, "cloud_step_crampons");
        reg(map, ModItems.RIFT_BOOTS.get(), Archetype.RIFT_STEP_BOOTS, "rift_boots");
        reg(map, ModItems.GALE_ANCHOR_CRAMPONS.get(), Archetype.GALE_CRAMPON_BOOTS, "gale_anchor_crampons");
        reg(map, ModItems.SPORE_STALKER_MOCCASINS.get(), Archetype.SPORE_MOCCASIN_BOOTS, "spore_stalker_moccasins");
        reg(map, ModItems.MIRAGE_STEP_BOOTS.get(), Archetype.MIRAGE_BOOTS, "mirage_step_boots");
        reg(map, ModItems.RESIN_TREAD_BOOTS.get(), Archetype.RESIN_BOOTS, "resin_tread_boots");
        reg(map, ModItems.STAR_STRIDER_BOOTS.get(), Archetype.STAR_STRIDER_BOOTS, "star_strider_boots");
        reg(map, ModItems.ABYSSAL_BALLAST_BOOTS.get(), Archetype.ABYSSAL_BALLAST_BOOTS, "abyssal_ballast_boots");
        reg(map, ModItems.BARROW_TREAD_BOOTS.get(), Archetype.BARROW_TREAD_BOOTS, "barrow_tread_boots");
        reg(map, ModItems.BARROW_TREAD_BOOTS.get(), Archetype.RESIN_BOOTS, "barrow_tread_boots");

        this.itemRegistry = map;
        return map;
    }

    private static void reg(Map<Item, Entry> map, Item item, Archetype archetype, String texName) {
        map.put(item, new Entry(
                archetype,
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "textures/entity/armor_3d/" + texName + ".png")
        ));
    }

    @Override
    public void submit(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            int packedLight,
            S state,
            float yRot,
            float xRot
    ) {
        if (state.isInvisible) {
            return;
        }
        M parent = this.getParentModel();
        parent.setupAnim(state);

        renderSlot(state.headEquipment, parent, poseStack, collector, packedLight, state, 1);
        renderSlot(state.chestEquipment, parent, poseStack, collector, packedLight, state, 2);
        renderSlot(state.legsEquipment, parent, poseStack, collector, packedLight, state, 3);
        renderSlot(state.feetEquipment, parent, poseStack, collector, packedLight, state, 4);
    }

    private void renderSlot(
            ItemStack stack,
            M parent,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            int packedLight,
            S state,
            int order
    ) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        Entry entry = getItemRegistry().get(stack.getItem());
        if (entry == null) {
            return;
        }
        EntropicaArmorModel model = this.models.get(entry.archetype());
        if (model == null) {
            return;
        }
        model.copyPoseFrom(parent);
        coloredCutoutModelCopyLayerRender(
                model,
                entry.texture(),
                poseStack,
                collector,
                packedLight,
                state,
                -1,
                order
        );
    }
}
