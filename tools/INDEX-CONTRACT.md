# Library index JSON contract

Owner: the library-index job (`tools/build-library-index.mjs`, `data/library/LibraryIndex.kt`).
Published at `docs/library/index.json`; a tiny `docs/library/version.json` carries `{v, builtAt, counts, rawCounts}`.

Anyone adding a screen that reads library structure must read it from this index (via `LibraryIndexStore`),
never from Firestore on the browsing path.

## Shape

```json
{
  "v": 128374650291,
  "builtAt": 1765000000000,
  "counts": { "chapters": 12, "subjects": 92, "parcours": 4, "pdfs": 930 },
  "chapters": [ { "id": "…", "section": "private", "name": "الفصل 1", "order": 0 } ],
  "subjects": [
    {
      "id": "…",
      "name": "القانون المدني",
      "section": "private",
      "chapterId": "…",
      "icon": "",
      "order": 3,
      "parcoursIds": ["…"]
    }
  ],
  "parcours": [
    {
      "id": "…",
      "name": "الوحدة 1",
      "section": "private",
      "chapterId": "…",
      "orderIndex": 0,
      "lang": "ar",
      "active": true
    }
  ],
  "pdfs": { "<subjectId>": [ { "id": "…", "title": "…", "url": "https://…", "cover": "", "desc": "", "kb": 1234, "new": false, "at": 1764000000000, "link": false } ] }
}
```

Rules the app relies on:

- `v` is a content hash. It changes only when something in the content changed, so the app re-downloads
  only then (it checks `version.json` at most once every 24 hours, in the background).
- Missing or empty arrays are normal: an index built before `parcours` existed has no `parcours` key and
  subjects with no `parcoursIds`. Treat a missing array as empty; never fail the parse.
- Inactive chapters/subjects and hidden PDFs are dropped at build time and never appear.
- `parcours` keeps every entry including `active: false`; the app filters. `parcoursIds` is always an array
  of strings, empty when the subject belongs to no parcours.
- Ordering in the JSON is already by `orderIndex` (chapters, subjects, parcours); PDF lists keep document
  order, which is what the app showed before.
- Field naming is deliberately mixed: existing keys use short names (`order`, `icon`, `kb`), the parcours
  block uses the names agreed with the parcours job (`orderIndex`, `chapterId`, `lang`, `active`).

## Kotlin accessors (`data/library/LibraryIndex.kt`)

```kotlin
val index: LibraryIndex = LibraryIndexStore.getOrFetch(context) ?: return // null only when nothing is cached

index.chaptersForSection(section)                       // List<IndexChapter>, active, sorted
index.subjectsForChapter(chapterId, section)            // List<IndexSubject>, sorted
index.pdfsForSubject(subjectId)                         // List<PdfDocument>
index.pdfsForSections(listOf("master","phd","general")) // research route
index.parcoursForChapter(chapterId)                     // List<IndexParcours>, active only, sorted by order
index.subjectsForParcours(parcoursId)                   // List<IndexSubject> in that parcours
index.subjectsWithoutParcours(chapterId, section)       // «وحدات أخرى» bucket
```

`IndexSubject.parcoursIds` is exposed directly when a screen needs to test membership itself.

## Freshness

The builder runs every 10 minutes: it compares document counts (count aggregation, ~3 reads) and rebuilds
only when a count changed, plus a full rebuild every 6 hours for edits that do not change counts
(title, link, hide, delete). An admin save therefore reaches the published index within minutes; the app
picks it up on its next 24h check.
