package net.liopyu.entityjs.actions;

import com.mojang.logging.LogUtils;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.TickEvent;
import dev.latvian.mods.kubejs.script.ScriptType;
import net.liopyu.entityjs.entities.living.entityjs.MobEntityJS;
import net.liopyu.entityjs.util.EventHandlers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ActionGoal extends Goal {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Set<ActionGoal> ACTIVE = new HashSet<>();
    private static Map<String, ActionsEventJS.Rotation> definitions = Map.of();
    private static Object scope;

    private final Mob mob;
    private final String key;
    private ActionContext session, cast;
    private ActionSync sync;
    private ActionsEventJS.Rotation rotation;
    private ActionsEventJS.Action current;
    private int cursor, ready, lastTick = -1;

    public static void register() {
        TickEvent.SERVER_PRE.register(server -> refresh());
        TickEvent.SERVER_POST.register(server -> {
            if (ACTIVE.isEmpty()) return;
            for (var goal : List.copyOf(ACTIVE)) goal.check();
        });
        LifecycleEvent.SERVER_STOPPING.register(server -> reset("removed"));
    }

    private static void reset(String reason) {
        for (var goal : List.copyOf(ACTIVE)) goal.close(reason);
        definitions = Map.of();
        scope = null;
    }

    private static void refresh() {
        var manager = ScriptType.SERVER.manager.get();
        if (manager == null || manager.canListenEvents || manager.topLevelScope == scope) return;
        reset("reload");
        scope = manager.topLevelScope;
        if (!EventHandlers.actions.hasListeners()) return;
        try {
            var event = new ActionsEventJS();
            EventHandlers.actions.post(ScriptType.SERVER, event);
            definitions = event.resolve();
        } catch (RuntimeException e) {
            LOGGER.error("Invalid EntityJS actions", e);
        }
    }

    public ActionGoal(Mob mob, String key) {
        this.mob = mob;
        this.key = key;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    static String interruption(Mob mob, LivingEntity target) {
        if (mob.isDeadOrDying()) return "death";
        if (mob.isRemoved()) return "removed";
        if (mob.isNoAi()) return "disabled";
        var next = mob.getTarget();
        if (next == null || !next.isAlive() || next.level() != mob.level() || next.isSpectator()
                || (next instanceof Player player && player.isCreative())) return "lost";
        return target != null && next != target ? "retarget" : null;
    }

    @Override
    public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public boolean canUse() {
        var definition = definitions.get(key);
        return definition != null && (!definition.sync || mob instanceof MobEntityJS) && interruption(mob, null) == null;
    }

    @Override
    public boolean canContinueToUse() { return canUse() && (session == null || session.target == mob.getTarget()); }

    @Override
    public void stop() {
        check();
        close("preempted");
    }

    private void check() {
        if (session == null) return;
        String why = interruption(mob, session.target);
        if (why != null) close(why);
    }

    private void finish(String reason) {
        var previous = current;
        var context = cast;
        current = null;
        cast = null;
        if (previous == null) return;
        context.closed = true;
        context.clip = null;
        try {
            if (previous.stop != null) previous.stop.accept(context, reason);
        } finally {
            if (sync != null) sync.stop(reason, context.clip);
        }
    }

    private void close(String reason) {
        if (!ACTIVE.remove(this)) return;
        try {
            try {
                finish(reason);
            } finally {
                session.closed = true;
                mob.getNavigation().stop();
                if (rotation.stop != null) rotation.stop.accept(session, reason);
            }
        } catch (RuntimeException e) {
            LOGGER.error("Could not stop {} on {}", key, mob.getUUID(), e);
        } finally {
            if (sync != null) sync.stop(reason, null);
            sync = null;
            session = null;
            rotation = null;
        }
    }

    @Override
    public void tick() {
        if (lastTick == mob.tickCount) return;
        lastTick = mob.tickCount;
        try {
            check();
            if (!canUse()) return;
            if (session == null) {
                rotation = definitions.get(key);
                if (rotation.sync && mob instanceof MobEntityJS entity) sync = new ActionSync(entity);
                session = new ActionContext(mob, mob.getTarget(), rotation, new HashMap<>(), null);
                cursor = ready = 0;
                ACTIVE.add(this);
            }
            if (cast == null) {
                select();
            } else {
                cast.face();
                current.timeline.fire(cast.getTick(), cast, cast::running);
                if (sync != null && cast != null) sync.update(cast);
            }
            check();
            if (cast != null && (cast.finished || cast.getTick() >= current.duration)) {
                ready = mob.tickCount + 1 + current.cooldown;
                finish("finished");
            }
        } catch (RuntimeException e) {
            LOGGER.error("Action failure in {} on {}", key, mob.getUUID(), e);
            close("error");
        }
    }

    private void select() {
        session.cooling = mob.tickCount < ready;
        session.available = List.of();
        if (!session.cooling) {
            var choices = new ArrayList<String>();
            for (var action : rotation.actions) {
                if (action.condition == null || action.condition.test(session)) choices.add(action.id);
            }
            session.available = List.copyOf(choices);
            if (!choices.isEmpty()) {
                String wanted = rotation.select == null ? choices.get(cursor++ % choices.size()) : rotation.select.apply(session);
                if (wanted != null) {
                    if (!choices.contains(wanted)) throw new IllegalArgumentException("Unavailable action: " + wanted);
                    for (var action : rotation.actions) {
                        if (!action.id.equals(wanted)) continue;
                        if (interruption(mob, session.target) != null) return;
                        mob.getNavigation().stop();
                        current = action;
                        cast = new ActionContext(mob, session.target, rotation, session.memory, action.id);
                        if (action.start != null) action.start.accept(cast);
                        if (cast != null && cast.running()) {
                            if (action.prepare != null) cast.prepared = action.prepare.apply(cast).freeze();
                            if (sync != null) sync.start(cast, action);
                        }
                        return;
                    }
                }
            }
        }
        if (rotation.move != null) rotation.move.accept(session);
        if (sync != null) sync.update(session);
    }
}
