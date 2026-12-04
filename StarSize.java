package com.example.shootingstar;

import net.minecraft.util.math.random.Random;

public enum StarSize {
    // crater radius, crater depth, rock radius, render scale, impact damage
    SMALL(3, 2, 0, 0.8f, 6f),
    MEDIUM(5, 3, 1, 1.4f, 12f),
    BIG(8, 5, 2, 2.3f, 20f);

    public final int radius;
    public final int depth;
    public final int rockRadius;
    public final float scale;
    public final float damage;

    StarSize(int radius, int depth, int rockRadius, float scale, float damage) {
        this.radius = radius;
        this.depth = depth;
        this.rockRadius = rockRadius;
        this.scale = scale;
        this.damage = damage;
    }

    /** 60% small, 30% medium, 10% big. */
    public static StarSize random(Random random) {
        int roll = random.nextInt(100);
        return roll < 60 ? SMALL : roll < 90 ? MEDIUM : BIG;
    }
}
