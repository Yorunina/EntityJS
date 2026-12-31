package net.liopyu.entityjs.actions;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ActionContext {
    public final Mob mob;
    public final LivingEntity target;
    public final Level level;
    public final String action;
    public final Map<String, Object> memory;
    public final Map<String, Object> data = new HashMap<>();
    private final ActionsEventJS.Rotation rotation;
    private final int started;
    private Float yaw;
    String clip;
    ActionArea prepared;
    int hitCount = -1;
    public final CompoundTag payload = new CompoundTag();
    boolean finished;
    boolean closed;
    boolean cooling;
    List<String> available = List.of();

    ActionContext(Mob mob, LivingEntity target, ActionsEventJS.Rotation rotation, Map<String, Object> memory, String action) {
        this.mob = mob;
        this.target = target;
        this.level = mob.level();
        this.rotation = rotation;
        this.memory = memory;
        this.action = action;
        this.started = mob.tickCount;
    }

    public int getTick() { return action == null ? 0 : mob.tickCount - started; }
    public double getDistance() { return mob.distanceTo(target); }
    public boolean isCooling() { return cooling; }
    public List<String> getAvailable() { return available; }
    public int getHitCount() { return hitCount; }
    public ActionArea.Shape getShape() { return prepared == null ? null : prepared.shape(); }
    public void finish() { finished = true; }
    public ActionArea area() { return new ActionArea(this); }
    public ActionArea attack() { return area(); }

    public void play(String clip) {
        if (rotation.sync) this.clip = clip;
        else if (rotation.play != null) rotation.play.accept(mob, clip);
    }

    public void lockTarget() {
        yaw = (float) Math.toDegrees(Math.atan2(mob.getX() - target.getX(), target.getZ() - mob.getZ()));
        face();
    }

    float direction() { return yaw == null ? mob.getYRot() : yaw; }

    void face() {
        if (yaw == null) return;
        mob.setYRot(yaw);
        mob.setYBodyRot(yaw);
        mob.setYHeadRot(yaw);
    }

    boolean resolvingHit() {
        return !finished && !closed && mob.isAlive() && !mob.isRemoved() && !mob.isNoAi() && mob.level() == level;
    }

    boolean running() {
        return !finished && !closed && action != null && ActionGoal.interruption(mob, target) == null;
    }
}
