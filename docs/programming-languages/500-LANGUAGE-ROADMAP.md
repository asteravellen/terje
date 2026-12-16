# TERJE — 500-language ecosystem target

> **Status: roadmap inventory, not an availability claim.** Listing a language, dialect, markup syntax, query language, or domain-specific language here does not mean its compiler, interpreter, SDK, debugger, or package is currently shipped in TERJE. Every entry must pass packaging, Android ABI, license, security, and device-validation gates before it can be marked supported.

TERJE targets a broad language ecosystem through its Linux userland, package manager, managed runtimes, cross-compilers, and specialized toolchains. The catalog separates language coverage from what can execute natively on the Android host.

## Support states

- **Available** — installable from a configured repository and verified on a supported device.
- **Buildable** — toolchain can be built or packaged for the target Linux userland, but is not yet verified as a shipped TERJE package.
- **Cross-compile** — tools run in TERJE but produce binaries for another target or require a remote/host toolchain.
- **Specialized** — requires a dedicated SDK, hardware, GPU, external service, or domain-specific environment.
- **Planned** — catalog target only; no working installation claim.

All 500 entries begin as **Planned** until implementation and verification evidence are recorded.

## Catalog

### Systems & low-level

1. C
2. C++
3. Rust
4. Zig
5. Assembly
6. D
7. Nim
8. Odin
9. V
10. Hare
11. Carbon
12. Ada
13. Modula-2
14. Modula-3
15. Pascal
16. Object Pascal
17. Component Pascal
18. Oberon-2
19. Chapel
20. Go
21. C3
22. C4
23. Cilk
24. Cilk Plus
25. OpenCL C
26. CUDA C++
27. HIP C++
28. SYCL
29. ISPC
30. OpenMP C
31. OpenMP C++
32. OpenACC
33. UPC
34. Unified Parallel C
35. Coarray Fortran
36. Embedded C
37. nesC++
38. eC
39. Cyclone
40. BitC
41. Myrddin
42. PonyC
43. P4-16
44. BPFtrace
45. eBPF Assembly
46. WebAssembly Text
47. Wat
48. LLVM IR
49. MLIR
50. SPIR-V

### General-purpose & modern

1. Java
2. Kotlin
3. C#
4. Swift
5. Crystal
6. Pony
7. Haxe
8. Red
9. Rebol
10. Ring
11. Janet
12. Unison
13. Grain
14. Lobster
15. Beef
16. Vala
17. Genie
18. Hylo
19. Bosque
20. Roc
21. Mojo
22. Carbon Language
23. Vale
24. Ate
25. Dhall
26. Gleam
27. OdinScript
28. VyperLang
29. KokaScript
30. Ballerina
31. Pike
32. Eiffel
33. Sather
34. Self
35. Io
36. Ioke
37. MiniScript
38. GosuScript
39. Dylan
40. EuLisp
41. Euclid
42. Cedar
43. Cecil
44. Mercury Language
45. ATS
46. LobsterLang
47. Zeno
48. Jai
49. Hylo Language
50. Vale Language

### Scripting & automation

1. Python
2. Ruby
3. Perl
4. Lua
5. Bash
6. Zsh
7. Fish
8. PowerShell
9. Tcl
10. AWK
11. REXX
12. AutoHotkey
13. AutoIt
14. AppleScript
15. VBScript
16. Wren
17. Fennel
18. MoonScript
19. AngelScript
20. Squirrel
21. nushell
22. Elvish
23. Oil Shell
24. Xonsh
25. Murex
26. Babashka
27. Gauche
28. Guile
29. Chicken Scheme
30. Gambit Scheme
31. MIT Scheme
32. Emacs Lisp
33. AutoLISP
34. Maxima Lisp
35. Hy
36. Pythran
37. Raku
38. Julia scripting
39. BeanShell
40. Jython
41. IronPython
42. Groovy Script
43. GAML
44. Gosu scripting
45. Pkl
46. Starlark
47. Skylark
48. GYP
49. SCons
50. Justfile

### Web, application & mobile

