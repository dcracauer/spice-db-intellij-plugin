# Build & Run

- `./gradlew build` — full build (generates lexer/parser, compiles, packages)
- `./gradlew runIde` — launch sandbox IntelliJ to test the plugin manually
- `./gradlew generateLexer` — regenerate `_SpiceDbLexer.java` from `grammars/SpiceDb.flex`
- `./gradlew generateParser` — regenerate parser + PSI classes from `grammars/SpiceDb.bnf`

# Code Generation

- NEVER edit files under `src/main/gen/` — they are generated and will be overwritten
- To change tokenization: edit `grammars/SpiceDb.flex`, then `./gradlew generateLexer`
- To change grammar/PSI: edit `grammars/SpiceDb.bnf`, then `./gradlew generateParser`
- `compileKotlin` depends on both generate tasks, so `./gradlew build` handles regeneration automatically

# Important Gotchas

- The lexer only accepts **lowercase identifiers**: `[a-z_][a-z0-9_]*`. No uppercase. This is intentional for SpiceDB syntax.
- The completion contributor sets `dummyIdentifier = "zzzplaceholder"` in `beforeCompletion()`. This MUST stay lowercase or completion breaks (IntelliJ's default `IntellijIdeaRulezzz` has uppercase which the lexer rejects as BAD_CHARACTER).
- Caveat bodies are parsed as opaque token sequences — there is no CEL parser. Don't try to add grammar rules for CEL expressions inside caveats.

# Architecture

- Requires IntelliJ Ultimate (`com.intellij.modules.ultimate`) for LSP support
- LSP validation runs via `spicedb lsp` binary. Path is configurable in Settings > Tools > SpiceDB (defaults to `"spicedb"` on PATH)
- All extension points are registered in `src/main/resources/META-INF/plugin.xml` — new features need registration there
- Semantic highlighting (type names, relation names, permission names) is done by the Annotator, not the lexer — the lexer can't distinguish context

# SpiceDB Schema Reference

- Authoritative grammar: https://github.com/authzed/tree-sitter-spicedb
- Schema docs: https://authzed.com/docs/spicedb/concepts/schema
- LSP docs: https://authzed.com/blog/launching-2-new-developer-tools-lsp-and-vs-code-extension

# Verification

After making changes, always run `./gradlew build` to confirm compilation. Use `./gradlew runIde` to open a sandbox IDE and test with a `.zed` file.
