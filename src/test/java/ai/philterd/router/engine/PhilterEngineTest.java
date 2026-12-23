/*
 * Copyright 2026 Philterd, LLC @ https://www.philterd.ai
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *          http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package ai.philterd.router.engine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PhilterEngineTest {

    @Test
    void perRequestAuthorizationWins() {
        assertEquals("caller", PhilterEngine.resolveAuthorization("caller", "configured"));
    }

    @Test
    void fallsBackToConfiguredKey() {
        assertEquals("Bearer configured", PhilterEngine.resolveAuthorization(null, "configured"));
        assertEquals("Bearer configured", PhilterEngine.resolveAuthorization("   ", "configured"));
    }

    @Test
    void keepsAConfiguredKeyThatAlreadyHasTheScheme() {
        assertEquals("Bearer sk_a", PhilterEngine.resolveAuthorization(null, "Bearer sk_a"));
        assertEquals("Bearer sk_a", PhilterEngine.resolveAuthorization(null, "bearer sk_a"));
    }

    @Test
    void noneWhenNeitherPresent() {
        assertNull(PhilterEngine.resolveAuthorization(null, null));
        assertNull(PhilterEngine.resolveAuthorization("", ""));
    }

}
