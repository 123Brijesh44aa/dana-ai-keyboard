package com.bm.dana.core.domain.model

sealed interface ProviderResult<out T> {
    data class Success<out T>(val data: T) : ProviderResult<T>
    data class Failure(val exception: Throwable) : ProviderResult<Nothing>
}
