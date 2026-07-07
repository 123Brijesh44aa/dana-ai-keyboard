package com.bm.dana.feature.dev

import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

object DevToolsStats {
    private val _requestCount = AtomicInteger(0)
    private val _fallbackCount = AtomicInteger(0)
    private val _totalLatencyMs = AtomicLong(0L)
    private val _successCount = AtomicInteger(0)
    private val _cacheHitCount = AtomicInteger(0)
    private val _lastError = AtomicReference<String?>(null)
    private val _lastModelUsed = AtomicReference<String>("")

    var requestCount: Int
        get() = _requestCount.get()
        set(value) = _requestCount.set(value)

    var fallbackCount: Int
        get() = _fallbackCount.get()
        set(value) = _fallbackCount.set(value)

    var totalLatencyMs: Long
        get() = _totalLatencyMs.get()
        set(value) = _totalLatencyMs.set(value)

    var successCount: Int
        get() = _successCount.get()
        set(value) = _successCount.set(value)

    var cacheHitCount: Int
        get() = _cacheHitCount.get()
        set(value) = _cacheHitCount.set(value)

    var lastError: String?
        get() = _lastError.get()
        set(value) = _lastError.set(value)

    var lastModelUsed: String
        get() = _lastModelUsed.get() ?: ""
        set(value) = _lastModelUsed.set(value)

    fun incrementRequestCount() {
        _requestCount.incrementAndGet()
    }

    fun incrementFallbackCount() {
        _fallbackCount.incrementAndGet()
    }

    fun incrementCacheHitCount() {
        _cacheHitCount.incrementAndGet()
    }

    fun recordSuccess(model: String, latency: Long) {
        _successCount.incrementAndGet()
        _totalLatencyMs.addAndGet(latency)
        _lastModelUsed.set(model)
    }

    fun recordError(errorMessage: String) {
        _lastError.set(errorMessage)
    }

    fun getAverageResponseTime(): Long {
        val count = _successCount.get()
        if (count == 0) return 0L
        return _totalLatencyMs.get() / count
    }

    fun reset() {
        _requestCount.set(0)
        _fallbackCount.set(0)
        _totalLatencyMs.set(0L)
        _successCount.set(0)
        _cacheHitCount.set(0)
        _lastError.set(null)
        _lastModelUsed.set("")
    }
}
