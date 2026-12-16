# TERJE Brand Assets

Version: 1.0

## Primary palette

| Token | Color | Hex |
|---|---|---|
| Deep Indigo | Primary base | #141B3A |
| Burnt Sienna | Secondary accent | #D05A32 |
| Chartreuse | High-contrast accent | #B8D82A |
| Soft White | Mark / light surface | #F7F7F4 |

## Android launcher icon

- Adaptive launcher icon: `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`
- Foreground mark: `app/src/main/res/drawable/ic_terje_foreground.xml`
- Monochrome themed icon: `app/src/main/res/drawable/ic_terje_monochrome.xml`
- Legacy fallback: `app/src/main/res/drawable/ic_terje_legacy.xml`
- Background and palette tokens: `app/src/main/res/values/terje_brand.xml`

The launcher artwork is a scalable Android VectorDrawable, not a screenshot. Android applies adaptive-icon masking at runtime. The monochrome layer supports themed launcher icons on compatible Android versions.
