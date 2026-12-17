---
description: Kotlin and Java coding standards, clean architecture separation, null-safety, and Android lifecycle rules.
---

# Java & Kotlin Coding Rules

These standards apply to all JVM source code in `app/src/main/java/` (whether written in Kotlin or Java).

## 1. Separation of Concerns
- Keep **validation, formatting, and business rules** in pure Kotlin/Java classes (`*Validator`, `*Mapper`, `*UseCase`) with **zero `android.*` framework dependencies** so they run fast in local JVM unit tests.
- Keep `Activity` / `Fragment` focused strictly on ViewBinding, user interaction listeners, rendering UI state, and lifecycle management.

## 2. ViewBinding & Null Safety
- Always use **ViewBinding** (`Activity*Binding`, `Fragment*Binding`); never use `findViewById` or deprecated synthetic imports.
- In Fragments, clear the `_binding = null` reference in `onDestroyView()`.
- Avoid force-unwrapping (`!!` in Kotlin) and unchecked dereferences in Java (`Objects.requireNonNull` or explicit null guards with `@Nullable` / `@NonNull`).

## 3. Immutability & Data Models
- Prefer immutable `data class` (Kotlin) or `final` value classes (Java) for form state and validation results.
- Represent distinct error reasons with typed `enum class` or `sealed interface` rather than raw magic strings so UI layers map them cleanly to `strings.xml`.

## 4. Lifecycle & Concurrency
- Run asynchronous operations in lifecycle-aware scopes (`lifecycleScope`, `viewModelScope` in Kotlin; cancellable `ExecutorService` / `LiveData` in Java) so work is cancelled automatically when the screen is destroyed.
- Never block the main/UI thread with network, disk I/O, or `Thread.sleep`.
- Use `kotlin.time.Duration` (e.g., `800.milliseconds`) rather than legacy `Long` overloads for coroutine `delay`.

## 5. Clean Code & Warnings
- Run `studio_analyze_file` on modified source files and resolve all errors and significant warnings.
- Avoid deprecated Android APIs (e.g., use `onBackPressedDispatcher` instead of overriding deprecated `onBackPressed()`).
- Keep methods concise and single-purpose (`setupEdgeToEdge`, `setupInputListeners`, `renderValidationErrors`, `submitRegistration`).
