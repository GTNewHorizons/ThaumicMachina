package jcm2606.thaumicmachina.mixins.late.thaumcraft.common.items.wands;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;

import jcm2606.thaumicmachina.wand.WandHelper;
import jcm2606.thaumicmachina.wand.augmentation.AugmentationChargeBuffer;
import jcm2606.thaumicmachina.wand.augmentation.AugmentationContactDischarge;
import jcm2606.thaumicmachina.wand.augmentation.AugmentationVisChannel;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.common.items.wands.ItemWandCasting;

@Mixin(value = ItemWandCasting.class, remap = false)
public abstract class MixinItemWandCasting_Augmentations extends Item {

    /**
     * @author koolkrafter5
     * @reason Apply Charge Buffer's 25% increase to vis capacity.
     */
    @WrapMethod(method = "getMaxVis")
    public int tm$chargeBuffer(ItemStack stack, Operation<Integer> original) {
        Integer capacity = original.call(stack);
        // * 5 / 4 == *= 1.25 with int math
        return WandHelper.hasAugmentation(stack, AugmentationChargeBuffer.INSTANCE) ? capacity * 5 / 4 : capacity;
    }

    /**
     * @author koolkrafter5
     * @reason Apply Vis Channel's 10% discount to vis cost.
     */
    @ModifyExpressionValue(
        method = "getConsumptionModifier",
        at = @At(value = "INVOKE", target = "Lthaumcraft/api/wands/WandCap;getBaseCostModifier()F"))
    private float tm$baseCostModifier(float modifier, @Local(name = "is", argsOnly = true) ItemStack is) {
        return tm$visChannel(is, modifier);
    }

    /**
     * @author koolkrafter5
     * @reason Apply Vis Channel's 10% discount to vis cost.
     */
    @ModifyExpressionValue(
        method = "getConsumptionModifier",
        at = @At(value = "INVOKE", target = "Lthaumcraft/api/wands/WandCap;getSpecialCostModifier()F"))
    private float tm$specialCostModifier(float modifier, @Local(name = "is", argsOnly = true) ItemStack is) {
        return tm$visChannel(is, modifier);
    }

    @Unique
    private float tm$visChannel(ItemStack stack, float modifier) {
        return WandHelper.hasAugmentation(stack, AugmentationVisChannel.INSTANCE) ? modifier * 0.9f : modifier;
    }

    /**
     * @author koolkrafter5
     * @reason All augmentations apply runes to wands.
     */
    @WrapMethod(method = "hasRunes")
    public boolean hasRunes(ItemStack stack, Operation<Boolean> original) {
        return original.call(stack) || WandHelper.hasAugmentations(stack);
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        boolean result = super.hitEntity(stack, target, attacker);
        if (attacker.worldObj.isRemote || !(attacker instanceof EntityPlayer player)
            || !WandHelper.hasAugmentation(stack, AugmentationContactDischarge.INSTANCE)) {
            return result;
        }

        ItemWandCasting wand = (ItemWandCasting) (Object) this;
        AspectList aspectList = wand.getAllVis(stack);
        int aspectCount = 0;
        for (Aspect aspect : aspectList.getAspects()) {
            if (aspectList.getAmount(aspect) <= 15) continue;
            ++aspectCount;
        }
        if (aspectCount >= 6) {
            int prevHurtResistantTime = target.hurtResistantTime;
            boolean dealt;
            try {
                target.hurtResistantTime = 0;
                dealt = target.attackEntityFrom(DamageSource.magic, 4.0f);
            } finally {
                target.hurtResistantTime = prevHurtResistantTime;
            }
            if (dealt) {
                for (Aspect aspect : aspectList.getAspects()) {
                    wand.consumeVis(stack, player, aspect, 15, false);
                }
                player.worldObj.playSoundAtEntity(player, "thaumcraft:zap", 1.0f, 1.1f);
            }
        }
        return result;
    }
}
