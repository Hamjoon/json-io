package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import com.cedarsoftware.util.ClassUtilities;

@ExtendWith(MockitoExtension.class)
class MetaUtils_loadMapDefinition_Test {

    /**
     * Mocked static holder for {@link ClassUtilities}.
     */
    private MockedStatic<ClassUtilities> classUtilitiesMock;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh mock for each test method – prevents cross‑test contamination.
        classUtilitiesMock = mockStatic(ClassUtilities.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock – important to avoid interference with other tests.
        if (classUtilitiesMock != null) {
            classUtilitiesMock.close();
        }
    }

    @Test
    void loadMapDefinition_returnsParsedMap_whenResourceIsValid() {
        // given
        String resourceName = "testConfig.txt";
        String resourceContent = """
            # This is a comment line
            key1 = value1
            
            key2=   value 2
            # Another comment
            key3= value3
            """;
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resourceName)).thenReturn(resourceContent);
        // when
        Map<String, String> result = MetaUtils.loadMapDefinition(resourceName);
        // then
        assertNotNull(result, "Resulting map should never be null");
        assertEquals(3, result.size(), "Map should contain exactly three entries");
        assertEquals("value1", result.get("key1"));
        assertEquals("value 2", result.get("key2"));
        assertEquals("value3", result.get("key3"));
    }

    @Test
    void loadMapDefinition_throwsIllegalArgumentException_whenResourceLoadingFails() {
        // given
        String resourceName = "nonexistent.txt";
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resourceName)).thenThrow(new RuntimeException("IO failure"));
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.loadMapDefinition(resourceName));
        assertTrue(ex.getMessage().contains("Error reading in " + resourceName), "Exception message should contain the resource name");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void loadMapDefinition_normalCase() {
        // given
        String resName = "normal.properties";
        String content = """
            key1=value1
            key2=value2
            key3=value3
            """;
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenReturn(content);
        // when
        Map<String, String> result = MetaUtils.loadMapDefinition(resName);
        // then
        assertEquals(Map.of("key1", "value1", "key2", "value2", "key3", "value3"), result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void loadMapDefinition_whitespaceAndComments() {
        // given
        String resName = "whitespace_and_comments.properties";
        String content = """
            # comment line
            alpha   =   a
            
            # another comment
            beta= b
            """;
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenReturn(content);
        // when
        Map<String, String> result = MetaUtils.loadMapDefinition(resName);
        // then
        assertEquals(Map.of("alpha", "a", "beta", "b"), result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void loadMapDefinition_duplicateKeys() {
        // given
        String resName = "duplicate_keys.properties";
        String content = """
            dup=first
            dup=second
            """;
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenReturn(content);
        // when
        Map<String, String> result = MetaUtils.loadMapDefinition(resName);
        // then
        assertEquals(1, result.size());
        assertEquals("second", result.get("dup"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void loadMapDefinition_extraEquals() {
        // given
        String resName = "extra_equals.properties";
        String content = """
            path=/usr/local=ignoredPart
            url=http://example.com?param=1=extra
            """;
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenReturn(content);
        // when
        Map<String, String> result = MetaUtils.loadMapDefinition(resName);
        // then
        assertEquals(Map.of("path", "/usr/local", "url", "http://example.com?param=1"), result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void loadMapDefinition_missingEquals() {
        // given
        String resName = "missing_equals.properties";
        String content = """
            keyWithoutEquals
            """;
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenReturn(content);
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.loadMapDefinition(resName));
        assertTrue(ex.getMessage().contains("Error reading in " + resName));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void loadMapDefinition_resourceNotFound() {
        // given
        String resName = "nonexistent.properties";
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenThrow(new RuntimeException("IO failure"));
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.loadMapDefinition(resName));
        assertTrue(ex.getMessage().contains("Error reading in " + resName));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void loadMapDefinition_emptyFile() {
        // given
        String resName = "empty.properties";
        // completely empty
        String content = "";
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenReturn(content);
        // when
        Map<String, String> result = MetaUtils.loadMapDefinition(resName);
        // then
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Result should be an empty map");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void loadMapDefinition_nullResName() {
        // given
        String resName = null;
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenThrow(new NullPointerException("null name"));
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.loadMapDefinition(resName));
        assertTrue(ex.getMessage().contains("Error reading in null"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void loadMapDefinition_nullContent() {
        // given
        String resName = "null_content.properties";
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenReturn(// simulate null content
        null);
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.loadMapDefinition(resName));
        assertTrue(ex.getMessage().contains("Error reading in " + resName));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void loadMapDefinition_whitespaceOnlyLine() {
        // given
        String resName = "whitespace_only.properties";
        // whitespace but not empty
        String content = "   \t   ";
        classUtilitiesMock.when(() -> ClassUtilities.loadResourceAsString(resName)).thenReturn(content);
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MetaUtils.loadMapDefinition(resName));
        assertTrue(ex.getMessage().contains("Error reading in " + resName));
    }
}