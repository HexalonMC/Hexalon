# Releasing Hexalon

This guide covers release signing and publishing. Releases are created from version tags; ordinary commits
are built by `build.yml` for testing but are not published.

## One-time signing key setup

1. Run `java tools/UpdateKeys.java keygen` to generate a public and private key.
2. Put the **public** key in `src/main/resources/update-public-key.txt` and commit it. The public key is
   intended to be public.
3. Add the **private** key as the repository secret `UPDATE_SIGNING_KEY` and never commit it.
4. Configure `WEBSITE_PUBLISH_TOKEN` as a repository secret with push access to the website repository.

## Publish a release

Create and push a version tag from `main`, for example:

```sh
git tag v1.3.0
git push origin v1.3.0
```

`release.yml` checks that the tag uses the `vX.Y.Z` format and points to `main`, runs tests, builds and signs
the jar, creates a GitHub Release, and publishes the jar, signature, version file, and `hexalon-api` Maven
artifact to the website's Maven repository. Publishing only proceeds if the version is newer than the one
already on the site.

The updater accepts a downloaded jar only when its `Hexalon.jar.sig` signature verifies against the public
key bundled in the plugin and the jar's `paper-plugin.yml` version matches the advertised version. Downloaded
updates are placed in `plugins/update/` and take effect on the next restart.
