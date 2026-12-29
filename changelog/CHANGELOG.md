## [v2.14.0](https://github.com/techkadak/techkadak-app/releases/tag/v2.14.0) - 2026-12-29 - 10 professional themes + 10 iOS glass navigation bars 🎨

- 🎨 Purane saare themes hata diye — ab sirf 10 professional themes: App Store Light, Netflix Dark, Play Store Clean, iOS Glass, Spotify Black-Green, YouTube Dark, Prime Video, Disney Hotstar, Apple Music, Material You
- 🧊 Purane 32 navigation designs hata diye — ab sirf 10 iOS glass navigation bars: Frosted Capsule, Glass Bubble Lens, Translucent Dock, Liquid Glass, Dark Glass, Light Glass Minimal, Center Search Glass, Expanding Label Glass, Gradient Glass, Floating Island Duo
- 👀 Settings me har theme aur navigation bar ka live preview — tap karte hi poora app usi look me badal jata hai, selection yaad rehta hai
- 🔄 Purana theme/navigation chuna hua tha to app apne aap naye default (App Store Light + Frosted Capsule) par aa jayega, data kuch nahi hatega
- ✅ Baaki sab waisa hi: website ke saare apps, app ke andar download, card animations, featured crown, headline, trending crown, New Year countdown, browser, calculator, login, widget

## [v2.13.9](https://github.com/techkadak/techkadak-app/releases/tag/v2.13.9) - 2026-12-29 - Website catalog + KadakStore wali cheezein 🔥

- 🌐 App ab nayi website techkadak.co.in ke catalog se jud gaya — saare 372 apps app ke andar, roz naye apps bina update ke
- ⬇️ Download app ke andar hi hota hai (official GitHub / F-Droid source se), Play Store wale official page par
- 🐍 Rainbow Snake card animation — poore border par ghumta hai, scroll karne par fast ho jata hai. Saath me Rainbow Border, Card Snow, Light Sweep, Neon Glow, Sparkle, Gradient Wave — Settings se chun sakte ho
- 🎨 Saare themes ab selectable hain (pehle sirf journal themes chalte the), navigation ke 32 designs pehle se hain
- 👑 Featured app crown ke saath top par + headline announcement ticker + roz badalta trending crown (website se)
- 🎆 New Year live countdown home par, 1 January ko celebration, 2 January se apne aap gayab
- ❄️ Opening animation me winter snow
- 📖 Har app ki poori jaankari + step-by-step guide detail page par
- 🗂️ Categories ek jaise uniform cards me, nayi categories ke icon ke saath

## [v2.13.8](https://github.com/techkadak/techkadak-app/releases/tag/v2.13.8) - 2026-12-10 - Bloom-inspired editorial redesign

- Change: make Bloom Paper the default app-wide look and replace the Home theme gallery with six persistent journal themes
- Add: Bloom Paper, Botanical Journal, Rose Editorial, Minimal Ivory, Vintage Notebook and Forest Journal, each with its own palette and accent
- Improve: editorial typography, warm paper surfaces, restrained borders and the compact themed navigation dock across Home and app details
- Improve: apply the shared palette to Customize, AI and CalcX screens while keeping their existing controls and app actions
- Fix: restore the missing DetailScreen clickable import and cover all six theme mappings in regression tests

## [v2.13.7](https://github.com/techkadak/techkadak-app/releases/tag/v2.13.7) - 2026-12-10 - Complete storefront detail flow

- Improve: storefront app details now use a mint product-style hero with app icon, developer, category and price
- Improve: sticky bottom action adapts to download, pause/resume, install, update, open, Play Store and website states
- Fix: storefront detail page keeps its install action visible while the content scrolls and moves favourites beside the primary action
- Preserve: official-source download behavior and existing detail/review/screenshots sections

## [v2.13.6](https://github.com/techkadak/techkadak-app/releases/tag/v2.13.6) - 2026-12-10 - Mint storefront default UI

- Change: new installs and legacy default choices open with the Mint Fresh storefront and raised circular bottom navigation
- Improve: storefront home adds category icon rail, dark green featured hero and compact horizontal app cards inspired by the supplied reference
- Improve: mint storefront applies app-wide pale mint surfaces, rounded controls and a dark floating dock with a raised green active item
- Fix: storefront bottom navigation fits all seven destinations on screen and re-runs its indicator animation when a style is selected
- Add: regression coverage for the new default home/navigation and storefront design mapping

