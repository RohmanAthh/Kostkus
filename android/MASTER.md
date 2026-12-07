# Kostkus Android — Design System (`MASTER.md`)

Single source of truth for the **Kostkus** native Android (Jetpack Compose) visual identity and interaction system. Every color, typography style, spacing unit, corner radius, elevation, and animation spec in `app/src/main/java/id/kostkus/app/ui/` derives from this file.

---

## 1. Validated Theses

### Visual Thesis
Identitas terang berdisiplin dua warna di atas kanvas `#F8F9FB` dan permukaan kartu putih `#FFFFFF` berbingkai `1dp` `#E7E9EF` dengan bayangan halus `#111524`, menggunakan Biru Dongker `#111524` hanya untuk kartu panggung utama (`24dp`), tombol kapsul aksi utama berlingkaran panah putih di kanan, serta teks primer (`18.15:1`), dipadukan Biru Dongker sekunder `#314C72` dan abu `#555B6E` untuk hierarki informasi, tipografi `Plus Jakarta Sans` terbundel (`-0.028em` pada nominal & judul utama + `tabular-nums`), dan grid kolom tunggal bertepi `20dp` tanpa ornamen badge atau titik warna dekoratif.

**First screen:** Layar Login menampilkan nama `Kostkus` dan ikon pengaturan server di baris atas, judul lugas *"Masuk ke akun Anda"*, kartu putih `22dp` berisi dua input garis bawah (*Nomor WhatsApp atau Email* dan *Kata Sandi*) serta satu tombol kapsul `#111524` bertuliskan *Masuk* dengan lingkaran panah putih; pada Beranda Penghuni & Pengelola (potret *compact*), kartu Biru Dongker mandiri menampilkan nominal nyata (`Rp1.500.000` beserta tombol salin rekening BCA / `Rp18.000.000` penerimaan sewa) di atas kartu tugas kontekstual dan daftar menu baris ber-*chevron*.

### Interaction Thesis
Gerak pegas taktil cepat-menengah (`180ms–280ms`, `spring(stiffness = 420f, dampingRatio = 0.84f)`) dengan penekanan skala `0.978f` via `graphicsLayer` disertai geseran halus `+2dp` pada panah tombol utama, garis bawah input `#111524` setebal `1.5dp` yang membentang saat fokus, *stagger* masuk `40ms` tanpa paralaks, serta melarang warna aksen neon, penomoran seksi `01`/`02`, titik status dekoratif, kotak `OutlinedTextField` bawaan, ilustrasi SVG, maupun animasi properti ukuran *layout*.

**The one motion:** Penekanan tombol kapsul utama mengecilkan tombol ke `0.978f` via `graphicsLayer` sembari menggeser panah di dalam lingkaran putih ke arah kanan (`+2dp`) sebelum membuka halaman/lembar tujuan; dalam keadaan diam kontras lingkaran putih di ujung kapsul `#111524` sudah menandai aksi utama, dan saat *Reduced Motion* aktif (`!ValueAnimator.areAnimatorsEnabled()`) seluruh transisi beralih ke `snap()`.

- **Allowed patterns:** Angka `tabular-nums` (`fontFeatureSettings = "tnum"`) pada nominal Rupiah dan hitungan kamar (`12 / 14`), garis batas `1dp` `#E7E9EF`, satu tombol kapsul berlingkaran panah per layar, garis putus-putus `#8B96B0` khusus penanda kamar kosong pada matriks Pengelola.
- **Set aside:** Dashboard lengkung biru bertumpuk dengan ikon pelangi; permukaan putih polos tanpa kartu panggung maupun gerak pegas; papan pengumuman kos; struk termal. **Kept:** Instrumen operasional bersih berfokus kontras tunggal Biru Dongker `#111524` di atas kartu `#FFFFFF`.
- **Design dials (`ui-ux-pro-max`):** `--variance 5` (kartu panggung mandiri + daftar baris asimetris), `--motion 4` (pegas taktil singkat tanpa *scroll-jacking*), `--density 4` (ruang bernapas bergrid `20dp` dengan kelipatan `4dp`). Usulan dataset yang bertentangan dengan tesis (`Bodoni Moda` serif dan latar abu `#888888`) dibuang demi `Plus Jakarta Sans` terbundel dan `#F8F9FB` + `#111524`.
- **Thesis against modules:** `no gap` terhadap `motion-principles`, `mobile-principles`, dan `compose-motion`.

---

## 2. Color Tokens (`ui/theme/Color.kt`)

