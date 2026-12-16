# TERJE Repository Structure

This document defines the expanded target architecture while preserving the repository's existing, working module paths. Existing directories are extended in place; they are not renamed or replaced merely to match a diagram.

## Top-level architecture

```text
terje/
├── .github/workflows/
├── app/src/main/java/dev/terje/
│   ├── navigation/
│   ├── ui/{dashboard,terminal,editor,explorer,projects,runtimes,packages,ai,agents,mcp,git,debugger,compiler,build,tasks,settings,permissions,storage,components}/
│   ├── design/{theme,colors,typography,shapes,icons,components}/
│   ├── service/ receiver/ worker/ di/
│   └── AndroidManifest.xml
├── core/{model,common,database,datastore,security,filesystem,networking,configuration}/
├── engine/{terminal,process,filesystem,environment,scheduler,task,event,resource,diagnostics}/
├── linux/{bootstrap,rootfs,package-manager,distro,compatibility,services,networking,storage}/
├── runtime/                         # Existing runtime module; expanded in place
│   ├── python/ nodejs/ java/ kotlin/ rust/ go/ c/ cpp/
│   ├── ruby/ php/ lua/ swift/ dart/ dotnet/ deno/ bun/
│   └── registry and runtime lifecycle
├── development/{editor,language-server,project,compiler,build,debugger,git,preview,testing}/
├── ai/
│   ├── provider/                     # Existing provider module
│   ├── agent/                        # Existing agent module
│   ├── gateway/ models/ orchestration/ tools/
│   ├── permissions/ token-accounting/ usage/ prompt/ conversation/ embeddings/
│   └── providers/{openai,anthropic,google,mistral,deepseek,xai,cohere,groq,together,openrouter,ollama,custom}/
├── mcp/                              # Existing MCP module; expanded in place
│   ├── client/ transport/ protocol/ tools/ resources/ prompts/ discovery/
├── integrations/{github,gitlab,bitbucket,docker,cloud,databases,web,custom}/
├── security/{secrets,encrypted-storage,permissions,execution-policy,sandbox,audit,integrity}/
├── storage/{projects,runtime,packages,cache,backups,exports}/
├── native/{terminal,pty,process,filesystem,compatibility,jni}/
├── third_party/{terminal-emulator,libandroid-support,proot,libarchive,openssl,licenses}/
├── resources/{bootstrap,package-repositories,runtime-manifests,language-definitions,templates,certificates}/
├── config/{default,development,production,runtime}/
├── scripts/{bootstrap,build,test,lint,release,packaging,verification,development}/
├── tests/{unit,integration,terminal,linux,runtimes,package-manager,development,ai,mcp,security,performance,stress,compatibility}/
├── benchmarks/{startup,terminal,process,filesystem,package-install,runtime,memory,battery}/
├── docs/{architecture,getting-started,installation,terminal,linux-runtime,package-management,programming-languages,project-development,ai,providers,agents,mcp,security,permissions,troubleshooting,testing,benchmarking,contributing,api}/
├── gradle/wrapper/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── CMakeLists.txt
├── README.md
├── LICENSE
├── SECURITY.md
├── CONTRIBUTING.md
├── CHANGELOG.md
├── CODE_OF_CONDUCT.md
└── .gitignore
```

## Existing paths retained

The current codebase already uses `workspace/`, `runtime/`, `ai/provider/`, `ai/agent/`, `mcp/`, and `preview/`. These remain canonical until a deliberate migration is implemented and tested. Do not create parallel duplicate implementations under `development/` or `runtimes/`.

## Directory contract

- A directory is a module boundary only when it has a documented responsibility and implementation owner.
- `.gitkeep` files preserve planned empty directories; they are scaffolding, not feature implementations.
- Native code belongs in `native/`; Android UI and lifecycle code remain in `app/`.
- Linux userland must respect Android ABI, SELinux, process, storage, and kernel constraints.
- Provider integrations must be adapter-based; credentials belong in secure storage, never source control.
- Every executable operation must be permission-gated, observable, cancellable where possible, and tested.
- CI, unit/integration/instrumentation tests, security checks, and reproducible benchmarks are part of the architecture.

This is a structural foundation only. It does not claim that the planned modules or product capabilities are implemented.
