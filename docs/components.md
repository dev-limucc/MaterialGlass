# Components

How to use the components this fork added. The original seven (split button,
button group, icon button, FAB menu, floating toolbar, media controls, radial
menu) work the same way; each has a page in the sample app to copy from.

All of them:

- are extensions on `GlassScope`, so they're called inside a `GlassScope { }`,
  or an `InlineGlass { }` for the ones marked **inline**;
- hold no state: you pass a value in and get asked to change it;
- take `colors` and `appearance` from their `…Defaults`, which also names
  their sizes and springs;
- have an `enabled` parameter where that makes sense, semantics for
  accessibility services, and a layout that mirrors in right-to-left.

Text that a screen reader says (`contentDescription`,
`decreaseDescription`...) is a parameter, so you can translate it. A few
defaults, such as the menu's "Expanded", are in English.

## Which scope?

| Where it is | Use |
|---|---|
| Floats over content: a toolbar, a FAB, a control over a photo | `GlassScope` |
| In a row, card or sheet, or anything that scrolls | `InlineGlass` |

[appearance.md](appearance.md#inline-glass-for-controls-in-content) has the
differences. A `GlassScope` covers a whole screen; an `InlineGlass` wraps one
control.

## Button

**Inline.** A label, with an icon or on its own, in the five sizes of the
split button.

```kotlin
GlassButton(onClick = ::save) { Text("Save") }

GlassButton(
    onClick = ::send,
    size = GlassButtonSize.Large,
    colors = GlassButtonDefaults.accentColors(),
    icon = { Icon(Icons.Filled.Bolt, contentDescription = null) },
) { Text("Charge") }
```

For an icon alone, there's `GlassIconButton`.

## Switch

**Inline.** Tap it or drag the bead. Its bead has the tint its track will
have once it gets to the other side.

```kotlin
GlassSwitch(checked = wifi, onCheckedChange = { wifi = it })
```

When the whole row toggles, give the row the semantics and the switch `null`:

```kotlin
Row(Modifier.toggleable(wifi, role = Role.Switch) { wifi = it }) {
    Text("Wi-Fi", Modifier.weight(1f))
    InlineGlass { GlassSwitch(checked = wifi, onCheckedChange = null) }
}
```

## Checkbox

**Inline.** The same `null` works here, and for the radio button's `onClick`.

```kotlin
GlassCheckbox(checked = agreed, onCheckedChange = { agreed = it })

// Some, but not all, of what's under it.
GlassTriStateCheckbox(state = ToggleableState.Indeterminate, onClick = ::toggleAll)
```

## Radio buttons

**Inline.** The group draws its rings itself and moves one bead between them.
Tap an option, or slide over them.

```kotlin
GlassRadioGroup(selectedIndex = sort, onSelect = { sort = it }, count = sorts.size) { i ->
    Text(sorts[i])
}
```

`GlassRadioButton(selected, onClick)` is a single one, for a layout of your own.

## Slider

**Inline.** `steps` is the number of stops *between* the ends, as in Material.

```kotlin
GlassSlider(value = volume, onValueChange = { volume = it })

GlassSlider(value = size, onValueChange = { size = it }, valueRange = 1f..6f, steps = 4)

GlassRangeSlider(
    value = price,
    onValueChange = { price = it },
    valueRange = 0f..500f,
    startDescription = "Lowest price",
    endDescription = "Highest price",
)
```

A vertical drag that starts on one still scrolls the list it's in. A focused
slider takes the arrow keys, Page Up and Down, Home and End.

## Segmented control

**Inline.** For two to five short options of one kind. It's as wide as its
labels need, or as wide as you make it; the segments are always equal.

```kotlin
GlassSegmentedControl(
    selectedIndex = view,
    onSelect = { view = it },
    count = 3,
    modifier = Modifier.fillMaxWidth(),
) { i -> Text(views[i]) }
```

Each segment's content is composed twice, once in each color, so the label
changes color exactly along the pill's edge. Keep it to a label or an icon.

## Chips

**Inline.**

```kotlin
GlassFilterChip(selected = unread, onSelectedChange = { unread = it }) { Text("Unread") }

GlassAssistChip(
    onClick = ::addToCalendar,
    leadingIcon = { Icon(Icons.Filled.Event, contentDescription = null) },
) { Text("Add to calendar") }

GlassInputChip(
    selected = false,
    onClick = ::edit,
    onRemove = ::remove,
    removeDescription = "Remove Ada",
) { Text("Ada") }
```

## Stepper

**Inline.** Hold a side to keep going. A side with nowhere to go is disabled.

```kotlin
GlassStepper(
    value = guests,
    onValueChange = { guests = it },
    decreaseDescription = "Fewer guests",
    increaseDescription = "More guests",
    range = 1..12,
)
```

## Badge

**Inline.** Place it with Material's `BadgedBox`. A `null` count is a dot.

```kotlin
BadgedBox(badge = { GlassBadge(count = unread) }) {
    GlassIconButton(onClick = ::open) {
        Icon(Icons.Filled.Notifications, contentDescription = "Notifications, $unread unread")
    }
}
```

It hides itself at zero, so keep it in the composition to see it go.

## Search bar

Needs a `GlassScope`. It takes the width it's given and starts as a button at
its `anchor` end.

```kotlin
val query = rememberTextFieldState()

GlassSearchBar(
    expanded = searching,
    onExpandedChange = { searching = it },
    state = query,
    openDescription = "Search",
    closeDescription = "Close search",
    placeholder = "Search",
) { Icon(Icons.Filled.Search, contentDescription = null) }
```

## Menu

Needs a `GlassScope`. It takes the space of its button.

```kotlin
GlassMenu(
    expanded = open,
    onExpandedChange = { open = it },
    items = listOf(
        GlassMenuItem("Share", ::share) { Icon(Icons.Filled.Share, contentDescription = null) },
        GlassMenuItem("Delete", ::delete),
    ),
    contentDescription = "More options",
) { Icon(Icons.Filled.MoreVert, contentDescription = null) }
```

It isn't a popup window, because glass can only blob with what's in its own
scope. So put it **after** what its panel should cover, and not in anything
that clips. It doesn't scroll: keep it to what fits on the screen.

## Snackbar

Needs a `GlassScope`. The host takes Material's `SnackbarHostState`, so
queueing, durations and results work as they do there.

```kotlin
val snackbars = remember { SnackbarHostState() }

GlassSnackbarHost(snackbars, Modifier.align(Alignment.BottomCenter))

scope.launch {
    val result = snackbars.showSnackbar("Archived", actionLabel = "Undo")
    if (result == SnackbarResult.ActionPerformed) restore()
}
```

`GlassSnackbar(visible, message, onDismiss, …)` is the same thing with the
visibility left to you.
