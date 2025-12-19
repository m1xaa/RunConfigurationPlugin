package com.github.m1xaa.runconfigurationplugin

enum class ExecutableType(val displayName: String) {
    RUSTC("Rust Compiler (rustc)"),
    CARGO("Cargo"),
    CUSTOM("Custom executable")
}