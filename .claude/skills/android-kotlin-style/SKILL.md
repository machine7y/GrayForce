---
name: android-kotlin-style
description: Code style, formatting and naming conventions for Android projects in Kotlin — 120-char line limit, file size limits per file type and how to split large files, ktlint/detekt-compatible import order, named arguments and trailing commas, blank-line rules, collection suffixes, UseCase/DataSource suffixes, extensions, delegates instead of lateinit, null-free state, no hardcoded strings, plus resource and drawable naming (svg_/ic_/img_/bg_/sel_/gif_). Use this skill whenever writing, generating, refactoring, splitting or reviewing Kotlin code for Android, and whenever creating or naming any drawable, string, dimen, color or layout resource — apply it even when the user does not explicitly ask about code style.
---

# Android Kotlin Style

## How to apply

- **When writing new code** — follow silently, don't comment on every rule.
- **In review/refactoring** — name the specific violated rule and give the fixed fragment right away.
- **On conflict with the existing style of a file** — consistency within the project wins. Report the conflict and ask: bring the file to the convention, or continue in its current style.
- These rules don't justify a worse architecture: if a rule and common sense disagree, pick common sense and explain why.

---

## Formatting

### Basic parameters

- Maximum line length — **120** characters. This is also the decision point: if a call doesn't fit in 120, it's laid out in a column per the rule below.
- Imports are one list in ASCII alphabetical order by full path, import aliases included. `java.*`, `javax.*`, `kotlin.*` get no separate block. No blank lines between imports. This is the ktlint layout (`ij_kotlin_imports_layout = *` in `.editorconfig`), which *Optimize Imports* in Android Studio follows once that property is set.
- Formatting is enforced by ktlint with `ktlint_code_style = android_studio` and by detekt. Run `./gradlew ktlintFormat` to fix what ktlint can, then `./gradlew ktlintCheck detekt`. When a rule here conflicts with ktlint, ktlint wins.

### Call arguments and declaration parameters

If a call or declaration doesn't fit on one line — each argument goes on its own line, all named, with a trailing comma at the end.

Naming is contagious: if at least one argument is named, all of them are named and the call is laid out in a column.

Exceptions where a name isn't given:
- a trailing lambda — pulled outside the call's parentheses;
- `vararg` arguments;
- the single argument of a one-line call.

### Blank lines

A blank line goes as the first line of a class body and the first line of a `companion object` body.

### Comments

Comment only what can't be derived from the code: non-obvious logic, gotchas, workarounds for specific bugs, the reason "why this way, not the obvious way." Don't restate in words what the code already does.

---

## Naming

### Classes and files

The suffix reflects the architectural role and goes at the end of the name: `UseCase`, `Repository`, `DataSource`, `Mapper`, `ViewModel`, `Adapter`, `Delegate`, `Provider`.

Names use full words, even when that makes them long. Allowed abbreviations: `id`, `url`, `api`, `db`, `ui`, `px`, `dp`, `sp`.

`Manager`, `Helper`, `Utils` aren't roles — they're a sign the responsibility isn't defined. Use them only when a more specific name genuinely can't be found, and flag it in review.

### Collections and streams

The name suffix is the container type (`List`, `Set`, `Map`, `Flow`), not an English plural at the end of the word. Exception — lambda parameters and local variables inside call chains, where the type is obvious from context.

### Delegates

A field initialized on first access goes into a delegate instead of a manual "nullable field + null check."

`by lazy` — for something computed once and independent of the View lifecycle. For fields tied to the Fragment lifecycle, use specialized delegates (`viewBinding`, `viewModels`, `argument`), otherwise you get a View leak after `onDestroyView`.

---

## Code structure

### Reuse

Extract repeated logic: pure transformations go into `extensions`, work with shared state goes into a separate class with a well-defined role.

Extract starting from the second repetition, not "for the future." An extension with a single call site and no chance of a second one only smears logic across the project.

### return

Don't scatter `return` across a function's body. Acceptable scheme: guard conditions on top, the main result at the bottom — no exits from the middle of nested blocks or loops.

If an early exit is needed inside a loop — use `firstOrNull`/`any`/`none` and return the result at the bottom.

### null

Avoid `null` as a routine state. `null` is allowed only for values coming from external APIs and for model fields that are genuinely optional. Instead of nullable fields — non-null types with a default value: an empty collection, an empty string, `false`.

Don't use `!!`. If a value is guaranteed non-null, that's ensured by the type and the delegate, not by exclamation marks.

`lateinit` — only for fields filled in by a DI container (Dagger/Hilt, `@Inject lateinit var`). In every other case — a delegate (`by lazy`, `by viewModels`, `by viewBinding`) or a constructor.

### Hardcoding

Values from this table aren't written inline at the call site:

| What | Where |
|---|---|
| User-facing strings | `strings.xml` |
| URLs and other non-translatable strings | `donottranslate.xml` with `translatable="false"` |
| Paddings, sizes | `dimens.xml` |
| Text sizes | Compose: `Typography` in the theme; Views: `dimens.xml` in `sp` |
| Colors | `colors.xml` / theme |
| Argument, bundle, prefs keys | `const val` in a `companion object` or a keys object |
| Timings, limits, "magic numbers" | `const val` with a descriptive name |

Exception — technical strings that are never shown to the user and are used once.

---

## File size

Count physical lines of the file (`wc -l`): package, imports, comments and blank lines included.

### Limits by file type

| File | Check at | Split at |
|---|---|---|
| UseCase | 100 | 150 |
| Compose UI: composables with their previews | 300 | 500 |
| Test class | 500 | 800 |
| Any other file with logic: ViewModel, Repository, DataSource, Delegate, Fragment, Activity, custom View | 200 | 400 |

