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
|   |   ├── tag
|   └── top_frame/
├── icon/
├── motifs/

## Aturan

- px untuk kanvas/atlas, dp untuk layout, sp untuk teks. Master 4×: 1 dp = 4 px.
- `skin.json` adalah data deklaratif; jangan pernah mengeksekusi apa pun dari skin.
- Skin dari zip adalah input tidak tepercaya: ikuti batas di `docs/03_REFERENSI_ASET.md` §10.
- Hal yang belum terverifikasi dari kode NekOS dicatat di `docs/03_REFERENSI_ASET.md` §12; jangan dianggap fakta.
