package com.dr1xx.cs2awp.ballistics;

import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** Pure math for shot spread and hit-zone classification. No world access. */
public final class Ballistics {
    /** Fraction of the target bounding-box height at or above which a hit counts as a head hit. */
    public static final double HEAD_FRACTION = 0.78D;
    /** Fraction of the target bounding-box height below which a hit counts as a leg hit. */
    public static final double LEG_FRACTION = 0.42D;

    public enum HitZone { HEAD, BODY, LEG }

    private Ballistics() {
    }

    /** Heuristic by bounding-box height fraction, not model-accurate. Non-finite or degenerate input yields BODY. */
    public static HitZone classifyZone(double hitY, double boxMinY, double boxMaxY) {
        double height = boxMaxY - boxMinY;
        if (!Double.isFinite(hitY) || !(height > 1.0E-6D)) {
            return HitZone.BODY;
        }
        double fraction = (hitY - boxMinY) / height;
        if (fraction >= HEAD_FRACTION) {
            return HitZone.HEAD;
        }
        if (fraction < LEG_FRACTION) {
            return HitZone.LEG;
        }
        return HitZone.BODY;
    }

    /** Cone half-angle in degrees for a shot. Scoped and standing still is perfectly accurate. */
    public static double spreadDegrees(int scopeLevel, double horizontalSpeed, boolean onGround,
                                       double unscoped, double moving, double airborne, double speedThreshold) {
        double spread = scopeLevel > 0 ? 0.0D : unscoped;
        if (!onGround) {
            spread = Math.max(spread, airborne);
        } else if (horizontalSpeed > speedThreshold) {
            spread = Math.max(spread, scopeLevel > 0 ? moving : unscoped);
        }
        return spread;
    }

    /** Uniformly distributed offset inside a cone of the given half-angle around {@code direction}. */
    public static Vec3 applySpread(Vec3 direction, double maxSpreadDegrees, RandomSource random) {
        Vec3 d = direction.normalize();
        if (!(maxSpreadDegrees > 0.0D) || d.lengthSqr() < 1.0E-12D) {
            return d;
        }
        double angle = Math.toRadians(maxSpreadDegrees) * Math.sqrt(random.nextDouble());
        double phi = random.nextDouble() * (Math.PI * 2.0D);
        Vec3 helper = Math.abs(d.y) > 0.99D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 right = d.cross(helper).normalize();
        Vec3 up = right.cross(d).normalize();
        double sin = Math.sin(angle);
        return d.scale(Math.cos(angle))
                .add(right.scale(sin * Math.cos(phi)))
                .add(up.scale(sin * Math.sin(phi)))
                .normalize();
    }
}
