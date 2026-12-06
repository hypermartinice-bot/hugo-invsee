package de.hugo.invsee;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class InvseeClient implements ClientModInitializer {
    private static final double REICHWEITE = 64.0;

    private String gegner;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("hugoinvsee", "main"));
        KeyMapping taste = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.hugoinvsee.invsee",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_F9,
                category));

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (overlay) return;
            String name = OpponentParser.parse(message.getString());
            if (name != null) gegner = name;
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> gegner = null);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (taste.consumeClick()) {
                invsee(client);
            }
        });
    }

    private void invsee(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null) return;
        String ziel = anvisierterSpieler(mc);
        if (ziel == null) ziel = gegner;
        if (ziel == null) {
            player.displayClientMessage(Component.literal("Kein Spieler gefunden"), true);
            return;
        }
        player.connection.sendCommand("invsee " + ziel);
    }

    private String anvisierterSpieler(Minecraft mc) {
        LocalPlayer player = mc.player;
        Vec3 start = player.getEyePosition();
        Vec3 blick = player.getViewVector(1.0F);
        HitResult block = player.pick(REICHWEITE, 1.0F, false);
        double dist = block.getType() == HitResult.Type.MISS ? REICHWEITE : block.getLocation().distanceTo(start);
        Vec3 ende = start.add(blick.scale(dist));
        EntityHitResult treffer = ProjectileUtil.getEntityHitResult(
                player, start, ende,
                player.getBoundingBox().expandTowards(blick.scale(dist)).inflate(1.0),
                e -> e instanceof Player && !e.isSpectator() && !e.isInvisible(),
                dist * dist);
        return treffer == null ? null : treffer.getEntity().getScoreboardName();
    }
}
