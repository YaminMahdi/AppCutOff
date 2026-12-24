Vendored from [MaterialGlass](https://github.com/Rahkeen/MaterialGlass) at
`b7e7b6789a5365057dfdd83413ad056561f81bfe` (MIT, see `app/src/main/assets/licenses/MaterialGlass.txt`).
Upstream is a sample app, not a published library.

Local changes:

- `GlassScopeNode` draws translucent shapes below Android 14, where the glass shader isn't supported.
- `GlassButtonDefaults.kt` holds only the shared parts of upstream's `GlassSplitButton.kt`.
- `GlassShader` keeps the backdrop's alpha, so glass also works on a translucent sheet.
- `GlassAppearance.edgeOnly` draws only the bevel, for the edge of a sheet.
