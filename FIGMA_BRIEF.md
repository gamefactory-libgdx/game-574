# Dragon Flap — Figma AI Design Brief

---

## 1. Art Style & Color Palette

**Art Style:** Flat cartoon with bold outlines and soft rounded corners. Primary inspiration is whimsical storybook illustration meets arcade game energy—simple readable silhouettes with rich, saturated colors and gentle drop shadows for depth. All text uses sans-serif fonts with medium-to-bold weights for high legibility on mobile screens.

**Primary Color Palette:**
- Fire Orange: `#FF6B35` (Burning Citadel primary)
- Ice Cyan: `#4DD0E1` (Frozen Keep primary)
- Shadow Purple: `#5E35B1` (Shadow Fortress primary)
- Warm Cream: `#FFF8E1` (UI backgrounds, safe contrast)

**Accent Colors:**
- Gem Gold: `#FFD700` (collectible gems, high-value UI elements)
- Danger Red: `#E63946` (hazards, loss states)

**Font Mood:** Playful, energetic, and child-friendly yet readable. Use rounded sans-serif (e.g., Poppins Bold or Nunito ExtraBold) for headers and titles; Poppins Regular or Open Sans for body text and UI labels. All fonts should have smooth anti-aliasing and minimum 18pt for body text on mobile.

---

## 2. App Icon — icon_512.png (512×512px)

**Background:** A radial gradient from `#FF6B35` (outer) to `#FFB84D` (center), creating warm fire-castle atmosphere. Subtle noise texture overlay to prevent flat appearance.

**Central Symbol:** A stylized baby dragon in 3/4 profile view, head tilted upward in mid-flap motion. Dragon is rendered in soft cream (`#FFF8E1`) with bold black outlines (2–3px weight). Wings spread wide mid-beat, trailing soft orange-yellow motion lines (`#FFD700`) behind the silhouette. Dragon's eye is a bright black dot with a small white shine highlight for life and personality.

**Depth Effects:** Subtle inner shadow along the dragon's underside (black, 15% opacity) to ground the figure against the gradient background. A soft outer glow around the wing tips in `#FFD700` (8px blur, 20% opacity) suggests movement energy. Tiny castle tower silhouettes in darker orange (`#CC4422`) frame the bottom corners, small but recognizable.

**Overall Mood:** Energetic, welcoming, and instantly communicates "tap to fly." The baby dragon is charming and non-threatening, appealing to casual players while the flame gradient signals arcade action.

---

## 3. UI Screens (854×480 landscape)

### MainMenuScreen
Background: Full-bleed illustration of a baby dragon perched on a castle tower outcropping, warm sunset sky gradient from orange (`#FF6B35`) to purple (`#8B4789`). Title "DRAGON FLAP" in bold sans-serif (80pt, white with black outline stroke) centered in upper-third. Subtitle "Tap to Flap" in smaller serif (24pt, cream) directly below. Large centered **Play** button in fire orange with white text, positioned center-screen. Smaller buttons in bottom-right corner: **Leaderboard** (cyan text), **Shop** (gold text), **Settings** (gray text)—all aligned vertically. Bottom-left corner displays current gem balance (gem icon + count in white text).

### CastleSelectScreen
Background: Gradient split three ways—top third fire orange (`#FF6B35`), middle cyan (`#4DD0E1`), bottom purple (`#5E35B1`). Three large card-style containers (rounded rectangles) arranged horizontally left-to-right, each 240×280px, centered vertically. **Card 1 (Burning Citadel):** Orange border, flame icon, "BURNING CITADEL" label (white bold text), difficulty badge "HARD" in red, preview image of narrow red towers. **Card 2 (Frozen Keep):** Cyan border, snowflake icon, "FROZEN KEEP" label (white bold text), difficulty badge "EASY" in green, preview of wide icy towers. **Card 3 (Shadow Fortress):** Purple border, moon icon, "SHADOW FORTRESS" label (white bold text), difficulty badge "MEDIUM" in yellow, preview of dark stone towers. Back button (left arrow) in top-left corner. Each card is tappable to enter gameplay.

### BurningCitadelScreen (Gameplay)
Background: Animated parallax layers—distant volcano silhouette, mid-layer flame effects in orange/red, foreground stone towers with narrow red gaps. HUD top-left: distance counter (white bold text, 36pt) showing meters traveled. HUD top-right: gem counter with gem icon and white bold count. Center-screen during gameplay: baby dragon sprite (yellow/cream body, orange wings, black outline). Dragon position updates smoothly on each tap flap input. Obstacles (red stone tower segments) scroll downward continuously. Gaps between towers are narrow (~110px wide) creating high-difficulty challenge. Collected gems appear briefly as yellow-gold animated sprites with scale-up animation. Pause button (subtle icon) in top-center. No visible score number during play—only distance and gems are shown. Game-over triggered when dragon collides with tower or screen boundary.

