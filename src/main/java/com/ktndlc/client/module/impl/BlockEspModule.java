package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Highlights selected valuable blocks in the loaded client-side world. */
public final class BlockEspModule extends ClientModule {
    public static int range = 16;
    public static boolean ores = true, chests = true, spawners = true;

    public BlockEspModule() {
        super("BlockESP", "Outlines ores, chests and spawners", Category.RENDER);
        WorldRenderEvents.AFTER_ENTITIES.register(BlockEspModule::render);
    }

    private static void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || !client.options.getPerspective().isFirstPerson() && client.world == null) return;
        if (com.ktndlc.client.KTndlcClient.MODULES == null || !com.ktndlc.client.KTndlcClient.MODULES.enabled("BlockESP")) return;
        var matrices = context.matrixStack();
        if (matrices == null || context.consumers() == null) return;
        Vec3d camera = context.camera().getPos();
        BlockPos center = client.player.getBlockPos();
        VertexConsumer lines = context.consumers().getBuffer(RenderLayer.getLines());
        matrices.push();
        matrices.translate(-camera.x, -camera.y, -camera.z);
        BlockPos.Mutable pos = new BlockPos.Mutable();
        int r = Math.max(1, Math.min(48, range));
        for (int x = center.getX() - r; x <= center.getX() + r; x++) {
            for (int y = Math.max(client.world.getBottomY(), center.getY() - r); y <= Math.min(client.world.getTopYInclusive(), center.getY() + r); y++) {
                for (int z = center.getZ() - r; z <= center.getZ() + r; z++) {
                    pos.set(x, y, z);
                    BlockState state = client.world.getBlockState(pos);
                    int color = color(state);
                    if (color == 0) continue;
                    Box box = new Box(pos).expand(0.002);
                   VertexRendering.drawBox(matrices, lines, box, ((color >> 16) & 255) / 255f, ((color >> 8) & 255) / 255f, (color & 255) / 255f, 0.95f);
                }
            }
        }
        matrices.pop();
    }

    private static int color(BlockState s) {
        var b = s.getBlock();
        if (chests && (b == Blocks.CHEST || b == Blocks.TRAPPED_CHEST || b == Blocks.ENDER_CHEST || b == Blocks.BARREL)) return 0xFFB52B;
        if (spawners && b == Blocks.SPAWNER) return 0xFF3333;
        if (!ores) return 0;
        if (b == Blocks.DIAMOND_ORE || b == Blocks.DEEPSLATE_DIAMOND_ORE) return 0x36E6FF;
        if (b == Blocks.EMERALD_ORE || b == Blocks.DEEPSLATE_EMERALD_ORE) return 0x36FF78;
        if (b == Blocks.ANCIENT_DEBRIS) return 0xD58A55;
        if (b == Blocks.GOLD_ORE || b == Blocks.DEEPSLATE_GOLD_ORE || b == Blocks.NETHER_GOLD_ORE) return 0xFFD447;
        if (b == Blocks.IRON_ORE || b == Blocks.DEEPSLATE_IRON_ORE) return 0xD9D9D9;
        return 0;
    }
}
