# Fixture zip for testing the skin installer

Used in the launcher installer unit test (see `nekos_skin_kit/README.md`) and to test `tools/validate_skin.py`.

| File | Contents | Expected result |
|---|---|---|
| `ok_default.zip` | Full default skin (`default-2.0.0`) | Passed validator. **The `default` ID is reserved** for the APK's default skin, so the installer can use it.
validator/size, not for import |
| `ok_partial.zip` | partial skin: badge + `icon_brain` + `icon_gear` | accepted; other assets fall to default |
| `bad_slip.zip` | `../evil.json` entry | rejected 
| `bad_ext.zip` | `run.sh`, `classes.dex` | rejected (extension) |
| `bad_wrap.zip` | `skin.json` inside wrapper folder | rejected (no skin.json in root) |
| `bad_link.zip` | symlink entry | rejected/ignored; Never follow links |
| `bad_bomb.zip` | one 40 MB zero file (±40 KB compressed) | rejected (exceeded limit after reading) |
| `bad_icons.zip` | colored icons, wrong size, number name, manifest points to non-existent file | wrong icon rejected/fallback; no crash |

Check with validator: `python3 -I tools/validate_skin.py tests/fixtures/<file>.zip`.Check with validator: `python3 -I tools/validate_skin.py tests/fixtures/<file>.zip`.