| Token | Hex | Role | Computed Contrast |
|---|---|---|---|
| `InkNavy900` | `#111524` | Primary ink, standalone stage card, primary shuttle pill CTA | `18.15:1` vs `#FFFFFF`, `17.36:1` vs `#F8F9FB` (AAA) |
| `InkNavy800` | `#1E253D` | Pressed dark surface / dark subtle border | `14.82:1` vs `#FFFFFF` (AAA) |
| `SlateNavy700` | `#314C72` | Secondary interactive ink, monochrome row icons, vacant room label | `8.49:1` vs `#FFFFFF`, `7.78:1` vs `#F2F4F8` (AAA) |
| `MutedInk` | `#555B6E` | Secondary body & field label text | `6.78:1` vs `#FFFFFF`, `6.48:1` vs `#F8F9FB` (AA) |
| `SubtleInk` | `#687086` | Placeholder text & trailing chevrons | `4.95:1` vs `#FFFFFF`, `4.73:1` vs `#F8F9FB` (AA) |
| `CanvasAlabaster` | `#F8F9FB` | App screen ground | — |
| `SurfacePure` | `#FFFFFF` | Cards, bottom sheets, floating pill dock | — |
| `SurfaceMuted` | `#F2F4F8` | Segmented switch track, tonal chips, vacant room cell ground | — |
| `HairlineSubtle` | `#E7E9EF` | `1dp` card & dock border | Decorative hairline container edge |
| `HairlineDivider` | `#EDEFF5` | `1dp` internal row divider | Decorative row separator |
| `FieldRuleIdle` | `#8B94AA` | `1dp` architectural underline input border at rest | `3.11:1` vs `#FFFFFF` (WCAG 1.4.11 UI boundary >= 3:1) |
| `VacantDashStroke` | `#7E88A2` | `1dp` dashed stroke for vacant room cells | `3.42:1` vs `#F2F4F8` (WCAG 1.4.11 UI boundary >= 3:1) |
| `DisabledSurface` | `#E5E8F0` | Disabled button container | — |
| `DisabledInk` | `#687086` | Disabled label ink | `3.95:1` (disabled control exemption) |
| `WhiteOnNavyMuted` | `#C7CCDC` | Secondary caption inside `#111524` stage card | `11.42:1` vs `#111524` (AAA) |
| `WhiteOnNavyRule` | `#293048` | `1dp` divider inside `#111524` stage card | — |
| `StatusSuccessBg` / `Fg` | `#EAF6EF` / `#0E6435` | Paid / Active / Resolved status pill (text only, no dot) | `6.91:1` (AA) |
| `StatusWarningBg` / `Fg` | `#FFF4E8` / `#8F3F00` | Pending / In-progress status pill (text only, no dot) | `6.42:1` (AA) |
| `StatusDangerBg` / `Fg` | `#FDECEB` / `#A81910` | Overdue / Rejected / Error banner | `6.84:1` (AA) |
| `StatusNeutralBg` / `Fg` | `#F2F4F8` / `#314C72` | Neutral category / informational pill | `7.78:1` (AAA) |

---

## 3. Typography Tokens (`ui/theme/Type.kt`)

- **Bundled Font:** `res/font/plus_jakarta_sans.ttf` (`Plus Jakarta Sans` variable TrueType mapped explicitly to `400`, `500`, `600`, `700` via `FontVariation.weight`, fallback `FontFamily.SansSerif`).
- **Tabular Figures:** `tnum` OpenType feature enabled on currency displays, dates, room counts, and numeric inputs.

| Style | Size | Line Height | Weight | Tracking | Usage |
|---|---|---|---|---|---|
| `displayMedium` | `30.sp` | `36.sp` | `SemiBold (600)` | `-0.85.sp` (`-0.028em`) | Primary Rupiah amount on `#111524` stage card (`tnum`) |
| `headlineLarge` | `28.sp` | `34.sp` | `SemiBold (600)` | `-0.75.sp` | Auth screen headline |
| `headlineMedium` | `21.sp` | `27.sp` | `SemiBold (600)` | `-0.45.sp` | Screen header title (`Andi Pratama`, `Kostkus Pusat`) |
| `titleLarge` | `17.sp` | `23.sp` | `SemiBold (600)` | `-0.25.sp` | Bottom sheet header & card monetary figures (`tnum`) |
| `titleMedium` | `14.sp` | `20.sp` | `SemiBold (600)` | `-0.15.sp` | Card headings & grouped row titles |
| `bodyLarge` | `15.sp` | `22.sp` | `Medium (500)` | `0.sp` | Form field text & primary descriptions |
| `bodyMedium` | `13.sp` | `19.sp` | `Normal (400)` | `0.sp` | Subtitles, metadata, helper copy |
| `labelLarge` | `13.sp` | `18.sp` | `SemiBold (600)` | `0.sp` | Shuttle CTA, secondary buttons, active tab |
| `labelMedium` | `12.sp` | `16.sp` | `Medium (500)` | `0.sp` | Input labels, status chips, captions (min `12.sp`) |

