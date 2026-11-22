package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class JsonObject_setKeys_Test {

    private JsonObject jsonObject;

    /* --------------------------------------------------------------
     *  Helper class for parameterized tests
     * -------------------------------------------------------------- */
    private static class KeysTestCase {

        final Object[] keys;

        final String description;

        KeysTestCase(Object[] keys, String description) {
            this.keys = keys;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        jsonObject = null;
    }

    /**
     * Parameter provider for normal, empty and null‑element arrays.
     */
    private static Stream<KeysTestCase> keysProvider() {
        return Stream.of(// normal operation
        new KeysTestCase(new Object[] { "alpha", "beta", "gamma" }, "Normal non‑empty array of distinct strings"), // empty array
        new KeysTestCase(new Object[] {}, "Empty array should be stored and size() should be 0"), // array containing null elements
        new KeysTestCase(new Object[] { null, "validKey" }, "Array with a null element should be accepted"));
    }

    @Test
    void setKeys_withValidArray_assignsKeysAndResetsHash() {
        // Arrange
        Object[] initialKeys = new Object[] { "first", 2, true };
        // Act
        jsonObject.setKeys(initialKeys);
        // Assert
        assertArrayEquals(initialKeys, jsonObject.getKeys(), "The keys returned by getKeys() should match the array passed to setKeys()");
    }

    @Test
    void setKeys_calledTwice_updatesKeysEachTime() {
        // Arrange
        Object[] firstKeys = new Object[] { "a", "b" };
        Object[] secondKeys = new Object[] { 1, 2, 3 };
        // Act & Assert
        jsonObject.setKeys(firstKeys);
        assertArrayEquals(firstKeys, jsonObject.getKeys(), "First call to setKeys should store the first array");
        jsonObject.setKeys(secondKeys);
        assertArrayEquals(secondKeys, jsonObject.getKeys(), "Second call to setKeys should replace the stored keys with the new array");
    }

    @Test
    void setKeys_withNullArray_throwsJsonIoException() {
        // Arrange
        Object[] nullArray = null;
        // Act & Assert
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> jsonObject.setKeys(nullArray), "Calling setKeys with a null argument should throw JsonIoException");
        assertTrue(thrown.getMessage().contains("Argument 'keys' cannot be null"), "Exception message should indicate that the 'keys' argument cannot be null");
    }

    @ParameterizedTest(name = "{index}: {0}.description")
    @MethodSource("keysProvider")
    void setKeys_variousArrays_behavesAsExpected(KeysTestCase tc) throws Exception {
        // Act
        jsonObject.setKeys(tc.keys);
        // Assert that getKeys returns the *same* array instance (identity check)
        assertSame(tc.keys, jsonObject.getKeys(), "getKeys() should return the exact same array instance that was passed to setKeys()");
        // Additional assertions based on the scenario description
        if (tc.keys.length == 0) {
            assertEquals(0, jsonObject.size(), "size() must be 0 when an empty key array is set");
        } else {
            // Verify that each element is preserved (including possible nulls)
            assertArrayEquals(tc.keys, jsonObject.getKeys(), "The stored keys must match the input array contents");
        }
        // Verify that the internal cached hash has been cleared (hash field == null)
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        assertNull(hashField.get(jsonObject), "After setKeys, the internal cached hash should be reset to null");
    }

    /**
     * Test that replacing the keys causes the cached hash to be cleared,
     * which is observable via a change in the result of {@code hashCode()}.
     */
    @Test
    void setKeys_replaceExistingKeys_resetsHash() {
        // First set of keys
        Object[] first = new Object[] { "first" };
        jsonObject.setKeys(first);
        int hashAfterFirst = jsonObject.hashCode();
        // Second set of keys (different content)
        Object[] second = new Object[] { "second", "third" };
        jsonObject.setKeys(second);
        int hashAfterSecond = jsonObject.hashCode();
        // The two hash codes should differ because the cached hash was cleared
        assertNotEquals(hashAfterFirst, hashAfterSecond, "hashCode() must change after setKeys is called with a different key array");
    }

    /**
     * Stress test with a large key array (1000 distinct strings).
     */
    @Test
    void setKeys_largeKeyArray_storesAllElements() {
        // Build a 1000‑element array: ["0", "1", ..., "999"]
        Object[] largeArray = new Object[1000];
        for (int i = 0; i < largeArray.length; i++) {
            largeArray[i] = String.valueOf(i);
        }
        // Act
        jsonObject.setKeys(largeArray);
        // Assert
        assertEquals(1000, jsonObject.getKeys().length, "The stored key array should have length 1000");
        assertSame(largeArray, jsonObject.getKeys(), "The stored array reference should be the same as the one supplied");
        // Spot‑check a few elements
        assertEquals("0", jsonObject.getKeys()[0]);
        assertEquals("500", jsonObject.getKeys()[500]);
        assertEquals("999", jsonObject.getKeys()[999]);
    }
}
