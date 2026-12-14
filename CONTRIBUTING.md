# Contributing to Hexalon

Thanks for helping out. Hexalon is a small project, so the process is light.

## Where to go

| I want to... | Go to |
| --- | --- |
| Get help or ask a question | [Discord](https://gamingto12.me/discord) |
| Report a bug or suggest a feature | [GitHub issue](https://github.com/gamingto12/Hexalon/issues/new/choose) |
| Report a security problem | See [SECURITY.md](SECURITY.md). Do not open a public issue |
| Send a code change | Pull request, see below |

## Pull requests

1. For anything larger than a small fix, open an issue or ask on Discord first so we agree on the direction.
2. Branch from `main`, keep the change focused, and keep unrelated reformatting out of it.
3. Follow the existing style: Allman braces, no wildcard imports, and Javadoc on public API.
4. Build with `./gradlew clean build` (JDK 25) and try the change on a Paper server.
5. Fill in the pull request template. Be ready to iterate on review comments.

## Ground rules for the public API

Anything in `me.gamingto12.api` is public and other plugins depend on it, so:

- Don't remove or change the signature of an existing method. Deprecate it and add a new one.
- Keep `me.gamingto12.api.minecraft` free of any Discord or Hexalon dependency. It is shaded into other plugins.
- Add an entry to the README when you add API.

## Example modules

The example modules are there to be read and copied. They are **not** held to the rules above: no style requirements, no
tests, and no review process beyond keeping them compiling. Fixes that make an example clearer are always welcome.
