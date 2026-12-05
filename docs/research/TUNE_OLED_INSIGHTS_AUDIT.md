# Tune OLED Insights UI Audit

**Date:** 2026-12-05  
**Audited revision:** `54913035c8c7d87c5cda0f5d43470e275db69b7c` plus the current uncommitted working-tree changes  
**Verification boundary:** static source/resource audit and color calculations only. No product code was edited, no build or test was run, no emulator/device/hardware was used, and no Git mutation was performed. Findings below are implementation evidence, not claims of on-device reproduction.

## 1. Scope and classification

Inspected in full:

- `InsightContent.kt`, `InsightComponents.kt`, `InsightCharts.kt`, and `AirmedyTheme.kt`.
- The Insights route/host, `Card`, `Selection`, `AnchoredPopupMenu`, `TrackRow`, `DiscCard`, `StackPageLayout`, and relevant theme state propagation.
- `InsightContentTest`, `InsightViewModelTest`, `AppNavigationTest` (Insights case), `AirmedyThemeTest`, `AppearanceContentTest`, `ThemeModeTest`, and the OLED persistence case in `MainViewModelTest`.
- Insights strings, including long non-English labels, and the pinned Vico 3.2.1 marker/text implementation where needed to avoid a false contrast diagnosis.

For exact references below, these aliases mean:

| Alias | Repository-relative file |
| --- | --- |
| `IC` | `mobile/androidApp/src/main/kotlin/me/misa198/airmedy/ui/screens/InsightContent.kt` |
| `IComp` | `mobile/androidApp/src/main/kotlin/me/misa198/airmedy/ui/screens/InsightComponents.kt` |
| `IChart` | `mobile/androidApp/src/main/kotlin/me/misa198/airmedy/ui/screens/InsightCharts.kt` |
| `Theme` | `mobile/androidApp/src/main/kotlin/me/misa198/airmedy/ui/theme/AirmedyTheme.kt` |
| `ITest` | `mobile/androidApp/src/androidTest/kotlin/me/misa198/airmedy/InsightContentTest.kt` |

Classification is deliberate:

- **OLED-specific:** depends on the OLED palette/theme path rather than merely being visible in OLED.
- **Shared theme/chart defect:** present in OLED but also in Dark and/or Light; changing only OLED would hide rather than fix it.
- **Generic responsiveness:** depends on available width, font scale, localization, or data length and is independent of OLED.
- **Latent:** real code behavior, but not reachable through the current `App` call path.

## 2. Executive conclusions

1. **The ordinary Insights text colors are not an OLED contrast failure.** OLED uses `textMain = white` and `textMuted = #A1A1AA` on `card = #191919` and a black page (`Theme:76-97`). WCAG sRGB calculations give approximately **17.58:1** for main text on cards, **6.86:1** for muted text on cards, and **8.19:1** for muted text on black. The page and cards consume these tokens correctly; there is no hard-coded white/gray Insights card that bypasses OLED.
2. **The concrete color defects are shared chart-palette defects:** a green accent violates the monochrome direction, DSD/Unknown and several genre colors are almost indistinguishable, and playback-outcome colors change with ranking. These are visible in OLED but are not OLED-only (`IComp:151-165`, `IC:231-244`, `Theme:81-85`).
3. **The concrete chart-label defects are generic layout defects:** a one-point chart renders the same edge label twice, edge labels have no collision budget, and donut center text is not constrained to the 82dp hole (`IChart:137-168`). On OLED, center text can become white-on-white when it overlaps the primary slice; Dark/Light have equivalent failures with their primary colors.
4. **The section filters, listening hero, data rows, and fixed-height artist cards have narrow/font-scale failure modes.** These should not be shipped as an “OLED fix”; they need responsive layout fixes tested at constrained widths and increased font scales (`IC:59-63`, `IC:95-102`, `IC:129-138`, `IC:188-199`).
5. **No current Insights Compose test exercises `ThemeMode.Oled`.** Existing chart tests use Dark and assert presence, not geometry or color (`ITest:93-118`). The current uncommitted `MetricPair` responsiveness change also invalidates the old width assertion whenever test content is below 600dp (`IComp:93-103`, `ITest:71-73`).
6. **One active OLED-only visual-hierarchy concern exists, but it is not a text-contrast defect:** cards are `#191919` on black (about **1.19:1**), and 10%-white dividers over those cards composite to about `#303030` (about **1.33:1** against the card). This can look too faint on an OLED panel, but the divider is decorative and the source alone does not establish an accessibility failure. Treat stronger OLED separation as a small visual-polish follow-up, ideally confirmed with an owner screenshot (`Theme:75,88-97`, `IC:161-166`).

