package com._2884omgpy.create_jei_sequenced_assembly_split.recipe;

import com._2884omgpy.create_jei_sequenced_assembly_split.CreateJEISequencedAssemblyRecipeSplit;
import com._2884omgpy.create_jei_sequenced_assembly_split.helper.DisplayItemStackIngredient;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class SequencedAssemblySingleStepRecipeFactory
{
    public static List<SequencedAssemblySingleStepRecipe> createAll()
    {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null)
        {
            return List.of();
        }

        List<SequencedAssemblySingleStepRecipe> displayRecipes = new ArrayList<>();
        List<SequencedAssemblyRecipe> parents = level.getRecipeManager().getRecipes().stream().filter(SequencedAssemblyRecipe.class::isInstance).map(SequencedAssemblyRecipe.class::cast).toList();

        for (SequencedAssemblyRecipe parent : parents)
        {
            int sequenceSize = parent.getSequence().size();
            int totalSteps = sequenceSize * parent.getLoops();

            if (sequenceSize == 0 || totalSteps == 0)
            {
                continue;
            }

            ItemStack[] rawArray = parent.getIngredient().getItems();
            if (rawArray.length == 0)
            {
                continue;
            }

            List<ItemStack> rawInputs = Arrays.stream(rawArray).map(ItemStack::copy).toList();
            ItemStack current = rawInputs.get(0).copy();
            for (int i = 0; i < totalSteps; i++)
            {
                SequencedRecipe<?> step = parent.getSequence().get(i % sequenceSize);
                boolean finalStep = (i == totalSteps - 1);

                List<ProcessingOutput> outputs;
                ItemStack next = ItemStack.EMPTY;

                if (finalStep)
                {
                    if (parent.resultPool.isEmpty())
                    {
                        continue;
                    }
                    outputs = parent.resultPool.stream().map(output -> new ProcessingOutput(output.getStack().copy(), output.getChance())).toList();
                }
                    else
                    {
                        next = forceNext(level, current, step.getRecipe());
                        outputs = List.of(new ProcessingOutput(next.copy(), 1f));
                    }

                List<ItemStack> mainInputs = (i == 0) ? rawInputs : List.of(current.copy());

                Ingredient displayIngredient = new DisplayItemStackIngredient(mainInputs);
                ResourceLocation displayId = ResourceLocation.fromNamespaceAndPath(CreateJEISequencedAssemblyRecipeSplit.MOD_ID, "display_step/" + parent.getId().getNamespace() + "/" + parent.getId().getPath() + "/" + i);
                displayRecipes.add(new SequencedAssemblySingleStepRecipe(displayId, displayIngredient, parent.getTransitionalItem(), step, outputs));

                if (!finalStep)
                {
                    current = next.copy();
                }
            }
        }

        return List.copyOf(displayRecipes);
    }

    private static ItemStack forceNext(Level level, ItemStack current, ProcessingRecipe<?> targetStep)
    {
        Stream<ProcessingRecipe<?>> candidates = (Stream<ProcessingRecipe<?>>) (Stream<?>) SequencedAssemblyRecipe.getRecipes(level, current, (RecipeType) targetStep.getType(), (Class) targetStep.getClass());
        ProcessingRecipe<?> forcedStep = candidates.filter(candidate -> candidate == targetStep || candidate.getId().equals(targetStep.getId())).findFirst().orElseThrow(() -> new IllegalStateException("无匹配的序列组装配方步骤: " + targetStep.getId()));
        List<ItemStack> results = forcedStep.rollResults();
        if (results.isEmpty())
        {
            throw new IllegalStateException("序列组装配方输出为空: " + targetStep.getId());
        }

        return results.get(0).copy();
    }
}
