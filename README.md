# Material Glass

> **This is a fork of [Rahkeen/MaterialGlass](https://github.com/Rahkeen/MaterialGlass)**
> by Rikin Marfatia, who came up with it and wrote the engine, the first seven
> components and the design rules. It's under the same MIT license. This fork
> makes it bigger: a library module you can depend on, twelve more kinds of
> component, glass that works in scrolling lists, and all of the motion in
> one place, with cubic-bezier equivalents.

m3eｘLG: a blending of these two design aesthetics to create a beautiful and playful set of components.

https://github.com/user-attachments/assets/30398506-4ce3-492f-aa33-2f96a65cb558

The original is an exploration, NOT a library, and says so: a sample of
what's possible, not necessarily of what should be used. This fork has the
shape of a library but the same spirit. Its API may still change.

It comes with a sample app that has a few different scenes, as well as component sandboxes to tweak the appearance of glass or material 3.

<!-- Prototypes: Pinboard, Photos, Media Player and Camera, side by side. -->

## What this fork adds

- **`:materialglass`**, an Android library module with the engine and the
  components. The packages are the original's, so imports of them don't
  change.
- **`GlassMotion`**, every spring, threshold and formula the components move
  by, named. Each spring also comes as a fitted `cubic-bezier` and duration
  for CSS, Views or a design tool ([docs/motion.md](docs/motion.md#springs-and-their-beziers)).
- **`InlineGlass`**, for controls in content that scrolls. It doesn't capture
  what's behind it, so there can be one in every row.
- **`Modifier.glass { … }`**, whose shape and tint are read while drawing, so
  an animation redraws it without recomposing.
- **The components in the second table below**, and unit tests for the maths.

## Components

From the original:

| Component | What it does |
|---|---|
| `GlassSplitButton` | Icon and label with a trailing toggle, in five sizes |
| `GlassButtonGroup` | Connected toggles, single or multi select |
| `GlassIconButton` | A single glass icon button, in narrow, default and wide |
| `GlassFabMenu` | Menu items bead out of the FAB |
| `GlassHorizontalFloatingToolbar` | A pill that tucks its FAB in and out |
| `GlassMediaControls` | Play shoots out replay and forward |
| `GlassRadialMenu` | A long-press menu that fans out under the finger |

Added here ([how to use each](docs/components.md)):

| Component | What it does | In a list |
|---|---|:-:|
| `GlassButton` | A label, an icon or both, in the five sizes | ✓ |
| `GlassSwitch` | A tinted bead that stretches across its track and swaps colors with it | ✓ |
| `GlassCheckbox`, `GlassTriStateCheckbox` | A tick that draws itself, and bends into a dash | ✓ |
| `GlassRadioButton`, `GlassRadioGroup` | One bead travels between the rings | ✓ |
| `GlassSlider`, `GlassRangeSlider` | A tinted bead that thins into a lens over the rail while held | ✓ |
| `GlassSegmentedControl` | One pill slides between the segments | ✓ |
| `GlassFilterChip`, `GlassAssistChip`, `GlassInputChip` | The filter's tick unrolls ahead of its label | ✓ |
| `GlassStepper` | Minus, value and plus, which shove each other | ✓ |
| `GlassBadge` | Pops up, and swells when its number changes | ✓ |
| `GlassSearchBar` | A button that unrolls into a field; its close button buds off | |
| `GlassMenu` | A panel that comes out of its button | |
| `GlassSnackbarHost`, `GlassSnackbar` | A bead that rises and unrolls; its action buds off | |

Every component takes `colors` and `appearance`, with those, its sizes and
its springs in its `…Defaults` object.

## Usage

The library is the `:materialglass` module. There are no releases yet: build
it from source, or try [JitPack](https://jitpack.io), which the repository is
set up for but which hasn't built it yet.

```kotlin
// settings.gradle.kts, in dependencyResolutionManagement
repositories { maven("https://jitpack.io") }

// build.gradle.kts, with a commit hash as the version
implementation("com.github.dev-limucc.MaterialGlass:materialglass:<commit>")
```

It needs `minSdk` 34 and `compileSdk` 37.1.

Glass lives inside a `GlassScope`. Everything else in the scope is the
backdrop it refracts.

```kotlin
GlassScope(Modifier.fillMaxSize()) {
    Box(Modifier.fillMaxSize()) {
        PhotoGrid() // what the glass refracts

        var playing by remember { mutableStateOf(false) }
        GlassMediaControls(
            playing = playing,
            onPlayingChange = { playing = it },
            onReplay = {},
            onForward = {},
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}
```

In content that scrolls, use `InlineGlass` around the same components:

```kotlin
LazyColumn {
    items(settings) { setting ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(setting.name, Modifier.weight(1f))
            InlineGlass { GlassSwitch(setting.on, { setting.on = it }) }
        }
    }
}
```

Or put glass on anything with the `glass` modifier. Shapes that share a
`GlassGroup` render as one surface and blob together within its merge radius:

```kotlin
GlassScope {
    val group = remember { GlassGroup(mergeRadius = 24.dp) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(56.dp).glass(cornerRadius = 28.dp, group = group))
        Box(Modifier.size(56.dp).glass(cornerRadius = 28.dp, group = group))
    }
}
```

## How it works

`GlassScope` draws its content, then hands it to one AGSL `RuntimeShader`
along with every glass shape in the scope. The shader merges the shapes
into a single signed distance field, extrudes it into a beveled surface, and
bends the backdrop through that surface's normals. Glass draws in an overlay
above the scope's other content, so it can sit anywhere in the tree.

`InlineGlass` draws the same kind of surface where it sits, with a smaller
shader and no captured backdrop: a control tells it what's behind (a slider
its rail, a switch its track) and it bends that.

How to use the new components is in [docs/components.md](docs/components.md).
The design rules they all follow are in [docs/appearance.md](docs/appearance.md)
and [docs/motion.md](docs/motion.md).

## Running it

Requires Android 14 (API 34) or later.

```sh
./gradlew :app:installDebug
```

To open one screen directly, pass its name:

```sh
adb shell am start -n dev.supergooey.materialglass/.MainActivity --es scene Photos # add --ez dark true for dark
```

Names: `Pinboard`, `Photos`, `MediaPlayer`, `Camera`, `Lineup`,
`SplitButton`, `ButtonGroup`, `IconButton`, `FabMenu`, `FloatingToolbar`,
`MediaControls`, `RadialMenu`; and from this fork `Controls`, `InList`,
`Motion`, `Button`, `Switch`, `Checkbox`, `Radio`, `Slider`,
`SegmentedControl`, `Chip`, `Stepper`, `SearchBar`, `Menu`, `Badge`,
`Snackbar`.

## Credits

- [Rahkeen/MaterialGlass](https://github.com/Rahkeen/MaterialGlass) by Rikin Marfatia, which this is a fork of.
- [Material Kolor](https://github.com/jordond/MaterialKolor) builds the color schemes from a seed.
- Google Sans Flex and IBM Plex Mono, both under the SIL Open Font License.
- Stock video from [Mixkit](https://mixkit.co).
- [Haze](https://github.com/chrisbanes/haze) was the reference for backdrop capture.
- [Claude](https://claude.com/claude-code) helped carry out some of these ideas along the way.

## License

MIT. See [LICENSE](LICENSE).