### FrozenKeepScreen (Gameplay)
Background: Parallax icy landscape—snow-capped mountains in distance (white/light blue), mid-layer snowfall effect (animated white particles drifting slowly), foreground cyan ice towers with wide blue gaps. HUD layout identical to BurningCitadelScreen (distance top-left, gems top-right). Baby dragon sprite rendered in cream/white with light blue wing accents. Obstacles (cyan ice tower segments) scroll downward slowly (slower speed than Burning Citadel) making this difficulty tier "EASY." Gaps between towers are wide (~180px) giving players more margin for error. Gems appear as pale gold sprites. Pause button top-center. Game-over on collision.

### ShadowFortressScreen (Gameplay)
Background: Parallax dark landscape—distant moon and stars (white/pale yellow on deep purple sky), mid-layer shadow mist effects (dark semi-transparent animated overlays), foreground dark purple/gray stone towers with medium-width dark blue gaps. HUD layout identical (distance top-left, gems top-right). Baby dragon sprite rendered in cream with dark purple wing accents. Obstacles (dark tower segments) scroll downward at medium speed (between Burning and Frozen). Gaps are medium width (~145px). Gems appear as gold with slight purple tint. Pause button top-center. Game-over on collision.

### GameOverScreen
Background: Semi-transparent dark overlay (black, 60% opacity) over frozen frame of the last gameplay environment. Center-screen panel (rounded rectangle, cream `#FFF8E1` background, 380×320px) titled "GAME OVER" in bold red text (48pt). Stats displayed vertically: **Distance: [X]m** (bold, 28pt black), **Gems Collected: [X]** (bold, 28pt black with gem icon), **High Score: [X]m** (smaller, 18pt gray). Buttons arranged below stats: **Play Again** (full-width, fire orange, white text), **Leaderboard** (full-width, cyan, white text), **Shop** (full-width, gold, dark text), **Menu** (full-width, gray, white text). Each button is 300×44px with rounded corners. Layout flows top-to-bottom, centered horizontally on screen.

### LeaderboardScreen
Background: Vertical gradient from cream (`#FFF8E1`) top to light orange (`#FFE0B2`) bottom. Header: "LEADERBOARD" in bold sans-serif (56pt, dark text) centered top. Subtitle "Global Rankings" (18pt, gray) below. Centered input field with placeholder "Enter Name" (for score submission, if applicable). Scrollable list of 10 ranking entries below, each row showing: **[Rank #] [Player Name] [Score]m** formatted with monospace font (18pt). Alternating row background: cream and very light orange for readability. Top-3 entries highlighted with gold background (`#FFD700`, 20% opacity) and small medal icon (gold, silver, bronze). Back button (arrow) in top-left corner.

### ShopScreen
Background: Vertical gradient from cream (`#FFF8E1`) top to light cyan (`#B3E5FC`) bottom. Header: "DRAGON SKINS" in bold sans-serif (56pt, dark text) centered top. Player's current gem balance displayed top-right (gem icon + count, bold white text on dark pill background). Scrollable grid of 6 dragon skin cards below, 2 columns × 3 rows (or 1 column stacked on narrow viewport). Each card: rounded rectangle, 200×240px, light background, dragon skin preview illustration (full-body friendly dragon design in distinct color scheme), card title below (e.g., "Ember Dragon," "Frost Drake," "Shadow Wyrm"), gem cost in bottom-right corner (gold text with gem icon), **UNLOCK** button (orange, white text, 80×32px) or **LOCKED** label if insufficient gems. Back button top-left corner.

### SettingsScreen
Background: Vertical gradient from cream (`#FFF8E1`) to light purple (`#E1BEE7`). Header: "SETTINGS" in bold sans-serif (56pt, dark text) centered top. Three toggle rows, each 280×60px, centered and spaced evenly: **Row 1:** "Sound Effects" label (left), toggle switch (right, currently ON/OFF state). **Row 2:** "Background Music" label (left), toggle switch (right). **Row 3:** "Difficulty Hints" label (left), toggle switch (right). Below toggles: "Credits" text link (18pt, underlined, gray). Back button (arrow) in top-left corner. All text is dark gray or black for clarity.

---

## 4. Export Checklist

- icon_512.png (512×512)
- ui/main_menu_bg.png (854×480)
- ui/castle_select_bg.png (854×480)
- ui/game_burning_citadel.png (854×480)
- ui/game_frozen_keep.png (854×480)
- ui/game_shadow_fortress.png (854×480)
- ui/game_over_panel.png (380×320)
- ui/leaderboard_bg.png (854×480)
- ui/shop_bg.png (854×480)
- ui/settings_bg.png (854×480)
- ui/dragon_sprite_idle.png (64×64)
- ui/gem_collectible.png (32×32)
- ui/castle_select_card_burning.png (240×280)
- ui/castle_select_card_frozen.png (240×280)
- ui/castle_select_card_shadow.png (240×280)
- ui/shop_skin_card_template.png (200×240)
