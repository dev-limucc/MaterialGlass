package dev.supergooey.materialglass.scenes

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.CallToAction
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Exposure
import androidx.compose.material.icons.rounded.LinearScale
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SmartButton
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.ToggleOn
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material.icons.rounded.ViewWeek
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import dev.supergooey.materialglass.R
import dev.supergooey.materialglass.playground.BadgePlayground
import dev.supergooey.materialglass.playground.ButtonGroupPlayground
import dev.supergooey.materialglass.playground.ButtonPlayground
import dev.supergooey.materialglass.playground.CheckboxPlayground
import dev.supergooey.materialglass.playground.ChipPlayground
import dev.supergooey.materialglass.playground.FabMenuPlayground
import dev.supergooey.materialglass.playground.FloatingToolbarPlayground
import dev.supergooey.materialglass.playground.IconButtonPlayground
import dev.supergooey.materialglass.playground.MediaControlsPlayground
import dev.supergooey.materialglass.playground.MenuPlayground
import dev.supergooey.materialglass.playground.RadialMenuPlayground
import dev.supergooey.materialglass.playground.RadioPlayground
import dev.supergooey.materialglass.playground.SearchBarPlayground
import dev.supergooey.materialglass.playground.SegmentedControlPlayground
import dev.supergooey.materialglass.playground.SliderPlayground
import dev.supergooey.materialglass.playground.SnackbarPlayground
import dev.supergooey.materialglass.playground.SplitButtonPlayground
import dev.supergooey.materialglass.playground.StepperPlayground
import dev.supergooey.materialglass.playground.SwitchPlayground

/** A prototype: a whole screen built from the glass components, in an app's clothes. */
enum class Prototype(
    val title: String,
    val description: String,
    @DrawableRes val art: Int,
    val content: @Composable () -> Unit,
) {
    Pinboard(
        title = "Pinboard",
        description = "Glass toolbar; long-press a pin for the radial menu.",
        art = R.drawable.luffy,
        content = { PinboardScene() },
    ),
    Photos(
        title = "Photos",
        description = "Photo grid; the glass FAB menu swaps palette styles.",
        art = R.drawable.album_golden,
        content = { PhotosScene() },
    ),
    MediaPlayer(
        title = "Media Player",
        description = "Glass media controls over a looping video, with a wavy seek bar.",
        art = R.drawable.album_petunia,
        content = { MediaPlayerScene() },
    ),
    Camera(
        title = "Camera",
        description = "A viewfinder zoomed with a glass button group.",
        art = R.drawable.album_peaks,
        content = { CameraScene() },
    ),
}

/** A component page: one glass component, or all of them, with tweaks. */
enum class ComponentPage(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val content: @Composable () -> Unit,
) {
    Lineup(
        title = "All components",
        description = "Every component on one toggle, side by side.",
        icon = Icons.Rounded.Dashboard,
        content = { ComponentLineupScene() },
    ),
    Controls(
        title = "All controls",
        description = "The other half of the lineup: everything small.",
        icon = Icons.Rounded.Tune,
        content = { ComponentLineupScene(controls = true) },
    ),
    InList(
        title = "In a list",
        description = "The same controls as inline glass, in scrolling rows.",
        icon = Icons.AutoMirrored.Rounded.List,
        content = { InListScene() },
    ),
    Motion(
        title = "Motion",
        description = "Every spring, and the cubic-bezier closest to it.",
        icon = Icons.Rounded.Animation,
        content = { MotionScene() },
    ),
    SplitButton(
        title = "Split button",
        description = "Icon and label, in every size and style.",
        icon = Icons.Rounded.SmartButton,
        content = { SplitButtonPlayground() },
    ),
    ButtonGroup(
        title = "Button group",
        description = "Connected toggles, single or multi select.",
        icon = Icons.Rounded.ViewWeek,
        content = { ButtonGroupPlayground() },
    ),
    IconButton(
        title = "Icon button",
        description = "Sizes and widths.",
        icon = Icons.Rounded.TouchApp,
        content = { IconButtonPlayground() },
    ),
    FabMenu(
        title = "FAB menu",
        description = "Items bead out of the FAB.",
        icon = Icons.Rounded.Add,
        content = { FabMenuPlayground() },
    ),
    FloatingToolbar(
        title = "Floating toolbar",
        description = "A pill that tucks its FAB in and out.",
        icon = Icons.Rounded.CallToAction,
        content = { FloatingToolbarPlayground() },
    ),
    MediaControls(
        title = "Media controls",
        description = "Play shoots out replay and forward.",
        icon = Icons.Rounded.PlayArrow,
        content = { MediaControlsPlayground() },
    ),
    RadialMenu(
        title = "Radial menu",
        description = "Long-press menu that fans out under the finger.",
        icon = Icons.Rounded.DonutLarge,
        content = { RadialMenuPlayground() },
    ),
    Button(
        title = "Button",
        description = "Label and icon, in the five sizes.",
        icon = Icons.Rounded.TouchApp,
        content = { ButtonPlayground() },
    ),
    Switch(
        title = "Switch",
        description = "A bead that stretches across its track.",
        icon = Icons.Rounded.ToggleOn,
        content = { SwitchPlayground() },
    ),
    Checkbox(
        title = "Checkbox",
        description = "A tick that draws itself, or a dash.",
        icon = Icons.Rounded.CheckBox,
        content = { CheckboxPlayground() },
    ),
    Radio(
        title = "Radio buttons",
        description = "One bead travels between the rings.",
        icon = Icons.Rounded.RadioButtonChecked,
        content = { RadioPlayground() },
    ),
    Slider(
        title = "Slider",
        description = "A bead that clears into a lens; one or two.",
        icon = Icons.Rounded.LinearScale,
        content = { SliderPlayground() },
    ),
    SegmentedControl(
        title = "Segmented control",
        description = "One pill slides between the segments.",
        icon = Icons.Rounded.ViewColumn,
        content = { SegmentedControlPlayground() },
    ),
    Chip(
        title = "Chips",
        description = "Filter, assist and input.",
        icon = Icons.AutoMirrored.Rounded.Label,
        content = { ChipPlayground() },
    ),
    Stepper(
        title = "Stepper",
        description = "Minus, value, plus: they shove each other.",
        icon = Icons.Rounded.Exposure,
        content = { StepperPlayground() },
    ),
    SearchBar(
        title = "Search bar",
        description = "A button that unrolls into a field.",
        icon = Icons.Rounded.Search,
        content = { SearchBarPlayground() },
    ),
    Menu(
        title = "Menu",
        description = "A panel that comes out of its button.",
        icon = Icons.Rounded.MoreVert,
        content = { MenuPlayground() },
    ),
    Badge(
        title = "Badge",
        description = "Pops up, and swells when it changes.",
        icon = Icons.Rounded.Notifications,
        content = { BadgePlayground() },
    ),
    Snackbar(
        title = "Snackbar",
        description = "Rises as a bead and unrolls.",
        icon = Icons.Rounded.Sms,
        content = { SnackbarPlayground() },
    ),
}

/**
 * The prototype or component page with this enum name. The landing screen
 * opens them by name, and so does `adb shell am start ... --es scene <name>`.
 */
fun sceneContent(name: String): (@Composable () -> Unit)? =
    Prototype.entries.firstOrNull { it.name == name }?.content
        ?: ComponentPage.entries.firstOrNull { it.name == name }?.content
