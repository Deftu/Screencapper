# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [2.8.1] - 2026-12-25

### Added

- A Discord link in Mod Menu, which also shows in the mod's settings with OneConfig 1.13.0 or newer.

### Changed

- The Discord button in the Support category now opens the invite directly.

## [2.8.0] - 2026-12-24

### Added

- A close button on the screenshot preview.

### Changed

- The screenshot preview's other buttons are now in the top left, with Delete first.

### Fixed

- The screenshot preview's buttons now work while a menu is open on 26.3 and newer.

## [2.7.0] - 2026-12-24

### Added

- A Support category in the settings, with links to Discord, the bug tracker, Ko-fi and my other mods, plus a button that copies debug info for bug reports.

## [2.6.1] - 2026-12-20

### Changed

- Now needs Fabric Loader 0.19.5 or newer, or 0.20.1 or newer on 26.4.

### Fixed

- Using a panorama as the title screen background on 1.8.9 no longer leaves it blank and grey. Resetting it brings the normal background back.

## [2.6.0] - 2026-12-18

### Changed

- Now needs OneConfig 1.12.1 or newer.
- Uploaders now show as one connected list. Click a row to edit it, and use the star to pick the default.
- Add uploader shows every option on one screen, grouped into built in, services and advanced.
- The 26.4 build now targets 26.4.1.

### Removed

- Dropped support for Minecraft 1.21.4 to 1.21.10.

## [2.5.0] - 2026-12-17

### Added

- Panoramas can now leave out other players or every entity, and name tags, from the shot.
- The screenshot preview now shows above the pause menu and other menus in a world, and its buttons work there.
- Choose which buttons the screenshot preview shows.
- Screenshot message setting: Minecraft's message, the Screencapper card, or nothing.

### Changed

- The screenshot preview has moved out of the HUD editor. Its settings now sit under General > Preview, where you can turn it off, resize it, or place it in a corner, at the middle of an edge, or in the centre. A preview you had already placed moves to the nearest of those spots.

### Fixed

- On 1.8.9, screenshots taken with fast saving off now include the OneConfig menu and other menus built on Compose.
- Left and right arrow keys now switch screenshots in the full-screen viewer, and keep working when you reopen OneConfig onto the Screenshots page.

## [2.4.1] - 2026-12-09

### Fixed

- Panoramas work on Minecraft 26.2 with Sodium installed. Before, they failed with "Couldn't take panorama".
- A panorama that fails partway on Minecraft 26.2 or newer no longer crashes the game.

## [2.4.0] - 2026-12-09

### Added

- Works on Minecraft 26.4, where it needs OneConfig 1.11.2 or newer.

### Changed

- Fabric now logs a warning at launch if Smooth Loading Screen or the Faster Screenshots library it bundles is installed. Screencapper's panorama on leave covers what it does.

### Fixed

- Mods that take their own screenshots in the background, like Smooth Loading Screen's panoramas, no longer leave them in your screenshots folder or post them in chat.

## [2.3.0] - 2026-12-01

### Added

- Controller support through Controlify on 1.21.1 and newer:
  - On the Screenshots page, Y selects screenshots and Start moves to the actions for your selection.
  - In the viewers and the editor, the triggers zoom and the right stick pans.
  - In the editor, the bumpers undo and redo, X deletes the selected edit and Start saves a copy.
  - "Take screenshot" and "Open screenshots" can be bound in Controlify's controls.
  - The right stick steers the capture wheel.

### Changed

- Needs OneConfig 1.10.0 or newer.

## [2.2.1] - 2026-11-28

### Changed

- The shutter sound is a little quieter.

### Fixed

- Screenshots and high-resolution shots on 1.8.9 no longer come out blank when Argentum's direct rendering is on.
- Screenshots taken on 1.8.9 with a OneConfig or OneClient menu open now include the menu.

## [2.2.0] - 2026-11-21

### Added