## 3. Confirmed findings and minimal fixes

### F1 — Shared theme/chart: the palette is neither fully monochrome nor reliably distinguishable

**Evidence**

- `qualityColor(Lossless)` returns `colors.success`, and the second genre slice also returns `colors.success` (`IComp:151-165`). Dark/OLED success is green `#4ADE80` (`Theme:81`; OLED inherits it at `Theme:88-97`). Light uses green `#16A34A` (`Theme:57`). Thus the Insights quality and genre donuts introduce a non-monochrome accent in every theme, including OLED.
- Dark/OLED DSD is `#A1A1A1`, Unknown is `textMuted = #A1A1AA` (`Theme:77,83-85`, `IComp:157-158`). Their luminance ratio is only about **1.008:1**; they are effectively the same gray with a tiny blue difference. Their donut slices and legend dots cannot provide a dependable visual distinction.
- Genre entries 4–6 use `qualityDsd`, 65%-alpha `textMain`, and `textMuted` (`IComp:163-165`). On the OLED card, the last three are all nearby mid/light grays; `qualityDsd` and `textMuted` are again nearly identical. This is a chart-encoding problem, not insufficient label contrast.
- `QualityCard` and `GenreCard` correctly reuse the same color for each slice and its legend row (`IC:211-225`), so the defect is the palette itself, not a slice/legend indexing mismatch.

**Minimal fix**

- Do **not** globally recolor `success`; it may remain a semantic success token elsewhere.
- Give Insights a small neutral chart palette in `AirmedyColors`, with theme-appropriate, visibly separated solid values for Light, Dark, and OLED. Use the same semantic mapping in `qualityColor` and `insightPalette`. In particular, make DSD and Unknown distinct and avoid alpha-derived near-duplicates.
- Reuse that mapping for both slices and legend dots. Keep the existing textual labels/values; they are useful redundant encoding.

**Tests**

- Extend the host `AirmedyThemeTest` to include OLED chart tokens, assert neutral RGB channels, and assert that required palette entries are not equal or near-equal by the chosen perceptual/luminance tolerance.
- Add an OLED Compose case that checks each quality/genre legend dot uses the same token as its corresponding chart input.

### F2 — Shared chart semantics: playback-outcome colors change when counts reorder

**Evidence**

- `OutcomeCard` creates Completed/Skipped/Stopped pairs and sorts them by count (`IC:231-236`).
- It then assigns `primary`, `qualityHiRes`, and `textMuted` by the **sorted index**, both to slices and rows (`IC:237-244`). When counts change, Completed can move from white to light gray or muted gray while another outcome takes white. A listener cannot learn a stable color-to-outcome association.

**Minimal fix**

Associate the outcome kind and its color before sorting, for example as a small local presentation model containing label, count, and color. Sort that model by count but retain each outcome's color. Do not derive semantic color from the sorted position.

**Tests**

Render two states in which Completed, Skipped, and Stopped exchange rank. Assert that each named legend row retains its color and that its slice input uses the same color in both states, in Dark and OLED.

### F3 — Shared chart layout/contrast: donut center labels can draw across the ring

**Evidence**

