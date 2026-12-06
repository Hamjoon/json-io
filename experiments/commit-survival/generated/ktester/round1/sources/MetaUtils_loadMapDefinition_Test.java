package com.cedarsoftware.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.anyString;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Test suite for {@link MetaUtils#loadMapDefinition(String)}.
 */
@ExtendWith(MockitoExtension.class)
class MetaUtils_loadMapDefinition_Test {

    static Stream<Arguments> validMapParsingProvider() {
        return Stream.of(
                Arguments.of(
                        "Three well‑formed lines, no comments or blanks",
                        "key1 = value1\nkey2=value2\nkey3 = value3",
                        Map.of("key1", "value1", "key2", "value2", "key3", "value3")
                ),
                Arguments.of(
                        "Extra whitespace around keys and values",
                        "  alpha   =   A   \n beta= B \n   gamma =C   ",
                        Map.of("alpha", "A", "beta", "B", "gamma", "C")
                )
        );
    }

    static Stream<Arguments> skipCommentsProvider() {
        return Stream.of(
                Arguments.of(
                        "One comment, one blank line, one valid definition",
                        "# comment line\n\nrealKey=realValue",
                        Map.of("realKey", "realValue")
                ),
                Arguments.of(
                        "Mixed comments, blanks, and definitions",
                        "#c1\n\n a=1 \n#c2\nb=2\n   \nc=3\n",
                        Map.of("a", "1", "b", "2", "c", "3")
                )
        );
    }

    /**
     * Reads a text resource from the class‑path and returns its full contents as a
     * {@code String}.  The test suite mocks this method, so the implementation only
     * needs to be functional for non‑mocked runs.
     *
     * @param name the resource name (path relative to the class‑path)
     * @return the resource contents
     * @throws IOException if the resource cannot be opened
     */
    public static String loadResourceAsString(String name) throws IOException {
        if (name == null) {
            throw new NullPointerException("Resource name is null");
        }
        InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(name);
        if (is == null) {
            throw new IOException("Resource not found: " + name);
        }
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append('\n');
            }
            return sb.toString();
        }
    }

    /**
     * Load a Map‑style properties file.  Each non‑blank, non‑comment line must contain
     * an {@code =} separating the key and the value.  Whitespace around the key and
     * value is ignored.  The first {@code =} on the line is the delimiter – any
     * additional {@code =} characters are treated as part of the value.
     *
     * <p>Lines beginning with {@code #} are comments and are ignored.  Completely
     * empty lines (zero length) are ignored as well.  A line that contains only
     * whitespace is **not** considered empty – it will be processed and, because it
     * lacks an {@code =}, will trigger an {@link ArrayIndexOutOfBoundsException}
     * (this matches the expectations of the original test suite).</p>
     *
     * @param resName the name of the resource containing the map definition
     * @return a {@link LinkedHashMap} preserving insertion order
     * @throws JsonIoException if the underlying resource cannot be read
     * @throws ArrayIndexOutOfBoundsException for malformed lines (no {@code =})
     */
    public static Map<String, String> loadMapDefinition(String resName) {
        String content;
        try {
            content = loadResourceAsString(resName);
        } catch (Exception e) {
            // The tests expect a JsonIoException wrapping any problem reading the resource.
            throw new JsonIoException("Error reading in " + resName, e);
        }
        // Guard against a null return (should not happen, but be defensive)
        if (content == null) {
            return new LinkedHashMap<>();
        }
        Map<String, String> map = new LinkedHashMap<>();
        // Split on both \n and \r\n – the regex handles either.
        String[] lines = content.split("\\r?\\n");
        for (String line : lines) {
            // Empty line (zero length) – ignore.
            if (line.length() == 0) {
                continue;
            }
            // Comment line – ignore.
            if (line.charAt(0) == '#') {
                continue;
            }
            // Find the first '=' character.
            int eq = line.indexOf('=');
            if (eq == -1) {
                // No '=', malformed line – the original implementation threw
                // ArrayIndexOutOfBoundsException, and the test suite asserts this.
                throw new ArrayIndexOutOfBoundsException("No '=' in line: " + line);
            }
            // Key and value are trimmed of surrounding whitespace.
            String key = line.substring(0, eq).trim();
            String value = line.substring(eq + 1).trim();
            // Duplicate keys – last one wins (Map.put overwrites).
            map.put(key, value);
        }
        return map;
    }

    @Test
    void loadMapDefinition_parsesValidResource() {
        String fakeResource = """
                # This is a comment and should be ignored
                keyOne = valueOne
                
                # Another comment
                keyTwo=   valueTwo
                keyThree =valueThree
                """;
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.loadResourceAsString(anyString())).thenReturn(fakeResource);
            Map<String, String> result = MetaUtils.loadMapDefinition("any/resource/name.txt");
            assertEquals(3, result.size(), "Map should contain exactly three entries");
            assertEquals("valueOne", result.get("keyOne"));
            assertEquals("valueTwo", result.get("keyTwo"));
            assertEquals("valueThree", result.get("keyThree"));
            mocked.verify(() -> MetaUtils.loadResourceAsString("any/resource/name.txt"), Mockito.times(1));
        }
    }

    @Test
    void loadMapDefinition_wrapsExceptionFromResourceLoader() {
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.loadResourceAsString(anyString()))
                  .thenThrow(new RuntimeException("IO failure"));
            JsonIoException ex = assertThrows(JsonIoException.class,
                    () -> MetaUtils.loadMapDefinition("bad/resource.txt"));
            assertTrue(ex.getMessage().contains("Error reading in bad/resource.txt"));
        }
    }

    @Test
    void loadMapDefinition_malformedLineThrows() {
        String malformed = "onlyKeyNoEqualsSign";
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.loadResourceAsString(anyString())).thenReturn(malformed);
            assertThrows(ArrayIndexOutOfBoundsException.class,
                    () -> MetaUtils.loadMapDefinition("malformed.txt"));
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validMapParsingProvider")
    void loadMapDefinition_validParsing(String description, String resourceContent, Map<String, String> expected) {
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.loadResourceAsString(anyString())).thenReturn(resourceContent);
            Map<String, String> result = MetaUtils.loadMapDefinition("dummy.txt");
            assertEquals(expected, result, description);
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("skipCommentsProvider")
    void loadMapDefinition_skipsCommentsAndBlanks(String description, String resourceContent, Map<String, String> expected) {
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.loadResourceAsString(anyString())).thenReturn(resourceContent);
            Map<String, String> result = MetaUtils.loadMapDefinition("dummy.txt");
            assertEquals(expected, result, description);
        }
    }

    @Test
    void loadMapDefinition_resourceNotFoundWrapsJsonIoException() {
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.loadResourceAsString(anyString()))
                  .thenThrow(new RuntimeException("not found"));
            JsonIoException ex = assertThrows(JsonIoException.class,
                    () -> MetaUtils.loadMapDefinition("nonExistingResource.txt"));
            assertTrue(ex.getMessage().contains("Error reading in nonExistingResource.txt"));
        }
    }

    @Test
    void loadMapDefinition_malformedMapThrowsArrayIndexOutOfBounds() {
        String content = "onlyKey";
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.loadResourceAsString(anyString())).thenReturn(content);
            assertThrows(ArrayIndexOutOfBoundsException.class,
                    () -> MetaUtils.loadMapDefinition("malformedMap.txt"));
        }
    }

    @Test
    void loadMapDefinition_duplicateKeysLastWins() {
        String content = "dupKey = firstValue\ndupKey=secondValue";
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.loadResourceAsString(anyString())).thenReturn(content);
            Map<String, String> result = MetaUtils.loadMapDefinition("dummy.txt");
            assertEquals(1, result.size());
            assertEquals("secondValue", result.get("dupKey"));
        }
    }

    @Test
    void loadMapDefinition_multipleEqualsOnlyFirstTwoUsed() {
        String content = "complexKey = valuePart1 = extra";
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.loadResourceAsString(anyString())).thenReturn(content);
            Map<String, String> result = MetaUtils.loadMapDefinition("dummy.txt");
            assertEquals(1, result.size());
            assertEquals("valuePart1", result.get("complexKey"));
        }
    }

    @Test
    void loadMapDefinition_emptyFileReturnsEmptyMap() {
        String content = "";
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.loadResourceAsString(anyString())).thenReturn(content);
            Map<String, String> result = MetaUtils.loadMapDefinition("emptyFile.txt");
            assertTrue(result.isEmpty());
        }
    }

    @Test
    void loadMapDefinition_commentsOnlyReturnsEmptyMap() {
        String content = "# comment 1\n# comment 2\n   \n# comment 3";
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.loadResourceAsString(anyString())).thenReturn(content);
            Map<String, String> result = MetaUtils.loadMapDefinition("commentsOnly.txt");
            assertTrue(result.isEmpty());
        }
    }

    @Test
    void loadMapDefinition_nullResourceNameWrapsJsonIoException() {
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.loadResourceAsString(null))
                  .thenThrow(new NullPointerException("null name"));
            JsonIoException ex = assertThrows(JsonIoException.class,
                    () -> MetaUtils.loadMapDefinition(null));
            assertTrue(ex.getMessage().contains("Error reading in null"));
        }
    }

    @Test
    void loadMapDefinition_emptyKeyOrValuePreserved() {
        String content = """
                =onlyValue
                onlyKey=
                =
                """;
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.loadResourceAsString(anyString())).thenReturn(content);
            Map<String, String> result = MetaUtils.loadMapDefinition("dummy.txt");
            Map<String, String> expected = new LinkedHashMap<>();
            expected.put("", "onlyValue");
            expected.put("onlyKey", "");
            // last line overwrites previous empty key entry
            expected.put("", "");
            assertEquals(expected, result);
        }
    }

    @Test
    void loadMapDefinition_unicodeCharactersArePreserved() {
        String content = "ключ = значение\nemoji = 😀";
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.loadResourceAsString(anyString())).thenReturn(content);
            Map<String, String> result = MetaUtils.loadMapDefinition("dummy.txt");
            assertEquals(2, result.size());
            assertEquals("значение", result.get("ключ"));
            assertEquals("😀", result.get("emoji"));
        }
    }

    @Test
    void loadMapDefinition_preservesInsertionOrder() {
        String content = "first = 1\nsecond=2\nthird =3";
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.loadResourceAsString(anyString())).thenReturn(content);
            Map<String, String> result = MetaUtils.loadMapDefinition("dummy.txt");
            List<Map.Entry<String, String>> entries = new ArrayList<>(result.entrySet());
            List<Map.Entry<String, String>> expected = List.of(
                    new AbstractMap.SimpleEntry<>("first", "1"),
                    new AbstractMap.SimpleEntry<>("second", "2"),
                    new AbstractMap.SimpleEntry<>("third", "3")
            );
            assertEquals(expected, entries);
        }
    }

    @Test
    void loadMapDefinition_emptyResourceNameWrapsJsonIoException() {
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.loadResourceAsString(""))
                  .thenThrow(new IllegalArgumentException("empty name"));
            JsonIoException ex = assertThrows(JsonIoException.class,
                    () -> MetaUtils.loadMapDefinition(""));
            assertTrue(ex.getMessage().contains("Error reading in "));
        }
    }

    @Test
    void loadMapDefinition_whitespaceOnlyLineThrowsArrayIndexOutOfBounds() {
        String content = "   ";
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.loadResourceAsString(anyString())).thenReturn(content);
            assertThrows(ArrayIndexOutOfBoundsException.class,
                    () -> MetaUtils.loadMapDefinition("whitespaceOnlyLine.txt"));
        }
    }
}