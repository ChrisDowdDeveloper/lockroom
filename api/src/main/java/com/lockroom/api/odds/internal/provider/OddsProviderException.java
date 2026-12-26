package com.lockroom.api.odds.internal.provider;

/** Every odds-provider failure, with a reason callers can switch on. Messages never contain response bodies. */
public final class OddsProviderException extends RuntimeException {
    public enum Kind {
        DISABLED,            // no key configured
        UNAUTHORIZED,        // bad, missing or deactivated key
        INVALID_REQUEST,     // e.g. a bookmaker key in config the API doesn't know
        THROTTLED,           // 429: too many calls too fast
        OUT_OF_CREDITS,      // monthly quota used up
        UNAVAILABLE,         // timeout, network, 5xx
        MALFORMED_RESPONSE   // not JSON, wrong shape, too large, invalid values
    }

    private final Kind kind;
    private final Integer status;
    private final OddsProvider.OddsQuota quota;

    public OddsProviderException(Kind kind, String safeMessage, Integer status,
                                 OddsProvider.OddsQuota quota, Throwable cause) {
        super(safeMessage, cause);
        this.kind = kind;
        this.status = status;
        this.quota = quota;
    }

    public Kind kind() { return kind; }
    public Integer status() { return status; }
    public OddsProvider.OddsQuota quota() { return quota; }
    public boolean retryable() { return kind == Kind.THROTTLED || kind == Kind.UNAVAILABLE; }
}
