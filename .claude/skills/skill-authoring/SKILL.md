---
name: skill-authoring
description: How to write new skills in the skills folder — frontmatter, metadata.txt, self-containedness, concise style. Load before creating a skill or editing another skill's frontmatter/structure/text.
---

# How to write skills

A skill is a `skills/<name>/` folder with `SKILL.md` (frontmatter + body), a
`metadata.txt` next to it, and optionally files alongside it (code templates,
configs — finished artifacts, not descriptions of them).

## Frontmatter

```yaml
---
name: kebab-case-slug
description: What the skill covers + when to load it (triggers). 1-2 sentences.
---
```

- `name` — kebab-case, literally = the folder name. When renaming a skill,
  change both places in one pass.
- `description` — the only thing visible before the body loads. Must name
  both "what" and "when to load" (task, keywords), not just the topic.
- Only `name` and `description` — that's the only part actually loaded as
  the skill. Bookkeeping fields (id/author/updated) don't go here: they live
  in the sibling `metadata.txt`, so they don't take up space in `SKILL.md`
  itself.

## metadata.txt

A plain text file next to `SKILL.md`, one field per line:

```
id: <UUID>
author: <email of the last editor>
updated: <YYYY-MM-DD HH:MM>
```

- `id` — the skill's UUID. Generated once when the file is created and never
  changes afterward, even on later edits.
- `author` — email of the last editor.
- `updated` — date and time of the last substantive edit, in
  `YYYY-MM-DD HH:MM` format. A skill can be copied without its git history,
  so freshness must be visible from the file itself. Update it on meaningful
  edits, not on typo fixes.

## Self-containedness

A skill is self-contained: it works if only it is copied — into another
project or in isolation from the rest of the repo's skills. Don't reference
other skills as a required condition for it to work.

## Body style: concise and precise

- Direct instructions and facts, no filler ("it's worth noting", "you should
  consider").
- Short sentences. One idea per sentence, not the same idea restated.
- Lists and tables instead of long paragraphs wherever that doesn't lose
  meaning.
- Specifics instead of vague words: not "use an appropriate format", but the
  exact format/command/structure.
- No "and so on", "and similar cases" — either list every case or don't
  mention it.
- The body doesn't repeat `description` — it adds what didn't fit in 1-2
  sentences.
- Avoid examples as much as possible: state the rule as a rule, not as a
  "for example..." illustration or a right/wrong comparison. Include one
  only where its absence would significantly degrade the generated skill's
  quality — typically a literal, exact format/command/structure (a config
  block, a call to copy verbatim) that prose alone can't state unambiguously.
  Naming, conceptual, and judgment-based rules stay prose-only.

## Supporting files

If a skill needs to hand over a finished artifact (a base class, a config, a
structure template) — the file goes next to `SKILL.md`, not described in
text.

## Checklist before publishing

1. The folder and `name` match.
2. `description` contains both "what" and "when to load".
3. `metadata.txt` has `id`, `author`, `updated` filled in.
4. The file works without opening other skills.
5. The body has been checked against the "Body style" points — no filler
   phrases, no repetition, no vague words without specifics, no example or
   comparison left in that isn't a genuinely necessary literal
   format/command/structure.
6. Supporting files (if any) sit next to `SKILL.md`.
