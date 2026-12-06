# RootCause.kt game repository

This is the RootCause.kt game repository built in Kotlin Multiplatform with Compose Multiplatform as it base for UI and interactivity.

The app uses MVVM pattern as the base for the screens. The app strives to be Kotlin-only, so no or almost none native dependencies must be added.

The app uses the shared framework (Kotlin Multiplatform) for every single feature. No feature code must be added to native parts of the project (`iosApp` and `androidApp`) 

## Architecture

Use MVVM in Kotlin Multiplatform. Keep feature code in the corresponding feature module and Android/iOS app targets as entry points.

- Data layer (`data`): DTOs, offline sources and repositories. Repositories map DTOs into domain models and manage access to stored state.
- View-model layer: domain models and use cases own game rules and operations. ViewModels invoke use cases, handle screen events and expose UI state.
- Presentation layer (`presentation`): Compose screens and UI models follow the existing feature examples. Screens render state and emit user actions.
- `shared` wires dependencies and navigation across feature modules. Prefer constructor injection. Koin can be used when the dependency graph warrants it.

The prototype starts in OmniTracker with the five bundled tickets. App Runner and diagnostic tools simulate their results locally.

## Modules

The app is subdivided into modules, every significant feature must be in a feature-module.

For example, OmniTracker screen and it's components (VM, Repositories...) are in a feature-module `feature:omnitracker`

The base feature-module is `core`, it contains the design-system, the app's theme and other common things. All the basics that make the shared framework (Kotlin Multiplatform) run.

At this point in time the following modules are present:

- `feature:engine` - the game engine with basic BDUI implementation for the AppRunner tool
- `feature:investigation` - the investigation screen
- `feature:issuedetails` - the issue details screen
- `feature:omnitracker` - the main screen of the app, the omni tracker

You can get more information by consulting the AGENTS.md in the root directory of a module. If none is present, feel free to create one, but first consult the `creating-feature-description.md` skill.

Add a module to this list if you happen to create one.

Always create an `AGENTS.md` for the new module.

## Run and test

You can run the app on Android using Gradle task `:androidApp:assembleDebug`

If this section is still empty and missing some commands, feel free to add the necessary information

## Communicating with the user

Use Russian to communicate with the user. Inform the user of any changes before commiting, use short summaries and explain your implementation and possible caveats.

## Skills

All the available skills are located in `skills` directory.