## [v2.13.5](https://github.com/techkadak/techkadak-app/releases/tag/v2.13.5) - 2026-12-09 - Brand-wide UI and navigation fix

- Fix: active bottom-navigation indicator now renders behind its icon instead of obscuring it; selected brand gets its own active color
- Improve: Spotify, YouTube, App Store and Netflix selections apply app-wide design languages (global type, Material shapes, buttons, cards and navigation), not just accent colors
- Improve: Spotify home uses a distinct bento/grid layout; YouTube remains compact/list and App Store uses editorial styling
- Fix: Settings gallery headings show the actual 32 theme and 32 navigation counts
- Add: regression tests for brand-wide design mappings

## [v2.13.4](https://github.com/techkadak/techkadak-app/releases/tag/v2.13.4) - 2026-12-09 - 32 themes and navigation styles

- Fix: import the Compose infinite-animation extension used by the animated hue spectrum
- Add: 12 new Home themes and 12 new navigation styles (32 of each in total)
- Improve: custom hue picker gets a softly animated spectrum inspired by the shader reference
- Add: regression coverage for all 32 theme mappings and navigation presets

## [v2.13.3](https://github.com/techkadak/techkadak-app/releases/tag/v2.13.3) - 2026-12-09 - 32 themes and navigation styles

- Add: 12 new Home themes — Aurora Flow, Midnight Studio, Nordic Calm, Sunset Boulevard, Ocean Depths, Forest Canopy, Sakura Bloom, Retro Terminal, Warm Espresso, Arctic Glass, Pixel Arcade, and Terracotta Paper
- Add: 12 new navigation styles with distinct label, indicator, glow, dock and height combinations; all 32 choices remain selectable and persisted
- Improve: custom hue picker now has a softly animated spectrum inspired by the shader reference
- Add: regression coverage for all 32 theme mappings and navigation presets

## [v2.13.2](https://github.com/techkadak/techkadak-app/releases/tag/v2.13.2) - 2026-12-09 - Theme and navigation apply

- Fix: remove unsupported icon resource from the cyber theme header
- Fix: theme gallery selection applies its real app palette/background, accent, and card renderer; legacy theme picker is removed from Settings
- Improve: Home themes apply grid/list layouts, spacing, corners, glow and distinct magazine/cyber headers
- Fix: all 20 navigation choices apply their configured dimensions and indicator behaviors and persist
- Add: regression coverage for theme mapping and navigation presets
- Research: reviewed requested Compose/UI repositories; no incompatible dependency or third-party source/assets added

## [v2.13.1](https://github.com/techkadak/techkadak-app/releases/tag/v2.13.1) - 2026-12-09 - Theme and navigation apply fix

- Fix: compile-time icon reference in the Cyber theme header; no release was published for the failed v2.13.0 build
- Fix: selecting a gallery preset now applies a real app palette/background, accent, and card renderer (grid, list, or compact)
- Remove: legacy theme picker from Settings; the curated 20 UI themes are now the visible theme gallery
- Improve: Home grid presets apply their configured spacing, corner radius, glow/border, and large-title treatment; magazine and cyber presets get distinct headers
- Fix: all 20 navigation choices use their configured height and selection/indicator behavior and remain persisted
- Add: regression tests cover 20 distinct theme palette mappings and navigation preset validity
- Research: reviewed the requested Compose/UI repositories; no unnecessary or incompatible dependency was added

## [v2.13.0](https://github.com/techkadak/techkadak-app/releases/tag/v2.13.0) - 2026-12-09 - Real theme and navigation application

- Fix: selecting any of the 20 Home themes now applies its matching full app palette/background, accent, and card renderer (grid, list, or compact), not just an accent colour
- Remove: legacy ThemeMode gallery from Settings; the curated 20 UI themes are now the app's theme gallery
- Fix: dense F-Droid, Microsoft Store, and YouTube layouts explicitly use list cards instead of inheriting a grid preference
- Improve: Home grid presets now apply their configured spacing, corner radius, glow/border, and large-title treatment; magazine and cyber presets get distinct headers
- Fix: all 20 navigation choices now use their configured height and distinct dock/indicator/selection behavior; selection remains instant and persisted
- Add: regression tests verify all 20 themes resolve to unique palettes and the 20 navigation presets remain valid
- Research: implementation uses native Compose patterns informed by Compose Samples, Now in Android, SmoothBottomBar, AnimatedBottomBar, and Haze; no incompatible or unnecessary UI dependency added

