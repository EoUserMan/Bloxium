# Bloxium feature status

Updated for the current Android companion implementation.

| Area | Implemented behavior | Boundary |
|---|---|---|
| FastFlags editor | Local add/edit/delete/search/toggle and JSON import/export | Drafts only; no claim of in-game application |
| FastFlags validation | Conservative name/value format checks in Rust/JNI with Kotlin fallback | Unknown support stays unconfirmed; no reliable version catalogue is bundled |
| FastFlags catalogue | Explains accepted prefix types | Not a list of currently supported Roblox keys |
| Profiles | Save, load, delete local flag sets | Profiles are local to this Bloxium installation unless exported in a backup |
| Appearance | Preset themes, HEX accent, wallpaper, TTF/OTF font, animation preference | Changes Bloxium UI only |
| Roblox management | Detect package, read public version/install metadata, launch app | No private app data access or package replacement |
| Version history | Remember versions observed when launching from Bloxium | Not a remote changelog; no downgrade/installer |
| Activity | Optional launch history of Bloxium-initiated launches | No background monitoring or session duration |
| Backup | JSON backup of flags, profiles, theme and custom accent | Wallpaper/font files are not embedded in the JSON backup |
| Diagnostics | Android/API/ABI/package metadata and Bloxium logs | No Roblox logcat/private logs |
| Discord | Status shown as not integrated | No Rich Presence implementation |
| Server history | Explanation of unavailable interface | No unsupported scraping or private endpoint use |

## Why some items remain unavailable

Android separates each app's private storage. Bloxium stays within public Android package APIs and user-selected documents. Roblox server history and in-client FastFlag application need supported interfaces and a verifiable compatibility source; the app does not fake these capabilities.