1. JavaScript
2. TypeScript
3. PHP
4. Dart
5. Elm
6. PureScript
7. ReScript
8. Reason
9. ClojureScript
10. CoffeeScript
11. LiveScript
12. ActionScript
13. CFML
14. Hack
15. QML
16. Ur/Web
17. Links
18. Opa
19. Jolie
20. Neko
21. JSX
22. TSX
23. Vue SFC
24. Svelte
25. Astro
26. Angular Template
27. HTML
28. CSS
29. SCSS
30. Sass
31. Less
32. Stylus
33. PostCSS
34. Handlebars
35. Mustache
36. Liquid
37. Nunjucks
38. Pug
39. Jade
40. EJS
41. ERB
42. Haml
43. Slim
44. Razor
45. Blazor
46. WebAssembly
47. WAT
48. AssemblyScript
49. ReScript JSX
50. Marko

### Functional, logic & proof

1. Haskell
2. OCaml
3. F#
4. Erlang
5. Clojure
6. Common Lisp
7. Scheme
8. Racket
9. Standard ML
10. Idris
11. Agda
12. Coq
13. Lean
14. Mercury
15. Pure
16. Koka
17. Eff
18. Curry
19. Clean
20. Shen
21. Elm Architecture
22. Unison Code
23. Flix
24. Scala 3
25. Dotty
26. Gleam Language
27. Elixir
28. LFE
29. Lisp Flavored Erlang
30. F*
31. F-star
32. Dafny
33. WhyML
34. TLCA
35. HOL
36. Isabelle
37. PVS
38. ACL2
39. MiniKanren
40. Kanren
41. Logtalk
42. Mercury Prolog
43. λProlog
44. Twelf
45. Maude
46. Stratego
47. Rascal
48. Makam
49. Links Language
50. Ott

### Scientific, numerical & data

1. R
2. MATLAB
3. Julia
4. Wolfram Language
5. SAS
6. GNU Octave
7. Scilab
8. Stan
9. Modelica
10. Maple
11. Maxima
12. IDL
13. Yorick
14. Futhark
15. APL
16. J
17. K
18. Q
19. Fortress
20. S-Lang
21. Fortran
22. Fortran 77
23. Fortran 90
24. Fortran 95
25. Fortran 2003
26. Fortran 2008
27. Fortran 2018
28. GNU Data Language
29. GDL
30. Chapel HPC
31. OpenACC Fortran
32. CUDA Fortran
33. ArrayFire DSL
34. Halide
35. Tensor Comprehensions
36. TVM TensorIR
37. Triton
38. Pallas
39. Taichi
40. Bohrium
41. Numba IR
42. XLA HLO
43. StableHLO
44. ONNX Script
45. MLIR Linalg
46. Raku numerics
47. SAS DATA Step
48. SPSS Syntax
49. Stata
50. EViews

### JVM, .NET & managed ecosystems

1. Scala
2. Groovy
3. Ceylon
4. Fantom
5. Gosu
6. Boo
7. Visual Basic .NET
8. J#
9. Nemerle
10. Cobra
11. Spec#
12. Cω
13. Xtend
14. Golo
15. Mirah
16. JavaFX Script
17. Tea
18. X10
19. PowerBuilder
20. OpenEdge ABL
21. Kotlin Script
22. Kotlin DSL
23. Java Template
24. JSP
25. JSF Expression Language
26. MVEL
27. OGNL
28. SpEL
29. Jakarta EL
30. JEXL
31. AviatorScript
32. Kotlin Native
33. Ceylon Language
34. Ballerina JVM
35. Gosu Language
36. Fantom Language
37. Xbase
38. Xcore
39. Xtend Expressions
40. EGL
41. MPS BaseLanguage
42. JetBrains MPS
43. M#
44. Cω Language
45. Visual J++
46. J++
47. Judoscript
48. BeanShell Script
49. Jacl
50. Jython Language

### Database, query & data transformation

