package com.example.shootingstar;

import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/** Draws a spinning, full-bright star rock. */
public class ShootingStarRenderer extends EntityRenderer<ShootingStarEntity> {
    private final BlockRenderManager blocks;

    public ShootingStarRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.blocks = context.getBlockRenderManager();
    }

    @Override
    public void render(ShootingStarEntity star, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider consumers, int light) {
        float scale = star.getStarSize().scale;
        float spin = (star.age + tickDelta) * 18f;
        matrices.push();
        matrices.translate(0, 0.5, 0);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(spin));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(spin * 0.7f));
        matrices.scale(scale, scale, scale);
        matrices.translate(-0.5, -0.5, -0.5);
        blocks.renderBlockAsEntity(ShootingStarMod.STAR_ROCK.getDefaultState(), matrices, consumers,
                LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV);
        matrices.pop();
        super.render(star, yaw, tickDelta, matrices, consumers, light);
    }

    @Override
    public Identifier getTexture(ShootingStarEntity entity) {
        return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
    }
}
