/*
 * Copyright 2026 Matteo Basso
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.matteobax.mimetypes;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * Looks up MIME types by file name extension. The file content is not inspected.
 * <p>
 * Mappings are loaded once, at class initialization, from the {@code mime.types}
 * resource and then from {@code custom.types}. If an extension is declared more
 * than once, the last declaration wins, so entries in {@code custom.types}
 * override those in {@code mime.types}.
 * <p>
 * Lookups are case-insensitive and safe for concurrent use.
 *
 * <pre>{@code
 * MimeTypes.of("report.pdf");            // "application/pdf"
 * MimeTypes.of("unknown", "text/plain"); // "text/plain"
 * }</pre>
 *
 * @author Matteo Basso
 * @since 0.1.0
 */
public final class MimeTypes {

    /**
     * Private constructor
     */
    private MimeTypes() {}

    /**
     * Extension (lower case) to MIME type.
     * <p>
     * The initial capacity of 1024 with a load factor of 1.0 fits the roughly
     * 1000 extensions in {@code mime.types} without the larger table (2048 slots)
     * that the default load factor would require. The map still grows
     * automatically if more than 1024 entries are added.
     */
    private static final HashMap<String, String> TYPES = new HashMap<String, String>(1024, 1f);

    static {
        load("mime.types");
        load("custom.types");
    }

    /**
     * Adds the mappings declared in a types resource, replacing any existing
     * mapping for the same extension. Each line contains a MIME type followed by
     * its extensions, separated by whitespace. Blank lines, lines starting with
     * {@code #} and types without extensions are ignored.
     *
     * @param resource resource name, relative to this class's package
     * @throws UncheckedIOException if an I/O error occurs while closing the resource
     */
    private static void load(String resource) {
        InputStream is = MimeTypes.class.getResourceAsStream(resource);

        try(BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            Stream<String> lines = reader.lines();
            lines.map(String::trim).filter(line -> !line.isEmpty() && !line.startsWith("#")).forEach(line -> {
                String[] parts = line.split("\\s+");
                if(parts.length > 1) {
                    String mime = parts[0];
                    for(int i = 1; i < parts.length; i++) {
                        TYPES.put(parts[i].toLowerCase(Locale.ROOT), mime);
                    }
                }
            });
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } 
    }

    /**
     * Returns the MIME type for the extension of the given file name, ignoring
     * case. The extension is the text after the last {@code '.'}.
     *
     * @param fileName        file name or path, not {@code null}
     * @param defaultMimeType value returned if the extension is missing or
     *                        unknown, may be {@code null}
     * @return the matching MIME type, or {@code defaultMimeType}
     * @throws NullPointerException if {@code fileName} is {@code null}
     */
    public static String of(String fileName, String defaultMimeType) {
        int dot = fileName.lastIndexOf('.');

        if(dot >= 0) {
            String ext = fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
            return TYPES.getOrDefault(ext, defaultMimeType);
        } else {
            return defaultMimeType;
        }
    }

    /**
     * Returns the MIME type for the extension of the given file name, ignoring
     * case.
     *
     * @param fileName file name or path, not {@code null}
     * @return the matching MIME type, or {@code application/octet-stream} if the
     *         extension is missing or unknown
     * @throws NullPointerException if {@code fileName} is {@code null}
     */
    public static String of(String fileName) {
        return of(fileName, "application/octet-stream");
    }
}
