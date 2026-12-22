package com.feragusper.maleta.testing

/** Reads a response recorded from the real API, from the test resources of the caller. */
fun fixture(name: String): String =
    checkNotNull(object {}.javaClass.getResource("/fixtures/$name")) { "Missing fixture: $name" }
        .readText()
