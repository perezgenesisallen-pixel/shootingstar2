package com.example.shootingstar;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public class ShootingStarEntity extends Entity {
    private static final TrackedData<Integer> SIZE =
            DataTracker.registerData(ShootingStarEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private int life;

    public ShootingStarEntity(EntityType<? extends ShootingStarEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.ignoreCameraFrustum = true;
    }

    /** Picks a landing spot 24 to 56 blocks away and launches a star at it. */
    public static boolean spawnNear(ServerWorld world, Vec3d center, StarSize size) {
        for (int attempt = 0; attempt < 10; attempt++) {
            double angle = world.getRandom().nextDouble() * Math.PI * 2;
            double distance = 24 + world.getRandom().nextDouble() * 32;
            int x = MathHelper.floor(center.x + Math.cos(angle) * distance);
            int z = MathHelper.floor(center.z + Math.sin(angle) * distance);
            if (!world.isChunkLoaded(x >> 4, z >> 4)) continue;

            int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
            Vec3d target = new Vec3d(x + 0.5, y, z + 0.5);

            double from = world.getRandom().nextDouble() * Math.PI * 2;
            Vec3d start = target.add(Math.cos(from) * 35, 70, Math.sin(from) * 35);

            ShootingStarEntity star = new ShootingStarEntity(ShootingStarMod.SHOOTING_STAR, world);
            star.dataTracker.set(SIZE, size.ordinal());
            star.setPosition(start.x, start.y, start.z);
            star.setVelocity(target.subtract(start).normalize().multiply(1.2));
            if (world.spawnEntity(star)) {
                world.playSound(null, x, y + 20, z, SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH,
                        SoundCategory.AMBIENT, 4.0f, 0.5f);
                return true;
            }
        }
        return false;
    }

    public StarSize getStarSize() {
        return StarSize.values()[MathHelper.clamp(dataTracker.get(SIZE), 0, StarSize.values().length - 1)];
    }

    @Override
    public void tick() {
        super.tick();
        Vec3d velocity = getVelocity();
        Vec3d next = getPos().add(velocity);

        if (getWorld().isClient) {
            spawnTrail(velocity);
        } else {
            if (++life > 400) {
                discard();
                return;
            }
            BlockHitResult hit = getWorld().raycast(new RaycastContext(getPos(), next,
                    RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.ANY, this));
            if (hit.getType() != HitResult.Type.MISS) {
                // Leaves and branches do not stop a star; solid ground and water do.
                BlockPos pos = hit.getBlockPos();
                int ground = getWorld().getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
                if (pos.getY() <= ground - 1) {
                    StarImpact.impact((ServerWorld) getWorld(), pos, getStarSize());
                    discard();
                    return;
                }
            }
            if (next.y < getWorld().getBottomY()) {
                discard();
                return;
            }
        }
        setPosition(next.x, next.y, next.z);
    }

    private void spawnTrail(Vec3d velocity) {
        float scale = getStarSize().scale;
        for (int i = 0; i < 6; i++) {
            Vec3d p = getPos().subtract(velocity.multiply(i / 6.0));
            double ox = (random.nextDouble() - 0.5) * scale * 0.5;
            double oy = (random.nextDouble() - 0.5) * scale * 0.5 + 0.5;
            double oz = (random.nextDouble() - 0.5) * scale * 0.5;
            getWorld().addImportantParticle(ParticleTypes.END_ROD, true,
                    p.x + ox, p.y + oy, p.z + oz, 0, 0, 0);
            if (i % 2 == 0) {
                getWorld().addImportantParticle(ParticleTypes.FLAME, true,
                        p.x - ox, p.y + oy, p.z - oz, 0, 0.01, 0);
            }
        }
        getWorld().addImportantParticle(ParticleTypes.FIREWORK, true,
                getX(), getY() + 0.5, getZ(),
                (random.nextDouble() - 0.5) * 0.2, 0.05, (random.nextDouble() - 0.5) * 0.2);
    }

    @Override
    public boolean shouldRender(double distance) {
        return distance < 256 * 256;
    }

    @Override
    protected void initDataTracker() {
        dataTracker.startTracking(SIZE, 0);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        dataTracker.set(SIZE, nbt.getInt("StarSize"));
        life = nbt.getInt("Life");
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putInt("StarSize", dataTracker.get(SIZE));
        nbt.putInt("Life", life);
    }

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket() {
        return new EntitySpawnS2CPacket(this);
    }
}
