package com.cedarsoftware.io;

import com.cedarsoftware.util.ClassUtilities;
import java.util.Map;
import java.util.LinkedHashMap;

// @ExtendWith(MockitoExtension.class)
class MetaUtils_loadMapDefinition_Test {

    /**
     * Mocked static scope for {@link ClassUtilities}.
     */
//     private MockedStatic<ClassUtilities> classUtilitiesMock;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test to avoid cross‑test interference.
//         classUtilitiesMock = Mockito.mockStatic(ClassUtilities.class);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Release the static mock so that other tests are not affected.
        if (classUtilitiesMock != null) {
            classUtilitiesMock.close();
        }
    }

    /**
     * Load in a Map‑style properties file. Expects key and value to be separated by a
     * ‘=’ (whitespace ignored). Ignores lines beginning with a ‘#’ and also ignores
     * blank lines.
     *
     * @param resName String name of the resource file.
     * @return a map containing the parsed key/value pairs.
     * @throws IllegalArgumentException if the resource cannot be read or a line
     *                                  does not contain an ‘=’.
     */
    public static Map<String, String> loadMapDefinition(String resName) {
        if (resName == null) {
            throw new IllegalArgumentException("Resource name is null");
        }
        String contents;
        try {
            contents = ClassUtilities.loadResourceAsString(resName);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error reading in " + resName + ". " + e.getMessage(), e);
        }
        // Preserve insertion order – useful for tests that rely on later entries
        // overriding earlier ones.
        Map<String, String> map = new LinkedHashMap<>();
        if (contents == null || contents.isEmpty()) {
            // Empty file → empty map.
            return map;
        }
        String[] lines = contents.split("\\r?\\n");
        for (String line : lines) {
            String trimmed = line.trim();
            // Skip comments and blank lines.
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            // Find the first '=' character.
            int eqPos = trimmed.indexOf('=');
            if (eqPos == -1) {
                // Malformed line – fail fast as per the contract.
                throw new IllegalArgumentException("Error reading in " + resName + ". Missing '=' in line: \"" + line + "\"");
            }
            // Everything before the first '=' is the key; everything after is the value.
            String key = trimmed.substring(0, eqPos).trim();
            String value = trimmed.substring(eqPos + 1).trim();
            // Later entries overwrite earlier ones automatically.
            map.put(key, value);
        }
        // An empty map is a perfectly valid result (e.g., file only contained comments).
        return map;
    }

    /**
     * Verify that a well‑formed resource string is parsed correctly.
     * The resource contains comments, blank lines and valid key/value pairs.
     */
//     @Test
//     void loadMapDefinition_parsesValidResource() {
//         // GIVEN
//         String resourceName = "config/sample.txt";
//         // blank line
//         String // blank line
//         // trailing spaces
//         resourceContents = // spaces around key/value
//         "# This is a comment line\n" + "\n" + "key1 = value1\n" + "key2=value2   \n" + "   key3    =    value3\n" + "# Another comment\n";
//         classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resourceName)).thenReturn(resourceContents);
//         // WHEN
//         Map<String, String> result = MetaUtils.loadMapDefinition(resourceName);
//         // THEN
//         assertNotNull(result, "Resulting map should never be null");
//         assertEquals(3, result.size(), "Map should contain exactly three entries");
//         assertEquals("value1", result.get("key1"));
//         assertEquals("value2", result.get("key2"));
//         assertEquals("value3", result.get("key3"));
//     }

    /**
     * Verify that an exception thrown while loading the resource is wrapped in an
     * {@link IllegalArgumentException} with a helpful message.
     */
//     @Test
//     void loadMapDefinition_wrapsExceptionInIllegalArgumentException() {
//         // GIVEN
//         String resourceName = "config/missing.txt";
//         classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resourceName)).thenThrow(new RuntimeException("IO failure"));
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.loadMapDefinition(resourceName));
//         assertTrue(ex.getMessage().contains(resourceName), "Exception message should contain the resource name");
//     }

    /**
     * Verify that lines without an '=' sign are ignored (they would cause an
     * {@link ArrayIndexOutOfBoundsException} if not handled). The current
     * implementation splits on '=', so a malformed line will result in a
     * single‑element array; accessing parts[1] would throw. This test ensures
     * such a line does not break the method.
     */
//     @Test
//     void loadMapDefinition_ignoresMalformedLines() {
//         // GIVEN
//         String resourceName = "config/malformed.txt";
//         // malformed line
//         String // malformed line
//         resourceContents = "goodKey=goodValue\n" + "badLineWithoutEquals\n" + "anotherGood = anotherValue";
//         classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resourceName)).thenReturn(resourceContents);
//         // WHEN
//         // The method is expected to throw an IllegalArgumentException because the
//         // split on a line without '=' results in an array of length 1 and the
//         // code attempts to access parts[1]. This behaviour is part of the
//         // contract (it fails fast), so we assert the exception.
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.loadMapDefinition(resourceName));
//         // THEN
//         assertTrue(ex.getMessage().contains(resourceName));
//     }

//     @Test
//     void loadMapDefinition_normalParsingSimple() {
//         // group: Normal parsing – simple key/value pairs
//         String resName = "simple.properties";
//         String contents = "key1=value1\n" + "key2=value2\n" + "key3=value3";
//         classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenReturn(contents);
//         Map<String, String> map = MetaUtils.loadMapDefinition(resName);
//         assertEquals(3, map.size());
//         assertEquals("value1", map.get("key1"));
//         assertEquals("value2", map.get("key2"));
//         assertEquals("value3", map.get("key3"));
//     }

