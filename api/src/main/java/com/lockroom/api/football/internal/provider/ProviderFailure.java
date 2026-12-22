package com.lockroom.api.football.internal.provider;

// unavailable, incomplete or unrecognized source must not look like an empty schedule
public class ProviderFailure extends RuntimeException {
    public ProviderFailure(String message) { super(message); }
    public ProviderFailure(String message, Throwable cause) { super(message, cause); }
}
