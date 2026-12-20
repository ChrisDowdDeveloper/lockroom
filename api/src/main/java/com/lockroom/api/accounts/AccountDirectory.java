package com.lockroom.api.accounts;

import java.util.UUID;

public interface AccountDirectory {
    UUID resolveActiveUser(String verifiedIssuer, String verifiedSubject);
    UUID requireActiveUser(UUID userId);
}
