# 灵体转移台 · 贴图交付规格（可直接发给 Gemini）

> 给画图 AI 的说明。**只画下面 5 张**，其余（悬浮武器、符文光效、粒子）全部由代码用原版资源与粒子实现，**不需要任何额外贴图**。

---

## 0. 统一风格约束（每张都适用，请让 Gemini 一起遵守）

```
STYLE RULES (apply to every texture below):
- Minecraft Java Edition 1.20 vanilla pixel-art style. Hand-placed pixels, crisp edges.
- NO anti-aliasing, NO blur, NO gradients, NO photo texture, NO noise/film grain.
- NO text, NO letters, NO numbers, NO logos, NO watermarks.
- Limited palette: at most 8 colors per texture, taken from the palette below.
- Every shape must read clearly at 100% zoom (1 tile = 1 pixel).
- Export exactly the pixel size requested, PNG, RGBA.
```

**主题**：灵体转移台 = 一台"黑曜石祭坛 + 灵魂刻纹"的附魔台变体。要能和原版附魔台放在一起不违和，但一眼能看出是另一台机器。

**调色板（取自本模组现有 UI/物品，请严格使用）**

| 用途 | HEX |
| --- | --- |
| 最暗的石/阴影 | `#1A1422` |
| 石体主色 | `#241B2E` |
| 石体亮面 | `#3A2E4A` |
| 刻纹凹槽（暗紫） | `#6C4FA1` |
| 符文亮紫（未点亮时的"余韵"） | `#9A7BD0` |
| 灵光高光（点亮色） | `#D8C8FF` |
| 金色点缀（灵魂/契约感） | `#E8C06A` |
| 极亮白（仅用于 1px 高光） | `#F2ECFF` |

---

## 1. `spirit_transfer_table_top.png` — 16×16，**不透明**

```
Create a 16x16 Minecraft block top-face texture: the top of a dark obsidian-purple ritual table.

Layout (pixel grid, x/y from top-left):
- Full 16x16 filled with dark stone: base #241B2E, with #1A1422 in the four corners (1px), #3A2E4A as a 1px highlight along the top and left inner edge only.
- A carved circular rune ring: center at (8,8), outer radius 6px, inner radius 4px. The ring itself is drawn as a 1px groove in #6C4FA1 with a 1px shadow in #1A1422 on its lower-right side.
- Inside the ring, a 6x6 square recess centered at (8,8): border #6C4FA1, fill #1A1422 (this is where the spirit sits).
- At the 4 cardinal points of the ring (top/bottom/left/right, at radius 5) place a single 2x2 rune mark in #9A7BD0, each mark a distinct simple glyph (a wedge, a T, a dot-cross, a chevron) — must look carved, not glowing.
- One tiny gold accent: a 1px #E8C06A pixel at each of the 4 corners of the recess.

IMPORTANT: do NOT draw any glow, bloom or bright light here — the illumination is a separate overlay texture. Runes must look carved into the stone, slightly darker than the surface, with #9A7BD0 only as the thinnest hint of colour.
Fully opaque 16x16 PNG.
```

## 2. `spirit_transfer_table_side.png` — 16×16，**不透明，可平铺**

```
Create a 16x16 Minecraft block side-face texture for the same dark obsidian ritual table.

Layout:
- Top 4 pixels (y 0-3): the table's lip — #3A2E4A with a 1px #4A3A5E highlight on the very top row, and a 1px #1A1422 shadow line at y=3.
- Body (y 4-13): vertical dark stone #241B2E with subtle vertical striations: two 1px columns of #3A2E4A at x=3 and x=12 running the full body height, plus a 1px #1A1422 gap between them and the surrounding stone.
- A carved vertical rune band in the middle: at y 6-11, x 6-9, draw a 4x6 recess (#1A1422 fill, #6C4FA1 1px border) containing one simple rune glyph in #9A7BD0.
- Bottom 2 pixels (y 14-15): base plinth in #1A1422 with a 1px #3A2E4A top edge.

The texture must tile seamlessly left-to-right (no element may be cut by the left/right border except the two vertical striations, which must line up when repeated).
Fully opaque 16x16 PNG.
```

## 3. `spirit_transfer_table_bottom.png` — 16×16，**不透明**

```
Create a 16x16 Minecraft block bottom-face texture: plain underside of the dark obsidian ritual table.
Base #1A1422, with a 1px inner border of #241B2E, four 2x2 darker #120E18 blocks near the corners (feet), and 1px #2A2033 cracks running between them. No runes, no glow, no gold.
Fully opaque 16x16 PNG.
```

## 4. `spirit_transfer_table_runes.png` — 16×16，**透明底，只画符文（发光层）**