## [v2.12.0](https://github.com/techkadak/techkadak-app/releases/tag/v2.12.0) - 2026-12-09 - 18 naye themes (branded + dev-console)

- Add: 18 naye themes — Spotify Green, Discord Dark, WhatsApp Green, Netflix Red, YouTube Dark, Matrix Green, Twitch Purple, Instagram Pop, GTA V Style, PlayStation Blue, Xbox Green, GitHub Dark, Solarized Dark/Light, Nord, Gruvbox, Dracula, Windows 11
- Add: har naye theme ka apna default accent (Spotify green, Discord blurple, Netflix red, etc.) — apply karte hi sahi brand feel
- Add: dono naye light themes (Solarized Light, Windows 11) light-mode system mein fully included
- Sab themes Settings → Theme gallery mein turant dikhte hain, live apply hota hai (no restart)

## [v2.11.0](https://github.com/techkadak/techkadak-app/releases/tag/v2.11.0) - 2026-12-10 - Live theme apply (no restart)

- Fix: theme apply no longer restarts the app — config saves and the UI updates instantly
- Fix: each of the 20 full-UI themes now brings its own accent color (Play blue, Netflix red, Spotify green, Mint green, Lavender purple, etc.) so applying is visibly different
- Fix: F-Droid / Microsoft / YouTube themes now render real list rows (icon+name+version) instead of grid
- Fix: default config now points to the new theme names (Google Play Store + Floating Pill)
- Add: list-layout variant for dense non-grid themes

## [v2.10.0](https://github.com/techkadak/techkadak-app/releases/tag/v2.10.0) - 2026-12-10 - Themes back in Settings

- Added "UI Themes (20)" gallery straight into Settings — all 20 full-UI themes (Play Store, App Store, Netflix, AMOLED, Pastel, etc.)
- Added "Navigation Style (20)" gallery into Settings — all 20 nav designs
- Tapping any theme/nav applies instantly and restarts the app to show it
- Classic Theme + Accent sections remain

## [v2.9.0](https://github.com/techkadak/techkadak-app/releases/tag/v2.9.0) - 2026-12-10 - Cleanup + restart-on-apply

- Removed: Customize tab and AI tab from bottom navigation (7 tabs: Home, Categories, Search, Browser, Saved, Profile, CalcX)
- Removed: old UI themes (Liquid Glass, Retro, BitChord, etc.) — only the 20 Full-UI themes remain
- Navigation: 20 styles intact (Floating Pill, Raised Circular, Curved Wave, Liquid Glass, iOS Dock, Bubble, Expanding, Island, Icon, Labeled, Neon, Glass, Sliding, Morph, Capsule, Curved, Material, Scroll, Elastic, Signature)
- Apply now saves preferences and restarts the app so the new theme/navigation takes effect cleanly

## [v2.8.0](https://github.com/techkadak/techkadak-app/releases/tag/v2.8.0) - 2026-12-10 - 20 Full-UI themes

- Replaced the old UI-galleries with 20 genuine full-UI themes:
  Store/platform: Play Store, App Store, Samsung Galaxy Store, Xiaomi GetApps, F-Droid, Microsoft Store, Amazon Appstore, Netflix, Spotify, YouTube
  Premium dark: Liquid Glass Pro, Neon Cyberpunk, AMOLED Pure Black, Holographic 3D, Gaming Dashboard
  Light/minimal: Light Minimal, Pastel Dream, Paper & Ink, Mint Fresh, Lavender Cloud
- Each theme changes the real Home layout (grid/list/hero/metrics, spacing, corners, glass/glow, chips)
- Navigation studio keeps all 20 styles: Floating Pill, Raised Circular, Curved Wave, Liquid Glass, iOS Dock, Animated Bubble, Expanding, Island, Icon-only, Labeled, Neon Glow, Glass Dock, Sliding, Morph, Capsule, Curved Center, Material, Horizontal Scroll, Elastic, Signature
- Apply instantly updates Home/Nav; persists after restart

## [v2.7.1](https://github.com/techkadak/techkadak-app/releases/tag/v2.7.1) - 2026-12-10 - Classic theme restored

- Restored the original Theme + Accent colour sections in Settings (grid picker + swatches + custom)
- Removed the UI Studio card from Settings (customization lives in the Customize tab now)

## [v2.7.0](https://github.com/techkadak/techkadak-app/releases/tag/v2.7.0) - 2026-12-10 - Global engine wired

