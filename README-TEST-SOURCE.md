# Work Preview 10 reconstructed test source

This private staging commit materializes the 102 Java sources and the manifest described by 6372ed4421acac072e447f29de300abb04a1b3b1. All eleven assembly checkpoints were verified; final Java source manifest SHA-256: bc0d6f39a313a523ddc29dea3c467cc799271cf9fb34d3be55954ff8420a4a35. The assets and res trees are kept intact. No runtime patch besides the existing ordered Work recipe, no APK build, no CI, and no phone verification on this commit.

After the archive and GitHub administration gates, rename develop to test first, then advance test to this commit only by fast-forward and only with no concurrent writes. The original develop tip c242f29f64ade0ac0262d4cfdd737ffd91481ce6 is an ancestor. main is not modified. The release tags and branch archive are separate.

For the reproducible patch-layer host verification consult recovery/preview10-followup-20261215/assemble-turns.sh at this revision. The root legacy build.sh remains an old local-debug builder (old output name and developer signature); never treat its output as the 6372ed4 signed user APK. Do not merge the archival history into test or main. See recovery/preview10-followup-20261215/terminal-fix-review.md for feature audit and outstanding patch candidates.
