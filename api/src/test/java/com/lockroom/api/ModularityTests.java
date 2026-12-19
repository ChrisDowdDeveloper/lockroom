package com.lockroom.api;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTests {
    @Test
    void modulesUseOnlyAllowedPublicApisAndHaveNoCycles() {
        ApplicationModules.of(ApiApplication.class).verify();
    }
}
