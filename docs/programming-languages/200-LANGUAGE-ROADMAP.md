# TERJE — 200-language ecosystem target

> **Status: roadmap inventory, not an availability claim.** Listing a language here does not mean its compiler, interpreter, SDK, debugger, or package is currently shipped in TERJE. Each entry must pass packaging, Android ABI, license, security, and device-validation gates before it can be marked supported.

TERJE targets a broad language ecosystem through the Linux userland, package manager, managed runtimes, cross-compilers, and specialized toolchains. The catalog deliberately separates language coverage from what can execute natively on the Android host.

## Support states

- **Available** — installable from a configured repository and verified on a supported device.
- **Buildable** — toolchain can be built or packaged for the target Linux userland, but is not yet verified as a shipped TERJE package.
- **Cross-compile** — tools run in TERJE but produce binaries for another target or require a remote/host toolchain.
- **Specialized** — requires a dedicated SDK, hardware, GPU, external service, or domain-specific environment.
- **Planned** — catalog target only; no working installation claim.

All entries below begin as **Planned** until the implementation and verification evidence are recorded.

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

### General-purpose & modern

21. Java
22. Kotlin
23. C#
24. Swift
25. Crystal
26. Pony
27. Haxe
28. Red
29. Rebol
30. Ring
31. Janet
32. Unison
33. Grain
34. Lobster
35. Beef
36. Vala
37. Genie
38. Hylo
39. Bosque
40. Roc

### Scripting & automation

41. Python
42. Ruby
43. Perl
44. Lua
45. Bash
46. Zsh
47. Fish
48. PowerShell
49. Tcl
50. AWK
51. REXX
52. AutoHotkey
53. AutoIt
54. AppleScript
55. VBScript
56. Wren
57. Fennel
58. MoonScript
59. AngelScript
60. Squirrel

### Web, application & mobile

61. JavaScript
62. TypeScript
63. PHP
64. Dart
65. Elm
66. PureScript
67. ReScript
68. Reason
69. ClojureScript
70. CoffeeScript
71. LiveScript
72. ActionScript
73. CFML
74. Hack
75. QML
76. Ur/Web
77. Links
78. Opa
79. Jolie
80. Neko

### Functional, logic & proof

81. Haskell
82. OCaml
83. F#
84. Erlang
85. Clojure
86. Common Lisp
87. Scheme
88. Racket
89. Standard ML
90. Idris
91. Agda
92. Coq
93. Lean
94. Mercury
95. Pure
96. Koka
97. Eff
98. Curry
99. Clean
100. Shen

### Scientific, numerical & data

101. R
102. MATLAB
103. Julia
104. Wolfram Language
105. SAS
106. GNU Octave
107. Scilab
108. Stan
109. Modelica
110. Maple
111. Maxima
112. IDL
113. Yorick
114. Futhark
115. APL
116. J
117. K
118. Q
119. Fortress
120. S-Lang

### JVM, .NET & managed ecosystems

121. Scala
122. Groovy
123. Ceylon
124. Fantom
125. Gosu
126. Boo
127. Visual Basic .NET
128. J#
129. Nemerle
130. Cobra
131. Spec#
132. Cω
133. Xtend
134. Golo
135. Mirah
136. JavaFX Script
137. Tea
138. X10
139. PowerBuilder
140. OpenEdge ABL

### Database, query & data transformation

141. SQL
142. PL/SQL
143. PL/pgSQL
144. Transact-SQL
145. GraphQL
146. Cypher
147. SPARQL
148. Gremlin
149. XQuery
150. XPath
151. JSONata
152. jq
153. Kusto Query Language
154. Malloy
155. Pig Latin
156. PartiQL
157. PRQL
158. EdgeQL
159. SurrealQL
160. InfluxQL

### Hardware, HDL & graphics compute

161. Verilog
162. SystemVerilog
163. VHDL
164. Chisel
165. Bluespec SystemVerilog
166. P4
167. nesC
168. SystemC
169. SpinalHDL
170. TL-Verilog
171. Lucid
172. Clash
173. Hardcaml
174. Lava
175. MyHDL
176. PyMTL
177. Silice
178. VHDL-AMS
179. Verilog-AMS
180. eBPF C

### Legacy, enterprise & specialized DSLs

181. COBOL
182. RPG
183. PL/I
184. JCL
185. ABAP
186. Apex
187. MUMPS
188. SNOBOL
189. Icon
190. Prolog
191. ALGOL 60
192. ALGOL 68
193. BCPL
194. B
195. PL/M
196. M4
197. Solidity
198. Vyper
199. Move
200. Cairo

## Engineering rules

1. Do not expose an Install button until a package mapping and repository are configured for the selected ABI.
2. Do not infer support from a language name, a source folder, or a compiler existing on desktop Linux.
3. Record package name, upstream project, version pin, license, supported ABI(s), install size, runtime size, and verification command for every shipped toolchain.
4. Test at least compile/run, version detection, exit status, signal handling, filesystem boundaries, and package removal.
5. Keep dialects and domain-specific languages explicitly labeled; they are not interchangeable with a general-purpose compiler.
6. Prefer the distro package manager for maintainability. Use source builds only when no suitable package exists and the build can be reproduced.

## Initial implementation priority

1. C/C++ (Clang/LLVM), Python, Node.js/TypeScript, Go, Rust, Java/Kotlin, Bash, Lua.
2. PHP, Ruby, Swift, Dart, .NET, Julia, R, Fortran, Zig.
3. Functional languages, database/query languages, HDL, GPU and shader languages, legacy and specialized DSLs.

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

