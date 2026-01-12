package com.quad.androidassignmentmdnsprotocol.utils

sealed class Resource<out T> {
    class Success<T>(val data: T) : Resource<T>()
    class Error(val message: String) : Resource<Nothing>()
    class Loading : Resource<Nothing>()
}