---

## 4. Spacing, Touch Targets & Radii (`ui/theme/Shapes.kt`)

- **Base Grid:** `4.dp` increments; screen outer horizontal margin `20.dp` (`screenHorizontal`); vertical card rhythm `14.dp` (`sectionGap`); internal card padding `16.dp`–`20.dp`.
- **Touch Floor:** `48.dp` minimum interactive target (`touchMin = 48.dp`), `54.dp` slide-to-confirm track (`slideTrackHeight`), `42.dp` draggable thumb (`slideThumbSize`), `92.dp` horizontal WhatsApp swipe reveal (`swipeRevealMax`), `10.dp` status timeline node (`stepNodeSize`), `8.dp` minimum gap between adjacent interactive controls.
- **Corner Radii:**
  - `stage = 24.dp` (Standalone `#111524` stage card)
  - `sheet = topStart 26.dp, topEnd 26.dp` (`ModalBottomSheet`)
  - `formCard = 22.dp` (Auth form surface)
  - `card = 20.dp` (Standard content & grouped list card)
  - `contextual = 18.dp` (Single-row contextual alert card)
  - `cell = 14.dp` (Room matrix cell & inner summary box)
  - `pill = 999.dp` (Shuttle CTA, floating bottom dock, filter pills, status pills)

---

## 5. Motion & Accessibility Tokens (`ui/theme/Motion.kt`)

- **Reduced Motion Guard:** `rememberReduceMotion()` inspects `!ValueAnimator.areAnimatorsEnabled()`. When active, every spring/tween resolves to `snap()`, stagger delay resolves to `0L`, and press transforms stay at `1f` / `0f`.
- **Tactile Spring:** `spring(stiffness = 420f, dampingRatio = 0.84f)` (`~240ms` settle).
- **Tab / Content Swap:** Directional `AnimatedContent` (`KostkusMotion.directionalTabTransform`) at screen and sub-tab scope using `spring(stiffness = 380f, dampingRatio = 0.88f)` (`14%` horizontal slide + `220ms`/`170ms` fade, `snap` on reduced motion) paired with persistent screen-scoped tab data caches and saved `LazyListState` so revisited tabs transition at 60/120fps without skeleton flashes. Bottom dock (`KostkusBottomBar`) and segmented switch (`SegmentedPillSwitch`) drive a single `#111524` pill indicator via `graphicsLayer { translationX }` and continuous `lerp` label contrast.
- **Enter vs Exit:** Sheet/banner enter `240ms` `LinearOutSlowInEasing`; exit `150ms` `FastOutLinearInEasing` (opacity-led).
- **The One Motion (`ShuttlePillButton` & `SlideToConfirmButton`):** Press state on `ShuttlePillButton` animates button scale `1f -> 0.978f` via `graphicsLayer` and translates arrow `+2.dp` on X. Confirmation actions use `SlideToConfirmButton`: a `54.dp` `#111524` pill track with a `42.dp` `#FFFFFF` left thumb dragged horizontally via `graphicsLayer { translationX }` and draw-phase track fill (`drawBehind`, zero layout-bound animation), committing at `78%` travel (or rightward fling `>= 1100px/s`) with haptic confirmation, checkmark swap, spring snap-back below threshold, `snap()` under Reduced Motion, and `onClick` semantics fallback for TalkBack/Switch Access.
- **5 Interactive States:** Every interactive component (`ShuttlePillButton`, `KostkusCleanField`, `KostkusOutlinePillButton`, `GroupedActionRow`, `KostkusPillDock`, `SwipeToWhatsAppBox`, `ImagePreviewDialog`) explicitly handles **Default, Hover/Press, Focus (visible `2.dp` `#314C72` focus ring / `1.5.dp` `#111524` underline), Active/Selected, and Disabled**.
- **Micro-UX Suite:** `KostkusPullToRefreshBox` (tactile downward refresh keeping existing content mounted), `SwipeToWhatsAppBox` (`graphicsLayer` horizontal reveal + TalkBack `CustomAccessibilityAction` & visible fallback), `ImagePreviewDialog` (`1x–4x` pinch + `2.4x` double-tap zoom via `graphicsLayer`), `StatusTimelineStepper` (3-step minimal progress line), `DigitalReceiptSheet` (`1080×1320` PNG share via `FileProvider`), and `KostkusSkeletonList` (composite `alpha` pulse paused to static `0.75f` under Reduced Motion).