- **Check at** — confirm the file has one responsibility. If it has two or more, split it now.
- **Split at** — splitting is required, unless the file is homogeneous or generated.

The limits are tighter than detekt's `LargeClass` (600 lines per class) on purpose: an agent reads whole files into context, and in a long file an edit more often lands on the wrong one of several similar blocks.

### Homogeneous files

A file is homogeneous when all three hold:

1. It is a sequence of entries of one kind: fields, constants, `when` branches, sealed subclasses, annotated declarations (`@GET`, `@Query`, `@Provides`, `@Binds`), migrations.
2. Each entry is self-contained: changing one doesn't require reading the others.
3. Each entry is a single expression or call — however many lines its column layout takes — or a nested `when` whose branches meet the same rule (a state × event table). No `if`, loops, `try` or local variables inside an entry.

A homogeneous file has no line limit while all its entries belong to one scope:

| File | Scope of one file |
|---|---|
| Mapper | one source type to one target type, with their nested types |
| DTO, database entity, network or protobuf model | one external schema |
| State machine, reducer | one flow |
| Sealed hierarchy: events, actions, errors, destinations | one hierarchy |
| Constants, keys, design tokens | one domain |
| `when` lookup table: enum → resource | one enum |
| DI module | one feature or layer |
| Retrofit interface, Room DAO | one backend resource, one table |
| Navigation graph | one graph |
| Database migrations | one database |
| Test fixtures, fake data | one model |

- An entry breaks rule 3 → its body moves into a named private function. Once these functions push the file past 400 lines, they move into a separate class with a role suffix; the table itself stays.
- Entries of different scopes mix → split by scope. Direct subclasses of a sealed type may live in separate files of the same package and module.

A DTO's field count follows the external schema. Domain models and UI state have no such reason: from 15 fields up, group fields that are read or updated together into nested data classes. A flat model stays flat only when no such group exists.

Generated code isn't counted and isn't split by hand: build output and any source produced by a tool, even when it is committed to the repo.

### How to split

Split by responsibility: each new file has one role and a name with its role suffix.

| File over the limit | What moves out |
|---|---|
| ViewModel | business operations → UseCase; domain → UI-state conversion → Mapper; an independent part of the screen state → a Delegate with its own state |
| Repository | each data source → its own DataSource; conversion → Mapper |
| UseCase | each operation → its own UseCase; the original keeps only the orchestration |
| Compose file | each component → its own file in the same package; a preview stays in the file of its composable |
| Test class | each tested behavior → `<Subject><Behavior>Test`; shared setup → factory functions in a fixtures file. If the subject is over its own limit, split the subject first |

Forbidden ways to shrink a file:

- cutting by line count into numbered parts;
- moving a class's private functions into an extensions file only to shorten the class;
- dump files: `*Utils`, `*Helper`, a file holding all extensions of one class.

### When a limit is hit

- **New code** — lay out the files so that none passes its split threshold.
- **Adding to a file past its split threshold, or pushing it past** — put the new code into a new file by responsibility. Don't restructure the existing code without a request: report the file's line count and propose the split.
- **Review** — name the file, its line count, the threshold and the split by responsibility.

---

## Resources

A resource's name describes **the resource itself**, not the screen or feature that uses it. A resource outlives a feature. Exception — strings: group them by screen with a `<screen>_` prefix, because text without screen context isn't reused.

### Drawable name scheme

```
[prefix]_[name](_[param](_[value])?)*
```

- `prefix` — required, determines the resource type;
- `name` — what's depicted, `snake_case`;
- `param` — a modifier of the image, `snake_case`, with an optional `value`.

Prefixes:

| Prefix | Meaning | Format |
|---|---|---|
| `sel_` | state-list / selector | xml |
| `bg_` | container background: shape, layer-list, ripple | xml |
| `svg_` | **any** vector image | xml (`VectorDrawable`) |
| `ic_` | small raster icon | png/webp |
| `img_` | large raster image, a third of the screen or more | png/webp |
| `gif_` | animation | gif |

Order for choosing a prefix:

1. Is it a selector (`<selector>`)? → `sel_`
2. Is it an element's background (shape/layer-list/ripple)? → `bg_`
3. Otherwise the format decides: vector → `svg_`, raster → by size: small icon `ic_`, large image `img_`.

Converting a raster icon to a vector renames it `ic_*` → `svg_*` and changes every `R.drawable.*` reference. Create new icons as vectors.

`ic_` remains only for complex multicolor icons that can't be expressed as a vector and for ready-made assets from third-party SDKs, and requires a set of density folders.

---

## Review checklist

Go through the list before handing off the code:

1. No line longer than 120 characters; imports in one alphabetical list; `ktlintCheck` and `detekt` pass.
2. Multi-line calls — named arguments + trailing comma.
3. No partially named calls.
4. Blank line at the start of a class body and a `companion object`.
5. Collections with a type suffix (`List`/`Set`/`Map`), not an "s".
6. Classes have a correct role suffix; no unjustified `Manager`/`Helper`/`Utils`.
7. No `!!` and no nullable fields where a default value would fit.
8. `lateinit` only under `@Inject`; delegates everywhere else.
9. `return` only at the top (guard) and at the bottom (result).
10. No inline values from the Hardcoding table.
11. Resource names describe the resource, not the feature; drawable prefix chosen by the `sel_`/`bg_` → format rule.
12. Comments explain "why," not restate "what."
13. No file past its split threshold, except homogeneous and generated ones; a file past its check threshold has one responsibility.
