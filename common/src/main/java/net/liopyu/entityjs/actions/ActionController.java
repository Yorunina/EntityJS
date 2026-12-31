package net.liopyu.entityjs.actions;

import net.liopyu.entityjs.entities.living.entityjs.MobEntityJS;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

public final class ActionController extends AnimationController<MobEntityJS> {
    private String clip = "";
    private int sequence;
    private float partial;
    private boolean follow;

    public ActionController(MobEntityJS entity, String prefix) {
        super(entity, "entityjs_actions", 0, state -> {
            var controller = (ActionController) state.getController();
            controller.select(prefix, state.getPartialTick());
            return PlayState.CONTINUE;
        });
    }

    private void select(String prefix, float partialTick) {
        partial = partialTick;
        String next = animatable.isDeadOrDying() ? "death" : animatable.getActionClip();
        if (next.isEmpty()) next = "idle";
        int id = animatable.getActionSequence();
        if (sequence == id && next.equals(clip)) return;
        clip = next;
        sequence = id;
        follow = !next.equals("death") && !next.equals("idle") && !next.equals("walk");
        forceAnimationReset();
        var animation = RawAnimation.begin();
        setAnimation(follow || next.equals("death") ? animation.thenPlayAndHold(prefix + next) : animation.thenLoop(prefix + next));
    }

    @Override
    protected double adjustTick(double tick) {
        double local = super.adjustTick(tick);
        if (!follow || getAnimationState() != State.RUNNING) return local;
        int age = animatable.getActionClipTick();
        return age < 0 ? local : age + partial;
    }
}
