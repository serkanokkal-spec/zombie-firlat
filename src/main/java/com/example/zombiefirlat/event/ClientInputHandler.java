package com.example.zombiefirlat.event;

import com.example.zombiefirlat.ZombieFirlatMod;
import com.example.zombiefirlat.network.GrabActionPacket;
import com.example.zombiefirlat.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ZombieFirlatMod.MODID, value = Dist.CLIENT)
public class ClientInputHandler {

    private static boolean isHolding = false;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        boolean attackDown = mc.options.keyAttack.isDown();

        if (attackDown && !isHolding) {
            HitResult hit = mc.hitResult;
            if (hit != null && hit.getType() == HitResult.Type.ENTITY) {
                Entity target = ((EntityHitResult) hit).getEntity();
                if (target instanceof Zombie) {
                    isHolding = true;
                    ModNetwork.CHANNEL.sendToServer(new GrabActionPacket(0, target.getId()));
                }
            }
        } else if (!attackDown && isHolding) {
            isHolding = false;
            ModNetwork.CHANNEL.sendToServer(new GrabActionPacket(1, -1));
        }
    }

    @SubscribeEvent
    public static void onMouseButton(InputEvent.InteractionKeyMappingTriggered event) {
        if (event.isUseItem() && isHolding) {
            isHolding = false;
            ModNetwork.CHANNEL.sendToServer(new GrabActionPacket(2, -1));
            event.setCanceled(true);
            event.setSwingHand(true);
        }
    }
}
