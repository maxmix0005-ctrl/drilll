package ru.drillmod;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class AreaMining {
    private static boolean busy = false; // защита от бесконечной цепочки

    public static void register() {
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, be) -> {
            ItemStack stack = player.getMainHandStack();
            if (busy || player.isSneaking()
                    || !(player instanceof ServerPlayerEntity sp)
                    || !(stack.getItem() instanceof DrillItem drill)
                    || !stack.isSuitableFor(state)) return true;

            HitResult hit = player.raycast(player.getBlockInteractionRange() + 1, 0, false);
            if (!(hit instanceof BlockHitResult bhr) || hit.getType() == HitResult.Type.MISS) return true;
            Direction face = bhr.getSide();
            int n = drill.size;

            busy = true;
            try {
                for (int a = -(n - 1) / 2; a <= n / 2; a++) {
                    for (int b = -(n / 2); b <= (n - 1) / 2; b++) {
                        BlockPos p = switch (face.getAxis()) {
                            case Y -> pos.add(a, 0, b);
                            case X -> pos.add(0, b, a);
                            case Z -> pos.add(a, b, 0);
                        };
                        if (p.equals(pos)) continue;
                        BlockState s = world.getBlockState(p);
                        if (s.isAir() || s.getHardness(world, p) < 0 || !stack.isSuitableFor(s)) continue;
                        sp.interactionManager.tryBreakBlock(p);
                    }
                }
            } finally {
                busy = false;
            }
            return true;
        });
    }
}
