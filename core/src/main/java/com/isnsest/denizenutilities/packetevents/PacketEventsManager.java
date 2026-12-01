package com.isnsest.denizenutilities.packetevents;

import com.denizenscript.denizencore.utilities.debugging.Debug;
import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListener;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.event.UserDisconnectEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import org.bukkit.plugin.Plugin;

@SuppressWarnings("UnstableApiUsage")
public class PacketEventsManager {

    private static volatile boolean available;

    public static boolean isAvailable() {
        return available;
    }

    public static void load(Plugin plugin) {
        try {
            PacketEvents.setAPI(SpigotPacketEventsBuilder.build(plugin));
            PacketEvents.getAPI().getSettings().checkForUpdates(false);
            PacketEvents.getAPI().load();
            available = true;
        } catch (Throwable t) {
            plugin.getLogger().warning("PacketEvents could not be loaded on this server version, client version tags are disabled: " + t);
        }
    }

    public static void init() {
        if (!available) {
            return;
        }
        try {
            PacketEvents.getAPI().init();

            PacketEvents.getAPI().getEventManager().registerListener(
                    new PacketListener() {
                        @Override
                        public void onPacketReceive(PacketReceiveEvent event) {
                            if (event.getPacketType() == PacketType.Handshaking.Client.HANDSHAKE) {
                                PacketVersionHelper.cacheAddress(event.getSocketAddress(), event.getUser().getClientVersion());
                            }
                        }

                        @Override
                        public void onUserDisconnect(UserDisconnectEvent event) {
                            PacketVersionHelper.uncacheAddress(event.getUser().getAddress());
                        }
                    },
                    PacketListenerPriority.NORMAL
            );
        } catch (Throwable t) {
            available = false;
            Debug.echoError("denizen-utilities: PacketEvents failed to start on this server version, client version tags are disabled.");
            Debug.echoError(t);
        }
    }

    public static void terminate() {
        if (available) {
            PacketEvents.getAPI().terminate();
        }
    }
}
