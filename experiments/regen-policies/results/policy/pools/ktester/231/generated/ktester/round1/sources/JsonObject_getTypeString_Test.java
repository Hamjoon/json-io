package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonObject_getTypeString_Test {

    /**
     * Instance used in the individual test cases.
     */
    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh JsonObject for each test to avoid cross‑test contamination.
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helpful if future tests add heavy resources.
        jsonObject = null;
    }

    /**
     * Supplies the arguments for {@link #getTypeString_returnsExpectedValue(String, String)}.
     */
    private static Stream<Arguments> provideVariousTypeStrings() {
        return Stream.of(Arguments.of("", "After calling setTypeString(\"\") (empty string), the getter must return the exact empty string."), Arguments.of("CustomType", "After setting a non‑empty regular value with setTypeString(\"CustomType\"), getTypeString() should return that same value."), Arguments.of("特殊字符🚀", "When typeString contains Unicode and emoji characters, getTypeString() must return the exact string preserving all characters."), Arguments.of("   ", "After calling setTypeString(\"   \") with a string consisting solely of spaces, getTypeString() should return exactly the same three‑space string."), Arguments.of("\n\t\r", "Set the type string to a sequence of control characters (newline, tab, carriage‑return); the getter must return the identical control‑character string."), Arguments.of("\"quotes' and \\backslashes\\", "When setTypeString is given a string containing double quotes, single quotes and backslashes (\"\\\"quotes' and \\\\backslashes\\\\\"), getTypeString() must preserve all punctuation exactly."));
    }

    /**
     * The {@code typeString} field should be {@code null} when a JsonObject is newly created.
     */
    @Test
    void getTypeString_returnsNullByDefault() {
        assertNull(jsonObject.getTypeString(), "A newly constructed JsonObject should have a null typeString");
    }

    /**
     * Setting a non‑null type string should be reflected by the getter.
     */
    @Test
    void getTypeString_returnsValueSetViaSetter() {
        String expected = "com.example.MyClass";
        jsonObject.setTypeString(expected);
        assertEquals(expected, jsonObject.getTypeString(), "getTypeString should return the value previously set via setTypeString");
    }

    /**
     * Setting a null type string should reset the getter to return null.
     */
    @Test
    void getTypeString_returnsNullWhenSetToNull() {
        jsonObject.setTypeString("some.Type");
        // Verify the setter worked first
        assertEquals("some.Type", jsonObject.getTypeString());
        // Now reset to null
        jsonObject.setTypeString(null);
        assertNull(jsonObject.getTypeString(), "After setting typeString to null, getTypeString should return null");
    }

    /**
     * Re‑setting the same value should keep the getter consistent.
     */
    @Test
    void getTypeString_isIdempotentWhenSettingSameValueMultipleTimes() {
        String value = "org.sample.Type";
        jsonObject.setTypeString(value);
        assertEquals(value, jsonObject.getTypeString());
        // Set the same value again
        jsonObject.setTypeString(value);
        assertEquals(value, jsonObject.getTypeString(), "Repeatedly setting the same typeString should not change the returned value");
    }

    /**
     * Changing the external String reference after setting should not affect the stored value
     * (demonstrates immutability of String).
     */
    @Test
    void getTypeString_immutableStringBehaviour() {
        StringBuilder mutable = new StringBuilder("original");
        // creates a distinct String instance
        String initial = mutable.toString();
        jsonObject.setTypeString(initial);
        // Mutate the original StringBuilder – the stored string must stay unchanged.
        mutable.append("-modified");
        assertEquals("original", jsonObject.getTypeString(), "The stored typeString should remain unchanged after external mutation of the source");
    }

    /**
     * Verify a variety of strings (empty, normal, whitespace, control characters,
     * Unicode/emoji and punctuation) are stored and returned unchanged.
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("provideVariousTypeStrings")
    void getTypeString_returnsExpectedValue(String expected, String description) {
        jsonObject.setTypeString(expected);
        assertEquals(expected, jsonObject.getTypeString(), description);
    }

    /**
     * Very long strings must be handled without truncation or corruption.
     */
    @Test
    void getTypeString_returnsVeryLongString() {
        // Build a string of 5 000 'a' characters (well beyond typical line lengths)
        StringBuilder sb = new StringBuilder(5000);
        for (int i = 0; i < 5000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        jsonObject.setTypeString(longString);
        assertEquals(longString, jsonObject.getTypeString(), "The getter should return the exact very‑long string that was set.");
    }

    /**
     * After setting a value, a subsequent set overwrites the previous value.
     */
    @Test
    void getTypeString_multipleUpdates_lastValueWins() {
        jsonObject.setTypeString("First");
        jsonObject.setTypeString("Second");
        assertEquals("Second", jsonObject.getTypeString(), "After calling setTypeString(\"First\") and then setTypeString(\"Second\"), getTypeString() must return \"Second\".");
    }

    /**
     * Setting the same value twice must leave the stored value unchanged.
     */
    @Test
    void getTypeString_idempotentSet_sameValueTwice() {
        jsonObject.setTypeString("Same");
        jsonObject.setTypeString("Same");
        assertEquals("Same", jsonObject.getTypeString(), "Calling setTypeString(\"Same\") twice should not change the stored value.");
    }

    /**
     * clear() should not affect the stored typeString.
     */
    @Test
    void getTypeString_afterClear_mapEntriesDoNotAffectTypeString() {
        jsonObject.setTypeString("BeforeClear");
        // clears map entries, not the typeString field
        jsonObject.clear();
        assertEquals("BeforeClear", jsonObject.getTypeString(), "Calling clear() must not modify the previously set typeString.");
    }

    /**
     * putAll(emptyMap) should not affect the stored typeString.
     */
    @Test
    void getTypeString_afterPutAll_emptyMapDoesNotAffectTypeString() {
        jsonObject.setTypeString("BeforePutAll");
        // no entries added
        jsonObject.putAll(Collections.emptyMap());
        assertEquals("BeforePutAll", jsonObject.getTypeString(), "Calling putAll with an empty map must not modify the previously set typeString.");
    }
}
