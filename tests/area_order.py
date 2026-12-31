from pathlib import Path
import subprocess
import tempfile

root = Path(__file__).resolve().parents[1]
actions = root / 'common/src/main/java/net/liopyu/entityjs/actions'
fixtures = {
    'net.minecraft.nbt.CompoundTag': 'public class CompoundTag {}',
    'net.minecraft.world.entity.LivingEntity': """
public class LivingEntity {
    public boolean alive = true;
    public double x;
    public double getX() { return x; }
    public double getY() { return 0; }
    public double getZ() { return 0; }
    public boolean isAlive() { return alive; }
    public boolean isRemoved() { return false; }
    public boolean hurt(Object source, float damage) { alive = false; return true; }
}
""",
    'net.minecraft.world.entity.player.Player': """
public class Player extends net.minecraft.world.entity.LivingEntity {
    public boolean isCreative() { return false; }
    public boolean isSpectator() { return false; }
}
""",
    'net.minecraft.world.level.Level': """
import net.minecraft.world.entity.player.Player;
public class Level {
    public java.util.List<Player> players;
    public java.util.List<Player> players() { return players; }
}
""",
    'net.minecraft.world.entity.Mob': """
import net.minecraft.world.level.Level;
public class Mob extends LivingEntity {
    public int tickCount;
    public boolean disabled;
    public Level world = new Level();
    public Level level() { return world; }
    public float distanceTo(LivingEntity other) { return 0; }
    public float getYRot() { return 0; }
    public void setYRot(float value) {}
    public void setYBodyRot(float value) {}
    public void setYHeadRot(float value) {}
    public boolean isNoAi() { return disabled; }
    public boolean isDeadOrDying() { return !alive; }
    public boolean canAttack(LivingEntity other) { return other.isAlive(); }
    public boolean isAlliedTo(LivingEntity other) { return false; }
    public boolean hasLineOfSight(LivingEntity other) { return true; }
    public Mob damageSources() { return this; }
    public Object mobAttack(Mob mob) { return mob; }
}
""",
    'net.liopyu.entityjs.actions.ActionsEventJS': """
class ActionsEventJS {
    static class Rotation { boolean sync; java.util.function.BiConsumer<net.minecraft.world.entity.Mob, String> play; }
}
""",
    'net.liopyu.entityjs.actions.ActionGoal': """
import net.minecraft.world.entity.*;
class ActionGoal {
    static String interruption(Mob mob, LivingEntity target) {
        return !mob.isAlive() || mob.isNoAi() || !target.isAlive() ? "interrupted" : null;
    }
}
""",
    'net.liopyu.entityjs.actions.AreaOrder': """
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import java.util.*;
public class AreaOrder {
    static void check(boolean primaryFirst, String cancel, int expected) {
        var mob = new Mob();
        var primary = new Player();
        var other = new Player();
        mob.level().players = primaryFirst ? List.of(primary, other) : List.of(other, primary);
        var ctx = new ActionContext(mob, primary, null, new HashMap<>(), "strike");
        var attack = ctx.attack().radius(3).damage(5).onHit(p -> {
            switch (cancel) {
                case "finish" -> ctx.finish();
                case "death" -> mob.alive = false;
                case "disable" -> mob.disabled = true;
            }
        });
        int count = attack.execute().hitCount;
        System.out.println(primaryFirst + " " + cancel + " hits=" + count);
        assert count == expected;
        assert attack.execute().hitCount == 0;
    }
    public static void main(String[] args) {
        var mob = new Mob();
        var primary = new Player();
        mob.level().players = List.of(primary);
        var ctx = new ActionContext(mob, primary, null, new HashMap<>(), "strike");
        var circle = ctx.area().forward(2).radius(2.5).freeze();
        var arc = ctx.area().radius(3).angle(90).freeze();
        mob.x = 12;
        assert circle.entities().size() == 1 && arc.entities().size() == 1;
        assert ctx.area().radius(3).entities().isEmpty();
        primary.x = 2;
        assert arc.entities().isEmpty() && circle.entities().isEmpty();
        check(false, "none", 2);
        check(true, "none", 2);
        check(true, "finish", 1);
        check(true, "death", 1);
        check(true, "disable", 1);
    }
}
"""
}

with tempfile.TemporaryDirectory() as tmp:
    files = [actions / (name + '.java') for name in ('ActionContext', 'ActionArea', 'Sector')]
    for name, body in fixtures.items():
        package, _, simple = name.rpartition('.')
        path = Path(tmp) / (simple + '.java')
        path.write_text('package ' + package + ';' + body, encoding='utf8')
        files.append(path)
    subprocess.run(['javac', '-d', tmp, *files], check=True)
    subprocess.run(['java', '-ea', '-cp', tmp, 'net.liopyu.entityjs.actions.AreaOrder'], check=True)
