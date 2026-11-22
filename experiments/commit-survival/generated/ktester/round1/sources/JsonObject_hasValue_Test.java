package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
// allows non‑static @MethodSource
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class JsonObject_hasValue_Test {

    /**
     * The object under test – a fresh instance for each test method.
     */
    private JsonObject jsonObject;

    /**
     * The internal {@code VALUE} constant defined in {@link JsonValue}.
     */
    private static String INTERNAL_VALUE_KEY;

    @BeforeAll
    static void initConstants() throws Exception {
        // JsonValue defines a package‑private static final String VALUE.
        // Use reflection to obtain its value for tests that need the exact key.
        Field f = JsonValue.class.getDeclaredField("VALUE");
        f.setAccessible(true);
        INTERNAL_VALUE_KEY = (String) f.get(null);
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        jsonObject = null;
    }

//     private static Stream<Arguments> provideHasValueScenarios() {
//         return Stream.of(// description, setup lambda, expected result
//         Arguments.of("single VALUE entry (via setValue)", (Runnable) () -> jsonObject.setValue("val"), true), Arguments.of("empty object", (Runnable) () -> {
//             /* nothing */
//         }, false), Arguments.of("VALUE entry plus another entry", (Runnable) () -> {
//             jsonObject.setValue(1);
//             jsonObject.put("extra", "x");
//         }, false), Arguments.of("single non‑VALUE entry", (Runnable) () -> jsonObject.put("k", "v"), false), Arguments.of("multiple non‑VALUE entries", (Runnable) () -> {
//             jsonObject.put("a", 1);
//             jsonObject.put("b", 2);
//         }, false), Arguments.of("different String instance equal to VALUE constant", (Runnable) () -> {
//             String other = new String(INTERNAL_VALUE_KEY);
//             jsonObject.put(other, "data");
//         }, true));
//     }

    /**
     * When the JsonObject contains exactly one entry whose key is the special
     * {@code VALUE} key, {@code hasValue()} must return {@code true}.
     *
     * The library provides {@code setValue(Object)} which stores the value
     * under the internal {@code VALUE} key and also ensures the map size is 1.
     */
    @Test
    void hasValue_returnsTrue_forSingleValueEntry() {
        // Arrange – store a value via the public API (uses the internal VALUE key).
        jsonObject.setValue("some value");
        // Act
        boolean result = jsonObject.hasValue();
        // Assert
        assertTrue(result, "hasValue() should be true when a single VALUE entry is present");
    }

    /**
     * An empty JsonObject does not have a value.
     */
    @Test
    void hasValue_returnsFalse_forEmptyObject() {
        // Act
        boolean result = jsonObject.hasValue();
        // Assert
        assertFalse(result, "hasValue() should be false for an empty JsonObject");
    }

    /**
     * If the JsonObject contains the {@code VALUE} entry but also another entry,
     * {@code hasValue()} must return {@code false} because the size is greater
     * than one.
     */
    @Test
    void hasValue_returnsFalse_whenValueEntryPlusOtherEntry() {
        // Arrange – first add the VALUE entry via setValue, then add another key.
        jsonObject.setValue(123);
        jsonObject.put("extraKey", "extraValue");
        // Act
        boolean result = jsonObject.hasValue();
        // Assert
        assertFalse(result, "hasValue() should be false when more than one entry exists");
    }

    /**
     * If the JsonObject contains a single entry that is **not** the {@code VALUE}
     * key, {@code hasValue()} must return {@code false}.
     */
    @Test
    void hasValue_returnsFalse_forSingleNonValueEntry() {
        // Arrange – put a regular key/value pair.
        jsonObject.put("regularKey", "regularValue");
        // Act
        boolean result = jsonObject.hasValue();
        // Assert
        assertFalse(result, "hasValue() should be false when the sole entry is not VALUE");
    }

    @Test
    void hasValue_returnsFalse_forMultipleNonValueEntries() {
        // Arrange – two regular entries, no VALUE key.
        jsonObject.put("k1", "v1");
        jsonObject.put("k2", "v2");
        // Act
        boolean result = jsonObject.hasValue();
        // Assert
        assertFalse(result, "hasValue() should be false when there are multiple entries without VALUE");
    }

    /**
     * The library stores the special key as a {@code String} constant.
     * This test verifies that a *different* {@code String} instance that is
     * {@code .equals()} to the constant is still recognised as the VALUE key.
     */
    @Test
    void hasValue_returnsTrue_whenKeyEqualsValueConstantButIsDifferentInstance() {
        // Arrange – create a new String with the same content as the internal constant.
        String equalButNewInstance = new String(INTERNAL_VALUE_KEY);
        assertNotSame(INTERNAL_VALUE_KEY, equalButNewInstance, "Test setup error: the new key must be a different instance");
        jsonObject.put(equalButNewInstance, "payload");
        // Act
        boolean result = jsonObject.hasValue();
        // Assert
        assertTrue(result, "hasValue() should be true when a single entry's key equals VALUE (by equals) even if it's a different instance");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideHasValueScenarios")
    void hasValue_parameterizedTests(String description, Runnable setup, boolean expected) {
        // Arrange
        setup.run();
        // Act
        boolean actual = jsonObject.hasValue();
        // Assert
        assertEquals(expected, actual, () -> "Scenario '" + description + "' expected hasValue() to be " + expected);
    }
}