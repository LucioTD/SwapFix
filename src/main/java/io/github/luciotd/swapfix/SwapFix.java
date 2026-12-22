package io.github.luciotd.swapfix;

import io.papermc.paper.configuration.GlobalConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.server.RemoteServerCommandEvent;
import org.bukkit.event.server.ServerCommandEvent;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Restores vanilla attribute swapping (MC-28289) on Paper 1.21.4 and newer.
 *
 * <p>Paper recalculates a player's equipment attributes inside its packet handlers instead of once per tick, which is
 * what kills swapping. Since 1.21.11 build 109 the same code path also resets the attack cooldown early. Every one of
 * those calls sits behind a single boolean, so clearing it brings back the vanilla code path. Nothing has to run per
 * tick, per hit or per slot change.
 *
 * <p>The value is only changed in memory, paper-global.yml is never touched.
 */
public final class SwapFix extends JavaPlugin implements Listener, Runnable {

    /** True while Paper's setting is off because of us, so it is only put back if we changed it. */
    private boolean applied;

    @Override
    public void onEnable() {
        try {
            if (!GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) {
                this.getLogger().info("Paper's swap blocking is already off (paper-global.yml or another plugin), so SwapFix is not needed.");
                this.getServer().getPluginManager().disablePlugin(this);
                return;
            }
            this.run();
        } catch (final LinkageError e) { // the class or field does not exist on this server
            this.getLogger().warning("This server has no update-equipment-on-player-actions setting. Swapping already works on 1.21.3 and older; on 1.21.4 update to build 208 or newer.");
            this.getServer().getPluginManager().disablePlugin(this);
            return;
        }
        this.applied = true;
        this.getServer().getPluginManager().registerEvents(this, this);
        this.getLogger().info("Vanilla attribute swapping is on.");
    }

    @Override
    public void onDisable() {
        if (this.applied) {
            this.applied = false;
            GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions = true;
        }
    }

    /** Applies the fix. Also used as the task body after a reload, which avoids generating a lambda class. */
    @Override
    public void run() {
        GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions = false;
    }

    // "/paper reload" reads paper-global.yml again and silently undoes the fix, and Paper fires no event for it.
    // These only run when somebody executes a command, never during combat.

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onConsole(final ServerCommandEvent event) {
        this.afterCommand(event.getCommand());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onRcon(final RemoteServerCommandEvent event) {
        this.afterCommand(event.getCommand());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayer(final PlayerCommandPreprocessEvent event) {
        this.afterCommand(event.getMessage());
    }

    private void afterCommand(final String command) {
        // Deliberately loose: a false match costs one boolean write, a missed reload would break swapping.
        if (command.contains("paper")) {
            this.getServer().getGlobalRegionScheduler().execute(this, this);
        }
    }
}
