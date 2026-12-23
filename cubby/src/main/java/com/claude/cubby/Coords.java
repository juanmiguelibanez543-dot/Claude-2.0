package com.claude.cubby;

/** Minecraft coordinate math. */
final class Coords {

    static final int OVERWORLD = 0;
    static final int NETHER = 1;
    static final int END = 2;

    private static final String[] COMPASS = {"E", "SE", "S", "SW", "W", "NW", "N", "NE"};

    private Coords() { }

    static String dimName(int dim) {
        switch (dim) {
            case NETHER:
                return "Nether";
            case END:
                return "End";
            default:
                return "Overworld";
        }
    }

    /** One block in the Nether is eight blocks in the Overworld. */
    static int toNether(int v) {
        return Math.floorDiv(v, 8);
    }

    static int toOverworld(int v) {
        return v * 8;
    }

    static int chunk(int v) {
        return Math.floorDiv(v, 16);
    }

    static String fmt(int x, int y, int z) {
        return "X " + x + "   Y " + y + "   Z " + z;
    }

    /** In Minecraft, +X is east and +Z is south. */
    static String direction(double dx, double dz) {
        double angle = Math.toDegrees(Math.atan2(dz, dx));
        int index = ((int) Math.round(angle / 45.0) + 8) % 8;
        return COMPASS[index];
    }

    /**
     * How far a saved spot is from where you are, like "142 blocks SE".
     * Returns null when it can't be worked out (for example the End).
     */
    static String distanceFrom(Spot me, Spot spot) {
        int sx = spot.x;
        int sz = spot.z;
        if (me.dim != spot.dim) {
            if (me.dim == OVERWORLD && spot.dim == NETHER) {
                sx = toOverworld(spot.x);
                sz = toOverworld(spot.z);
            } else if (me.dim == NETHER && spot.dim == OVERWORLD) {
                sx = toNether(spot.x);
                sz = toNether(spot.z);
            } else {
                return null;
            }
        }
        double dx = sx - me.x;
        double dz = sz - me.z;
        long dist = Math.round(Math.sqrt(dx * dx + dz * dz));
        if (dist == 0) return "You're here";
        String text = dist + " blocks " + direction(dx, dz);
        if (me.dim != spot.dim) text += " (in " + dimName(me.dim) + " blocks)";
        return text;
    }
}
