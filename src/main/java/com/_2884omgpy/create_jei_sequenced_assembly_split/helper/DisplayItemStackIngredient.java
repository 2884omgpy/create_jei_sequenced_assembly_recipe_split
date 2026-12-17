package com._2884omgpy.create_jei_sequenced_assembly_split.helper;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Collection;
import java.util.List;

public class DisplayItemStackIngredient extends Ingredient
{
    private final List<ItemStack> itemStacks;

    public DisplayItemStackIngredient(Collection<ItemStack> itemStacks)
    {
        super(itemStacks.stream().map(Ingredient.ItemValue::new));
        this.itemStacks = itemStacks.stream().map(ItemStack::copy).toList();
    }

    @Override
    public ItemStack[] getItems()
    {
        return itemStacks.stream().map(ItemStack::copy).toArray(ItemStack[]::new);
    }

    @Override
    public boolean test(ItemStack itemStack)
    {
        return itemStacks.stream().anyMatch(candidate -> ItemStack.isSameItemSameTags(candidate, itemStack));
    }

    @Override
    public boolean isEmpty()
    {
        return itemStacks.isEmpty();
    }

    @Override
    public boolean isSimple()
    {
        return false;
    }
}
