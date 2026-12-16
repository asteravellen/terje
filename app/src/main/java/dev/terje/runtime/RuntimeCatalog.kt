package dev.terje.runtime

/**
 * Installable toolchain mappings for the Alpine Linux userland.
 *
 * These are package-manager mappings, not device-validation claims. A runtime is
 * only reported as installed after its executable successfully answers the
 * version probe inside the configured PRoot rootfs.
 */
object RuntimeCatalog {
    val runtimes = listOf(
        RuntimeDescriptor(
            id = "python",
            displayName = "Python 3",
            executable = "python3",
            packages = listOf("python3", "py3-pip", "py3-virtualenv"),
            versionArguments = listOf("--version")
        ),
        RuntimeDescriptor(
            id = "node",
            displayName = "Node.js",
            executable = "node",
            packages = listOf("nodejs", "npm"),
            versionArguments = listOf("--version")
        ),
        RuntimeDescriptor(
            id = "npm",
            displayName = "npm",
            executable = "npm",
            packages = listOf("npm"),
            versionArguments = listOf("--version")
        ),
        RuntimeDescriptor(
            id = "clang",
            displayName = "Clang / LLVM (C and C++)",
            executable = "clang",
            packages = listOf("clang", "lld", "llvm"),
            versionArguments = listOf("--version")
        ),
        RuntimeDescriptor(
            id = "clang++",
            displayName = "Clang++ (C++)",
            executable = "clang++",
            packages = listOf("clang", "lld", "llvm"),
            versionArguments = listOf("--version")
        ),
        RuntimeDescriptor(
            id = "gcc",
            displayName = "GCC (C)",
            executable = "gcc",
            packages = listOf("build-base"),
            versionArguments = listOf("--version")
        ),
        RuntimeDescriptor(
            id = "g++",
            displayName = "G++ (C++)",
            executable = "g++",
            packages = listOf("build-base"),
            versionArguments = listOf("--version")
        ),
        RuntimeDescriptor(
            id = "go",
            displayName = "Go",
            executable = "go",
            packages = listOf("go"),
            versionArguments = listOf("version")
        ),
        RuntimeDescriptor(
            id = "rustc",
            displayName = "Rust compiler",
            executable = "rustc",
            packages = listOf("rust"),
            versionArguments = listOf("--version")
        ),
        RuntimeDescriptor(
            id = "cargo",
            displayName = "Cargo",
            executable = "cargo",
            packages = listOf("cargo"),
            versionArguments = listOf("--version")
        ),
        RuntimeDescriptor(
            id = "java",
            displayName = "Java 17 runtime",
            executable = "java",
            packages = listOf("openjdk17-jre"),
            versionArguments = listOf("-version")
        ),
        RuntimeDescriptor(
            id = "javac",
            displayName = "Java 17 compiler",
            executable = "javac",
            packages = listOf("openjdk17-jdk"),
            versionArguments = listOf("-version")
        ),
        RuntimeDescriptor(
            id = "bash",
            displayName = "Bash",
            executable = "bash",
            packages = listOf("bash"),
            versionArguments = listOf("--version")
        ),
        RuntimeDescriptor(
            id = "php",
            displayName = "PHP",
            executable = "php",
            packages = listOf("php", "php-cli"),
            versionArguments = listOf("--version")
        ),
        RuntimeDescriptor(
            id = "ruby",
            displayName = "Ruby",
            executable = "ruby",
            packages = listOf("ruby", "ruby-bundler"),
            versionArguments = listOf("--version")
        ),
        RuntimeDescriptor(
            id = "lua",
            displayName = "Lua 5.4",
            executable = "lua5.4",
            packages = listOf("lua5.4"),
            versionArguments = listOf("-v")
        ),
        RuntimeDescriptor(
            id = "perl",
            displayName = "Perl",
            executable = "perl",
            packages = listOf("perl"),
            versionArguments = listOf("--version")
        ),
        RuntimeDescriptor(
            id = "cmake",
            displayName = "CMake",
            executable = "cmake",
            packages = listOf("cmake"),
            versionArguments = listOf("--version")
        ),
        RuntimeDescriptor(
            id = "make",
            displayName = "GNU Make",
            executable = "make",
            packages = listOf("make"),
            versionArguments = listOf("--version")
        ),
        RuntimeDescriptor(
            id = "git",
            displayName = "Git",
            executable = "git",
            packages = listOf("git"),
            versionArguments = listOf("--version")
        ),
        RuntimeDescriptor(
            id = "ninja",
            displayName = "Ninja",
            executable = "ninja",
            packages = listOf("ninja"),
            versionArguments = listOf("--version")
        ),
        RuntimeDescriptor(
            id = "pkgconf",
            displayName = "pkgconf",
            executable = "pkgconf",
            packages = listOf("pkgconf"),
            versionArguments = listOf("--version")
        )
    )

    private val byId = runtimes.associateBy(RuntimeDescriptor::id)

    fun get(id: String): RuntimeDescriptor? = byId[id]

    fun search(query: String): List<RuntimeDescriptor> {
        val normalized = query.trim()
        if (normalized.isEmpty()) return runtimes
        return runtimes.filter {
            it.id.contains(normalized, ignoreCase = true) ||
                it.displayName.contains(normalized, ignoreCase = true) ||
                it.packages.any { pkg -> pkg.contains(normalized, ignoreCase = true) }
        }
    }
}
