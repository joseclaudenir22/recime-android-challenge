# ReciMe — Android Coding Challenge

A native Android app (Kotlin + Jetpack Compose) to browse and search cooking recipes. Data comes from a local JSON file served through a mocked HTTP layer, so the app is built as if it talked to a real API.

<p align="center"><img src="docs/screenshots/demo.gif" width="280" alt="Demo: Home, search for mushroom, include beef, open Beef Bourguignon, swipe back"></p>

## Highlights

- **A real API contract, not a file reader:** the JSON is served by a tiny in-process backend (OkHttp interceptor) with search, detail and ingredient endpoints, latency, `404`s and simulated failures.
- **Search that behaves like production:** debounced, every filter from the brief, and stale requests cancelled all the way down to OkHttp.
- **Every state designed:** loading skeletons, empty states with a way out, typed errors with retry.
- **Tested and checked on every push:** 38 unit tests, Compose UI tests, detekt and ktlint in GitHub Actions.
- **Phones, tablets and TalkBack:** adaptive grid, capped content width, headings and labels, verified at 200% font scale.

| Home | Search | Ingredients | Results | Detail |
|---|---|---|---|---|
| ![Home](docs/screenshots/home.png) | ![Search](docs/screenshots/search-idle.png) | ![Ingredients](docs/screenshots/ingredients-sheet.png) | ![Results](docs/screenshots/search-filtered.png) | ![Detail](docs/screenshots/detail.png) |

| Tablet: Home | Tablet: Detail |
|---|---|
| ![Tablet home](docs/screenshots/tablet-home.png) | ![Tablet detail](docs/screenshots/tablet-detail.png) |

## Setup

**Just want to try it?** Download `app-release.apk` from the [latest release](../../releases/latest) and install it on any device running Android 8.0+. It is an R8-optimized release build signed with the debug key, so it scrolls like production but is not meant for the Play Store.

Requirements: Android Studio (latest stable) and Android SDK 37. Gradle runs on JDK 21, which it downloads by itself through the daemon toolchain (`gradle/gradle-daemon-jvm.properties`).

```bash
./gradlew assembleDebug          # build
./gradlew testDebugUnitTest      # unit tests
./gradlew connectedDebugAndroidTest  # UI tests (needs an emulator or device)
./gradlew detekt ktlintCheck     # static analysis
```

