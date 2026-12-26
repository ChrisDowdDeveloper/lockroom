package com.lockroom.api.odds.internal.provider;

public final class OddsProviderException extends RuntimeException {
    public enum Kind {
        DISABLED,
        UNAUTHORIZED,
        INVALID_REQUEST,
        THROTTLED,
        OUT_OF_CREDITS,
        UNAVAILABLE,
        MALFORMED_RESPONSE
    }

    private final Kind kind;
    private final Integer status;
    private final OddsProvider.OddsQuota quota;

    public OddsProviderException(Kind kind, String safeMessage, Integer status,
                                 OddsProvider.OddsQuota quota, Throwable cause) {
        super(safeMessage, cause);
        this.kind = kind; this.status = status; this.quota = quota;
    }

    public Kind kind() { return kind; }
    public Integer status() { return status; }
    public OddsProvider.OddsQuota quota() { return quota; }
    public boolean retryable() { return kind == Kind.THROTTLED || kind == Kind.UNAVAILABLE; }
}
