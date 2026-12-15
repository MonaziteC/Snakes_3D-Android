# Accepted 13c7806 — reconstructed source checkpoint (no release)

This checkpoint contains 90 Java source files, a SHA-256 manifest and a compile-only script. It was reconstructed against exact accepted APK SHA-256 b9b6a0f6bb09344ae758d919dfb0cc2fc3da6b1e3b4849e6678f2586fba49c0d. It is not the original Git commit.

- Archive SHA-256: `054180f0feab45ffaafa2fc5dc07ce1f8ef7b5f0667582abf53a8773b2c6efa9`.
- Full Java 8 target compile against public Android API 35 passed (154 class files). D8 emitted one DEX, SHA-256 `14c7fbab252c1842cb7b0074ebed35adf415f5e0ed15b2c19a65d333457c6da0`.
- The eleven known JADX unimplemented bodies are replaced. Two complex Scene hot-path methods are accepted-DEX control-flow references: performance and full behavioral equivalence still need verification. Do not ship this checkpoint or label it an upgrade.
- It contains no APK, packaged resources or game assets, signing key, device logs, or external dependencies. The newer experimental patches remain separate; they are not folded into this baseline.
