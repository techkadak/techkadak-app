# Android UI/UX repository review

Reviewed for the Tech Kadak Android app update, 2026-12-09. The app is a
single-platform Android app (minSdk 24, compileSdk 34, Java 17, Compose BOM
2024.09.03). Repositories were cloned where available, and their README,
source/build layout, and available license files were checked. This is a
compatibility review, not an endorsement of every upstream project.

## Findings applied

- **Compose Samples (Apache-2.0)** and **Now in Android (Apache-2.0)**:
  preserve one source of truth for UI state, use Material 3 color schemes,
  stable lazy-list keys, explicit content descriptions, and test visual/state
  changes. The theme picker now resolves each preset to a real app palette
  rather than changing only a label/accent.
- **Jetpack Compose Tutorials (Apache-2.0)**: use Compose-native state and
  animation rather than introducing a View-based navigation dependency.
- **SmoothBottomBar (MIT)**: controlled selection state and animated active
  indicators informed the existing Compose bottom bar. Its current README
  requires API 32+ (and documents a Compose module whose latest tagged release
  does not contain it); that is incompatible with this app's API 24 minimum.
- **Haze (Apache-2.0)**: glass effects need a captured visual source and
  explicit performance choices, not just a translucent color. No Haze runtime
  was added: a rendering dependency needs device/performance validation and the
  current app supports older/low-memory Android devices. Existing lightweight
  glass surfaces remain the fallback.
- **Snapper (Apache-2.0)**: upstream marks it deprecated and directs users to
  Compose Foundation `SnapFlingBehavior`; do not add the deprecated artifact.
- **Coil** is already used by the app. **Lottie** is already part of the app's
  animation stack. No duplicate image or animation runtime was added.

The implementation in this update uses the app's existing Compose, DataStore,
theme, and navigation code. It adds no third-party runtime and copies no source
or assets from the reviewed repositories.

## Repository-by-repository compatibility

| Repository | License noted during review | Finding / decision |
|---|---|---|
| `android/compose-samples` | Apache-2.0 | Material 3, adaptive layout, carousel, and animation patterns; reference only |
| `android/nowinandroid` | Apache-2.0 | State-driven Compose, accessibility, and screenshot-testing practices; reference only |
| `SmartToolFactory/Jetpack-Compose-Tutorials` | Apache-2.0 | Compose state/layout/animation examples; reference only |
| `JetBrains/compose-multiplatform` | Apache-2.0 | Multiplatform framework, unnecessary for this Android-only app |
| `compose-multiplatform/compose-multiplatform` | Repository not found at supplied URL | Not accessible; JetBrains repository above was inspected |
| `google/accompanist` (listed twice) | Apache-2.0 | Experimental/supplemental APIs; use stable AndroidX APIs where available |
| `ibrahimsn98/SmoothBottomBar` | MIT | Compose pattern reviewed; current documented API 32+ and tagged Compose artifact caveat conflict with minSdk 24 |
| `Droppers/AnimatedBottomBar` | MIT | Legacy XML/View widget; not compatible with the Compose-native bottom bar without a bridge |
| `10clouds/FluidBottomNavigation-android` | No top-level license file found | Legacy Android View animation; no code imported |
| `ashok-varma/BottomNavigation` | Apache-2.0 | View-era widget; no code imported |
| `volsahin/bottomify-navigation-view` | Apache-2.0 | Android View navigation; no code imported |
| `arkivanov/Decompose` | Apache-2.0 | Full routing/lifecycle architecture; replacing current routes is out of scope and adds migration risk |
| `adrielcafe/voyager` | MIT | Alternative navigation stack; existing routes retained |
| `bumble-tech/appyx` | Apache-2.0 | Alternative navigation/transition architecture; existing routes retained |
| `airbnb/lottie-android` | Apache-2.0 | Already used in the app; no duplicate dependency |
| `rive-app/rive-android` | MIT | Adds a separate runtime and authored asset pipeline; no current Rive assets/use case |
| `DanielMartinus/Konfetti` | ISC | Optional particle effect; no new dependency for the requested theme/navigation work |
| `chrisbanes/haze` (listed twice) | Apache-2.0 | Modern blur/glass API reviewed; defer until API/device performance testing |
| `Calvin-LL/Reorderable` | Apache-2.0 | Drag-reorder library; not required for applying themes/navigation |
| `chrisbanes/snapper` | Apache-2.0 | Deprecated; Foundation snapping is the supported replacement |
| `coil-kt/coil` | Apache-2.0 | Already used; no duplicate image loader |
| `skydoves/landscapist` | Apache-2.0 | Alternative image-loading abstraction over Coil/Glide/Fresco; not needed |
| `raamcosta/compose-destinations` | Apache-2.0 | KSP-generated alternative to existing navigation; not needed for this change |
| `google/material-design-icons` | Apache-2.0 / asset-specific notices | Existing Material icons retained; no external icon files copied |
| `compose-icons/compose-icons` | Repository not found at supplied URL | Not accessible |
| `NEORUAA/Glasmio` | Apache-2.0 | Requires JDK 21 / SDK 37 and source-build min API 31; incompatible with current JDK 17 / compile SDK 34 / min API 24 |
| `Droid-ify/client` | GPL-family license in repository | Complete app with its own product/data behavior; no source or assets copied |
| `NeoApplications/Neo-Store` | GPL-family license in repository | Complete app; design reference only, no source or assets copied |
| `ImranR98/Obtainium` | GPL-family license in repository | Complete app; design reference only, no source or assets copied |
| `jetpack-compose/jetpack-compose-awesome` | Curated-list repository; no app dependency | Discovery list only; not runtime code |
| `midhxn/awesome-jetpack-compose` | MIT | Curated list only; not runtime code |

## Verification scope

- Added unit coverage checks that all 20 gallery themes resolve to distinct
  real palette modes and an accent, and that the 20 navigation presets have
  unique names, valid sizes, and representative indicator variants.
- Android build and unit tests must still pass in CI before release. A local
  wrapper run was attempted, but the Gradle 8.9 distribution download timed
  out in this environment; this is an environment/network limitation, not a
  passing build result.
