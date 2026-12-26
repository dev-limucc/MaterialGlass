# Material Glass: guide for agents

Liquid glass components for Material 3 Expressive in Jetpack Compose, plus a
sample app. A fork of [Rahkeen/MaterialGlass](https://github.com/Rahkeen/MaterialGlass).
Two Gradle modules: `:materialglass` is the library, `:app` the sample that
depends on it. Both keep their code under `dev.supergooey.materialglass`.

## Layout

In `:materialglass`:

| Package | What's there | Depends on |
|---|---|---|
| `glass/` | The rendering engine: `GlassScope`, `InlineGlass`, `Modifier.glass`, `GlassGroup`, `GlassAppearance`, the AGSL shaders | Compose only |
| `motion/` | `GlassMotion` (every spring, threshold and motion formula) and `GlassSpring` (a spring with its cubic-bezier) | Compose only |
| `components/` | The glass components (`Glass*.kt`), the shared press geometry (`PressShape`, `PressSpring`) and what the small controls share (`ControlSupport.kt`) | `glass/`, `motion/` |

In `:app`:

| Package | What's there | Depends on |
|---|---|---|
| `ui/theme/` | `MaterialGlassTheme`, the shared `ThemeSettings` + `SharedTheme`, seeds, type | Material Kolor |
| `playground/` | One tuning page per component (`*Playground.kt`), built on `ComponentPlayground` and the controls in `Controls.kt` | everything above |
| `scenes/` | The landing screen, the four prototypes (`*Scene.kt`), the all-components lineup, and the registry in `Scenes.kt` | everything above |

Keep that direction: the library never needs anything from the sample.

### The engine in brief

- `GlassScope { … }` draws its content as the backdrop, then every glass
  element in it on top, refracting that backdrop. Glass is lifted into an
  overlay, so it can sit anywhere in the scope's tree.
- `Modifier.glass(corners, tint, group, scale, appearance, mergeRadius)` makes
  a node glass. Its content draws on top of the glass.
- `Modifier.glass(group, appearance) { corners = …; tint = …; scale = … }` is
  the same, set while drawing: read `Animatable`s in it and nothing
  recomposes. Prefer it in new components.
- `InlineGlass { … }` is a `GlassScope` whose glass draws in place, with no
  captured backdrop and no merging. Glass in it can be told what's behind it
  with `behind(bar, …)`, which captured glass ignores.
- Captured glass never sees other captured glass: over a piece of glass it
  shows the backdrop behind both. A part that sits *on* glass (a switch's
  bead, a segmented control's pill) uses the internal `Modifier.inlineGlass`,
  which draws into that glass's content.
- Shapes sharing a `GlassGroup` render as one smooth-union surface and blob
  together within the merge radius. At most `MAX_GLASS_SHAPES` (8) per group.
- `GlassShader.kt` holds the AGSL source. `GlassScopeNode` gathers shapes and
  feeds it; `GlassElementNode` is one element; `GlassBackdrop` captures what's
  behind.

### Components

Each component file follows the same shape: a `…Colors` data class, a
`…Defaults` object (sizes, colors, `Appearance`, `TravelMergeRadius`,
springs), and a `GlassScope.Glass…()` composable. All of them must be called
inside a `GlassScope` or an `InlineGlass`. The ones whose pieces travel out
of each other (the FAB menu, toolbar, media controls, radial menu, search
bar, menu, snackbar) need a real `GlassScope`.

What the small controls share is in `ControlSupport.kt`: `rememberPressMotion`
(a press, read while drawing), `TravelEdges` (two edges on a leading and a
trailing spring), `detectSweep` (a finger crossing siblings) and the disabled
alphas.

## Building and running

```sh
./gradlew :app:compileDebugKotlin   # fast check
./gradlew testDebugUnitTest lintDebug
./gradlew :app:installDebug          # install on the connected device
adb shell am start -n dev.supergooey.materialglass/.MainActivity --es scene <Name>
```

`<Name>` is an enum name from `scenes/Scenes.kt`: a `Prototype` (`Pinboard`,
`Photos`, `MediaPlayer`, `Camera`) or a `ComponentPage` (`Lineup`,
`SplitButton`, `ButtonGroup`, `IconButton`, `FabMenu`, `FloatingToolbar`,
`MediaControls`, `RadialMenu`, `Controls`, `InList`, `Motion`, `Button`,
`Switch`, `Checkbox`, `Radio`, `Slider`, `SegmentedControl`, `Chip`,
`Stepper`, `SearchBar`, `Menu`, `Badge`, `Snackbar`). Without it the app opens on the landing screen.

Prefer a real device: the glass is almost all GPU cost and the emulator
doesn't represent it. Requires API 34+.

## Rules the code follows

- **Captured glass floats above content.** Put `GlassScope` glass only on the
  fixed, floating layer (toolbars, FABs, controls), never on scrolling
  content. A control that has to scroll goes in `InlineGlass`.
- **Motion comes from `GlassMotion`.** A component's `…Defaults` name the
  springs it uses and point there; no new numbers in component code without a
  reason written next to them.
- **One press formula.** Every pressable piece uses `PressShape`: morph to
  one even rounded rect at `PressShape.corner(height)` and scale 1.12×
  uniformly. The springs that drive it stay per component.
- **Merge only while traveling.** Merge radius is 0 at rest and follows a
  `4t(1 − t)` bell during travel. No press or resting merge.
- **Animate in layout and draw.** Read `Animatable`s in measure, layout and
  draw lambdas, not in composition.
- **Progress uses Material's wavy indicator**, not glass.
- **Theme:** scenes and playground pages wrap themselves in `SharedTheme`, so
  seed, dark mode and palette style carry across screens. Change them
  through `ThemeSettings`.

The full design rules are in [docs/appearance.md](docs/appearance.md) and
[docs/motion.md](docs/motion.md). Read them before adding or changing a component.

## Adding things

- **A component:** add `components/GlassX.kt` following the shape above, a
  `playground/XPlayground.kt` page using `ComponentPlayground`, a
  `ComponentPage` entry in `scenes/Scenes.kt`, a place in
  `scenes/ControlLineup.kt` if it's a control, and a section in
  [docs/components.md](docs/components.md). Put its maths in plain functions
  and test them.
- **A prototype:** add `scenes/XScene.kt` wrapped in `SharedTheme`, and a
  `Prototype` entry in `scenes/Scenes.kt` with its art.
