package com.farmeris.mobile.core.serialization

import kotlinx.serialization.json.Json

object JsonCodec {
    val json: Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }
}
