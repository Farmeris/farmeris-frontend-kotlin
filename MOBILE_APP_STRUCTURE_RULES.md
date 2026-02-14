# Kotlin Mobile Project Structure Rules

## Goal
Build a sustainable Kotlin mobile codebase with Rust-like discipline:
- domain-first structure
- strict module boundaries
- clear ownership
- routing/wiring separated from implementation

## 1. Structure Principles
- Organize by domain, not by technical layer globally.
- Keep each domain self-contained.
- Keep wiring files thin and dedicated to registration/navigation/DI only.
- Prefer explicit dependencies over hidden coupling.
- Avoid shared mutable global state.
- Every directory must have a clear ownership reason. If you cannot justify it, remove it.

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

:auth
:products
:user-profile
:app-settings
:location
```

Optional:

```text
:build-logic
:benchmark
```

## 3. Dependency Direction Rules
- `:app` may depend on all domain modules and all `:core:*` modules.
- Domain modules may depend only on `:core:*` modules.
- Domains must not depend directly on other domain internals.
- If cross-domain access is needed, expose a small `api` package or dedicated interface module.
- No cyclic module dependencies.

## 4. Domain Module Internal Layout
Each domain module follows the same internal structure.

```text
<domain>/src/main/kotlin/.../<domain>/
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
- Use `src/main/kotlin` for Kotlin code (not `src/main/java`).
- Never create a parent directory or module named `feature`.
- `navigation/` is routing-only.
- `di/` is binding/wiring-only.
- UI package is isolated from transport/storage DTOs.
- `model/` holds domain-owned types used across the module.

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
- Module names are clear nouns: `:products`, not abbreviations.
- Base package should be stable and concise (e.g. `com.farmeris.mobile`), without redundant repetition.
- Files are explicit: `ProductsRoute.kt`, `ProductsScreen.kt`, `ProductsRepository.kt`.
- Types are nouns, functions are verbs.
- Avoid generic names like `Utils.kt`, `Helper.kt`, `Manager.kt` without domain prefix.
- Avoid umbrella folder names that add no ownership value (`feature`, `misc`, `stuff`, `temp`).

## 8. Wiring File Rules
Files responsible for wiring only:
- `navigation/*Route.kt`
- `di/*Module.kt`
- application startup composition in `:app`

Wiring files must not become implementation containers.

## 9. API Contract Placement
- Keep backend contract definitions within owning domain module.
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
- Any directory/module named `feature`.
- Cross-domain deep imports into internal packages.
- Shared mutable singleton state used as global data bus.
- Catch-all `common/utils` module holding unrelated feature code.
- Mixing navigation, DI, UI, networking, and storage in one file.
- Creating files/folders "just in case".

## 13. Growth Rule
- Every new backend domain should map to a dedicated mobile domain module.
- Preserve the same structure template for all domains.
- Refactor early when a module starts becoming a dumping ground.

## 14. Library Standards Rule
- Use well-established, actively maintained libraries by default; avoid niche or abandoned dependencies.
- Prefer official AndroidX/Jetpack solutions first when they cover the use case.
- Do not build custom infrastructure when a standard library already solves it reliably.
- Every dependency must have a clear ownership reason and ongoing maintenance signal (recent releases, active issue triage, broad adoption).
