# Project instructions

## Scope and compatibility

- Use Java 25 and the existing Gradle build; do not add build tools or dependencies without a concrete need.
- Keep implementation code under `me.gamingto12.hexalon` and consumer-facing contracts under `me.gamingto12.api`.
- Keep Discord, bridge, Minecraft, configuration, account-linking, and update responsibilities in their existing feature packages.
- Treat published API artifacts as compatibility-sensitive. Prefer additive changes. If replacing a public API member, add the replacement and deprecate the old member; preserve it until an explicitly planned breaking release.
- Keep `me.gamingto12.api.minecraft` independent of Discord and Hexalon implementation classes because consumers may shade and relocate it.
- Preserve existing configuration keys, permission names, command behavior, and user-visible behavior unless the task explicitly requires a change.
- Make the smallest change that fully addresses the request. Avoid unrelated refactors, broad reformatting, speculative API additions, and unnecessary abstractions.

## Code style

- Follow the surrounding code style: four-space indentation, Allman braces, and no wildcard imports.
- Keep imports explicit and grouped consistently with nearby files. Use descriptive names; avoid unexplained abbreviations.
- Match established Java conventions: `UpperCamelCase` for types, `lowerCamelCase` for methods and fields, and uppercase names for constants.
- Keep methods focused and make lifecycle, threading, ownership, and error behavior clear.
- Add comments only when they clarify non-obvious intent or constraints. Do not narrate straightforward code.
- Add Javadoc to public API types and members, including threading, nullability, lifecycle, and compatibility details where relevant.
- Surface failures using the project's normal exceptions or logging. Do not silently swallow errors, return success-shaped fallbacks, or add broad catches without a clear recovery action.

## Sensitive files and approval

- Treat `LICENSE`, `README.md`, `CONTRIBUTING.md`, and `SECURITY.md` as protected project-owner files. Never edit, rename, delete, regenerate, reformat, or change their line endings unless the user explicitly requests a change to that specific file in the current task.
- A general request to clean up, reorganize, document, or improve the project does not authorize changes to protected files. If a necessary change is unclear or its scope is broader than requested, leave the file untouched and ask first.
- Preserve `LICENSE` verbatim. Do not change the license text, year, copyright holder, headers, or add/remove licensing notices without explicit user direction.
- Treat `.github/workflows/**`, `.github/CODEOWNERS`, release/versioning configuration, and update-signing code or keys as protected operational files. Do not alter them unless the user explicitly requests that specific change; preserve release, permission, and signing behavior otherwise.
- Documentation and policy changes are intentional product changes, not incidental cleanup. Edit only the documentation explicitly in scope and leave other docs untouched.
- Never expose secrets in logs or chat, or commit tokens, private keys, or other credentials. The public update-verification key is not secret, but only change it as part of an explicitly requested key rotation.

## Validation

- Add focused tests for behavior changes, preferably beside existing tests.
- Run `./gradlew test` for Java changes. Run the relevant packaging task when build scripts, plugin metadata, or packaging behavior changes.
- Run `git diff --check` and inspect the final diff. Do not include generated build output or unrelated worktree changes.
