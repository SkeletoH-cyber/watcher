package dev.watcher.client;

import dev.watcher.Config;
import dev.watcher.Watcher;
import dev.watcher.WatcherEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.EntityModelLayer;

public class WatcherClient implements ClientModInitializer {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Watcher.id("watcher"), "main");
    private static float fear;

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(LAYER, WatcherModel::texturedData);
        EntityRendererRegistry.register(Watcher.ENTITY, WatcherRenderer::new);
        HudRenderCallback.EVENT.register((ctx, counter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!Config.screenEffects || mc.world == null || mc.player == null) return;
            float target = 0;
            for (var e : mc.world.getEntities()) {
                if (e instanceof WatcherEntity w && w.distanceTo(mc.player) < 24) {
                    float near = 1f - w.distanceTo(mc.player) / 24f;
                    target = Math.max(target, w.poseId() == WatcherEntity.CHASE ? 0.5f + near * 0.5f : near * 0.5f);
                }
            }
            fear += (target - fear) * 0.04f;
            if (fear < 0.02f) return;
            int width = ctx.getScaledWindowWidth(), height = ctx.getScaledWindowHeight();
            float beat = 0.85f + 0.15f * (float) Math.sin(System.currentTimeMillis() / 140.0);
            int dark = (int) (230 * fear * beat) << 24;
            ctx.fillGradient(0, 0, width, height / 3, dark, 0);
            ctx.fillGradient(0, height * 2 / 3, width, height, 0, dark);
        });
    }
}
