package jcm2606.thaumicmachina.core.crafting.infusion;

import java.util.ArrayList;
import java.util.List;

import net.glease.tc4tweak.api.infusionrecipe.EnhancedInfusionRecipe;
import net.glease.tc4tweak.api.infusionrecipe.RecipeIngredient;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import jcm2606.thaumicmachina.core.implement.IAugmentationWand;
import thaumcraft.api.crafting.InfusionRecipe;

public class EnhancedRecipeInfusionWandAugmentation extends EnhancedInfusionRecipe {

    public final IAugmentationWand augmentation;
    public final boolean isResearchRecipe;

    public EnhancedRecipeInfusionWandAugmentation(IAugmentationWand augmentation, boolean isResearchRecipe) {
        super(
            "@" + augmentation.getAugmentationResearch(),
            null,
            augmentation.getInfusionInstability(),
            augmentation.getInfusionAspects(),
            RecipeIngredient
                .item(false, RecipeInfusionWandAugmentation.buildStackIfResearch(augmentation, isResearchRecipe)),
            buildComponentIngredients(augmentation));
        this.augmentation = augmentation;
        this.isResearchRecipe = isResearchRecipe;
    }

    public static InfusionRecipe create(IAugmentationWand augmentation, boolean isResearchRecipe) {
        return new EnhancedRecipeInfusionWandAugmentation(augmentation, isResearchRecipe);
    }

    private static List<RecipeIngredient> buildComponentIngredients(IAugmentationWand augmentation) {
        ItemStack[] stacks = RecipeInfusionWandAugmentation.getComponents(augmentation.getInfusionComponents());
        List<RecipeIngredient> ingredients = new ArrayList<>(stacks.length);
        for (ItemStack stack : stacks) {
            ingredients.add(RecipeIngredient.item(false, stack));
        }
        return ingredients;
    }

    @Override
    public boolean matches(ArrayList<ItemStack> input, ItemStack central, World world, EntityPlayer player) {
        return RecipeInfusionWandAugmentation
            .matchesAugmentation(this, this.augmentation, input, central, world, player);
    }

    @Override
    public ItemStack getRecipeOutput(ItemStack inputStack) {
        return RecipeInfusionWandAugmentation.buildAugmentedOutput(this.augmentation, inputStack);
    }
}
