package com._2884omgpy.create_jei_sequenced_assembly_split.recipe;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public class SequencedAssemblySingleStepRecipe extends SequencedAssemblyRecipe
{
    public SequencedAssemblySingleStepRecipe(ResourceLocation id, Ingredient ingredient, ItemStack transitionalItem, SequencedRecipe<?> step, List<ProcessingOutput> outputs)
    {
        super(id, AllRecipeTypes.SEQUENCED_ASSEMBLY.getSerializer());

        this.ingredient = ingredient;
        this.transitionalItem = new ProcessingOutput(transitionalItem, 1);
        this.sequence.add(step);
        this.loops = 1;
        for (ProcessingOutput output : outputs)
        {
            this.resultPool.add(new ProcessingOutput(output.getStack().copy(), output.getChance()));
        }
    }
}
