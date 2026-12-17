package com._2884omgpy.create_jei_sequenced_assembly_recipe_split.recipe;

import com._2884omgpy.create_jei_sequenced_assembly_recipe_split.CreateJEISequencedAssemblyRecipeSplit;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SequencedAssemblySingleStepRecipeFactory
{
    public static List<RecipeHolder<SequencedAssemblyRecipe>> createAll()
    {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null)
        {
            return List.of();
        }

        List<RecipeHolder<SequencedAssemblyRecipe>> displayRecipes = new ArrayList<>();
        List<RecipeHolder<SequencedAssemblyRecipe>> parents = level.getRecipeManager().getAllRecipesFor(AllRecipeTypes.SEQUENCED_ASSEMBLY.getType());

        for (RecipeHolder<SequencedAssemblyRecipe> parentHolder : parents)
        {
            SequencedAssemblyRecipe parent = parentHolder.value();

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
                        next = forceNext(level, current, step.getRecipe(), parentHolder.id());
                        outputs = List.of(new ProcessingOutput(next.copy(), 1f));
                    }

                List<ItemStack> mainInputs = (i == 0 ? rawInputs : List.of(current.copy()));
                Ingredient displayIngredient = Ingredient.of(mainInputs.stream());
                ResourceLocation displayId = ResourceLocation.fromNamespaceAndPath(CreateJEISequencedAssemblyRecipeSplit.MOD_ID, "display_step/" + parentHolder.id().getNamespace() + "/" + parentHolder.id().getPath() + "/" + i);
                SequencedAssemblyRecipe displayRecipe = new SequencedAssemblySingleStepRecipe(displayIngredient, parent.getTransitionalItem(), step, outputs);
                displayRecipes.add(new RecipeHolder<>(displayId, displayRecipe));

                if (!finalStep)
                {
                    current = next.copy();
                }
            }
        }

        return List.copyOf(displayRecipes);
    }

    private static ItemStack forceNext(Level level, ItemStack current, ProcessingRecipe<?, ?> targetStep, ResourceLocation parentId)
    {
        RecipeType<ProcessingRecipe<?, ?>> targetType = (RecipeType<ProcessingRecipe<?, ?>>) targetStep.getType();
        Class<ProcessingRecipe<?, ?>> targetClass = (Class<ProcessingRecipe<?, ?>>) targetStep.getClass();
        List<RecipeHolder<ProcessingRecipe<?, ?>>> candidates = SequencedAssemblyRecipe.getRecipes(level, current, targetType, targetClass, holder -> holder.id().equals(parentId) && holder.value() == targetStep);
        RecipeHolder<ProcessingRecipe<?, ?>> forcedStep = candidates.stream().filter(holder -> holder.id().equals(parentId) && holder.value() == targetStep).findFirst().orElseThrow(() -> new IllegalStateException("无匹配的序列组装配方步骤: " + targetStep));

        List<ItemStack> results = forcedStep.value().rollResults(level.random);
        if (results.isEmpty())
        {
            throw new IllegalStateException("序列组装配方输出为空: " + targetStep);
        }

        return results.get(0).copy();
    }
}