Cut a release (builds the APK in CI and publishes it on the repo's Releases page):

```bash
git tag v1.0.1 && git push origin v1.0.1
```

Simulate an unreliable network (debug builds only):

```bash
./gradlew installDebug -Precime.mockFailureRate=0.3
```

## Features

- **Home:** recipe grid and a search field.
- **Search:** debounced text search over title, description **and instructions**, plus every filter from the brief:
  - Vegetarian
  - Servings (Any, 2+, 4+, 6+)
  - Ingredients: one sheet, each row has Include and Exclude, picked from a list served by the API (`GET /ingredients`)
- **Detail:** hero image, author, rating, saves, diet badges, stat chips (servings, ingredients, steps), the ingredient list and numbered instructions.
- **Phones and tablets:** adaptive grid (2 columns on phones, more on tablets) with square images; Detail and Search content capped and centered on wide screens.
- **Navigation:** screens slide in and out, and the predictive back gesture scrubs the same slide, so button back, the toolbar arrow and the gesture look the same.
- **States everywhere:** loading skeletons, empty states (with "Clear filters" when filters hide everything), typed errors with retry when retrying can help.

## Accessibility

- Screen and section titles are marked as headings, so TalkBack users can jump between them.
- Clickable icons (back, clear search) have labels; decorative icons have `contentDescription = null` so TalkBack skips them.
- Include/Exclude chips in the ingredient sheet read the ingredient name ("Include Egg") along with the selected state.
- A recipe card reads as one item: the clickable card merges its children, and the rating badge uses `clearAndSetSemantics` to read "Rated 4.8 out of 5" instead of "star 4.8".
- Checked at 200% font scale: Home, Search and Detail reflow without overlap. The ingredient row uses a `FlowRow`, so the Include/Exclude chips wrap below the name instead of cutting it. Known gap: long card titles break mid-word in the 2-column grid on phones.

## Architecture

```
app/src/main/java/.../
├── core/
│   ├── domain/        Recipe, RecipeSearchQuery, RecipeRepository, DomainResult, NetworkError
│   ├── data/          Retrofit RecipeApi, DTOs + mappers, RemoteRecipeRepository, Hilt modules
│   │   └── remote/mock/   MockRecipeInterceptor + RecipeFilter (the fake backend)
│   ├── designsystem/  theme tokens + stateless components (RecipeCard, EmptyState, ErrorState…)
│   └── ui/            Compose code shared by features that knows domain types (RecipeGrid, error copy)
├── feature/
│   ├── home/ui/       HomeScreen, HomeViewModel, HomeUiState, HomeIntent
│   ├── search/ui/     SearchScreen, SearchFilters (tiles + sheets), SearchViewModel, SearchUiState, SearchIntent
│   └── detail/ui/     DetailScreen, DetailViewModel, DetailUiState, DetailIntent
└── navigation/        type-safe routes + ReciMeNavHost
```

```mermaid
flowchart LR
    subgraph UI["UI layer"]
        direction TB
        Home["HomeScreen<br/>HomeViewModel"]
        Search["SearchScreen<br/>SearchViewModel"]
        Detail["DetailScreen<br/>DetailViewModel"]
    end

    subgraph Domain["Domain layer"]
        direction TB
        Model["Recipe<br/>RecipeSearchQuery"]
        RepoI["RecipeRepository<br/>(interface)"]
    end

    subgraph Data["Data layer"]
        direction TB
        Repo["RemoteRecipeRepository"]
        Api["RecipeApi (Retrofit)"]
        Mock["MockRecipeInterceptor<br/>reads recipes.json"]
        Repo --> Api --> Mock
    end

    UI --> Domain
    Domain ~~~ Data
    Data --> Domain
```

Arrows show dependencies: both UI and Data point to Domain, and Domain depends on nothing: `RemoteRecipeRepository` implements the `RecipeRepository` interface (dependency inversion), so ViewModels never see Retrofit.

- **UDF / light MVI:** each screen has one immutable `UiState` and a sealed `Intent`. Screens are split into a stateful entry point (collects state) and a stateless `…Content` (rendered by Previews).
- **Search pipeline:** `query → debounce(300 ms) → distinctUntilChanged → flatMapLatest(search) → stateIn`. `flatMapLatest` cancels stale requests all the way down to OkHttp; retry joins the pipeline with `merge`.
- **Errors:** the repository maps exceptions to a sealed `NetworkError` inside `DomainResult`; no raw exception reaches the UI. `CancellationException` is always rethrown.
- **DI:** Hilt with constructor injection, so tests build classes directly with fakes.
- **Navigation:** Navigation Compose with `@Serializable` routes; screens receive lambdas, never the `NavController`. `navigation/` sits next to `core/` and `feature/`, not inside `core`, because it imports every feature: `core` must never depend on a feature. In a multi-module setup it would live in `:app`.
- **Process death:** the search text is kept in `SavedStateHandle`, so it survives process death and the pipeline searches again; results are not saved because they derive from the query.

## Mock backend

The brief asks for a local JSON file. I went one step further and served that file through a tiny in-process backend, so the app is built against a real HTTP contract instead of a file reader:

| Endpoint | What it does |
|---|---|
| `GET /recipes?q=&vegetarian=&minServings=&include=&exclude=` | Search; every filter is optional |
| `GET /recipes/{id}` | One recipe, `404` if it doesn't exist |
| `GET /ingredients` | Popular ingredients offered in the filter sheet |

- It lives in an OkHttp `MockRecipeInterceptor`, so Retrofit, kotlinx.serialization, status codes and cancellation run exactly as they would in production. Unknown routes return `404`.
- Filtering (`RecipeFilter`) runs on the "server", like a real search API; the app never filters locally.
- Every request has simulated latency, and an optional failure rate (`-Precime.mockFailureRate=0.3`) returns a `500` or drops the connection, so loading, error and retry states can be exercised by hand.
- Going live means removing one interceptor and pointing the base URL at the real API. Nothing above the data layer changes.
- Tradeoff: more code than reading a JSON file, but it's the honest way to show loading, errors and cancellation.

## Key design decisions

The main choices and why:

| Decision | Why |
|---|---|
| Single `search(query)` endpoint; Home calls it with an empty query | Matches "search endpoint with optional query filters" and a REST `GET /recipes?q=&vegetarian=…` |
| Retrofit + OkHttp interceptor as the mock backend | Real HTTP stack end to end: serialization, status codes, latency and cancellation behave like production |
| Three screens (Home, dedicated Search, Detail) | Keeps browse and search state separate, mirrors the ReciMe app |
| Search state = `query` + sealed `status` (`Idle / Loading / Success / Empty / Error`) | `Idle` ≠ `Empty`, and impossible states (loading + error) can't be represented |
| One ingredient sheet, Include / Exclude per row, applied on "Show results" | Both actions visible without a hidden gesture, no request per tap, and an ingredient is never both included and excluded |
| Instructions are always part of text search | A switch for it is a setting users would not find; the brief asks for instruction search, not a toggle |
| Packages by feature inside one Gradle module | Feature boundaries visible with zero build overhead; each package can become a module later |
| No use-case layer | ViewModels call the repository directly; use cases would only delegate today |
| Light theme only | Scope for the deadline; colors are centralized tokens |

## Assumptions

- **Servings filter** means "at least N servings" (`servings >= n`).
- **Include ingredients** is AND (all must be present); **exclude** wins over include; an ingredient can't be in both lists.
- **Ingredient matching** is case-insensitive whole-word on the ingredient name: "egg" matches "egg noodles", not "eggplant".
- **Instruction content search** is always on: the search text matches title, description and cooking steps.
- **Clearing the search** with no filter active returns to the initial screen without a request.
- **Unknown dietary values** from the API (e.g. `"keto"`) are kept as `Unknown` and never break parsing.

## Tradeoffs

- Navigation args are read from `SavedStateHandle` by key instead of `toRoute()`, so ViewModel tests stay plain JUnit (no Robolectric).
- Single module over multi-module: proportional to three screens.

## Known limitations

- No pagination: the catalog has 24 recipes, so each search returns the full list. With a real catalog I'd use cursor-based pagination with Paging 3 (`PagingSource` over the API, `LazyPagingItems` in the grid) and cache pages in Room.
- Ingredient filters offer only the popular list from `GET /ingredients` (no free-text ingredient), and emoji stand in for ingredient images.
- Only the search text survives process death; active filters are lost (`RecipeSearchQuery` would need to be saved as JSON in `SavedStateHandle`).
- Units are not pluralized ("3 clove"); the API would need to send display units.
- "flax egg" matches an "egg" filter; fixing it needs an ingredient taxonomy from the API.
- No dark theme, no favorites or collections (out of scope for this challenge).

## Testing

Unit tests (JUnit, kotlinx-coroutines-test, Turbine):

- `SearchViewModelTest`: debounce with virtual time, cancellation of a stale search, Idle rule, retry, quick filters, ingredient sheet (apply, dismiss, reopen, include/exclude exclusivity), servings sheet, ingredient list loading and retry, search text restored after process death.
- `HomeViewModelTest`, `DetailViewModelTest`: loading, empty, errors, retry, route id.
- `RemoteRecipeRepositoryTest`: query to API params, error mapping, 404 and cancellation.

Compose UI tests (`app/src/androidTest`, `createComposeRule`) for the main design-system components:

- `RecipeCardTest`: title, vegetarian badge only when vegetarian, click callback.
- `ErrorStateTest`: retry button only when `onRetry` is given, retry callback.
- `EmptyStateTest`: action callback.

Screen-level UI tests (Hilt + navigation) were left out on purpose: the ViewModels already cover the behavior, and the components cover what the user sees.

CI (GitHub Actions, `.github/workflows/ci.yml`) runs detekt, ktlint, unit tests, a debug build and compiles the UI tests on every push to `main` and every pull request. UI tests are not run in CI because they need an emulator; running them there (emulator runner or Firebase Test Lab) is a next step.

CD (`.github/workflows/release.yml`): pushing a `v*` tag builds the R8-optimized release APK and publishes it as a GitHub Release, so the APK linked in Setup comes from the pipeline, not from a laptop. It is signed with the runner's debug key, so installing a newer tag over an older one needs an uninstall first.

## How I'd A/B test this

- **Hypothesis:** filter tiles on the empty Search screen make filters easier to discover than a row of chips.
- **Variants:** A = tiles (current), B = a chips row above the results.
- **Primary metric:** share of searches with at least one filter applied. **Guardrails:** searches that end with a recipe opened, and empty-result rate.
- **Rollout:** a remote-config flag, 50/50 on new users, fixed duration from a pre-computed sample size. Ship B only if the primary metric moves without hurting the guardrails.

## What I'd do next

- Persist filters across process death, not only the search text.
- Pagination with Paging 3 and a Room cache once the catalog grows.
- Favorites, offline-first: Room as the source of truth for saved IDs, combined with API results in the ViewModel.
- Dark theme.
- Servings scaler on Detail.
- Screenshot tests from the existing Previews.
- Tablets: Detail in two columns (ingredients | instructions) on wide screens; list-detail for Search results.
- Release hardening: full R8 (drop the experimental `packageScope`), resource shrinking, a signing config and a release smoke test in CI.
- Fewer grid columns at very large font scales.
- Play Store CD: sign with an upload key from CI secrets, build an AAB and upload it to an internal track.

## Credits

- Fonts: [Nunito](https://fonts.google.com/specimen/Nunito) and [Inter](https://fonts.google.com/specimen/Inter), SIL Open Font License. Bundled in `res/font` as static weights subset to Latin (~290 KB), so text never flashes a fallback font and nothing is downloaded at runtime.
- Recipe photos: [TheMealDB](https://www.themealdb.com/).
