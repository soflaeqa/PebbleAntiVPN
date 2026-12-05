package pebbleantivpn.evnets;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import pebbleantivpn.data.SpigotHandler;
import pebbleantivpn.pebbleantivpn.PebbleAntiVPNSpigot;

import java.net.InetSocketAddress;

public class PlayerQuit implements Listener {

    private final SpigotHandler handler;

    public PlayerQuit(PebbleAntiVPNSpigot plugin) {
        this.handler = plugin.getHandler();
    }

    @EventHandler
    public void onDisconnect(PlayerQuitEvent e) {
        InetSocketAddress address = e.getPlayer().getAddress();

        if (address == null || address.getAddress() == null) {
            return;
        }

        String ip = address.getAddress().getHostAddress();
        this.handler.removeConnection(ip);
    }

}
