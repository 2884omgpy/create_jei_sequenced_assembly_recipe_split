package com._2884omgpy.create_jei_sequenced_assembly_split.jei;

import com._2884omgpy.create_jei_sequenced_assembly_split.CreateJEISequencedAssemblyRecipeSplit;
import com._2884omgpy.create_jei_sequenced_assembly_split.recipe.SequencedAssemblySingleStepRecipeFactory;
import com.simibubi.create.AllItems;
import com.simibubi.create.compat.jei.DoubleItemIcon;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.compat.jei.category.SequencedAssemblyCategory;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;
import java.util.stream.Collectors;

@JeiPlugin
public class JEIPlugin implements IModPlugin
{
    private final List<SequencedAssemblyCategory> categories = new ArrayList<>();

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration)
    {
        categories.clear();
        List<SequencedAssemblyRecipe> displayRecipes = new ArrayList<>(SequencedAssemblySingleStepRecipeFactory.createAll());
        Map<net.minecraft.world.item.crafting.RecipeType<?>, List<SequencedAssemblyRecipe>> grouped = displayRecipes.stream().collect(Collectors.groupingBy(recipe -> recipe.getSequence().get(0).getRecipe().getType(), LinkedHashMap::new, Collectors.toList()));
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();

        for (Map.Entry<net.minecraft.world.item.crafting.RecipeType<?>, List<SequencedAssemblyRecipe>> entry : grouped.entrySet())
        {
            ResourceLocation sourceId = ForgeRegistries.RECIPE_TYPES.getKey(entry.getKey());
            String categoryPath = "sequenced_assembly_single_step/" + (sourceId == null ? "unknown" : sourceId.getNamespace() + "/" + sourceId.getPath());
            mezz.jei.api.recipe.RecipeType<SequencedAssemblyRecipe> jeiRecipeType = mezz.jei.api.recipe.RecipeType.create(CreateJEISequencedAssemblyRecipeSplit.MOD_ID, categoryPath, SequencedAssemblyRecipe.class);
            final List<SequencedAssemblyRecipe> recipes = entry.getValue();
            SequencedRecipe<?> sampleStep = recipes.get(0).getSequence().get(0);
            Set<ItemLike> requiredMachines = new LinkedHashSet<>();
            sampleStep.getAsAssemblyRecipe().addRequiredMachines(requiredMachines);
            Item machineItem = requiredMachines.stream().findFirst().map(ItemLike::asItem).orElseGet(AllItems.PRECISION_MECHANISM);
            CreateRecipeCategory.Info<SequencedAssemblyRecipe> info = new CreateRecipeCategory.Info<>(jeiRecipeType, Component.literal(Component.translatable("create.recipe.sequenced_assembly").getString() + " - " + machineItem.getName(new ItemStack(machineItem)).getString()), guiHelper.createBlankDrawable(180, 115), new DoubleItemIcon(() -> new ItemStack(AllItems.PRECISION_MECHANISM.get()), () -> new ItemStack(machineItem)), () -> recipes, List.of());
            SequencedAssemblyCategory category = new SequencedAssemblyCategory(info);
            categories.add(category);
            registration.addRecipeCategories(category);
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration)
    {
        for (SequencedAssemblyCategory category : categories)
        {
            category.registerRecipes(registration);
        }
    }

    @Override
    public ResourceLocation getPluginUid()
    {
        return ResourceLocation.fromNamespaceAndPath(CreateJEISequencedAssemblyRecipeSplit.MOD_ID, "jei_plugin");
    }
}
