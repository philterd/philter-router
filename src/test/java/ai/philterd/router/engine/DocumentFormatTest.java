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
import static org.junit.jupiter.api.Assertions.assertThrows;

class DocumentFormatTest {

    @Test
    void picksPdfFromTheBytesWhateverTheExtension() throws Exception {
        assertEquals(DocumentFormat.PDF, DocumentFormat.of("application/pdf", ".txt"));
    }

    @Test
    void picksTextForKnownTextExtensions() throws Exception {
        assertEquals(DocumentFormat.TEXT, DocumentFormat.of("text/plain", ".txt"));
        assertEquals(DocumentFormat.TEXT, DocumentFormat.of("text/x-log", ".log"));
        assertEquals(DocumentFormat.TEXT, DocumentFormat.of("text/csv", ".csv"));
    }

    @Test
    void refusesEverythingElse() {
        refused("application/vnd.openxmlformats-officedocument.wordprocessingml.document", ".docx");
        refused("message/rfc822", ".txt");
        refused("text/plain", ".eml");
        refused("text/plain", ".json");
        refused("application/zip", ".pdf");
        refused("text/plain", "");
        refused(null, ".txt");
    }

    private static void refused(final String contentType, final String extension) {
        assertThrows(UnsupportedDocumentException.class, () -> DocumentFormat.of(contentType, extension));
    }

}
