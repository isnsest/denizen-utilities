package com.isnsest.denizenutilities.bridges.packetevents;

import com.denizenscript.denizen.objects.PlayerTag;
import com.denizenscript.denizencore.objects.core.ElementTag;
import com.denizenscript.denizencore.tags.core.UtilTagBase;
import com.denizenscript.denizencore.utilities.debugging.Debug;
import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListener;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.event.UserDisconnectEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.isnsest.denizenutilities.bridges.BridgeModule;
import com.isnsest.denizenutilities.extensions.objects.ConnectionTag;
import org.jspecify.annotations.NonNull;

public class PacketEventsModule implements BridgeModule {

    @Override
    public String getPluginName() {
        return "packetevents";
    }

    @Override
    public void register() {
        registerListener();
        registerTags();
        Debug.log("denizen-utilities", "PacketEvents bridge initialized.");
    }

    private void registerListener() {
        PacketEvents.getAPI().getEventManager().registerListener(new PacketListener() {
            @Override
            public void onPacketReceive(@NonNull PacketReceiveEvent event) {
                if (event.getPacketType() == PacketType.Handshaking.Client.HANDSHAKE) {
                    PacketVersionHelper.cacheAddress(event.getSocketAddress(), event.getUser().getClientVersion());
                }
            }

            @Override
            public void onUserDisconnect(@NonNull UserDisconnectEvent event) {
                PacketVersionHelper.uncacheAddress(event.getUser().getAddress());
            }
        }, PacketListenerPriority.NORMAL);
    }

    private void registerTags() {
        // <--[tag]
        // @attribute <PlayerTag.version>
        // @returns ElementTag
        // @plugin denizen-utilities, PacketEvents
        // @description
        // Returns the client release version name (such as "1.21.1" or "26.2") of this online player.
        // Append '.protocol' (as in <PlayerTag.version.protocol>) to return the numeric protocol version ID instead (e.g. 767).
        // @example
        // # Displays the player's client release name
        // - narrate "Your client version is: <player.version>"
        // @example
        // # Checks the numeric protocol version ID
        // - if <player.version.protocol> >= 767:
        //     - narrate "You are using a modern client!"
        // -->
        PlayerTag.tagProcessor.registerTag(ElementTag.class, "version", (attribute, object) ->
                PacketVersionHelper.format(attribute, PacketVersionHelper.getByUUID(object.getPlayerEntity().getUniqueId())));

        // <--[tag]
        // @attribute <ConnectionTag.version>
        // @returns ElementTag
        // @plugin denizen-utilities, PacketEvents
        // @description
        // Returns the client release version name (such as "1.21.1" or "26.2") associated with this connection.
        // Append '.protocol' (as in <ConnectionTag.version.protocol>) to return the numeric protocol version ID instead (e.g. 767).
        // @example
        // # Checks client version during the connection configuration stage
        // - if <context.connection.version.protocol> < 767:
        //     - adjust <context.connection> "disconnect:Please update your client to 1.21.1+!"
        // -->
        ConnectionTag.tagProcessor.registerTag(ElementTag.class, "version", (attribute, object) ->
                PacketVersionHelper.format(attribute, PacketVersionHelper.getByUUID(object.getUUID())));

        // <--[tag]
        // @attribute <util.client_version_by_address[<address>]>
        // @returns ElementTag
        // @plugin denizen-utilities, PacketEvents
        // @description
        // Returns the raw client release version name (e.g., "1.21.1" or "26.2") for the specified IP address.
        // Append '.protocol' (as in <util.client_version_by_address[<address>].protocol>) to return the numeric protocol version ID instead.
        //
        // NOTE: This tag is specifically designed for the 'on server list ping' event when using protocol translation plugins like ViaVersion.
        // ViaVersion rewrites the incoming packet version to match the server core version, allowing the server to accept the connection.
        // As a result, '<context.client_protocol_version>' in Paper ends up reporting the server core's version instead of the client's actual version when a newer client pings the server:
        // For example, if the server core version is 1.21.11 and a player pings from version 1.21.7, Paper correctly reports 1.21.7;
        // but if a player pings from a newer version (e.g., 26.2 via ViaVersion), Paper will cap the value and, due to ViaVersion's rewrite, incorrectly report the server's own version (1.21.11).
        // This tag determines the actual client version directly from the connection session before ViaVersion's packet translation occurs.
        // -->
        UtilTagBase.instance.tagProcessor.registerTag(ElementTag.class, ElementTag.class, "client_version_by_address", (attribute, _, input) ->
                PacketVersionHelper.format(attribute, PacketVersionHelper.getByAddress(input.asString())));
    }
}
