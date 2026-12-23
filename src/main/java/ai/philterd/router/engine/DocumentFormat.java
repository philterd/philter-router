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

import java.util.Locale;
import java.util.Set;

/** The document formats the router sends to Philter. */
public enum DocumentFormat {

    PDF,
    TEXT;

    private static final Set<String> TEXT_EXTENSIONS = Set.of(".txt", ".log", ".csv");

    /**
     * Picks the format from the content type detected from the file's bytes. Text also needs a known
     * extension: email, JSON, and similar files are text too, but can hold encoded values that no
     * filter would match.
     *
     * @throws UnsupportedDocumentException if the file is neither a PDF nor a supported text file.
     */
    public static DocumentFormat of(final String contentType, final String extension)
            throws UnsupportedDocumentException {
        final String type = contentType == null ? "" : contentType.toLowerCase(Locale.ROOT);
        if (type.equals("application/pdf")) {
            return PDF;
        }
        if (type.startsWith("text/") && TEXT_EXTENSIONS.contains(extension)) {
            return TEXT;
        }
        throw new UnsupportedDocumentException("Unsupported file type (detected "
                + (type.isEmpty() ? "unknown" : type) + "). Send a PDF or a .txt, .log, or .csv file.");
    }

}
