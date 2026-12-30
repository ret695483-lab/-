package com.dr1xx.cs2awp;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

/**
 * All tunables live here. Gameplay defaults are CS2 values recalled from memory and scaled
 * from 100 HP to 20 HP. They are not verified against the current CS2 build.
 */
public final class AwpConfig {
    public static final Common COMMON;
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final Client CLIENT;
    public static final ForgeConfigSpec CLIENT_SPEC;

    static {
        Pair<Common, ForgeConfigSpec> common = new ForgeConfigSpec.Builder().configure(Common::new);
        COMMON = common.getLeft();
        COMMON_SPEC = common.getRight();
        Pair<Client, ForgeConfigSpec> client = new ForgeConfigSpec.Builder().configure(Client::new);
        CLIENT = client.getLeft();
        CLIENT_SPEC = client.getRight();
    }

    private AwpConfig() {
    }

    public static final class Common {
        public final ForgeConfigSpec.IntValue magazineSize;
        public final ForgeConfigSpec.IntValue reloadTicks;
        public final ForgeConfigSpec.IntValue fireCooldownTicks;
        public final ForgeConfigSpec.DoubleValue maxRange;
        public final ForgeConfigSpec.DoubleValue bodyDamage;
        public final ForgeConfigSpec.DoubleValue headMultiplier;
        public final ForgeConfigSpec.DoubleValue legMultiplier;
        public final ForgeConfigSpec.DoubleValue unscopedSpread;
        public final ForgeConfigSpec.DoubleValue movingSpread;
        public final ForgeConfigSpec.DoubleValue airborneSpread;
        public final ForgeConfigSpec.DoubleValue movingSpeedThreshold;

        Common(ForgeConfigSpec.Builder b) {
            b.comment("AWP gameplay. Keep identical on client and server (HUD and ammo bar read this file locally).")
                    .push("awp");
            magazineSize = b.comment("Rounds per magazine.")
                    .defineInRange("magazineSize", 5, 1, 64);
            reloadTicks = b.comment("Reload duration in ticks (20 ticks = 1 s). Default 74 = 3.7 s.")
                    .defineInRange("reloadTicks", 74, 1, 600);
            fireCooldownTicks = b.comment("Bolt cycle time between shots in ticks. Default 29 = 1.45 s.")
                    .defineInRange("fireCooldownTicks", 29, 1, 600);
            maxRange = b.comment("Maximum hitscan range in blocks.")
                    .defineInRange("maxRange", 128.0D, 16.0D, 512.0D);
            bodyDamage = b.comment("Damage on a body hit, in half-hearts. Default 23.0 = 115 CS damage on a 100 HP scale -> 20 HP.")
                    .defineInRange("bodyDamage", 23.0D, 0.5D, 1000.0D);
            headMultiplier = b.comment("Head hit multiplier.")
                    .defineInRange("headMultiplier", 4.0D, 1.0D, 20.0D);
            legMultiplier = b.comment("Leg hit multiplier.")
                    .defineInRange("legMultiplier", 0.75D, 0.0D, 5.0D);
            unscopedSpread = b.comment("Max cone half-angle in degrees when not scoped. Tuning guess.")
                    .defineInRange("unscopedSpreadDegrees", 4.0D, 0.0D, 45.0D);
            movingSpread = b.comment("Max cone half-angle in degrees when scoped but moving. Tuning guess.")
                    .defineInRange("movingSpreadDegrees", 3.0D, 0.0D, 45.0D);
            airborneSpread = b.comment("Max cone half-angle in degrees while airborne. Tuning guess.")
                    .defineInRange("airborneSpreadDegrees", 8.0D, 0.0D, 45.0D);
            movingSpeedThreshold = b.comment("Horizontal speed in blocks/tick above which the shooter counts as moving. Sneak-walk is about 0.065.")
                    .defineInRange("movingSpeedThreshold", 0.07D, 0.0D, 1.0D);
            b.pop();
        }
    }

    public static final class Client {
        public final ForgeConfigSpec.DoubleValue zoomMagnification1;
        public final ForgeConfigSpec.DoubleValue zoomMagnification2;
        public final ForgeConfigSpec.DoubleValue recoilPitchDegrees;
        public final ForgeConfigSpec.BooleanValue unscopeOnFire;

        Client(ForgeConfigSpec.Builder b) {
            b.push("awp_client");
            zoomMagnification1 = b.comment("Magnification at first scope level. Tuning guess, not a CS2 value.")
                    .defineInRange("zoomMagnification1", 3.0D, 1.1D, 30.0D);
            zoomMagnification2 = b.comment("Magnification at second scope level. Tuning guess, not a CS2 value.")
                    .defineInRange("zoomMagnification2", 6.0D, 1.1D, 30.0D);
            recoilPitchDegrees = b.comment("Camera pitch kick per shot, degrees.")
                    .defineInRange("recoilPitchDegrees", 1.5D, 0.0D, 15.0D);
            unscopeOnFire = b.comment("Drop out of the scope after each shot.")
                    .define("unscopeOnFire", true);
            b.pop();
        }
    }
}
