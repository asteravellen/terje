package dev.terje.runtime

object RuntimeCatalog {
    val runtimes = listOf(
        RuntimeDescriptor("python", "Python", "python"),
        RuntimeDescriptor("node", "Node.js", "node"),
        RuntimeDescriptor("npm", "npm", "npm"),
        RuntimeDescriptor("clang", "Clang", "clang"),
        RuntimeDescriptor("rustc", "Rust", "rustc"),
        RuntimeDescriptor("cargo", "Cargo", "cargo"),
        RuntimeDescriptor("go", "Go", "go"),
        RuntimeDescriptor("java", "Java", "java"),
        RuntimeDescriptor("cmake", "CMake", "cmake"),
        RuntimeDescriptor("git", "Git", "git")
    )
}
