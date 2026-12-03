# NekOS Skin Kit (v3)

Aset bawaan NekOS + alat + panduan untuk membuat launcher **reskinable**. Skin dibagikan sebagai file **`.zip`**.

Semua gambar adalah **mask putih + alpha**; warna diberikan launcher saat runtime (tint). Skin hanya mengubah tampilan, tidak boleh mengubah peluncuran aplikasi, gestur, navigasi, penyimpanan, izin, atau aksesibilitas, dan tidak berisi kode.

## Struktur

```text
default_skin/                     skin bawaan = referensi; struktur SAMA dengan isi zip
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

## Aturan

- px untuk kanvas/atlas, dp untuk layout, sp untuk teks. Master 4×: 1 dp = 4 px.
- `skin.json` adalah data deklaratif; jangan pernah mengeksekusi apa pun dari skin.
- Skin dari zip adalah input tidak tepercaya: ikuti batas di `docs/03_REFERENSI_ASET.md` §10.
- Hal yang belum terverifikasi dari kode NekOS dicatat di `docs/03_REFERENSI_ASET.md` §12; jangan dianggap fakta.
