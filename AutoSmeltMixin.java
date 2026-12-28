package ru.drillmod.mixin;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.SingleStackRecipeInput;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.drillmod.DrillItem;

@Mixin(Block.class)
public class AutoSmeltMixin {
    @Inject(method = "getDroppedStacks(Lnet/minecraft/block/BlockState;Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/entity/BlockEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/item/ItemStack;)Ljava/util/List;",
            at = @At("RETURN"), cancellable = true)
    private static void drillmod$autoSmelt(BlockState state, ServerWorld world, BlockPos pos,
            BlockEntity blockEntity, Entity entity, ItemStack tool,
            CallbackInfoReturnable<List<ItemStack>> cir) {
        if (!(tool.getItem() instanceof DrillItem)) return;

        cir.setReturnValue(cir.getReturnValue().stream().map(drop -> {
            // камень и глубинный сланец не переплавляем
            if (drop.isOf(Items.COBBLESTONE) || drop.isOf(Items.STONE)
                    || drop.isOf(Items.COBBLED_DEEPSLATE) || drop.isOf(Items.DEEPSLATE)) return drop;

            return world.getRecipeManager()
                    .getFirstMatch(RecipeType.SMELTING, new SingleStackRecipeInput(drop), world)
                    .map(recipe -> {
                        ItemStack result = recipe.value().getResult(world.getRegistryManager());
                        return result.copyWithCount(result.getCount() * drop.getCount());
                    })
                    .orElse(drop);
        }).toList());
    }
}
