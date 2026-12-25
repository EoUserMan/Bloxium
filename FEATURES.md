# Bloxium feature status

Updated for the current Android companion implementation.

| Area | Implemented behavior | Boundary |
|---|---|---|
| FastFlags editor | Local add/edit/delete/search/toggle and JSON import/export | Drafts only; no claim of in-game application |
| FastFlags validation | Conservative name/value format checks in Rust/JNI with Kotlin fallback | Unknown support stays unconfirmed; no reliable version catalogue is bundled |
| FastFlags catalogue | Explains accepted prefix types | Not a list of currently supported Roblox keys |
| Profiles | Save, load, delete local flag sets | Profiles are local to this Bloxium installation unless exported in a backup |
| Roblox personalization | Guided in-game graphics profiles and a button to open Roblox | The player confirms settings inside Roblox; no private game files are modified |
| Interface | Landscape orientation with side navigation | Designed for horizontal use |
| Roblox management | Detect package, read public version/install metadata, launch app | No private app data access or package replacement |
| Version history | Remember versions observed when launching from Bloxium | Not a remote changelog; no downgrade/installer |
| Activity | Optional launch history of Bloxium-initiated launches | No background monitoring or session duration |
| Backup | JSON backup of local flags and profiles, with legacy preference fields retained for older backups | Appearance settings are no longer presented as Roblox features |
| Diagnostics | Android/API/ABI/package metadata and Bloxium logs | No Roblox logcat/private logs |
| Discord | Status shown as not integrated | No Rich Presence implementation |
| Server history | Explanation of unavailable interface | No unsupported scraping or private endpoint use |

## Roblox settings and Android limits

The Roblox graphics mode and quality are changed from the in-experience Roblox menu: Menu → Settings → Graphics Mode (Automatic or Manual) → Graphics Quality. The profile cards in Bloxium are guidance only; they do not silently change the game.

Android apps are isolated from each other's private storage. Bloxium does not attempt to read or write Roblox's private files, patch the client, or claim that FastFlags have been applied.

## Why some items remain unavailable

Android separates each app's private storage. Bloxium stays within public Android package APIs and user-selected documents. Roblox server history and in-client FastFlag application need supported interfaces and a verifiable compatibility source; the app does not fake these capabilities.
