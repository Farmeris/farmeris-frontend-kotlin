# Kotlin Mobile Project Structure Rules

## Goal
Build a sustainable Kotlin mobile codebase with Rust-like discipline:
- feature-first structure
- strict module boundaries
- clear ownership
- routing/wiring separated from implementation

## 1. Structure Principles
- Organize by feature/domain, not by technical layer globally.
- Keep each feature self-contained.
- Keep wiring files thin and dedicated to registration/navigation/DI only.
- Prefer explicit dependencies over hidden coupling.
- Avoid shared mutable global state.

## 2. Top-Level Module Layout
Use Gradle modules, not one giant `app` module.

```text
:app
:core:common
:core:ui
:core:designsystem
:core:network
:core:storage
:core:navigation
:core:testing

:feature:auth
:feature:products
:feature:user-profile
:feature:app-settings
:feature:location
```

Optional:

```text
:build-logic
:benchmark
```

## 3. Dependency Direction Rules
- `:app` may depend on all `:feature:*` and `:core:*` modules.
- `:feature:*` modules may depend only on `:core:*` modules.
- Features must not depend directly on other feature internals.
- If cross-feature access is needed, expose a small `api` package or dedicated interface module.
- No cyclic module dependencies.

## 4. Feature Module Internal Layout
Each feature module follows the same internal structure.

```text
feature/<name>/src/main/kotlin/.../<feature>/
  api/
  model/
  ui/
    screen/
    components/
    state/
  navigation/
  di/
  data/
    remote/
    local/
```

Rules:
- `navigation/` is routing-only.
- `di/` is binding/wiring-only.
- UI package is isolated from transport/storage DTOs.
- `model/` holds feature-owned types used across the module.

## 5. Core Module Ownership
- `core:common`: shared primitives, result wrappers, constants, extensions.
- `core:network`: HTTP client setup, interceptors, auth token plumbing, API base config.
- `core:storage`: local persistence setup and common storage abstractions.
- `core:ui`: reusable non-themed UI primitives.
- `core:designsystem`: theme, typography, components, spacing tokens.
- `core:navigation`: shared navigation contracts/types.
- `core:testing`: test fixtures, fakes, helpers, test rules.

Do not put feature-specific code in core modules.

## 6. Package Visibility Rules
- Keep implementation packages internal to module.
- Expose only intentional public API.
- Do not import from another module's internal package path.
- Avoid wildcard exports and wildcard imports.

## 7. Naming Rules
- Module names are clear nouns: `feature:products`, not abbreviations.
- Files are explicit: `ProductsRoute.kt`, `ProductsScreen.kt`, `ProductsRepository.kt`.
- Types are nouns, functions are verbs.
- Avoid generic names like `Utils.kt`, `Helper.kt`, `Manager.kt` without domain prefix.

## 8. Wiring File Rules
Files responsible for wiring only:
- `navigation/*Route.kt`
- `di/*Module.kt`
- application startup composition in `:app`

Wiring files must not become implementation containers.

## 9. API Contract Placement
- Keep backend contract definitions within owning feature module.
- Keep request/response transport models in `data/remote`.
- Map transport models at feature boundary before UI usage.
- Do not share raw transport models directly with UI components.

## 10. Testing Structure Rules
- Mirror production package layout in tests.
- Keep tests inside each owning module.
- Use:
  - `src/test` for JVM/unit tests
  - `src/androidTest` for instrumentation/UI integration tests
- Put shared test tools only in `:core:testing`.

## 11. Build and Dependency Governance
- Use `libs.versions.toml` as single source of dependency versions.
- Use convention plugins in `:build-logic` for common Android/Kotlin config.
- Keep module `build.gradle.kts` files minimal and consistent.
- Do not duplicate plugin/dependency declarations across modules when convention plugins can own them.

## 12. Forbidden Patterns
- One giant `app` module containing all features.
- Cross-feature deep imports into internal packages.
- Shared mutable singleton state used as global data bus.
- Catch-all `common/utils` module holding unrelated feature code.
- Mixing navigation, DI, UI, networking, and storage in one file.

## 13. Growth Rule
- Every new backend domain should map to a dedicated mobile feature module.
- Preserve the same structure template for all new features.
- Refactor early when a module starts becoming a dumping ground.
