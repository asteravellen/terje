package dev.terje.runtime

object RuntimeCatalog {
    val runtimes = listOf(
        RuntimeDescriptor("python", "Python", "python3", listOf("python3", "py3-pip", "py3-virtualenv")),
        RuntimeDescriptor("node", "Node.js", "node", listOf("nodejs")),
        RuntimeDescriptor("npm", "npm", "npm", listOf("npm")),
        RuntimeDescriptor("clang", "Clang", "clang", listOf("clang", "lld", "llvm")),
        RuntimeDescriptor("rustc", "Rust", "rustc", listOf("rust")),
        RuntimeDescriptor("cargo", "Cargo", "cargo", listOf("cargo")),
        RuntimeDescriptor("go", "Go", "go", listOf("go")),
        RuntimeDescriptor("java", "Java", "java", listOf("openjdk17-jre")),
        RuntimeDescriptor("cmake", "CMake", "cmake", listOf("cmake")),
        RuntimeDescriptor("git", "Git", "git", listOf("git"))
    )

    fun get(id: String): RuntimeDescriptor? = runtimes.firstOrNull { it.id == id }
}
