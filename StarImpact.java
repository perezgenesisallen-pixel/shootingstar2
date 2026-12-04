package com.example.shootingstar;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;

public class StarImpact {

    public static void impact(ServerWorld world, BlockPos center, StarSize size) {
        effects(world, center, size);
        hurt(world, center, size);
        if (!ShootingStarMod.CONFIG.craters) return;

        if (!world.getFluidState(center).isEmpty()) {
            // Water landing: no crater, the rock sinks to the bottom.
            int floor = world.getTopY(Heightmap.Type.OCEAN_FLOOR, center.getX(), center.getZ());
            placeRock(world, new BlockPos(center.getX(), floor, center.getZ()), size);
            return;
        }
        carve(world, center, size);
        placeRock(world, center.down(size.depth), size);
    }

    private static void carve(ServerWorld world, BlockPos center, StarSize size) {
        Random random = world.getRandom();
        int r = size.radius;
        for (int dx = -r - 1; dx <= r + 1; dx++) {
            for (int dz = -r - 1; dz <= r + 1; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz) + random.nextDouble() * 0.6 - 0.3;
                if (d <= r) {
                    int depth = (int) Math.round(size.depth * (1 - (d * d) / (r * r)));
                    for (int dy = r; dy >= -depth; dy--) {
                        BlockPos pos = center.add(dx, dy, dz);
                        if (canBreak(world, pos)) {
                            world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
                        }
                    }
                    BlockPos floor = center.add(dx, -depth - 1, dz);
                    if (canBreak(world, floor) && !world.getBlockState(floor).isAir()
                            && random.nextFloat() < 0.7f) {
                        world.setBlockState(floor, scorched(random), Block.NOTIFY_ALL);
                    }
                } else if (d <= r + 1.2 && random.nextFloat() < 0.55f) {
                    // Raised, broken rim.
                    int x = center.getX() + dx;
                    int z = center.getZ() + dz;
                    BlockPos top = new BlockPos(x, world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z);
                    if (Math.abs(top.getY() - center.getY()) <= 3 && world.getBlockState(top).isReplaceable()
                            && world.getFluidState(top).isEmpty()) {
                        world.setBlockState(top, scorched(random), Block.NOTIFY_ALL);
                    }
                }
            }
        }
    }

    /** Protects chests, furnaces, spawners, bedrock, obsidian and fluids. */
    private static boolean canBreak(ServerWorld world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        return world.getBlockEntity(pos) == null
                && state.getFluidState().isEmpty()
                && state.getHardness(world, pos) >= 0
                && state.getBlock().getBlastResistance() < 600;
    }

    private static BlockState scorched(Random random) {
        int roll = random.nextInt(10);
        if (roll < 4) return Blocks.BLACKSTONE.getDefaultState();
        if (roll < 7) return Blocks.COARSE_DIRT.getDefaultState();
        if (roll < 9) return Blocks.COBBLED_DEEPSLATE.getDefaultState();
        return Blocks.MAGMA_BLOCK.getDefaultState();
    }

    private static void placeRock(ServerWorld world, BlockPos base, StarSize size) {
        int r = size.rockRadius;
        for (BlockPos pos : BlockPos.iterate(base.add(-r, 0, -r), base.add(r, r, r))) {
            double dx = pos.getX() - base.getX();
            double dy = pos.getY() - base.getY();
            double dz = pos.getZ() - base.getZ();
            if (dx * dx + dy * dy + dz * dz <= r * r + 0.5 && canReplace(world, pos)) {
                world.setBlockState(pos, ShootingStarMod.STAR_ROCK.getDefaultState(), Block.NOTIFY_ALL);
            }
        }
    }

    private static boolean canReplace(ServerWorld world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        return world.getBlockEntity(pos) == null && state.getHardness(world, pos) >= 0
                && state.getBlock().getBlastResistance() < 600;
    }

    private static void effects(ServerWorld world, BlockPos pos, StarSize size) {
        double x = pos.getX() + 0.5, y = pos.getY() + 1, z = pos.getZ() + 0.5;
        world.playSound(null, x, y, z, SoundEvents.ENTITY_GENERIC_EXPLODE,
                SoundCategory.AMBIENT, 2.0f + size.scale * 2, 0.7f);
        world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, x, y, z, 1, 0, 0, 0, 0);
        world.spawnParticles(ParticleTypes.END_ROD, x, y, z, (int) (40 * size.scale), 0.5, 0.5, 0.5, 0.25);
        world.spawnParticles(ParticleTypes.LARGE_SMOKE, x, y, z, (int) (30 * size.scale),
                size.radius * 0.5, 0.5, size.radius * 0.5, 0.03);
    }

    private static void hurt(ServerWorld world, BlockPos pos, StarSize size) {
        Vec3d center = Vec3d.ofCenter(pos);
        for (LivingEntity entity : world.getEntitiesByClass(LivingEntity.class,
                new Box(pos).expand(size.radius), e -> true)) {
            double falloff = 1 - entity.getPos().distanceTo(center) / (size.radius + 1);
            if (falloff > 0) {
                entity.damage(world.getDamageSources().explosion(null, null), (float) (size.damage * falloff));
            }
        }
    }
}
