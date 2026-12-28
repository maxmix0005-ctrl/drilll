package ru.drillmod;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.server.network.ServerPlayerEntity;

public class Jetpack {
    private static final Set<UUID> FLYERS = new HashSet<>();

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                if (p.isCreative() || p.isSpectator()) continue;
                var abilities = p.getAbilities();
                if (p.getEquippedStack(EquipmentSlot.CHEST).isOf(DrillMod.JETPACK)) {
                    FLYERS.add(p.getUuid());
                    if (!abilities.allowFlying) {
                        abilities.allowFlying = true;
                        p.sendAbilitiesUpdate();
                    }
                } else if (FLYERS.remove(p.getUuid())) {
                    abilities.allowFlying = false;
                    abilities.flying = false;
                    p.sendAbilitiesUpdate();
                }
            }
        });
    }
}
