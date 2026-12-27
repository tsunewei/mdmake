# GeneralUtility Utility Specification

## Status

- feature_slug: general-utility
- implementation_status: implemented
- source_file: src/main/java/md/make/utility/GeneralUtility.java
- test_file: src/test/java/md/make/utility/GeneralUtilityTest.java

## Purpose

`GeneralUtility` provides reusable, stateless validation helpers for null values, blank strings, and collections containing null or blank string elements.

This utility belongs under `md.make.utility` and must not contain HTTP, Spring, Service, Controller, I/O, or business transaction logic.

## Public API

### `isNullOrBlank(String value)`

- Returns `true` when `value` is `null`.
- Returns `true` when `value` contains only whitespace, because `String.isBlank()` is used.
- Returns `false` for a nonblank string.
- The original string is not modified.

### `isNullOrEmpty(Collection<?> values)`

- Returns `true` when `values` is `null`.
- Returns `true` when `values` is empty.
- Returns `false` for a collection containing any element, including `null` elements.
- The collection is not modified.

### `hasAnyNullOrBlank(Collection<String> values)`

- Returns `true` when `values` is `null` or empty.
- Returns `true` when at least one collection element is `null` or blank.
- Returns `false` only when `values` is nonempty and every element is nonblank.
- The collection is not modified.

## Implementation Constraints

- The class must remain `final` and expose no instance constructor.
- All public operations must remain stateless and have no side effects.
- Generic collection parameters must avoid unnecessary type restrictions except where a method explicitly requires strings.
- Utility methods should remain deterministic and null-safe.
- Existing utility files are read-only unless explicit authorization is given.

## SOLID Analysis

- **Single Responsibility:** Each public method performs one generic validation concern.
- **Open/Closed:** The methods accept standard JDK types and require no modification for common collection implementations.
- **Liskov Substitution:** Standard `Collection` implementations may be passed through the collection-based APIs and must preserve normal collection semantics.
- **Interface Segregation:** The utility exposes only small, independent static operations; callers do not depend on unrelated methods.
- **Dependency Inversion:** The utility depends only on JDK collection and string APIs, not on application-specific abstractions or infrastructure.

## Integration

`GeneralUtility` may be called from Controllers, Services, Components, or tests for generic validation.

Example:

```java
if (request == null
        || GeneralUtility.isNullOrBlank(request.featureSlug())
        || GeneralUtility.isNullOrBlank(request.title())
        || GeneralUtility.isNullOrBlank(request.description())
        || GeneralUtility.hasAnyNullOrBlank(request.acceptanceCriteria())) {
    // Reject the request with HTTP 400.
}
```

Application-specific validation messages and HTTP status handling must remain outside this utility.

## Test Cases

- `isNullOrBlank(null)` returns `true`.
- `isNullOrBlank("   ")` returns `true`.
- `isNullOrBlank("value")` returns `false`.
- `isNullOrEmpty(null)` returns `true`.
- `isNullOrEmpty(emptyCollection)` returns `true`.
- `isNullOrEmpty(collectionWithElement)` returns `false`.
- `hasAnyNullOrBlank(null)` returns `true`.
- `hasAnyNullOrBlank(emptyCollection)` returns `true`.
- `hasAnyNullOrBlank(collectionWithBlankElement)` returns `true`.
- `hasAnyNullOrBlank(collectionWithOnlyValidElements)` returns `false`.

## Acceptance Criteria

- [ ] GeneralUtility remains stateless and side-effect free.
- [ ] String blank checks treat null and whitespace-only values consistently.
- [ ] Collection checks are null-safe.
- [ ] Collection content checks return `true` for null, empty, or invalid element collections.
- [ ] Valid nonempty collections with no blank string elements return `false`.
- [ ] Controller and service code reuse these helpers instead of duplicating generic null and blank checks.
- [ ] Existing utility behavior is covered by unit tests.
