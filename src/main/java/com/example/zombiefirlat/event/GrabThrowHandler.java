package com.example.zombiefirlat.event;

import com.example.zombiefirlat.ZombieFirlatMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = ZombieFirlatMod.MODID)
public class GrabThrowHandler {

    private static final Map<UUID, Integer> HELD_ENTITIES = new HashMap<>();

    public static void tryGrabEntity(ServerPlayer player, int entityId) {
        Entity target = player.level().getEntity(entityId);
        if (target instanceof Zombie && target.isAlive() && target.distanceTo(player) <= 6.0) {
            HELD_ENTITIES.put(player.getUUID(), target.getId());
            target.setNoGravity(true);
        }
    }

    public static void releaseEntity(Player player) {
        Integer entityId = HELD_ENTITIES.remove(player.getUUID());
        if (entityId != null) {
            Entity held = player.level().getEntity(entityId);
            if (held != null) {
                held.setNoGravity(false);
            }
        }
    }

    public static void throwEntity(Player player) {
        Integer entityId = HELD_ENTITIES.remove(player.getUUID());
        if (entityId != null) {
            Entity held = player.level().getEntity(entityId);
            if (held != null && held.isAlive()) {
                held.setNoGravity(false);
                Vec3 throwVec = player.getLookAngle().scale(2.8);
                held.setDeltaMovement(throwVec);
                held.hurtMarked = true;
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;

        Player player = event.player;
        Integer entityId = HELD_ENTITIES.get(player.getUUID());
        if (entityId == null) return;

        Entity held = player.level().getEntity(entityId);
        if (held == null || !held.isAlive()) {
            HELD_ENTITIES.remove(player.getUUID());
            return;
        }

        Vec3 lookVec = player.getLookAngle();
        Vec3 targetPos = player.getEyePosition().add(lookVec.scale(2.5));

        held.setNoGravity(true);
        held.setDeltaMovement(Vec3.ZERO);
        held.teleportTo(targetPos.x, targetPos.y - (held.getBbHeight() / 2.0), targetPos.z);
        held.fallDistance = 0;
    }

    // Tutulan zombi oyuncuya saldiramasin
    @SubscribeEvent
    public static void onTargetChange(LivingChangeTargetEvent event) {
        if (HELD_ENTITIES.containsValue(event.getEntity().getId())) {
            event.setCanceled(true);
        }
    }

    // Zombiyi tutarken oyuncunun ilk yumrugu zombiyi oldurmesin/itmesin
    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        if (HELD_ENTITIES.containsValue(event.getEntity().getId())) {
            if (event.getSource().getEntity() instanceof Player) {
                event.setCanceled(true);
            }
        }
    }
}
