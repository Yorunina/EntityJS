package net.liopyu.entityjs.actions;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class ActionArea {
    private final ActionContext ctx;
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

    public List<LivingEntity> entities() {
        var sector = new Sector(offset, radius, angle);
        if (!(height >= 0 && Double.isFinite(height))) throw new IllegalArgumentException("Invalid height");
        var mob = ctx.mob;
        double yaw = Math.toRadians(ctx.direction());
        double sin = Math.sin(yaw), cos = Math.cos(yaw);
        var targets = new ArrayList<LivingEntity>();
        for (Player p : ctx.level.players()) {
            if (p.isCreative() || p.isSpectator() || !mob.canAttack(p) || mob.isAlliedTo(p)) continue;
            if (Math.abs(p.getY() - mob.getY()) > height) continue;
            double dx = p.getX() - mob.getX(), dz = p.getZ() - mob.getZ();
            if (sector.contains(dz * cos - dx * sin, dx * cos + dz * sin) && mob.hasLineOfSight(p)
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