- Rename screenshots from the Screenshots page.
- File name templates for every screenshot, with tokens for the date, time, world, dimension, player and game version. A `/` in the template sorts screenshots into folders.
- A full-screen viewer, opened with the full screen button or a double-click, plus zoom and pan in both viewers.
- Copy several selected screenshots at once.
- Tags, albums and notes for screenshots, searchable with `tag:` and `album:`.
- The capture wheel can now be edited: pick its shots and their order, and set each one to hide the HUD, chat or hand, or to use a compression preset.
- Panorama shots from the capture wheel, which can be set as the title screen background.
- An option to take a panorama when you leave a world and make it your title screen background.
- A shutter sound when a screenshot is taken.
- An option to take a screenshot when you earn an advancement. It's off by default.
- A screenshot editor in the gallery. Crop freely or to a ratio like 16:9, rotate and flip, draw with a pen or a see-through marker, add arrows, boxes, circles, lines and numbered steps, add text, blur parts out, or cut out an area and move it. Pick any colour or grab one from the picture. Text works like a design app: drag the corners to scale it, the sides to change its width. Anything you add can be moved, recoloured or deleted later. Edits save as a new copy next to the original, and you can copy or upload it right away.
- Discord webhook and Immich uploader presets.
- Nextcloud uploader: sign in with your browser or an app password, save to a folder, and copy a public link if you want one.
- Google Photos uploader. Sign in with your own Google Cloud app; uploads can go to a Screencapper album, with an optional link only you can open.
- A Flickr uploader. Sign in with your own Flickr API key, choose public or private, and delete uploads from Screencapper.
- Uploads can be deleted from the host when it supports it, including ShareX `DeletionURL`.
- Uploader URLs, headers and form fields accept `{uuid}`, `{fileName}`, `{createdAt}`, `{modifiedAt}` and `{timestamp}`.
- Uploaders can record an upload that has no public link.

### Changed

- Screencapper now needs OneConfig 1.9.0 and PolyCompose 3.0.0.
- The screenshot preview uses Poppins by default instead of the Minecraft font.
- The preview HUD is now named "Screenshot Preview".
- The capture wheel now starts with Clean, No chat, 4K, Panorama and Timer. 8K and custom sizes can still be added.
- The mod list and a new About page credit everyone whose work Screencapper builds on, including Zetvue for the shutter sound.

### Fixed

- Profilers such as Spark no longer show Screencapper as taking most of the frame time.
- The preview could show an older screenshot when two were taken close together.
- Two screenshots taken in the same second could overwrite each other.
- Failed uploads now show the host's reason, not only the HTTP status.
- Imgur uploads send the image file directly instead of as base64 text.

## [2.1.2] - 2026-11-17

### Changed

- Updated to OneConfig 1.8.0.

## [2.1.1] - 2026-11-11

### Changed

- The capture wheel now uses your physical left and right mouse buttons when they're swapped in Windows.
- The screenshot key can now be changed from Screencapper's settings, under Capture. It stays in sync with the key in Controls.

### Fixed

- Fixed a crash on launch on 1.8.9 when Mellow is installed.
- Screencapper now works alongside other mods that change the same parts of the game, which should prevent similar crashes with other mods.
- Fixed holding the screenshot key taking a burst of screenshots on 1.8.9 when a key repeat mod such as Keyyyyyyyy is installed.
- Fixed high-res screenshots on 1.8.9 showing the full view in every tile when Argentum is installed.
- Quick taps of Escape or a number key in the capture wheel are no longer missed, and holding Escape no longer opens the pause menu after the wheel closes.
- The capture wheel closes if a menu opens while it's showing.

## [2.1.0] - 2026-11-10

### Added

