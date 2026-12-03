# NekOS Skin Kit (v3)

NekOS's built-in assets + tools + guide for creating a reskinable launcher. Skins are distributed as .zip files.

All images are white mask + alpha; colors are provided later.

## Struktur

```text
*notes: default skin = reference; structure is SAME as zip contents

default_skin/    
├── skin.json
├── components/
|   ├── tag_badge/
|   |   ├── badge.json
|   |   └── badge_cat.webp
|   ├── tag_frame/
|   |   ├── frame_spritesheet.json
|   |   └── frame_spritesheet.webp
|   └── top_frame/
|       ├── topframe_atlas.json
|       ├── topframe_formula.json
|       ├── topframe_spritesheet.png
|       ├── topframe_spritesheet@2x.png
|       └── topframe_spritesheet@4x.png
├── icon/
|   ├── tag/
|   |   ├── icons_index.json
|   |   ├── icons_index.md
|   |   ├── icon_alarm_clock.webp
|   |   ├── icon_bar_chart.webp
|   |   ├── icon_book.webp
|   |   ├── icon_brain.webp
|   |   ├── icon_briefcase.webp
|   |   ├── icon_calculator.webp
|   |   ├── icon_calendar.webp
|   |   ├── icon_camera.webp
|   |   ├── icon_cart.webp
|   |   ├── icon_chat.webp
|   |   ├── icon_cloud.webp
|   |   ├── icon_code.webp
|   |   ├── icon_contacts.webp
|   |   ├── icon_database.webp
|   |   ├── icon_download.webp
|   |   ├── icon_film.webp
|   |   ├── icon_folder.webp
|   |   ├── icon_gamepad.webp
|   |   ├── icon_gear_wrench.webp
|   |   ├── icon_globe.webp
|   |   ├── icon_google.webp
|   |   ├── icon_graduation_cap.webp
|   |   ├── icon_home.webp
|   |   ├── icon_image.webp
|   |   ├── icon_location_pin.webp
|   |   ├── icon_mail.webp
|   |   ├── icon_medical_cross.webp
|   |   ├── icon_music_note.webp
|   |   ├── icon_network.webp
|   |   ├── icon_newspaper.webp
|   |   ├── icon_palette.webp
|   |   ├── icon_running.webp
|   |   ├── icon_shield.webp
|   |   ├── icon_star.webp
|   |   ├── icon_terminal.webp
|   |   └── icon_weather.webp
|   └── ui/
|       ├── icon_heart.webp
|       ├── icon_help.webp
|       ├── icon_arrow_left.webp
|       ├── icon_arrow_right.webp
|       ├── icon_bell.webp
|       ├── icon_bookmark.webp
|       ├── icon_check.webp
|       ├── icon_chevron_down.webp
|       ├── icon_chevron_left.webp
|       ├── icon_chevron_right.webp
|       ├── icon_chevron_up.webp
|       ├── icon_close.webp
|       ├── icon_cloud.webp
|       ├── icon_copy.webp
|       ├── icon_dots_horizontal.webp
|       ├── icon_dots_vertical.webp
|       ├── icon_download.webp
|       ├── icon_drag_handle.webp
|       ├── icon_filter.webp
|       ├── icon_folder.webp
|       ├── icon_gear.webp
|       └──  icon_grid.webp
└── motifs/
    ├── motif_paw.png
    └── motif_paw@512.png

## Rules

- px for canvas/atlas, dp for layout, sp for text. Master 4×: 1 dp = 4 px.
- `skin.json` is declarative data; never execute anything from the skin.
- The skin from zip is Untrusted input: follow the boundaries in `docs/03_ASSET_REFERENCE.md` §10.
- Unverified items in the NekOS code are noted in `docs/03_ASSET_REFERENCE.md` §12; do not treat incorrect input as factual.
