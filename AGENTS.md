# General Information

- This project is a simple Android todo app.
- Target phone devices only. Tablet, foldable-specific, desktop, TV, Wear OS, and automotive experiences are out of scope.
- Keep the implementation straightforward and proportionate to the app's needs. Avoid speculative abstractions and unnecessary infrastructure.
- Always use braces for `if`, `else if`, and `else` bodies, including single-statement bodies.
- Prefer specifying argument names for all arguments at call sites where the language supports named arguments.
- Add themed Compose previews for every screen and reusable UI component, covering representative states where applicable.

## General Architecture

- Use Model–View–ViewModel (MVVM).
- ViewModels own screen state and coordinate user actions. Expose observable UI state and keep business and data-access logic out of composables.
- Use the repository pattern for data access. Repositories own access to their data sources and expose an API appropriate to the app's needs. We are careful to keep a repositories functions and logic tailored tot the data it handles
- Add use cases when coordinating multiple repositories or data sources, or when business logic falls outside a repository's responsibility. Do not add a use case for every repository method by default.
- Keep dependencies flowing from UI to ViewModels, then to use cases when needed, then to repositories and their data sources.
- Keep the project in a single app module initially. Organize related code clearly within that module; avoid premature modularization and advanced Gradle setup.

### ViewModel Structure

- Use internal, screen-specific state types named `<Screen>State` or `<Screen>UiState`. An immutable data class is appropriate when sensible defaults cover the screen and distinct loading or error states add little value. Use a sealed type when states such as `Loading`, `Ready`, and `Error` have distinct rendering or behavior.
- When using sealed variants that share screen data, expose an immutable data class through an abstract `data` property on the sealed base type. Initialize it with sensible defaults, carry it forward across state transitions, and update it with `copy` when values change.
- Preserve the shared data when entering loading or error states. Include the error in the error state. This is in-memory screen state, not persistence across process death.
- Use `@HiltViewModel` and constructor injection for repository or use case dependencies and `SavedStateHandle` when navigation arguments are needed.
- Keep a private `MutableStateFlow` initialized with a valid initial state, usually `Loading`, and expose a read-only `StateFlow` using `asStateFlow()`.
- Launch asynchronous work in `viewModelScope`. Handle expected failures and update state appropriately; do not swallow coroutine cancellation.
- Use `MutableStateFlow.update` for changes based on current state. Handle sealed variants explicitly with `when`; call `copy` only on a concrete data class variant that supports it.
- Read navigation arguments from `SavedStateHandle`. Use defaults only when they are valid for the screen; handle missing required arguments explicitly.
- Model ViewModel-to-UI notifications with an internal sealed `<Screen>Event` or `<Screen>UiEvent` type. Use `data object` for events without a payload.
- For the consumable-event pattern, use a private `MutableStateFlow<Event?>(null)` exposed as a read-only `StateFlow<Event?>` via `asStateFlow()`. The UI handles a non-null event and calls `consumeEvent()` to reset that same flow to `null`.
- Treat this event pattern as a single pending notification: equal events can be conflated, and new events can replace unconsumed ones. Use a different delivery mechanism if every occurrence must be delivered.
- Events primarily cover notifications such as load failures. Navigation can remain in screen callbacks unless the ViewModel needs to initiate it.

## UI and Navigation

- Build the UI with Jetpack Compose first.
- Prefer keeping screen data, user input, and business operation state in a ViewModel. Avoid using `remember` or `rememberSaveable` for state that belongs in the ViewModel.
- Keep composition-specific state—focus, animation, scroll, and some sheet mechanics—in Compose. Hoist it to the lowest owner that needs to coordinate it; hoisting everything to the screen creates unnecessary parameters and coupling.
- Collect ViewModel state in the route composable, pass it into the screen composable, and pass relevant state and callbacks to child components.
- Use the latest stable Material 3 components available when implementing UI work.
- Prefer Material 3 motion and transition APIs where they improve clarity and polish. Keep motion purposeful and respect accessibility and reduced-motion settings where supported.
- Keep navigation explicit and separate from reusable UI components. Pass state and callbacks into components so they can be previewed and tested independently.
- Design and validate layouts for phone screen sizes.

### Feature Screen Structure

- Organize each feature's UI code using this folder structure, preserving the names and casing:

  ```text
  presentables/
      components/
      ExampleScreen.kt
  viewModels/
  navigation/
  ```

