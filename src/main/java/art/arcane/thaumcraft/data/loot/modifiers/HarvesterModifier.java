package art.arcane.thaumcraft.data.loot.modifiers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import art.arcane.thaumcraft.api.enums.InfusionEnchantments;
import art.arcane.thaumcraft.data.aspects.AspectList;
import art.arcane.thaumcraft.registries.ConfigDataRegistries;
import art.arcane.thaumcraft.registries.ConfigItemComponents;
import art.arcane.thaumcraft.registries.ConfigItems;

public class HarvesterModifier extends LootModifier {

    protected HarvesterModifier(LootItemCondition[] conditionsIn) {
        super(conditionsIn);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if(context.hasParameter(LootContextParams.BLOCK_STATE))
            return generatedLoot;
        int level = ((Player)context.getParameter(LootContextParams.ATTACKING_ENTITY)).getMainHandItem()
                .get(ConfigItemComponents.INFUSION_ENCHANTMENT.value()).enchantments()
                .get(InfusionEnchantments.HARVESTER);
        Entity victim = context.getOptionalParameter(LootContextParams.THIS_ENTITY);
        AspectList list = ConfigDataRegistries.ASPECT_REGISTRY.getAspects(victim.getType());
        if(context.getLevel().getRandom().nextInt(5) > level || list.isEmpty())
            return generatedLoot;
        for (int i = 0; i < list.getAspects().size(); i += 1 + context.getRandom().nextInt(2))
            generatedLoot.add(ConfigItems.VIS_CRYSTAL.value().create(ConfigDataRegistries.ASPECTS.getHolderOrDefault(context.getLevel().registryAccess(), list.aspectsPresent().get(i))));
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }

    public static final MapCodec<HarvesterModifier> CODEC = RecordCodecBuilder.mapCodec(i -> LootModifier.codecStart(i).apply(i, HarvesterModifier::new));

}
