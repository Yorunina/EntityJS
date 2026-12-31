package net.liopyu.entityjs.entities.living.entityjs;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Mob;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

final class MobBossBar {
    private final Mob mob;
    // Tracking can start before the script first shows the bar, or while it is hidden.
    private final Set<ServerPlayer> tracking = new HashSet<>();
    private ServerBossEvent event;
    private String styleId;
    private Component customName;

    MobBossBar(Mob mob) {
        this.mob = mob;
    }

    void startTracking(ServerPlayer player) {
        if (tracking.add(player) && event != null) event.addPlayer(player);
    }

    void stopTracking(ServerPlayer player) {
        if (tracking.remove(player) && event != null) event.removePlayer(player);
    }

    void show(String styleId) {
        if (event == null) {
            event = new ServerBossEvent(title(styleId), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);
            updateProgress();
            tracking.forEach(event::addPlayer);
        } else if (!styleId.equals(this.styleId)) {
            event.setName(title(styleId));
        }
    }

    private Component title(String styleId) {
        this.styleId = styleId;
        customName = mob.getCustomName();
        return Component.empty().withStyle(style -> style.withInsertion("renderjs:boss_bar/" + styleId))
                .append(mob.getDisplayName());
    }

    private void updateProgress() {
        float max = mob.getMaxHealth();
        event.setProgress(max > 0 ? Math.min(1, Math.max(0, mob.getHealth() / max)) : 0);
    }

    void tick() {
        if (event == null) return;
        if (!mob.isAlive()) {
            hide();
            return;
        }
        if (!Objects.equals(customName, mob.getCustomName())) event.setName(title(styleId));
        updateProgress();
    }

    void hide() {
        if (event == null) return;
        event.removeAllPlayers();
        event = null;
        customName = null;
        styleId = null;
    }
}
