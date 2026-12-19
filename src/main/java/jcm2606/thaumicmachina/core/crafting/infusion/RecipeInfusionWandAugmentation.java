
package jcm2606.thaumicmachina.core.crafting.infusion;

import java.util.ArrayList;
import java.util.Arrays;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.oredict.OreDictionary;

import jcm2606.thaumicmachina.core.TMObjects;
import jcm2606.thaumicmachina.core.helper.NBTHelper;
import jcm2606.thaumicmachina.core.implement.IAugmentationWand;
import jcm2606.thaumicmachina.wand.WandHelper;
import thaumcraft.api.ThaumcraftApiHelper;
import thaumcraft.api.crafting.InfusionRecipe;
import thaumcraft.common.config.ConfigItems;
import thaumcraft.common.items.wands.ItemWandCasting;

public class RecipeInfusionWandAugmentation extends InfusionRecipe {

    public final IAugmentationWand augmentation;
    public final boolean isResearchRecipe;

    public RecipeInfusionWandAugmentation(IAugmentationWand augmentation, boolean isResearchRecipe) {
        super(
            "@" + augmentation.getAugmentationResearch(),
            null,
            augmentation.getInfusionInstability(),
            augmentation.getInfusionAspects(),
            RecipeInfusionWandAugmentation.buildStackIfResearch(augmentation, isResearchRecipe),
            RecipeInfusionWandAugmentation.getComponents(augmentation.getInfusionComponents()));
        this.augmentation = augmentation;
        this.isResearchRecipe = isResearchRecipe;
    }

    static ItemStack buildStackIfResearch(IAugmentationWand augmentation, boolean research) {
        ItemStack stack = new ItemStack(ConfigItems.itemWandCasting, 1, Short.MAX_VALUE);
        IAugmentationWand[] prereqs = augmentation.getPrerequisiteAugmentations();
        if (research && prereqs != null) {
            stack = WandHelper.addAugmentationsTo(stack, prereqs, true);
        }
        return stack;
    }

    @Override
    public boolean matches(ArrayList<ItemStack> input, ItemStack central, World world, EntityPlayer player) {
        return matchesAugmentation(this, this.augmentation, input, central, world, player);
    }

    static boolean matchesAugmentation(InfusionRecipe recipe, IAugmentationWand augmentation,
        ArrayList<ItemStack> input, ItemStack central, World world, EntityPlayer player) {
        if (recipe.getRecipeInput() == null || central == null) {
            return false;
        }
        String research = recipe.getResearch();
        if (!research.isEmpty() && !ThaumcraftApiHelper.isResearchComplete(player.getCommandSenderName(), research)) {
            return false;
        }
        if (!(central.getItem() instanceof ItemWandCasting)) {
            return false;
        }
        if (WandHelper.hasAugmentation(central, augmentation)) {
            return false;
        }
        if (augmentation.getPrerequisiteAugmentations() != null) {
            for (IAugmentationWand augmentation_ : augmentation.getPrerequisiteAugmentations()) {
                if (WandHelper.hasAugmentation(central, augmentation_)) continue;
                return false;
            }
        }
        ArrayList<ItemStack> items = new ArrayList<>();
        for (ItemStack is : input) {
            items.add(is.copy());
        }
        outer: for (ItemStack comp : recipe.getComponents()) {
            for (int a = 0; a < items.size(); a++) {
                ItemStack item = items.get(a);
                if (areItemStacksEqualExact(item, comp)) {
                    items.remove(a);
                    continue outer;
                }
            }
            return false;
        }
        return items.isEmpty();
    }

    static ItemStack[] getComponents(ItemStack[] augmentationComponents) {
        ArrayList<ItemStack> componentsList = new ArrayList<>();
        componentsList.add(new ItemStack(TMObjects.wandAugmentationCore));
        componentsList.add(new ItemStack(ConfigItems.itemResource, 1, 14));
        componentsList.add(new ItemStack(ConfigItems.itemResource, 1, 15));
        componentsList.addAll(Arrays.asList(augmentationComponents));
        ItemStack[] components = new ItemStack[componentsList.size()];
        for (int i = 0; i < componentsList.size(); ++i) {
            components[i] = componentsList.get(i);
        }
        return components;
    }

    @Override
    public ItemStack getRecipeOutput(ItemStack inputStack) {
        return buildAugmentedOutput(this.augmentation, inputStack);
    }

    static ItemStack buildAugmentedOutput(IAugmentationWand augmentation, ItemStack inputStack) {
        ItemStack stack = inputStack.copy();
        NBTTagCompound compound = NBTHelper.getCompoundFor(stack);
        NBTTagList list = compound.getTagList("Augmentations", Constants.NBT.TAG_STRING);
        list.appendTag(new NBTTagString(augmentation.getID()));
        compound.setTag("Augmentations", list);
        return stack;
    }

    private static boolean areItemStacksEqualExact(ItemStack inputItem, ItemStack component) {
        if (inputItem == null || component == null) {
            return inputItem == component;
        }
        if (inputItem.getItem() != component.getItem()) {
            return false;
        }
        int componentDamage = component.getItemDamage();
        if (componentDamage != OreDictionary.WILDCARD_VALUE && inputItem.getItemDamage() != componentDamage) {
            return false;
        }
        return ThaumcraftApiHelper.areItemStackTagsEqualForCrafting(inputItem, component);
    }
}