- Keep the feature's route and screen composables in `presentables/ExampleScreen.kt`, extracted UI components in `presentables/components/`, ViewModels and their state/event types in `viewModels/`, and navigation definitions in `navigation/`. Replace `Example` with the feature's name.
- Use an internal `<Feature>Screen` composable as the integration boundary for the feature. Obtain the ViewModel with `hiltViewModel()` and keep navigation wiring here.
- Collect ViewModel state and events in the route with `collectAsStateWithLifecycle()`.
- Have the route call a separate `<Feature>Screen` composable with plain state and action callbacks. Screens and their reusable children must not depend on a ViewModel or `NavController`.
- Wire callbacks to ViewModel methods or navigation actions in the route.
- Handle ViewModel events in the route using `LaunchedEffect(event)`. Handle each non-null event, then call `consumeEvent()` after handling it.
- Keep side effects such as snackbars, toasts, and navigation after a successful operation in the route. Generally coordinate sheets, dialogs, and popups there too, passing state and callbacks into their presentation components.
- When callback parameters become numerous, optionally group them in a `<Feature>Actions` data class. This is a convenience, not a requirement; no-op callbacks may be used for previews.
- Render distinct loading, success, and error states explicitly when the screen models them. Extract separate state-specific composables when that improves readability or reuse.
- Keep screen and helper visibility as narrow as practical while allowing focused component tests.
- Add previews using the app's theme and representative states, including loading and error when the screen models them. Supply state and callbacks directly in previews and component tests without creating a ViewModel or navigation controller.
- Reserve full AndroidTests for comprehensive flows that exercise route integration or navigation across the app; validate individual screens and components independently.

### Feature Navigation Structure

- Keep each feature's navigation definitions together in a dedicated navigation file.
- Define internal constants for the feature route and navigation argument keys, such as `ExampleScreen` and `ExampleIdArg`. Reuse argument keys when reading from `SavedStateHandle`.
- Expose an internal `NavController.navigateTo<Feature>(...)` extension that accepts the feature's navigation arguments and optional `NavOptions`. Keep route construction inside this helper instead of repeating route strings at call sites.
- Encode string arguments appropriately when constructing routes so values containing reserved URI characters do not alter the route structure.
- Register the destination through an internal `NavGraphBuilder.<feature>Screen(...)` extension. Declare its route pattern and arguments explicitly with `navArgument` and the appropriate `NavType`.
- Have the destination invoke the feature's route composable, supplying navigation dependencies or callbacks as required by that route's signature.
- Assemble feature destinations in the app's navigation graph. Keep destination registration and route construction separate from screen rendering.

## Networking

- Use Retrofit for network requests.
- Use OkHttp as Retrofit's HTTP client and for shared HTTP configuration, including interceptors and timeouts.
- Keep Retrofit services and network models in the data layer, behind repositories.
- Map network results and failures into types suitable for callers. Do not expose Retrofit-specific details to the UI.

## Database

- Use Room for local persistence and as the source of truth for repository data.
- The API fills the database: repositories fetch remote data and write it into Room, and expose database-backed data to callers. Do not use API responses as a competing source of UI data.
- Keep entities, DAOs, and database access in the data layer, behind repositories.
- Let repositories coordinate local and remote data when both are needed. Use usecases for broader coordination as described above.

## Testing

### Non-UI Tests

- Use AssertK for assertions in non-UI tests.
- Use Turbine to test coroutine Flow emissions and completion, alongside coroutine test utilities for controlling execution.
- Test ViewModels, repositories, use cases, and meaningful data transformations independently where practical.
- Keep tests deterministic and isolate external dependencies. Prefer fakes over MockK mocks; use mocks only when a fake would be impractical.

### Individual UI Components

- Test UI components individually with focused Compose component tests.
- Supply component state and callbacks directly. Validate rendering, user interactions, and relevant accessibility semantics without launching a complete app flow.
- Keep component tests separate from full application AndroidTests. Prefer a local Compose test environment where it supports the required behavior.

### Comprehensive AndroidTests

- Reserve full AndroidTests for larger, comprehensive flows that exercise integration across screens or app layers.
- Do not add full AndroidTests solely to validate an individual component or an isolated rule. Cover those behaviors with focused component or non-UI tests.
