<div align="center">
    
<img width="126" height="126" alt="Logo" src="https://github.com/user-attachments/assets/c2b2b1e0-9d1b-4e36-b086-95d4a0533e18" />


# Denizen-Utilities

[![](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/available/modrinth_vector.svg)](https://modrinth.com/plugin/denizen-utilities)
[![](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/available/github_vector.svg)](https://github.com/isnsest/denizen-utilities)
[![](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/documentation/ghpages_vector.svg)](https://isnsest.github.io/denizen-utilities/)

<br>

[![Discord](https://img.shields.io/discord/1450970030744539219?style=for-the-badge&logo=discord&label=Discord&color=5865F2)](https://discord.gg/SVwEmsvpjN)

</div>

<br>

**denizen-utilities** is a Denizen add-on that brings the latest Paper API features to your scripts: native dialogs, control over the connection phase before a player joins, client version tags, biome environment attributes and bridges to popular plugins.

### Supported Platforms
[![](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/paper_vector.svg)](https://papermc.io/downloads/paper)
[![](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/purpur_vector.svg)](https://purpurmc.org/)

### Requirements
- Paper 1.21+ or 26.x (dialogs need 1.21.7+)
- Java 25

---

## Features

- **Dialogs:** a `dialog` script container for Paper's native dialog screens: forms with inputs, lists, multi-button and confirmation dialogs. Open them with the `showdialog` command or the `show_dialog` mechanism, and handle clicks in the `player custom click` event.
- **Connection phase:** the `player connection configure` event and `ConnectionTag` let you work with a player before they join the world. Show the rules, pick a language or build a login screen with dialogs, then `transfer`, `disconnect` or `reconfigure` the connection.
- **Client version:** `<PlayerTag.version>`, `<ConnectionTag.version>` and `<util.client_version_by_address[...]>` return the player's real client version, even behind ViaVersion. Requires PacketEvents.
- **Biome attributes:** `<BiomeTag.attribute[...]>` and the `attribute` mechanism read and change environment attributes such as `sky_color` or `fog_color`.

### Plugin bridges
Each bridge loads automatically when its plugin is installed.

- [BetterModel](https://modrinth.com/plugin/bettermodel)
- [SkinsRestorer](https://modrinth.com/plugin/skinsrestorer)
- [DiscordSRV](https://modrinth.com/plugin/discordsrv)
- [LiteBans](https://www.spigotmc.org/resources/litebans.3715/)
- [PacketEvents](https://modrinth.com/plugin/packetevents)

**[Read the full documentation](https://isnsest.github.io/denizen-utilities/)**
