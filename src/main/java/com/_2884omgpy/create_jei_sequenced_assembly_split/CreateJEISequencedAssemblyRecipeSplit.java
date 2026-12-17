package com._2884omgpy.create_jei_sequenced_assembly_split;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(CreateJEISequencedAssemblyRecipeSplit.MOD_ID)
public class CreateJEISequencedAssemblyRecipeSplit
{
    public static final String MOD_ID = "create_jei_sequenced_assembly_recipe_split";
    public static CreateJEISequencedAssemblyRecipeSplit INSTANCE;

    public CreateJEISequencedAssemblyRecipeSplit(FMLJavaModLoadingContext context)
    {
        INSTANCE = this;
        MinecraftForge.EVENT_BUS.register(this);
    }
}
