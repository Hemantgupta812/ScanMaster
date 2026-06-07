# ScanMaster Figma Design System

## Design tokens

| Token | Value |
|-------|-------|
| color.primary | #1565C0 |
| color.secondary | #42A5F5 |
| color.success | #2E7D32 |
| color.error | #D32F2F |
| color.surface.light | #F8FAFC |
| color.surface.dark | #121212 |

## Typography (Material 3)

| Role | Size / Weight |
|------|----------------|
| Display Large | 57sp Bold |
| Headline Large | 32sp SemiBold |
| Title Large | 22sp Medium |
| Body Large | 16sp Regular |
| Label Large | 14sp Medium |

## Spacing scale

4, 8, 16, 24, 32, 48 dp

## Elevation

0, 1, 3, 6, 8, 12 dp

## Screens (layout specs)

1. **Splash** — Center logo 96dp, app name below 24dp margin, fade+scale 600ms
2. **Onboarding** — Horizontal pager, 3 pages, bottom CTA full-width 16dp padding
3. **Home** — Search bar top, stats row 3 cards, recent list, FAB bottom-end
4. **Camera** — Full-bleed preview, grid overlay, capture FAB 32dp from bottom
5. **Crop** — Full image, primary CTA bottom
6. **Editor** — Image 60% height, filter chips horizontal, sliders, save button
7. **OCR** — Multiline text field scrollable
8. **PDF Preview** — Path/status + share button
9. **Files** — Filter dropdown + document list
10. **Search** — Search bar + instant results list
11. **Settings** — Grouped list sections

## Components

Buttons, Cards, Dialogs, Bottom Sheets, Search Bar, Top App Bar, Empty/Loading states, Scan FAB, Document Card, PDF Card — see `core-ui` module.