- New: Customize Motion now changes the REAL download progress animation (mapped via central engine)
- New: Home structural variants — Bento big-first grid block, Dashboard metrics strip, glass strip, spacing/hero/chips per preset
- New: Appearance→theme, Colors→global accent, Cards→card style applied across the whole app via one configuration pipeline
- All categories stay independent and persist across restarts

## [v2.6.1](https://github.com/techkadak/techkadak-app/releases/tag/v2.6.1) - 2026-12-10 - Customization engine repair

- Fix: Apply now really changes the app — Appearance maps to the real theme, Colors to the accent, Cards to card style (central UiAuto pipeline)
- New: Home presets actually render differently — Bento/Dashboard use a real 2-column new-apps grid, Glass presets add a glass strip, spacing/hero/chips apply per preset
- New: Navigation styles now have real engine variants — glass dock, underline indicator, morph bubble, elastic spring, icon-only
- New: preview thumbnails show mini app structures (header, cards, dock, palette) instead of generic gradient boxes
- Fix: Customize screen no longer hides its buttons behind the floating dock

## [v2.6.0](https://github.com/techkadak/techkadak-app/releases/tag/v2.6.0) - 2026-12-09 - Customize tab

- New: dedicated CUSTOMIZE bottom nav tab (9th) — all customization in one place
- Removed: old UI Studio card/section from Settings
- New: Customize dashboard (Home designs, Navigation styles, Appearance, Colors, Cards, Motion, Saved designs) with live previews and instant apply
- All 9 tabs stay reachable via horizontal-scroll floating dock; Customize auto-centers when selected

## [v2.5.2](https://github.com/techkadak/techkadak-app/releases/tag/v2.5.2) - 2026-12-09 - UI Studio & animations fully interactive

- Fix: UI STUDIO card is now a full Surface tap target (icon+title+desc+arrow) that opens the studio
- Fix: Download animation cards now open a live preview dialog with Play/Pause and Replay
- New: each animation plays for real (circular ring, radar sweep, icon fill, liquid wave, gradient bar, particle trail, orbiting, morph-to-success)
- New: Apply button saves the chosen download animation persistently (DataStore)
- Selected state stays highlighted and persists after app restart

## [v2.5.1](https://github.com/techkadak/techkadak-app/releases/tag/v2.5.1) - 2026-12-09 - UI Studio tap fix + live previews

- Fix: UI STUDIO now reliably opens from Settings (dedicated button)
- New: tap any preset → live phone-style preview dialog (home, nav, colors, cards, motion, appearance) with Apply
- Home/Nav preset changes apply instantly; palettes preview accent

## [v2.5.0](https://github.com/techkadak/techkadak-app/releases/tag/v2.5.0) - 2026-12-09 - UI Studio

- New: UI STUDIO section (replaces old theme screen) — Home designs, navigation styles, appearance, colors, cards, motion, saved designs
- New: 35 Home UI presets (Minimal, Glass, Bento, Magazine, Cyber, Dashboard, Compact, Signature + variants)
- New: 20 Navigation designs (pill, raised circle, glass dock, icon-only, glow, morph etc.) all backed by the animated floating dock
- New: 15 Appearance presets, 20 color palettes, 7 card looks, 10 motion styles with speed/intensity/reduced-motion
- New: live preview gallery + instant Apply + Reset + persistent storage + save custom designs
- Home & navigation respond to chosen preset instantly (hero/chips/spacing/nav labels/glow)

## [v2.4.0](https://github.com/techkadak/techkadak-app/releases/tag/v2.4.0) - 2026-12-09 - Premium curved floating dock

- New: premium curved floating dock (rounded 46dp, soft shadow, subtle top-edge highlight)
- New: horizontal scrollable dock — ~5 items visible, smooth swipe physics, auto-centers selected item
- New: raised circular active bubble (58dp, 20dp rise) with spring animation + coordinated icon scale/alpha/label fade
- New: theme-aware colors — dark: #191919 dock / white bubble / #A0A0A0 inactive; light: white dock / #171717 bubble / #777777 inactive
- All 8 destinations work (Home, Categories, Search, Browser, Saved, Profile, CalcX, AI)

## [v2.3.0](https://github.com/techkadak/techkadak-app/releases/tag/v2.3.0) - 2026-12-09 - Premium floating nav with rising bubble

- New: premium floating navigation bar — charcoal pill, subtle outline, rounded 44dp, floating above the safe area
- New: signature animation — the active tab's circular bubble smoothly rises 22dp above the bar while sliding horizontally to the selected item (spring 0.55/300), with icon scale/alpha coordination
- New: haptic feedback on tab select; labels fade with selection
- All 8 destinations remain (Home, Categories, Search, Browser, Saved, Profile, CalcX, AI)