- The donut has a fixed 120dp outer size and 82dp inner size (`IChart:137-138`).
- The overlaid center `Text` has `maxLines = 1` and ellipsis but no width constraint tied to that inner hole (`IChart:143-156`). Its containing `Box` allows it to use the chart's full width, not merely the 82dp opening.
- Center strings are data-dependent: total counts/attempts and localized durations (`IC:212`, `IC:224`, `IC:243`). Long values or increased font scale therefore extend over the ring instead of being ellipsized at the hole boundary. In OLED, `textMain` and the primary slice are both white, so overlap can erase part of the label; Light has the equivalent black-on-black primary-slice failure.

**Minimal fix**

Constrain the center label to the inner opening, for example a centered width around 72dp (82dp minus a small safety inset), with centered text. Permit two lines if localized totals must remain readable, or deliberately ellipsize within that fixed safe width while preserving the full value for accessibility. Keep the 120dp/82dp chart geometry unchanged.

**Tests**

- Add a center-label test tag and assert its bounds stay inside the 82dp opening for long counts, long durations, and font scale 1.3 or greater.
- Run the same geometry case in Light, Dark, and OLED. Include a primary-colored single-slice donut so accidental ring overlap would also be caught by a pixel/golden check.

### F4 — Generic chart labels: one-point ranges duplicate the date; edge labels have no collision handling

**Evidence**

- Both Cartesian charts always call `ChartEdgeLabels(first, last)` (`IChart:82`, `IChart:119`).
- For one point, `first == last`, and `ChartEdgeLabels` unconditionally emits two Texts (`IChart:160-169`). The existing single-point fixture (`ITest:102-109`) therefore draws `2026` twice even though the test only checks that the chart exists.
- For multiple points, the two Texts have no weights, maximum widths, inter-label gap, or start/end alignment (`IChart:163-169`). At sufficiently narrow widths/font scales, the first label can consume the available width and the second can be squeezed or clipped. `TextOverflow.Ellipsis` does not reserve a fair share for each label.
- All-time library growth legitimately produces a one-point range when tracks exist in only one year (`mobile/androidApp/src/main/kotlin/me/misa198/airmedy/ui/screens/InsightViewModel.kt:173-178`), so this is reachable with ordinary data.

**Minimal fix**

- Render one label when `first == last` (and none for two blank values).
- Otherwise give the labels bounded equal shares with a small gap, ellipsize within those shares, and align the end label to the end. Do not allow the first label to measure against the entire row before the last label gets space.

**Tests**

- Strengthen `libraryGrowthChartDisplaysASingleDataPoint` to assert exactly one visible `2026` label.
- Add long first/last labels at a constrained width and font scale; assert both nodes remain inside the chart, do not overlap, and retain a nonzero gap.

### F5 — Generic narrow/localized layout: section headers and filter controls can starve or clip one another

**Evidence**

- Library puts a weighted title and an intrinsic-width period selector in one row (`IC:59-63`). History puts a weighted title beside an unweighted row containing **two** selectors (`IC:95-102`). There is no narrow layout or wrapping policy.
- The desktop filter substitutes the arbitrary `state.desktopName` as the visible selected label (`IComp:78-90`). `SelectionValue` renders that label plus an 18dp icon without a width cap, weight, line limit, or ellipsis (`mobile/androidApp/src/main/kotlin/me/misa198/airmedy/ui/components/Selection.kt:84-118`). A long desktop name or large-font localized source label can consume the row, leaving the period selector and/or title with no useful width.
- This is independent of theme. French `Tous les appareils`, Russian `Все устройства`, other long translations, and accessibility font scaling make the problem easier to reach; OLED only makes the same clipped UI visible in another palette.
- The filter popup also has a fixed 252dp width (`mobile/androidApp/src/main/kotlin/me/misa198/airmedy/ui/components/Selection.kt:53-60,129-130`). The popup host clamps its origin but not that width (`mobile/androidApp/src/main/kotlin/me/misa198/airmedy/ui/components/AnchoredPopupMenu.kt:148-168`). With 16dp edge insets, any host narrower than 284dp cannot contain it.

**Minimal fix**

