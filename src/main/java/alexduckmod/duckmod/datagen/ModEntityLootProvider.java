package alexduckmod.duckmod.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricEntityLootSubProvider;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SmeltItemFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;
import org.jetbrains.annotations.NotNull;

import alexduckmod.duckmod.ModEntities;

import java.util.concurrent.CompletableFuture;

public class ModEntityLootProvider extends FabricEntityLootSubProvider {
    private final HolderLookup.Provider registries;

    protected ModEntityLootProvider(FabricPackOutput output, @NotNull CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(output, registryLookup);
        this.registries = registryLookup.join();
    }

    private static Holder<ContextIntProvider> uniformInt(int min, int max) {
        return Holder.direct(new net.minecraft.world.level.storage.loot.providers.number.ints.UniformGenerator(
            Holder.direct(new net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue(min)),
            Holder.direct(new net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue(max))
        ));
    }

    private static Holder<ContextFloatProvider> uniformFloat(float min, float max) {
        return Holder.direct(new net.minecraft.world.level.storage.loot.providers.number.floats.UniformGenerator(
            Holder.direct(new net.minecraft.world.level.storage.loot.providers.number.floats.ConstantValue(min)),
            Holder.direct(new net.minecraft.world.level.storage.loot.providers.number.floats.ConstantValue(max))
        ));
    }

    @Override
    public void generate() {
        this.add(ModEntities.DUCK, LootTable.lootTable()
            .withPool(LootPool.lootPool()
                .setRolls(uniformInt(0, 1))
                .add(LootItem.lootTableItem(Items.FEATHER)
                    .apply(SetItemCountFunction.setCount(uniformInt(0, 2)))
                )
            )
            .withPool(LootPool.lootPool()
                .setRolls(uniformInt(1, 2))
                .add(LootItem.lootTableItem(Items.CHICKEN)
                    .apply(SmeltItemFunction.smelted().when(this.shouldSmeltLoot()))
                    .apply(EnchantedCountIncreaseFunction.lootingMultiplier(
                        this.registries.lookupOrThrow(Registries.ENCHANTMENT),
                        uniformFloat(0.0F, 1.0F)
                    ))
                )
            )
        );
    }
}