- Hold the screenshot key to open a capture wheel. It takes high-res shots at 4K, 8K or a size you set, a shot with the HUD hidden, or a shot on a 3 second timer. Tapping the key still takes a normal screenshot.
- High-res shots work on every supported version, including Vulkan on 26.2 and newer. On 1.21.4 and older they're rendered in tiles and still include the HUD and your hand.
- Screenshots can be saved smaller with presets, from lossless PNG to small JPEGs. Normal shots, high-res shots and uploads each have their own setting, and Custom lets you choose the format, quality, colours and size. You can keep an untouched copy of every shot as well.
- Screenshots can store when and where they were taken: the world or server, dimension, biome, and optionally your coordinates and recent chat. The Screenshots page can search all of it. Coordinates and chat are off by default, and uploads strip private details unless you allow them.
- Catbox is now a built-in uploader. Files too big for a host are made smaller before uploading, and you can set a size limit for your own hosts.

### Changed

- Screenshots save much faster. The file is written in the background with a quicker PNG encoder, so the game no longer freezes for a second or more after you press the key.
- The screenshot viewer now fits each screenshot exactly, and the film strip pages through your screenshots with arrows.
- Settings are split into General, Capture, Chat, Uploading, Compression and Metadata.
- Screencapper now refuses to load alongside Fabrishot, Screenshot Compression and Screenshot Message Enhancer, which conflict with it.
- New mod icon.

## [2.0.1] - 2026-11-08

### Fixed

- Fixed the chat card's actions not being clickable on 1.8.9.
- Copy link in the chat card now also works on 1.8.9.

## [2.0.0] - 2026-11-08

### Added

- Added a Screenshots page to the OneConfig sidebar, where you browse, search, sort, view, copy, upload, open and delete your screenshots, one at a time or in bulk.
- You can set up several uploaders, pick a default and upload to any of them. Imgur is built in, any host that takes an image over HTTP works, and ShareX `.sxcu` files can be imported.
- Added `/screencapper` and `/screenshots`.

### Changed

- Screencapper now runs on OneConfig and needs it installed. All of its settings are in the OneConfig menu.
- The screenshot preview is now a HUD. Move, resize and style it in the OneConfig HUD editor. With chat open, hover it to copy, upload or delete, or click it to view the screenshot.
- The chat message for a new screenshot is now a card showing its time, resolution and size, with its actions on a second line. Picking an uploader, confirming a delete and uploading all happen on that line instead of sending new messages.
- Every link a screenshot is uploaded to is remembered across restarts, and you can upload it again at any time.
- Upload, copy and delete results now show as notifications.
- Settings from older versions, including your custom upload host, move over on first launch.
- Supports Minecraft 1.21 to 1.21.1, 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11 and 26.1 to 26.3 on Fabric, and 1.8.9 on Ornithe.
- Screencapper is now licensed under AGPL-3.0-or-later.

### Removed

- Dropped support for Minecraft 1.18.2 to 1.20.6.

## [1.4.5] - 2024-06-13

### Added

- Added support for Minecraft 1.21

### Fixed

- Screenshots are still saved when something goes wrong while handling them

## [1.4.4] - 2024-06-04

### Fixed

- Fixed a crash on launch

## [1.4.0] - 2024-06-04

### Added

- Added support for Minecraft 1.18.2 and 1.19.4 to 1.20.6
- Added a Russian translation

## [1.3.0] - 2023-08-25

### Added

- Added support for Minecraft 1.20.1

### Changed

- Screencapper now needs DeftuLib

### Removed

- Dropped support for Minecraft 1.18.2

## [1.2.1] - 2022-09-10

### Added

- Added a Traditional Chinese translation

## [1.2.0] - 2022-07-27

### Added

- Import `.sxcu` files to fill in your upload settings

### Changed

- More kinds of ShareX hosts work
- New logo

## [1.1.0] - 2022-07-26

### Added

- Options to turn off the chat message and automatic uploads
- An option to copy screenshots to the clipboard automatically

### Fixed

- Fixed the delete and copy buttons in chat
- Fixed a crash from missing bundled libraries

## [1.0.0] - 2022-07-07

### Added

- First release
