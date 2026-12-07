package com.skillpulse.app.data.local

import com.skillpulse.app.data.model.GlossaryTerm
import java.util.concurrent.ConcurrentHashMap

interface GlossaryCache {
    suspend fun get(key: String): GlossaryTerm?
    suspend fun put(key: String, term: GlossaryTerm)
}

class InMemoryGlossaryCache : GlossaryCache {
    private val store = ConcurrentHashMap<String, GlossaryTerm>()

    override suspend fun get(key: String): GlossaryTerm? = store[key]

    override suspend fun put(key: String, term: GlossaryTerm) {
        store[key] = term
    }
}