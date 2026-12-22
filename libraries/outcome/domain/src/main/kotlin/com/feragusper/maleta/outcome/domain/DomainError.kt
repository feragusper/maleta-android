package com.feragusper.maleta.outcome.domain

enum class DomainError {
    /** The server could not be reached. */
    Network,

    /** The server replied with an error. */
    Server,

    /** Anything else, such as a response that cannot be read. */
    Unknown,
}
