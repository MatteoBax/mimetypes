/*
 * Copyright 2026 Matteo Basso
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.matteobax.mimetypes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Consistency checks for the {@code mime.types} and {@code custom.types}
 * resources used by {@link MimeTypes}.
 * 
 * @since 0.1.0
 * @author Matteo Basso
 */
class MimeTypesTest {

    /**
     * Verifies that every extension mapped to more than one MIME type in
     * {@code mime.types} has an override in {@code custom.types}, and that
     * {@code custom.types} does not map any extension to different MIME types.
     *
     * @throws IOException if a resource cannot be read
     */
    @Test
    void conflictsInMimeTypesAreResolvedInCustomTypes() throws IOException {
        Map<String, Set<String>> standard = parse("mime.types");
        Map<String, Set<String>> custom = parse("custom.types");

        Map<String, Set<String>> unresolved = new LinkedHashMap<>(standard);
        unresolved.keySet().removeAll(custom.keySet());
        unresolved.values().removeIf(mimes -> mimes.size() < 2);

        Map<String, Set<String>> ambiguous = new LinkedHashMap<>(custom);
        ambiguous.values().removeIf(mimes -> mimes.size() < 2);

        assertEquals("{}", unresolved.toString(), "Conflitti da risolvere in custom.types");
        assertEquals("{}", ambiguous.toString(), "Conflitti dentro custom.types");
    }

    /**
     * Verifies the MIME type returned for known extensions, including
     * upper-case names, names with several dots, paths and the overrides
     * declared in {@code custom.types}.
     *
     * @param fileName file name or path to look up
     * @param expected expected MIME type
     */
    @ParameterizedTest
    @CsvSource({
        "report.pdf,      application/pdf",
        "REPORT.PDF,      application/pdf",
        "photo.jpg,       image/jpeg",
        "my.photo.png,    image/png",
        "/tmp/index.html, text/html",
        "skin.wmz,        application/x-ms-wmz",
        "film.sub,        text/vnd.dvb.subtitle"
    })
    void returnsMimeTypeForKnownExtension(String fileName, String expected) {
        assertEquals(expected, MimeTypes.of(fileName));
    }

    /**
     * Verifies that the default MIME type is returned when the extension is
     * missing or unknown.
     *
     * @param fileName file name or path without a known extension
     */
    @ParameterizedTest
    @CsvSource({"pdf", "file.", "file.sconosciuto", "/tmp/dir.pdf/file", "''"})
    void returnsDefaultForMissingOrUnknownExtension(String fileName) {
        assertEquals("application/octet-stream", MimeTypes.of(fileName));
        assertEquals("text/plain", MimeTypes.of(fileName, "text/plain"));
    }

    /**
     * Verifies that a {@code null} file name is rejected with a
     * {@link NullPointerException}.
     */
    @Test
    void rejectsNullFileName() {
        assertThrows(NullPointerException.class, () -> MimeTypes.of(null));
    }

    /**
     * Parses a types resource, collecting all distinct MIME types declared for
     * each extension. Extensions are lower-cased; blank lines and lines starting
     * with {@code #} contribute no entries.
     *
     * @param resource resource name, relative to the {@link MimeTypes} package
     * @return the MIME types of each extension, in order of appearance
     * @throws IOException if the resource cannot be read
     */
    private static Map<String, Set<String>> parse(String resource) throws IOException {
        InputStream is = MimeTypes.class.getResourceAsStream(resource);
        assertNotNull(is, "Risorsa mancante: " + resource);

        Map<String, Set<String>> result = new LinkedHashMap<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.trim().split("\\s+");
                if (parts[0].startsWith("#")) {
                    continue;
                }
                for (int i = 1; i < parts.length; i++) {
                    result.computeIfAbsent(parts[i].toLowerCase(Locale.ROOT), k -> new LinkedHashSet<>())
                            .add(parts[0]);
                }
            }
        }
        return result;
    }
}