> 这张是叠加层：代码会把它贴在顶面上，用**加色混合 + 动态透明度**做"使用时亮起、2 秒内渐灭"的效果。所以它必须是**透明背景、只有符文、不能有光晕模糊**。

```
Create a 16x16 RGBA texture with a FULLY TRANSPARENT background that contains ONLY glowing rune pixels,
to be overlaid additively on top of the previously described table top face.

It must match that top face exactly:
- The same circular ring at center (8,8), outer radius 6, inner radius 4 — draw the ring line itself (1px) in #D8C8FF.
- The same 4 cardinal rune marks at radius 5 — redraw each glyph 1px thicker, in #D8C8FF, with the surrounding pixels in #9A7BD0 to suggest a faint rim.
- Inside the recess, a small 4x4 diamond/star shape in #F2ECFF at (8,8).
- Nothing else. Every other pixel must be alpha = 0.

Constraints: no blur, no outer glow, no drop shadow — the fade is done by the engine (alpha modulation), not baked in.
Use only 3 colors: #9A7BD0, #D8C8FF, #F2ECFF. Export 16x16 PNG with true transparency.
```

## 5. `spirit_transfer.png` — GUI 背景 **176×166**，**不透明**

```
Create a 176x166 Minecraft container GUI background (same canvas size as the vanilla enchanting table GUI),
in the style of the Weapon Spirit mod: dark blue-violet panel with thin gold trim — NOT the vanilla beige panel.

Colour scheme: main panel #1A1A22 (opaque), inner panel plate #232331 with a 1px #3A3A4A top highlight,
outer 2px border #3A3A4A then 1px #0E0E14, accents in #E8C06A (gold) and #9A7BD0 (violet).

Exact element positions (x, y are the pixel coordinates inside the 176x166 image; each "well" is an 18x18
recess with a 1px dark inset #0E0E14 and inner fill #2A2A38):
- Title bar: a 60px wide decorative gold rule centred at top, around y=6.
- Slot well A (source spirit weapon): top-left corner of the well at (34, 15).
- Slot well B (target weapon):      top-left corner of the well at (124, 15).
- Slot well C (medium: humanity / soul essence): top-left corner of the well at (79, 37).
- Two arrow/flow hints: a subtle violet arrow from well A to well C, and from well C to well B,
  drawn with 2px lines in #9A7BD0 at 60% strength (they must look like engraved channels, not labels).
- Button area: a 60x20 rectangle at (58, 60) — draw ONLY an engraved placeholder plate
  (#2A2A38 fill, #3A3A4A top-left highlight, #0E0E14 shadow), the actual button widget is drawn by code.
- Player inventory: 3 rows of 9 wells, each well 18x18 with 1px gap, starting at (7, 83); hotbar row at (7, 141).
  Wells use the same recess style as A/B/C but with fill #232331.
- Bottom-right corner: a tiny gold 3px sigil (#E8C06A) as the mod's mark.

NO text of any kind (labels are drawn by code). No item icons inside the wells.
176x166 opaque PNG.
```

---

## 6. 不需要你画的（我这边用代码/原版资源实现）

| 东西 | 怎么实现 |
| --- | --- |
| 悬浮在台面上的**武器贴图** | 直接渲染两把武器的**原版物品模型**（贴图就是那两把武器自己的），不需要新贴图 |
| 转移完成的**符文光效** | 第 4 张符文层 + 原版粒子（`enchant` 字形、`end_rod`、金色 `dust`）+ 提亮方块光强，不做新贴图 |
| **音效** | 使用原版附魔台音效（`block.enchantment_table.use`） |
| 按钮本体 | 原版按钮控件，代码绘制，不用贴图 |
| 图鉴图标 | 复用方块顶面贴图 |

---

## 7. 交付后放哪

| 文件 | 目标路径 |
| --- | --- |
| `spirit_transfer_table_top.png` | `src/main/resources/assets/weapon_spirit/textures/block/spirit_transfer_table_top.png` |
| `spirit_transfer_table_side.png` | `.../textures/block/spirit_transfer_table_side.png` |
| `spirit_transfer_table_bottom.png` | `.../textures/block/spirit_transfer_table_bottom.png` |
| `spirit_transfer_table_runes.png` | `.../textures/block/spirit_transfer_table_runes.png` |
| `spirit_transfer.png` | `src/main/resources/assets/weapon_spirit/textures/gui/spirit_transfer.png` |

> 尺寸/文件名/size 必须完全一致，否则代码里的 `ResourceLocation` 会找不到图（方块的 3 张用标准 `block/` 目录，会自动加载；符文层在代码里按 `block/spirit_transfer_table_runes` 引用）。
