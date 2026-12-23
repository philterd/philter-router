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
package ai.philterd.router.watch;

import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks processed files by path and content hash so a file is redacted exactly once even when the watcher
 * re-observes it (duplicate events, a reconcile scan, or a restart within the process lifetime).
 *
 * <p>This in-memory ledger is per-process. A durable, restart-surviving ledger is a follow-up.
 */
public class ProcessedLedger {

    private final Set<String> processed = ConcurrentHashMap.newKeySet();

    /** Records the file's path and hash; returns true if that pair was not already recorded. */
    public boolean markProcessed(final Path source, final String hash) {
        return processed.add(key(source, hash));
    }

    /** Removes a file that was not redacted, so it is processed when it is dropped again. */
    public void forget(final Path source, final String hash) {
        processed.remove(key(source, hash));
    }

    private static String key(final Path source, final String hash) {
        return hash + ' ' + source.toAbsolutePath().normalize();
    }

}
