package net.liopyu.entityjs.actions;

record Sector(double offset, double radius, double angle) {
    Sector {
        if (!Double.isFinite(offset) || !(radius > 0 && Double.isFinite(radius)) || !(angle > 0 && angle <= 360)) {
            throw new IllegalArgumentException("Invalid action area");
        }
    }

    boolean contains(double forward, double side) {
        double x = forward - offset;
        double d = x * x + side * side;
        return d <= radius * radius && (angle == 360 || x >= Math.sqrt(d) * Math.cos(Math.toRadians(angle / 2)));
    }
}
