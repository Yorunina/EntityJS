package net.liopyu.entityjs.actions;

import dev.latvian.mods.kubejs.event.EventJS;
import net.minecraft.world.entity.Mob;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public final class ActionsEventJS extends EventJS {
    private final Map<String, Action> actions = new HashMap<>();
    private final Map<String, Rotation> rotations = new HashMap<>();

    public Action create(String id) {
        if (id.isBlank() || actions.containsKey(id)) throw new IllegalArgumentException("Invalid or duplicate action: " + id);
        var action = new Action(id);
        actions.put(id, action);
        return action;
    }

    public Rotation rotation(String id) {
        if (id.isBlank() || rotations.containsKey(id)) throw new IllegalArgumentException("Invalid or duplicate rotation: " + id);
        var rotation = new Rotation();
        rotations.put(id, rotation);
        return rotation;
    }

    Map<String, Rotation> resolve() {
        for (var action : actions.values()) {
            if (action.duration <= 0 || action.cooldown < 0) throw new IllegalArgumentException("Invalid duration or cooldown: " + action.id);
            action.timeline.validate(action.duration);
        }
        rotations.forEach((key, rotation) -> {
            if (rotation.sync && rotation.play != null) throw new IllegalArgumentException("Choose sync or animation: " + key);
            if (rotation.ids.isEmpty()) throw new IllegalArgumentException("Empty rotation: " + key);
            for (String id : rotation.ids) {
                Action action = actions.get(id);
                if (action == null) throw new IllegalArgumentException("Unknown action " + id + " in " + key);
                rotation.actions.add(action);
            }
        });
        return Map.copyOf(rotations);
    }

    public static final class Action {
        final String id;
        final Timeline<ActionContext> timeline = new Timeline<>();
        int duration, cooldown, contact;
        Function<ActionContext, ActionArea> prepare;
        Predicate<ActionContext> condition;
        Consumer<ActionContext> start;
        BiConsumer<ActionContext, String> stop;

        private Action(String id) { this.id = id; }

        public Action duration(int ticks) { duration = ticks; return this; }
        public Action cooldown(int ticks) { cooldown = ticks; return this; }
        public Action canUse(Predicate<ActionContext> test) { condition = test; return this; }
        public Action onStart(Consumer<ActionContext> callback) { start = callback; return this; }
        public Action onStop(BiConsumer<ActionContext, String> callback) { stop = callback; return this; }

        public Action strikeAt(int tick, Function<ActionContext, ActionArea> factory) {
            if (prepare != null) throw new IllegalArgumentException("Duplicate telegraph: " + id);
            contact = tick;
            prepare = factory;
            return at(tick, c -> c.hitCount = c.prepared.execute().hitCount);
        }

        public Action at(int tick, Consumer<ActionContext> callback) {
            return between(tick, tick, callback);
        }

        public Action between(int first, int last, Consumer<ActionContext> callback) {
            timeline.add(first, last, 1, callback);
            return this;
        }

        public Action every(int interval, Consumer<ActionContext> callback) {
            timeline.add(interval, Integer.MAX_VALUE, interval, callback);
            return this;
        }

        public Action onTick(Consumer<ActionContext> callback) { return every(1, callback); }
    }

    public static final class Rotation {
        private final List<String> ids = new ArrayList<>();
        final List<Action> actions = new ArrayList<>();
        Consumer<ActionContext> move;
        Function<ActionContext, String> select;
        boolean sync;
        BiConsumer<Mob, String> play;
        BiConsumer<ActionContext, String> stop;

        private Rotation() {}

        public Rotation sync() { sync = true; return this; }

        public Rotation add(String id) { ids.add(id); return this; }
        public Rotation select(Function<ActionContext, String> callback) { select = callback; return this; }
        public Rotation move(Consumer<ActionContext> callback) { move = callback; return this; }
        public Rotation animation(BiConsumer<Mob, String> callback) { play = callback; return this; }
        public Rotation onStop(BiConsumer<ActionContext, String> callback) { stop = callback; return this; }
    }
}