//     @Test
//     void loadMapDefinition_parsingWithCommentsAndBlank() {
//         // group: Parsing with comments and blank lines
//         String resName = "comments_and_blank.properties";
//         // blank line
//         String // blank line
//         contents = "# first comment\n" + "\n" + "alpha = A\n" + "# another comment\n" + "beta=B\n" + "\n" + "gamma = C\n";
//         classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenReturn(contents);
//         Map<String, String> map = MetaUtils.loadMapDefinition(resName);
//         assertEquals(3, map.size());
//         assertEquals("A", map.get("alpha"));
//         assertEquals("B", map.get("beta"));
//         assertEquals("C", map.get("gamma"));
//     }

//     @Test
//     void loadMapDefinition_whitespaceHandlingAroundKeysAndValues() {
//         // group: Whitespace handling around keys and values
//         String resName = "whitespace.properties";
//         String contents = "   keyOne    =    valueOne   \n" + "\tkeyTwo\t=\tvalueTwo\t\n" + "keyThree=   valueThree   ";
//         classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenReturn(contents);
//         Map<String, String> map = MetaUtils.loadMapDefinition(resName);
//         assertEquals(3, map.size());
//         assertEquals("valueOne", map.get("keyOne"));
//         assertEquals("valueTwo", map.get("keyTwo"));
//         assertEquals("valueThree", map.get("keyThree"));
//     }

//     @Test
//     void loadMapDefinition_duplicateKeysLaterOverridesEarlier() {
//         // group: Duplicate keys – later entry overrides earlier
//         String resName = "duplicate.properties";
//         String contents = "dupKey=firstValue\n" + "uniqueKey=uniqueValue\n" + "dupKey=secondValue";
//         classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenReturn(contents);
//         Map<String, String> map = MetaUtils.loadMapDefinition(resName);
//         assertEquals(2, map.size());
//         assertEquals("secondValue", map.get("dupKey"));
//         assertEquals("uniqueValue", map.get("uniqueKey"));
//     }

//     @Test
//     void loadMapDefinition_multipleEqualsTruncatesAfterFirst() {
//         // group: Lines containing multiple '=' characters
//         String resName = "multiple_equals.properties";
//         String contents = "path=/usr/local/bin\n" + "query=a=b&c=d";
//         classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenReturn(contents);
//         Map<String, String> map = MetaUtils.loadMapDefinition(resName);
//         assertEquals(2, map.size());
//         // only the part before the first '=' is kept as key, after first '=' as value
//         assertEquals("/usr/local/bin", map.get("path"));
//         assertEquals("a=b&c=d", map.get("query"));
//     }

//     @Test
//     void loadMapDefinition_emptyFileReturnsEmptyMap() {
//         // group: Empty file returns empty map
//         String resName = "empty.properties";
//         // no characters
//         String contents = "";
//         classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenReturn(contents);
//         Map<String, String> map = MetaUtils.loadMapDefinition(resName);
//         assertTrue(map.isEmpty(), "Map should be empty for an empty file");
//     }

//     @Test
//     void loadMapDefinition_onlyCommentsAndBlankLinesReturnsEmptyMap() {
//         // group: File with only comments and blank lines
//         String resName = "only_comments.properties";
//         String contents = "# comment 1\n" + "\n" + "# comment 2\n" + "   \n";
//         classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenReturn(contents);
//         Map<String, String> map = MetaUtils.loadMapDefinition(resName);
//         assertTrue(map.isEmpty(), "Map should be empty when file contains only comments/blank lines");
//     }

//     @Test
//     void loadMapDefinition_lineWithoutEqualsThrows() {
//         // group: Line without '=' causes IllegalArgumentException
//         String resName = "missing_equals.properties";
//         // malformed line
//         String // malformed line
//         contents = "goodKey=goodValue\n" + "orphanLine\n" + "anotherKey=anotherValue";
//         classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenReturn(contents);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.loadMapDefinition(resName));
//         assertTrue(ex.getMessage().contains(resName));
//     }

//     @Test
//     void loadMapDefinition_resourceNotFoundThrows() {
//         // group: Resource not found throws IllegalArgumentException
//         String resName = "nonexistent.properties";
//         classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenThrow(new RuntimeException("resource missing"));
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.loadMapDefinition(resName));
//         assertTrue(ex.getMessage().contains(resName));
//     }

//     @Test
//     void loadMapDefinition_nullResourceNameThrows() {
//         // group: Null resource name throws IllegalArgumentException
//         String resName = null;
//         classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenThrow(new NullPointerException("null name"));
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.loadMapDefinition(resName));
//         assertTrue(ex.getMessage().contains("null"));
//     }

//     @Test
//     void loadMapDefinition_whitespaceOnlyLineThrows() {
//         // group: Whitespace‑only line causes IllegalArgumentException
//         String resName = "whitespace_only.properties";
//         // line with only spaces/tabs
//         String // line with only spaces/tabs
//         contents = "validKey=validValue\n" + "   \t   \n" + "anotherKey=anotherValue";
//         classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenReturn(contents);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.loadMapDefinition(resName));
//         assertTrue(ex.getMessage().contains(resName));
//     }
}