1. SQL
2. PL/SQL
3. PL/pgSQL
4. Transact-SQL
5. GraphQL
6. Cypher
7. SPARQL
8. Gremlin
9. XQuery
10. XPath
11. JSONata
12. jq
13. Kusto Query Language
14. Malloy
15. Pig Latin
16. PartiQL
17. PRQL
18. EdgeQL
19. SurrealQL
20. InfluxQL
21. HiveQL
22. HQL
23. JPQL
24. EQL
25. N1QL
26. SQL++
27. CQL
28. Cassandra Query Language
29. AQL
30. ArangoDB AQL
31. Datalog
32. Datomic Datalog
33. Logica
34. Malloy SQL
35. LookML
36. DAX
37. MDX
38. DML
39. DDL
40. DBML
41. KQL
42. YQL
43. PromQL
44. LogQL
45. TraceQL
46. PPL
47. SPL
48. Search Processing Language
49. Gremlin-Groovy
50. GSQL

### Hardware, HDL & graphics compute

1. Verilog
2. SystemVerilog
3. VHDL
4. Chisel
5. Bluespec SystemVerilog
6. P4
7. nesC
8. SystemC
9. SpinalHDL
10. TL-Verilog
11. Lucid
12. Clash
13. Hardcaml
14. Lava
15. MyHDL
16. PyMTL
17. Silice
18. VHDL-AMS
19. Verilog-AMS
20. eBPF C
21. CUDA
22. OpenCL
23. GLSL
24. HLSL
25. WGSL
26. Metal Shading Language
27. Slang Shader
28. Cg
29. RenderMan Shading Language
30. OSL
31. ISPC Shader
32. SPIR-V Assembly
33. OpenQASM
34. Q#
35. Silq
36. Quipper
37. QCL
38. Verilog-A
39. SystemVerilog Assertions
40. UVM
41. e
42. Specman e
43. BlueSpec
44. CλaSH
45. Amaranth HDL
46. nMigen
47. Migen
48. Chisel3
49. FIRRTL
50. RTLIL

### Legacy, enterprise & specialized DSLs

1. COBOL
2. RPG
3. PL/I
4. JCL
5. ABAP
6. Apex
7. MUMPS
8. SNOBOL
9. Icon
10. Prolog
11. ALGOL 60
12. ALGOL 68
13. BCPL
14. B
15. PL/M
16. M4
17. Solidity
18. Vyper
19. Move
20. Cairo
21. Fortran IV
22. ALGOL W
23. Simula
24. Smalltalk
25. Self Language
26. SNOBOL4
27. Icon Language
28. JOVIAL
29. MEL
30. MELSEC
31. Ladder Logic
32. Structured Text
33. Function Block Diagram
34. Instruction List
35. SFC
36. IEC 61131-3 ST
37. G-code
38. PostScript
39. Forth
40. Factor
41. Logo
42. Scratch
43. Blockly
44. Alice
45. Inform 7
46. GDL Game Definition
47. Ren'Py
48. Ink
49. TwineScript
50. Solidity Yul

## Engineering rules

1. Do not expose an Install action until a package mapping and repository are configured for the selected ABI.
2. Do not infer support from a language name, source folder, or compiler existing on desktop Linux.
3. Record package name, upstream project, version pin, license, supported ABI(s), install size, runtime size, and verification command for every shipped toolchain.
4. Test compile/run, version detection, exit status, signal handling, filesystem boundaries, and package removal.
5. Keep dialects, markup/template syntaxes, query languages, shells, and domain-specific languages explicitly labeled; they are not interchangeable with general-purpose programming languages.
6. Prefer the distro package manager for maintainability. Use source builds only when no suitable package exists and the build can be reproduced.
7. Prioritize useful Android-compatible toolchains before attempting broad but low-value coverage.

## Initial implementation priority

1. **Core development:** C/C++, Python, Node.js/TypeScript, Go, Rust, Java/Kotlin, Bash, Lua.
2. **Application stacks:** PHP, Ruby, Swift, Dart, .NET, Julia, R, Fortran, Zig.
3. **Specialized ecosystems:** GPU/shader, scientific/HPC, functional/proof, database/query, HDL, legacy and enterprise DSLs.

## Verification record

| Field | Required evidence |
|---|---|
| Package | Exact package name and repository |
| Version | Pinned or reproducibly resolved version |
| ABI | Android/Linux ABI tested |
| Install | Successful install log and exit code |
| Execute | Minimal compile/run test and captured output |
| Remove | Successful uninstall and cleanup |
| Device | Device model, Android version, date, result |
