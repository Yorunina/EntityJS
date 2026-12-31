package net.liopyu.entityjs.actions;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class ActionArea {
    public static final class Shape {
        public final double x, y, z, dx, dz, radius, angle, height;
        private final Sector sector;

        Shape(double x, double y, double z, double dx, double dz, double radius, double angle, double height) {
            if (!(height >= 0 && Double.isFinite(height))) throw new IllegalArgumentException("Invalid height");
            this.x = x;
            this.y = y;
            this.z = z;
            this.dx = dx;
            this.dz = dz;
            this.radius = radius;
            this.angle = angle;
            this.height = height;
            this.sector = new Sector(0, radius, angle);
        }

        public boolean contains(double x, double y, double z) {
            double a = x - this.x, b = z - this.z;
            return Math.abs(y - this.y) <= height && sector.contains(a * dx + b * dz, a * dz - b * dx);
        }
    }

    private final ActionContext ctx;
    private Shape frozen;
    private double offset, radius, angle = 360, height = 1.8;
    private float damage;
    private Consumer<LivingEntity> hit;
    private Predicate<LivingEntity> filter;

    ActionArea(ActionContext ctx) { this.ctx = ctx; }

    public ActionArea forward(double blocks) { offset = blocks; return this; }
    public ActionArea radius(double blocks) { radius = blocks; return this; }
    public ActionArea angle(double degrees) { angle = degrees; return this; }
    public ActionArea height(double blocks) { height = blocks; return this; }
    public ActionArea damage(float amount) { damage = amount; return this; }
    public ActionArea onHit(Consumer<LivingEntity> callback) { hit = callback; return this; }
    public ActionArea filter(Predicate<LivingEntity> predicate) { filter = predicate; return this; }

    ActionArea freeze() {
        frozen = shape();
        return this;
    }

    Shape shape() {
        if (frozen != null) return frozen;
        if (!Double.isFinite(offset)) throw new IllegalArgumentException("Invalid offset");
        double yaw = Math.toRadians(ctx.direction());
        double dx = -Math.sin(yaw), dz = Math.cos(yaw);
        return new Shape(ctx.mob.getX() + offset * dx, ctx.mob.getY(), ctx.mob.getZ() + offset * dz,
                dx, dz, radius, angle, height);
    }

    public List<LivingEntity> entities() {
        var shape = shape();
        var mob = ctx.mob;
        var targets = new ArrayList<LivingEntity>();
        for (Player p : ctx.level.players()) {
            if (p.isCreative() || p.isSpectator() || !mob.canAttack(p) || mob.isAlliedTo(p)) continue;
            if (shape.contains(p.getX(), p.getY(), p.getZ()) && mob.hasLineOfSight(p)
                    && (filter == null || filter.test(p))) targets.add(p);
        }
        return targets;
    }

    public Result execute() {
        if (!(damage > 0 && Float.isFinite(damage))) throw new IllegalArgumentException("Invalid damage");
        int count = 0;
        if (!ctx.running()) return new Result(0);
        var targets = entities();
        if (!ctx.running()) return new Result(0);
        for (LivingEntity target : targets) {
            if (!ctx.resolvingHit()) break;
            if (!target.isAlive() || target.isRemoved()) continue;
            if (target.hurt(ctx.mob.damageSources().mobAttack(ctx.mob), damage)) {
                count++;
                if (hit != null) hit.accept(target);
            }
        }
        return new Result(count);
    }

    public static final class Result {
        public final int hitCount;
        private Result(int count) { hitCount = count; }
    }
}
