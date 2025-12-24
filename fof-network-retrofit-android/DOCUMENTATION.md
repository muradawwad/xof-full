# fof-network-retrofit-android Module Documentation

## Overview

The `fof-network-retrofit-android` module provides a Retrofit-based implementation of the `HttpClient` interface for Android platforms. This is an alternative to the Ktor implementation, specifically optimized for Android.

## Purpose

This module:
- Implements the HttpClient interface using Retrofit
- Provides Android-specific HTTP client functionality
- Handles request/response conversion
- Implements security checks (URL allowlist)

## Key Components

### RetrofitHttpClient

Android-specific implementation using Retrofit library.

**Note**: This module is a placeholder/stub implementation. The primary implementation used in the FoF engine is `fof-network-ktor`, which provides cross-platform support.

## Usage

If you prefer Retrofit for Android-specific builds, you can implement this module similarly to `fof-network-ktor`:

1. Create a RetrofitHttpClient class implementing HttpClient
2. Use Retrofit's OkHttpClient for HTTP operations
3. Implement URL allowlist checking
4. Convert Retrofit responses to HttpResponse

## Dependencies

- `fof-network-api`: HttpClient interface
- `com.squareup.retrofit2:retrofit`: Retrofit library
- `com.squareup.okhttp3:okhttp`: OkHttp client

## Recommendation

For most use cases, prefer `fof-network-ktor` as it provides:
- Cross-platform support (Android, iOS, Desktop)
- Consistent API across platforms
- Better integration with Kotlin Multiplatform

Use this module only if you have specific requirements for Retrofit on Android.

---

*Last updated: Based on FoF Engine v1.0*


