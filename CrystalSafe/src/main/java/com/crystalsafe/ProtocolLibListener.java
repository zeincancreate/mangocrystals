
package com.crystalsafe;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import org.bukkit.entity.Player;

/**
 * Intercepts outgoing chat packets to suppress WorldGuard deny messages
 * for End Crystal actions in enabled regions.
 */
public class ProtocolLibListener {
    public ProtocolLibListener(CrystalSafePlugin plugin) {
        ProtocolManager manager = ProtocolLibrary.getProtocolManager();
        manager.addPacketListener(new PacketAdapter(plugin, PacketType.Play.Server.CHAT) {
            @Override
            public void onPacketSending(PacketEvent event) {
                Player player = event.getPlayer();
                String message = event.getPacket().getStrings().read(0);
                // TODO: Check if player is in an enabled region before suppressing
                if (message != null && (message.contains("Hey! Sorry, but you can't place things here.") || message.contains("Hey! Sorry, but you can't change that here."))) {
                    event.setCancelled(true);
                }
            }
        });
    }
}
