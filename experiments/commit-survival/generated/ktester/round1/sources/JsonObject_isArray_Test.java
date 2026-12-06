package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonObject_isArray_Test {

    private JsonObject jsonObject;

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
    }

    private static Stream<Arguments> targetNotNullProvider() {
        return Stream.of(// array case
        Arguments.of(new int[] { 1, 2, 3 }, true), // non‑array case
        Arguments.of("just a string", false));
    }

    /**
     * Verify the default state – no target, no JSON‑array representation.
     */
    @Test
    void isArray_defaultIsFalse() {
        assertFalse(jsonObject.isArray(), "A freshly created JsonObject without a JSON array should not be reported as an array");
    }

    /**
     * When a JSON array is supplied via {@link JsonObject#setJsonArray(Object[])},
     * {@code isArray()} must return {@code true}. The same call also guarantees that
     * the object is not considered a collection or a map.
     */
    @Test
    void isArray_afterSetJsonArray_isTrue() {
        Object[] data = { "alpha", "beta", "gamma" };
        jsonObject.setJsonArray(data);
        assertTrue(jsonObject.isArray(), "JsonObject should report true after a JSON array is set");
        assertFalse(jsonObject.isCollection(), "JsonObject with a JSON array must not be a collection");
        assertFalse(jsonObject.isMap(), "JsonObject with a JSON array must not be a map");
    }

    /**
     * If the underlying {@code target} is an actual Java array, {@code isArray()}
     * must return {@code true}. The public method {@link JsonObject#setFinishedTarget(Object, boolean)}
     * can be used to inject such a target.
     */
    @Test
    void isArray_whenTargetIsJavaArray_isTrue() {
        String[] javaArray = { "one", "two" };
        // The second argument (isFinished) does not affect the behaviour of isArray().
        jsonObject.setFinishedTarget(javaArray, true);
        assertTrue(jsonObject.isArray(), "JsonObject should report true when its internal target is a Java array");
    }

    /**
     * When the internal {@code javaType} represents an array class and the target is still {@code null},
     * {@code isArray()} must also return {@code true}. The {@code setJavaType} method is inherited
     * from {@link JsonValue} (the superclass of {@link JsonObject}) and is public.
     */
    @Test
    void isArray_whenJavaTypeIsArrayClass_isTrue() {
        // The JsonValue class (super‑class) exposes a public setter for the Java type.
        jsonObject.setJavaType(int[].class);
        assertTrue(jsonObject.isArray(), "JsonObject should report true when its javaType is an array class and target is null");
    }

    /**
     * Target is non‑null. The method should delegate to {@code target.getClass().isArray()}.
     */
    @ParameterizedTest(name = "{index} => target={0}, expected={1}")
    @MethodSource("targetNotNullProvider")
    void isArray_targetNotNull(Object target, boolean expected) {
        // The second argument (isFinished) does not affect isArray().
        jsonObject.setFinishedTarget(target, true);
        assertEquals(expected, jsonObject.isArray(), "isArray() with target of type " + target.getClass().getName() + " should be " + expected);
    }

    /**
     * javaType is a non‑array class while target remains {@code null}.
     */
    @Test
    void isArray_javaTypeNonArray_isFalse() {
        jsonObject.setJavaType(String.class);
        assertFalse(jsonObject.isArray(), "JsonObject should report false when javaType is a non‑array class and target is null");
    }

    /**
     * Map representation indicates an array: {@code ITEMS} present, {@code KEYS} absent.
     */
    @Test
    void isArray_mapIndicatesArray_isTrue() {
        // Populate the internal map with the "items" entry only.
        jsonObject.put("items", new Object[] { "a", "b", "c" });
        // Ensure "keys" is NOT present.
        assertFalse(jsonObject.containsKey("keys"));
        assertTrue(jsonObject.isArray(), "When only ITEMS is present (no KEYS) the JsonObject should be considered an array");
    }

    /**
     * Map representation indicates NOT an array because {@code ITEMS} is missing.
     */
    @Test
    void isArray_mapMissingItems_isFalse() {
        // No "items" entry at all – maybe add some unrelated entry.
        jsonObject.put("foo", "bar");
        assertFalse(jsonObject.isArray(), "When ITEMS key is absent the JsonObject must not be considered an array");
    }

    /**
     * Map representation indicates NOT an array because both {@code ITEMS} and {@code KEYS}
     * are present – the presence of KEYS overrides the array‑like hint.
     */
    @Test
    void isArray_mapItemsAndKeysPresent_isFalse() {
        jsonObject.put("items", new Object[] { "x", "y" });
        jsonObject.put("keys", new Object[] { "k1", "k2" });
        assertTrue(jsonObject.containsKey("items"));
        assertTrue(jsonObject.containsKey("keys"));
        assertFalse(jsonObject.isArray(), "When both ITEMS and KEYS are present the JsonObject should not be reported as an array");
    }
}
