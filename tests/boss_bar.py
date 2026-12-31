"""Run with JDK 17; capture the vanilla event calls without launching a server."""
from pathlib import Path
import subprocess
import tempfile

root = Path(__file__).resolve().parents[1]
package = 'net.liopyu.entityjs.entities.living.entityjs'
source = Path('src/main/java') / package.replace('.', '/')
for platform in ('forge', 'fabric'):
    mob = (root / platform / source / 'MobEntityJS.java').read_text(encoding='utf8')
    for method in ('showBossBar(String styleId)', 'hideBossBar()', 'startSeenByPlayer(',
                   'stopSeenByPlayer(', 'remove(RemovalReason'):
        assert 'public void ' + method in mob, f'{platform} MobEntityJS missing {method}'

fixtures = {
    'net.minecraft.server.level.ServerPlayer': 'public class ServerPlayer {}',
    'net.minecraft.world.BossEvent': """
public class BossEvent {
    public enum BossBarColor { RED }
    public enum BossBarOverlay { PROGRESS }
}
""",
    'net.minecraft.network.chat.Component': """
public class Component {
    public String insertion;
    public Component child;
    public static Component empty() { return new Component(); }
    public Component withStyle(java.util.function.UnaryOperator<Component> op) { return op.apply(this); }
    public Component withInsertion(String value) { insertion = value; return this; }
    public Component append(Component value) { child = value; return this; }
}
""",
    'net.minecraft.world.entity.Mob': """
import net.minecraft.network.chat.Component;
public class Mob {
    public float health = 10, max = 20;
    public boolean removed;
    public Component name = Component.empty();
    public Component getDisplayName() { return name; }
    public Component getCustomName() { return name; }
    public float getHealth() { return health; }
    public float getMaxHealth() { return max; }
    public boolean isAlive() { return health > 0 && !removed; }
}
""",
    'net.minecraft.server.level.ServerBossEvent': """
import net.minecraft.network.chat.Component;
import net.minecraft.world.BossEvent;
import java.util.*;
public class ServerBossEvent extends BossEvent {
    public static ServerBossEvent current;
    public final Set<ServerPlayer> players = new HashSet<>();
    public Component name;
    public float progress = 1, firstProgress;
    public int adds, names, changes;
    public ServerBossEvent(Component name, BossBarColor color, BossBarOverlay overlay) {
        current = this;
        this.name = name;
    }
    public void addPlayer(ServerPlayer p) {
        if (adds++ == 0) firstProgress = progress;
        players.add(p);
    }
    public void removePlayer(ServerPlayer p) { players.remove(p); }
    public void removeAllPlayers() { players.clear(); }
    public void setName(Component value) { names++; name = value; }
    public void setProgress(float value) {
        if (progress != value) changes++;
        progress = value;
    }
}
""",
    package + '.BossBarTest': """
import net.minecraft.server.level.*;
import net.minecraft.world.entity.Mob;
import java.util.Set;
import static net.minecraft.server.level.ServerBossEvent.current;
public class BossBarTest {
    public static void main(String[] args) {
        var mob = new Mob();
        var bar = new MobBossBar(mob);
        var a = new ServerPlayer();
        var b = new ServerPlayer();
        bar.startTracking(a);
        bar.tick();
        assert current == null;
        bar.show("test:one");
        var event = current;
        assert event.firstProgress == 0.5f && event.players.equals(Set.of(a));
        assert event.name.child == mob.name && event.name.insertion.equals("renderjs:boss_bar/test:one");
        for (int i = 0; i < 20; i++) {
            bar.show(new String("test:one"));
            bar.tick();
        }
        assert current == event && event.adds == 1 && event.names == 0 && event.changes == 1;
        bar.startTracking(b);
        bar.show("test:two");
        assert event == current && event.names == 1 && event.adds == 2;
        assert event.name.insertion.equals("renderjs:boss_bar/test:two");
        assert event.players.equals(Set.of(a, b));
        bar.stopTracking(a);
        assert event.players.equals(Set.of(b));
        mob.health = 5;
        bar.tick();
        assert event.progress == 0.25f;
        mob.health = 15;
        bar.tick();
        assert event.progress == 0.75f;
        mob.max = 10;
        bar.tick();
        assert event.progress == 1;
        bar.hide();
        bar.hide();
        assert event.players.isEmpty();
        bar.stopTracking(b);
        bar.startTracking(a);
        bar.show("test:two");
        assert current.players.equals(Set.of(a));
        mob.health = 0;
        bar.tick();
        assert current.players.isEmpty();
        mob.health = 10;
        bar.show("test:one");
        mob.removed = true;
        bar.tick();
        assert current.players.isEmpty();
        System.out.println("PASS boss bar: tracking, style, repeat, damage/heal, max, hide, death, removal");
    }
}
"""
}

with tempfile.TemporaryDirectory() as tmp:
    files = [root / 'common' / source / 'MobBossBar.java']
    for name, body in fixtures.items():
        namespace, _, simple = name.rpartition('.')
        path = Path(tmp) / (simple + '.java')
        path.write_text('package ' + namespace + ';' + body, encoding='utf8')
        files.append(path)
    subprocess.run(['javac', '-d', tmp, *files], check=True)
    subprocess.run(['java', '-ea', '-cp', tmp, package + '.BossBarTest'], check=True)
