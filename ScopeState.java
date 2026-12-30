package com.dr1xx.cs2awp.client;

import com.dr1xx.cs2awp.AwpConfig;

/** Client-only scope state. 0 = off, 1 and 2 = zoom levels. */
public final class ScopeState {
    private static int level;

    private ScopeState() {
    }

    public static int level() {
        return level;
    }

    public static boolean active() {
        return level > 0;
    }

    public static void reset() {
        level = 0;
    }

    /** RMB behaviour: off -> level 1 -> level 2 -> off. */
    public static void cycle() {
        level = (level + 1) % 3;
    }

    public static double magnification() {
        if (level == 1) {
            return AwpConfig.CLIENT.zoomMagnification1.get();
        }
        if (level == 2) {
            return AwpConfig.CLIENT.zoomMagnification2.get();
        }
        return 1.0D;
    }
}