- Use a responsive section-header layout: title and controls side by side only when they fit; otherwise put the title on its own line and wrap/align the controls below it. History needs this more urgently than Library because it owns two selectors.
- Bound the selected source presentation and ellipsize a long desktop name without removing the full name from the opened menu/accessibility text. Avoid allowing a dynamic selected label to determine the whole screen's header width.
- Clamp popup width to the host's available width (host width minus safe edge insets), preserving 252dp only where it fits.

**Tests**

At 320dp content width and at a below-284dp multi-window case, with font scale 1.3, a long desktop name, and a long locale:

- Assert Library/History titles and both filter controls retain nonzero bounds and remain inside the page.
- Open each selector and assert every option and the popup remain within safe drawing bounds.
- Verify selection callbacks still work after the layout wraps.

### F6 — Generic data/font-scale layout: the listening hero and dense rows can suppress primary labels

**Evidence**

- `ListeningHero` uses one `Row` with an unweighted duration/change `Column` and an unweighted plays `Text` (`IC:188-199`). Neither side has a width cap or line policy, and there is no explicit gap. Long durations, localized change text, large play counts, or font scaling can squeeze/truncate the trailing plays value or force awkward wrapping in the main metric.
- `BreakdownRow` gives the category label the remaining weighted width, but the value and percentage are intrinsic-width Texts (`IComp:113-120`). Large duration/count/percentage strings can reduce the category to zero useful width; `maxLines = 1` then hides it through ellipsis rather than preserving the information.
- Top-track rows similarly supply an unconstrained two-line trailing duration/play-count column (`IC:147-160`) to `TrackRow`; `TrackRow` gives the title/artist only the remaining weight (`mobile/androidApp/src/main/kotlin/me/misa198/airmedy/ui/components/TrackRow.kt:157-181`). Extreme values/font scales can erase the track title even though horizontal bounds remain technically valid.

**Minimal fix**

- Let the hero's main metric consume a weighted share, add an explicit gap and a single-line trailing metric where space permits, and stack the plays value below the main metric in the narrow/large-font arrangement.
- Keep breakdown values and percentages to one line and reserve a viable label area; use a two-line row at constrained widths rather than shrinking the category to zero.
- Cap the top-track trailing column and keep both trailing values single-line. If insufficient space remains, use the existing text/elision hierarchy rather than allowing the trailing column to take the title's full width.

**Tests**

Use maximum realistic counts/durations, long localized strings, 320dp width, and increased font scale. Assert the title/category and value nodes all retain nonzero bounds, remain inside their cards, and do not overlap. Check `TextLayoutResult.hasVisualOverflow` for values that must not truncate.

### F7 — Generic accessibility layout: fixed-height artist cards clip or crowd text at large font scales

**Evidence**

- Every top artist is forced to exactly `112dp × 168dp` (`IC:129-138`).
- `DiscCard` spends 112dp on square artwork, then adds title/subtitle line heights and 10dp of vertical text spacing (`mobile/androidApp/src/main/kotlin/me/misa198/airmedy/ui/components/DiscCard.kt:56-103`). At the default scale this leaves little slack; at larger font scales the two text lines require more height while the card remains fixed at 168dp. This is a font-scale defect, not an OLED defect.

**Minimal fix**

Keep `width(112.dp)` but replace the fixed height with `heightIn(min = 168.dp)` so the existing square artwork and one-line title/subtitle can grow vertically with text. The horizontal row can accommodate differing item heights.

**Tests**

Render long artist names/durations at font scales 1.0 and 1.3+, then assert title/subtitle bounds remain inside each artist item and the second line is not clipped. Width and horizontal scrolling should remain unchanged.

### F8 — Current responsive metric change needs its existing UI assertion updated

**Evidence**

- The current working tree changes `MetricPair` from an always-side-by-side row to `ResponsivePair` (`IComp:93-103`). `ResponsivePair` stacks below 600dp (`IComp:54-63`). This is the appropriate generic responsiveness direction and also makes metric pairs consistent with the chart pairs at `IC:83-93` and `IC:111-115`.
- `ITest:71-73` still asserts `libraryWidth > playlistWidth`. Below 600dp, the full-width Library size card and the now-stacked full-width Playlists card should instead have **equal** widths. On a wide layout, the old inequality remains true. Thus the test encodes the superseded layout and is width-dependent; this audit does not claim a CI failure without a run.

