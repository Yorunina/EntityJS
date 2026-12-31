package net.liopyu.entityjs.actions;

import com.mojang.logging.LogUtils;
import dev.latvian.mods.kubejs.event.EventJS;
import dev.latvian.mods.kubejs.script.ScriptType;
import net.liopyu.entityjs.entities.living.entityjs.MobEntityJS;
import net.liopyu.entityjs.util.EventHandlers;
import net.minecraft.nbt.CompoundTag;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class ClientActionsEventJS extends EventJS {
    private static ClientActionsEventJS registry;
    private static Object scope;
    private final Map<String, Action> actions = new HashMap<>();

    public Action create(String id) {
        var action = new Action();
        if (id.isBlank() || actions.putIfAbsent(id, action) != null) throw new IllegalArgumentException("Invalid or duplicate action: " + id);
        return action;
    }

    public static final class Action {
        private final Timeline<Context> timeline = new Timeline<>();
        private Consumer<Context> start, impact;
        private BiConsumer<Context, String> stop;

        public Action onStart(Consumer<Context> callback) { start = callback; return this; }
        public Action onImpact(Consumer<Context> callback) { impact = callback; return this; }
        public Action onStop(BiConsumer<Context, String> callback) { stop = callback; return this; }
        public Action at(int tick, Consumer<Context> callback) {
            timeline.add(tick, tick, 1, callback);
            return this;
        }
    }

    public static final class Context {
        public final MobEntityJS mob;
        public final String action, key;
        public final int sequence, duration, contact;
        public final ActionArea.Shape area;
        public final Map<String, Object> data = new HashMap<>();
        private CompoundTag payload;
        private int tick, hitCount = -1;

        private Context(MobEntityJS mob, CompoundTag tag, int tick) {
            this.mob = mob;
            this.tick = tick;
            action = tag.getString("action");
            sequence = tag.getInt("sequence");
            key = mob.getUUID() + "/" + sequence;
            duration = tag.getInt("duration");
            contact = tag.getInt("contact");
            payload = tag.getCompound("payload").copy();
            area = contact == 0 ? null : new ActionArea.Shape(tag.getDouble("x"), tag.getDouble("y"), tag.getDouble("z"),
                    tag.getDouble("dx"), tag.getDouble("dz"), tag.getDouble("radius"), tag.getDouble("angle"), tag.getDouble("height"));
        }

        public int getTick() { return tick; }
        public int getHitCount() { return hitCount; }
        public CompoundTag getPayload() { return payload; }
    }

    public static final class Playback {
        private ClientActionsEventJS definitions;
        private Action action;
        private Context current;
        private int seen;

        public void remove() { stop("removed"); }

        private void stop(String reason) {
            var old = current;
            current = null;
            if (old != null && action.stop != null) {
                try {
                    action.stop.accept(old, reason);
                } catch (RuntimeException e) {
                    LogUtils.getLogger().error("Could not stop client action {}", old.action, e);
                }
            }
            action = null;
        }

        public void tick(MobEntityJS mob, CompoundTag tag) {
            var manager = ScriptType.CLIENT.manager.get();
            if (manager == null || manager.canListenEvents) return;
            try {
                if (registry == null || scope != manager.topLevelScope) {
                    scope = manager.topLevelScope;
                    registry = new ClientActionsEventJS();
                    if (EventHandlers.clientActions.hasListeners()) EventHandlers.clientActions.post(ScriptType.CLIENT, registry);
                }
                if (definitions != registry) {
                    current = null;
                    action = null;
                    seen = 0;
                    definitions = registry;
                }
                int seq = tag.getInt("sequence");
                if (seq < seen) return;
                boolean stopped = tag.contains("stop");
                int elapsed = (int) Math.max(0, mob.level().getGameTime() - tag.getLong("start"));
                if (seq > seen) {
                    stop("replaced");
                    seen = seq;
                    action = definitions.actions.get(tag.getString("action"));
                    if (action == null || stopped || tag.contains("hits") || elapsed >= tag.getInt("duration")) return;
                    current = new Context(mob, tag, elapsed);
                    if (action.start != null) action.start.accept(current);
                }
                if (current == null) return;
                boolean impact = tag.contains("hits") && current.hitCount < 0;
                if (impact) elapsed = Math.max(elapsed, current.contact);
                if ((!stopped || impact) && elapsed > current.tick) {
                    int previous = current.tick;
                    current.tick = Math.min(elapsed, current.duration);
                    action.timeline.cross(previous, current.tick, current);
                }
                if (impact) {
                    current.hitCount = tag.getInt("hits");
                    current.payload = tag.getCompound("payload").copy();
                    if (action.impact != null) action.impact.accept(current);
                }
                if (stopped || mob.isDeadOrDying()) {
                    stop(stopped ? tag.getString("stop") : "death");
                }
            } catch (RuntimeException e) {
                LogUtils.getLogger().error("Client action failure on {}", mob.getUUID(), e);
                stop("error");
            }
        }
    }
}
