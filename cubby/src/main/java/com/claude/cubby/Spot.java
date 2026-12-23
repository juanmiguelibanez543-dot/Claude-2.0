package com.claude.cubby;

/** A saved place in a Minecraft world. */
final class Spot {
    final String name;
    final int dim; // 0 = Overworld, 1 = Nether, 2 = End
    final int x;
    final int y;
    final int z;

    Spot(String name, int dim, int x, int y, int z) {
        this.name = name;
        this.dim = dim;
        this.x = x;
        this.y = y;
        this.z = z;
    }
}