**Minimal fix**

Keep the new responsive product behavior. Replace the single inequality with explicit narrow and wide fixtures:

- Narrow: cards stack, widths are equal, and Playlists is below the Library size card.
- Wide: cards are side by side and each metric-pair card is narrower than the full-width Library size card.

## 4. OLED-specific theme observations

### O1 — Active visual-hierarchy concern, not a plain-text contrast defect

OLED correctly selects a black page/player background and a distinct card token (`Theme:88-97`), and the host actually consumes those tokens (`mobile/androidApp/src/main/kotlin/me/misa198/airmedy/ui/navigation/AppDestinationContent.kt:285-290,325-329`; `mobile/androidApp/src/main/kotlin/me/misa198/airmedy/ui/components/Card.kt:30-37`). The low card/page and divider/card ratios recorded in the executive summary can make Insights look flat or make track dividers difficult to see on an OLED display.

If the owner's complaint is specifically “cards/dividers disappear,” the minimal OLED-only polish is to strengthen `OledColors.borderGlass` and, if necessary, slightly adjust only the OLED card surface or add a subtle card outline. Do not change `textMain`/`textMuted`; their contrast already passes comfortably. Do not apply a global Dark/Light border change for an OLED-only complaint. Verify the chosen visual treatment with an OLED screenshot/golden and owner acceptance rather than treating the numerical surface ratio alone as a WCAG violation.

### O2 — Latent only: `profileAccent` can destroy true-black OLED, but current `App` does not pass it

`AirmedyTheme` selects `OledColors` and then applies `withProfileAccent` (`Theme:101-132`). A non-null accent blends `background` and `playerBackdrop`, so OLED would no longer be pure black. This is real OLED-specific behavior in the theme API.

It is **not a current Insights runtime diagnosis**: `mobile/androidApp/src/main/kotlin/me/misa198/airmedy/App.kt:158` calls `AirmedyTheme(themeMode = uiState.themeMode)` without an accent, and the active player-only scope removed the Retro profile-accent presentation. Prefer deleting the obsolete accent parameter/path in a separate scoped cleanup. If the API is intentionally retained, bypass accent blending for OLED and add a non-null-accent OLED regression test. It should not be included as a speculative fix for the current Insights report.

## 5. Hard-coded-color and contrast false positives ruled out

- The only direct color literal in the three Insights UI files is `Color.Transparent` for the tiny synthetic second slice used by the one-value donut workaround (`IChart:130-138`). It is transparent geometry, not an OLED-visible hard-coded surface. The bar/line gradients derive from `colors.primary` (`IChart:56-63,88-100`).
- `ChartCard`, metric values, section headers, empty states, breakdown labels, track metadata, and donut center text all use `LocalAirmedyColors` (`IComp:45-49,106-124`; `IC:156-178,188-203`). The shared `Card` uses `colors.card`, not a raw Light/Dark color (`mobile/androidApp/src/main/kotlin/me/misa198/airmedy/ui/components/Card.kt:30-37`).
- The Vico marker explicitly uses `textMain` (`IChart:172-177`). In pinned Vico 3.2.1, the default marker position is `Top` and top-layer margin is reserved for the label, so lack of a marker-label background is **not** reported as a confirmed overlap defect. A background pill would be optional styling, not a required OLED fix based on this source.
- `Color.Transparent`, token-derived alpha gradients, and decorative low-contrast dividers should not be confused with hard-coded foreground text. The genuine color work is F1's chart palette and, if the owner confirms invisible separation, O1's OLED-only surface polish.
- `QualityCard` has an unused `val colors = LocalAirmedyColors.current` at `IC:211`; removing it is harmless cleanup but has no visual effect and is not an OLED defect.

## 6. Existing test coverage and exact gaps

