package net.liopyu.entityjs.actions;

import net.liopyu.entityjs.entities.living.entityjs.MobEntityJS;
import net.minecraft.nbt.CompoundTag;

final class ActionSync {
    private final MobEntityJS mob;
    private CompoundTag state;

    ActionSync(MobEntityJS mob) {
        this.mob = mob;
        state = mob.getActionState();
    }

    void start(ActionContext context, ActionsEventJS.Action action) {
        int sequence = state.getInt("sequence") + 1;
        state = new CompoundTag();
        state.putInt("sequence", sequence);
        state.putString("action", action.id);
        state.putLong("start", mob.level().getGameTime());
        state.putInt("duration", action.duration);
        state.putInt("contact", action.contact);
        state.putLong("clipStart", state.getLong("start"));
        state.putString("clip", context.clip == null ? action.id.substring(action.id.indexOf(':') + 1) : context.clip);
        state.put("payload", context.payload.copy());
        var shape = context.getShape();
        if (shape != null) {
            state.putDouble("x", shape.x);
            state.putDouble("y", shape.y);
            state.putDouble("z", shape.z);
            state.putDouble("dx", shape.dx);
            state.putDouble("dz", shape.dz);
            state.putDouble("radius", shape.radius);
            state.putDouble("angle", shape.angle);
            state.putDouble("height", shape.height);
        }
        mob.setActionState(state);
    }

    void update(ActionContext context) {
        boolean impact = context.hitCount >= 0 && !state.contains("hits");
        if (!impact && (context.clip == null || context.clip.equals(state.getString("clip")))) return;
        if (impact) {
            state.putInt("hits", context.hitCount);
            state.put("payload", context.payload.copy());
        }
        if (context.clip != null && !context.clip.equals(state.getString("clip"))) {
            state.putString("clip", context.clip);
            state.putLong("clipStart", mob.level().getGameTime());
        }
        mob.setActionState(state);
    }

    void stop(String reason, String clip) {
        state.putString("stop", reason);
        state.putString("clip", clip == null ? "idle" : clip);
        mob.setActionState(state);
    }
}
