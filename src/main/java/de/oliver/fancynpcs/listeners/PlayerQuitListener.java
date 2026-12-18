package de.oliver.fancynpcs.listeners;

import de.oliver.fancynpcs.FancyNpcs;
import de.oliver.fancynpcs.api.Npc;
import de.oliver.fancynpcs.api.events.NpcStopLookingEvent;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

public class PlayerQuitListener implements Listener {

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID playerUuid = event.getPlayer().getUniqueId();
        FancyNpcs.getInstance().getVisibilityTracker().removeJoinDelayPlayer(playerUuid);

        for (Npc npc : FancyNpcs.getInstance().getNpcManagerImpl().getAllNpcs()) {
            // Changing isLookingAtPlayer state (of event player) to false.
            // This allows the NpcStartLookingEvent to be called when player joins back. (Because otherwise, state would remain true and no change would be detected)
            npc.getIsVisibleForPlayer().put(playerUuid, false);
            npc.getIsLookingAtPlayer().put(playerUuid, false);
            npc.getIsTeamCreated().put(playerUuid, false);
            // Calling NpcStopLookingEvent.
            Bukkit.getPluginManager().callEvent(new NpcStopLookingEvent(npc, event.getPlayer()));

            // Remove per-player entries after event dispatch so disconnected players do not leak memory.
            npc.getIsVisibleForPlayer().remove(playerUuid);
            npc.getIsLookingAtPlayer().remove(playerUuid);
            npc.getIsTeamCreated().remove(playerUuid);
            npc.getLastPlayerInteraction().remove(playerUuid);
        }
    }
}
