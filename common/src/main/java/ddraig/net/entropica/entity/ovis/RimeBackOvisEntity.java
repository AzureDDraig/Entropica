package ddraig.net.entropica.entity.ovis;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.mojang.serialization.Codec;
import org.jetbrains.annotations.Nullable;

public class RimeBackOvisEntity extends AbstractOvisEntity {
    public static final ResourceKey<Biome> LUMINOUS_CRAGS = ResourceKey.create(
            Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "luminous_crags")
    );

    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(RimeBackOvisEntity.class, EntityDataSerializers.INT);

    public RimeBackOvisEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VARIANT, 0); // 0 = Glacial, 1 = Patina Runic, 2 = Gilded Aegis
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnType, @Nullable SpawnGroupData spawnGroupData) {
        Holder<Biome> biomeHolder = level.getBiome(this.blockPosition());
        if (biomeHolder.is(LUMINOUS_CRAGS)) {
            this.setVariant(2);
        }
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setVariant(input.read("Variant", Codec.INT).orElse(0));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("Variant", Codec.INT, this.getVariant());
    }

    public int getVariant() {
        return this.entityData.get(VARIANT);
    }

    public void setVariant(int variant) {
        this.entityData.set(VARIANT, variant);
    }

    @Override
    public Item getPlateItem() {
        int v = this.getVariant();
        if (v == 2) {
            return ModItems.GILDED_AEGIS_PLATE.get();
        }
        return v == 1 ? ModItems.PATINA_AEGIS_PLATE.get() : ModItems.GLACIAL_AEGIS_PLATE.get();
    }

    @Override
    public ddraig.net.entropica.api.EssenceType getSecondaryEssenceType() {
        int v = this.getVariant();
        if (v == 2) {
            return ddraig.net.entropica.api.EssenceType.VITAE;
        }
        return v == 1 ? ddraig.net.entropica.api.EssenceType.STATIC : ddraig.net.entropica.api.EssenceType.GLACIAL;
    }
}