| Test | What it currently covers | What it cannot catch |
| --- | --- | --- |
| `ITest:42-91` | Filters, top-artist/track interaction, expansion, divider count, placeholder removal | Uses the default app theme, not OLED; no contrast, long-label, font-scale, or explicit narrow/wide matrix. Its width assertion also reflects the old metric layout. |
| `ITest:93-100` | Long-range line chart has no scroll action | No edge-label collision or colors; Dark only. |
| `ITest:102-109` | Single-point line chart is displayed | Does not detect the duplicate `2026` edge labels; Dark only. |
| `ITest:111-118` | Single-value donut is displayed | Does not inspect center-label bounds/ring overlap; Dark only. |
| `mobile/androidApp/src/test/kotlin/me/misa198/airmedy/ui/screens/InsightViewModelTest.kt:46-87` | Aggregation, filtering, rankings, activity data | Pure state tests cannot detect any Compose geometry or theme defect. |
| `mobile/androidApp/src/androidTest/kotlin/me/misa198/airmedy/AppNavigationTest.kt:810-833` | Reselecting Insights restores scroll to top | No OLED or responsive visual assertion. |
| `mobile/androidApp/src/test/kotlin/me/misa198/airmedy/ui/theme/AirmedyThemeTest.kt:9-47` | Monochrome primary/onPrimary and OLED token inheritance/black bases | Does not check OLED chart colors, contrast, profile accent, or any composable. The neutral-token list at lines 18-24 covers only Light/Dark quality tokens. |
| `mobile/androidApp/src/androidTest/kotlin/me/misa198/airmedy/ui/screens/AppearanceContentTest.kt:27-55` | Selecting OLED updates mode, black background, white main text, Material background | Does not navigate to/render Insights or test chart/card geometry. |
| `mobile/androidApp/src/test/kotlin/me/misa198/airmedy/settings/ThemeModeTest.kt:13-18` and `mobile/androidApp/src/test/kotlin/me/misa198/airmedy/MainViewModelTest.kt:186-197` | OLED storage restoration, persistence, UI-state update | Preference correctness only; no rendered appearance. |

## 7. Suggested cloud-only regression package

The following are proposals for GitHub-hosted checks; none was run during this audit.

1. **Host palette tests (`AirmedyThemeTest`):** WCAG checks for OLED main/muted text on card/background, neutral and distinct chart tokens, and—only if retained—the non-null profile-accent OLED case.
2. **OLED rendered Insights smoke test:** populate every card, both Cartesian charts, all three donut families, six genre rows, DSD plus Unknown quality rows, long track/artist values, and all outcome types. Switch Light → Dark → OLED without recreating the content and assert token propagation plus stable geometry.
3. **Responsive matrix:** at minimum 320dp and a width above 600dp, plus a sub-284dp popup case; include font scale 1.3 and a long locale. Assert bounds/non-overlap and the corrected narrow/wide metric invariants.
4. **Chart-specific tests:** one edge label for one point, fair non-overlapping labels for two points, center label inside the 82dp donut hole, stable outcome colors across rank changes, and matching slice/legend colors.
5. **Targeted pixel/golden checks:** OLED primary-slice donut with a long center value, OLED card/page/divider separation, and filter popups with transparency both enabled and reduced. Pixel tests should supplement bounds/semantics tests, not replace them.
6. **Owner acceptance after cloud verification:** check actual OLED Insights at default and increased font size, open both filter types, tap chart markers, and inspect all-time one-point growth. Record device/Android/font-scale/locale; source inspection and cloud tests are not owner visual verification.

## 8. Recommended minimal implementation order

1. Fix chart readability and semantics first: neutral/distinct palette (F1), stable outcome colors (F2), donut-center constraint (F3), and edge-label logic (F4).
2. Fix generic responsive suppression next: section/filter layout (F5), listening/data rows (F6), and artist-card height (F7). Keep these separate from OLED-only token changes.
3. Update `InsightContentTest` for the current `MetricPair` behavior (F8), then add the OLED/responsive regression matrix in the same slices.
4. Only if the owner confirms faint OLED separation, make the narrow OLED border/surface adjustment (O1). Do not alter the already-legible foreground tokens or reintroduce profile-accent blending (O2).