## [v2.2.1](https://github.com/techkadak/techkadak-app/releases/tag/v2.2.1) - 2026-12-09 - All tabs & BitChord polish

- Fix: floating pill nav now fits ALL 8 tabs (Home, Categories, Search, Browser, Saved, Profile, CalcX, AI) on any screen width — settings, themes and calculator are reachable again
- New: secondary ambient "mesh" blob on featured cards (BitChord-style gradient feel)
- Works with every theme (BitChord Black/Light included)

## [v2.2.0](https://github.com/techkadak/techkadak-app/releases/tag/v2.2.0) - 2026-12-09 - BitChord Look

- New: BitChord Black theme — pure #000 canvas, iOS greys (#0D0D0F / #1C1C1E / #2C2C2E), white primary
- New: BitChord Light theme — crisp off-white surfaces (#F7F7F9), iOS muted greys
- New: Floating pill navigation bar — frosted capsule, hairline border, spring-animated selected pill (BitChord signature)
- New: red badge (#FA2D48) for the daily-new count, like BitChord's accent
- Performance: spring-based tab transitions keep scrolling at 60fps

## [v2.1.1](https://github.com/techkadak/techkadak-app/releases/tag/v2.1.1) - 2026-12-09 - Daily Discoveries

- Fix: daily app publishing root cause (site bot queue empty + AI key missing → auto-refill from F-Droid/GitHub, perDay now 12; site workflow green again)
- New: Home "Aaj ki Discoveries" section — today's verified new apps, auto-refreshed from the site feed (no app update needed)
- New: "Naye Apps" now shows the daily 10–15 verified apps

## [v2.1.0](https://github.com/techkadak/techkadak-app/releases/tag/v2.1.0) - 2026-12-08 - AI Assistant

- New: TECH KADAK AI tab — chat with your own AI provider
- New: AI Provider Manager (OpenAI-compatible / Gemini / OpenRouter), API keys encrypted via Android Keystore
- New: connection test + automatic model discovery + default provider/model
- New: voice mode — Hindi/English/Hinglish speech-to-text + text-to-speech with speed/pitch controls
- New: automation engine — Accessibility service (user-enabled), quick actions (open/back/home/notifications/scroll)
- New: coding workspace — import/edit/save files, AI explain/bugs/refactor/write-test
- New: agent system — Main + specialized agents with enable/disable
- New: conversation history with search/delete/clear; memory toggle
- New: Liquid Glass capsule sub-navigation inside AI tab

## [v2.0.2](https://github.com/techkadak/techkadak-app/releases/tag/v2.0.2) - 2026-12-08 - CALCX tab

- New: CalcX tab — smart calculator (basic/scientific/programmer)
- New: 15+ tools (EMI, SIP, GST, discount, BMI, BMR, age, split, mileage, area, paint…)
- New: unit converter (length, weight, speed, data, temperature)
- New: private Vault — PIN-guarded, AES-256-GCM encrypted photos/videos via device Keystore
- New: private notes, theme studio (dark/accent/background), update center

# Changelog

All releases: https://github.com/techkadak/techkadak-app/releases

## [v2.0.1](https://github.com/techkadak/techkadak-app/releases/tag/v2.0.1) - 2026-12-08 - Wapas purana full-feature app

- New: Tech Kadak wapas purana (Kotlin) app — sab features wapas (browser, in-app install, widget, reviews, admin)
- New: update card ab professional "What's new" ✓ feature list dikhata hai
- New: release notes changelog se aate hain — har update mein features likhe dikhte hain
- Note: ye version v2.0.0 (Flutter preview) se upar hai — Flutter try karne wale bhi wapas aa jayenge

## [v2.0.0](https://github.com/techkadak/techkadak-app/releases/tag/v2.0.0) - 2026-12-07 - Flutter rewrite

- New: Tech Kadak ab Flutter mein (same package + signing — update in-app, data safe)
- New: Y2K 3D liquid-glass as default theme (animated blobs, glass nav)
- New: Retro Pixel Art theme (CRT scanlines, monospace headings)
- New: update card — professional "What's new" ✓ feature list
- New: apps, search, categories, favourites, settings — sab Flutter
- Note: full in-app APK installer agle update mein aayega

## [v1.10.2](https://github.com/techkadak/techkadak-app/releases/tag/v1.10.2) - 2026-12-07 - Stylish What's-new card

- New: update card me professional "What's new" feature list (✓ chips + stagger animations)
- New: release body ab changelog se aata hai — har update mein features likhe dikhte hain

## [v1.10.1](https://github.com/techkadak/techkadak-app/releases/tag/v1.10.1) - 2026-12-07 - Premium polish

- New: Retro window cards + pixel tag shapes (Retro Pixel Art)
- New: Y2K animated gradient blobs background (Y2K 3D)

## [v1.10.0](https://github.com/techkadak/techkadak-app/releases/tag/v1.10.0) - 2026-12-07 - 2 premium themes

- New: Retro Pixel Art theme (90s web — CRT scanlines, 8-bit buttons, pixel typography)
- New: Y2K 3D theme (liquid glass — glossy gradients, glass nav, glossy buttons)
- New: theme-specific default accents + shapes

## [v1.9.2](https://github.com/techkadak/techkadak-app/releases/tag/v1.9.2) - 2026-12-07 - Update check 2x reliable

- New: update check ab 2 channels (GitHub API + raw fallback file)
- Improved: Check Updates button ab real error dikhata hai (net fail = "try again")

## [v1.9.1](https://github.com/techkadak/techkadak-app/releases/tag/v1.9.1) - 2026-12-07 - Update popup har open pe

- Fixed: update popup ab har app open pe aata hai (pehle 30 min baad hi)

## [v1.9.0](https://github.com/techkadak/techkadak-app/releases/tag/v1.9.0) - 2026-12-07 - 10 new themes + 10 download animations

- New: 10 themes (Nothing OS, Retro Arcade, Rainbow, Paper Cut, Glossy Light, Tokyo Night, Synthwave, Candy Pop, Volcano Red, Gold Rush)
- New: 10 download animations with settings picker (live preview)
- Improved: force-update ab in-app (no browser link)

## [v1.8.0](https://github.com/techkadak/techkadak-app/releases/tag/v1.8.0) - 2026-12-07 - 30 themes + Firebase update check

- New: 30 theme looks in the theme selector (default stays AMOLED)
- New: Firebase Remote Config update check (latest_version_code + apk_url)
- New: build-only workflow

## [v1.5.0](https://github.com/techkadak/techkadak-app/releases/tag/v1.5.0) - 2026-11-05 - Browser, Reviews, Member Card

- New: opening animation (can be switched off in Settings)
- New: Browser tab with search, tabs, downloads, bookmarks, history and incognito
- New: official screenshots on app pages
- New: reviews (login needed, real reviews only)
- New: suggestion bulb in the top bar
- New: member card for everyone after the update, for new accounts, and in Profile
- New: update card and a QR code in About
- New: optional support button (Rs 50)
- Improved: smoother scrolling and bug fixes

## [v1.3.0](https://github.com/techkadak/techkadak-app/releases/tag/v1.3.0) - 2026-11-04 - New refresh animation

- New: pull-to-refresh animation with the Tech Kadak robot on Home, New apps, All apps, Kits and Videos
- New: Settings switch for the refresh animation

## [v1.2.1](https://github.com/techkadak/techkadak-app/releases/tag/v1.2.1) - 2026-11-04 - Crash fix

- Fixed: crash on launch in v1.2.0 (a setting was used before it was created)
- Improved: optional features can no longer stop the app from opening
- New: after a crash, a pop-up offers a crash report to copy
- New: safe mode after a crash on launch
- New: warning for modified or fake copies of the app

## [v1.2.0](https://github.com/techkadak/techkadak-app/releases/tag/v1.2.0) - 2026-11-03 - Kits, Poster, Videos, Glass theme

- New: Kits, a full set of apps in one tap
- New: share poster for any app (Story 1080x1920 or Square 1080x1080)
- New: Tech Kadak YouTube videos inside the app
- New: Liquid Glass theme (Settings > Theme)
- New: update pop-up
- New: anonymous usage stats, with an off switch in Settings

## [v1.1.0](https://github.com/techkadak/techkadak-app/releases/tag/v1.1.0) - 2026-11-03 - In-app install

- New: in-app Install, Open and Update, with background download and progress
- New: Downloads and Updates screen, app auto-update (Off / Wi-Fi / Always)
- New: AMOLED, Dark and Light themes, accent colour, font size, Hinglish or English
- New: favourites, recently viewed, sort and filter
- New: optional login (Google, email, phone)
- New: lime splash, intro screens, Today's App home-screen widget, About with version history
- New: in-app update

