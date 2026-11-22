package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// retained from the template; not used here
@ExtendWith(MockitoExtension.class)
class JsonObject_isMap_Test {

    /**
     * Supplies all test scenarios extracted from the JSON description.
     *
     * Each {@link Arguments} instance contains:
     * <ol>
     *   <li>description</li>
     *   <li>target object (or {@code null})</li>
     *   <li>type class (or {@code null}) – this is the raw type used by {@code isMap()}</li>
     *   <li>expected boolean result</li>
     * </ol>
     */
    private static Stream<Arguments> provideIsMapCases() {
        return Stream.of(// ----- branch‑coverage group -----
        Arguments.of("target is a Map instance; the first part of the OR expression evaluates to true, so isMap() returns true regardless of type.", new HashMap<>(), null, true), Arguments.of("target is not a Map and type is null, so both sides of the OR are false; isMap() should return false.", new Object(), null, false), Arguments.of("target is not a Map, but type is non‑null and getRawType() returns a class that implements Map (HashMap). The second part of the OR evaluates to true, so isMap() returns true.", new Object(), HashMap.class, true), Arguments.of("target is not a Map and type is non‑null, but getRawType() returns a class that does NOT implement Map (String). Both sides of the OR are false; isMap() returns false.", new Object(), String.class, false), // ----- additional‑coverage group -----
        Arguments.of("target implements Map; type is null. First part of OR is true, so isMap() returns true.", new TreeMap<>(), null, true), Arguments.of("target is a Map, but type is a non‑Map class. The method should still return true because the target check succeeds.", new HashMap<>(), String.class, true), Arguments.of("Both target and type are null; neither side of the OR can be true, so isMap() returns false.", null, null, false), Arguments.of("target is null but type is the Map interface; the second part of the OR evaluates to true, so isMap() returns true.", null, Map.class, true), Arguments.of("target is null and type does not represent a Map; both conditions are false, resulting in false.", null, String.class, false), Arguments.of("target is not a Map, but type is the Map interface; the second condition is true, so isMap() returns true.", new Object(), Map.class, true), Arguments.of("target is not a Map, but type is an abstract class that implements Map; isMap() should return true.", new Object(), AbstractMap.class, true), Arguments.of("target is not a Map, but type is a concrete Map subclass (TreeMap); isMap() returns true.", new Object(), TreeMap.class, true));
    }

    /**
     * Utility method to set a private field declared in {@link JsonValue}
     * (the superclass of {@link JsonObject}). The field is made accessible,
     * then the supplied value is injected.
     *
     * @param instance the {@link JsonObject} instance whose field is to be set
     * @param fieldName name of the private field (e.g., "target" or "type")
     * @param value the value to assign (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(JsonObject instance, String fieldName, Object value) throws Exception {
        // The fields are declared in the superclass JsonValue
        Field field = JsonValue.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(instance, value);
    }

    /**
     * When the JsonObject holds a concrete {@link Map} as its target,
     * {@code isMap()} must return {@code true}.
     */
    @Test
    void isMap_returnsTrueWhenTargetIsMap() {
        JsonObject jsonObject = new JsonObject();
        // Using the public {@code put} API causes the internal target to become a Map.
        jsonObject.put("key", "value");
        assertTrue(jsonObject.isMap(), "isMap() should be true when the underlying target is a Map");
    }

    /**
     * When the JsonObject does not have a Map target but its declared Java type
     * is a Map (or a subclass thereof), {@code isMap()} must still return {@code true}.
     */
    @Test
    void isMap_returnsTrueWhenJavaTypeIsMapEvenIfTargetIsNotMap() {
        JsonObject jsonObject = new JsonObject();
        // No entries are added, so the internal target is not a Map.
        // Declare the Java type explicitly as a Map subclass.
        jsonObject.setJavaType(LinkedHashMap.class);
        assertTrue(jsonObject.isMap(), "isMap() should be true when the Java type is a Map subclass even if the target is not a Map");
    }

    /**
     * When neither the target nor the declared Java type is a Map,
     * {@code isMap()} must return {@code false}.
     */
    @Test
    void isMap_returnsFalseWhenNeitherTargetNorJavaTypeIsMap() {
        JsonObject jsonObject = new JsonObject();
        // Set a non‑Map Java type (e.g., String) and do not put any map entries.
        jsonObject.setJavaType(String.class);
        jsonObject.setValue("just a plain string");
        assertFalse(jsonObject.isMap(), "isMap() should be false when neither target nor Java type is a Map");
    }

    /**
     * Verify that a concrete {@link HashMap} declared as the Java type also triggers {@code true}.
     */
    @Test
    void isMap_returnsTrueForExplicitHashMapJavaType() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.setJavaType(HashMap.class);
        assertTrue(jsonObject.isMap(), "isMap() should be true when the Java type is HashMap");
    }

    /**
     * Parameterised test that directly manipulates the private {@code target}
     * and {@code type} fields of {@link JsonObject} to verify the logical
     * branches of {@link JsonObject#isMap()}.
     *
     * @param description textual description of the scenario (used as test name)
     * @param target      value to assign to the private {@code target} field
     * @param type        value to assign to the private {@code type} field (may be {@code null})
     * @param expected    expected result of {@code isMap()}
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideIsMapCases")
    void isMap_parameterised(String description, Object target, Class<?> type, boolean expected) throws Exception {
        JsonObject jsonObject = new JsonObject();
        // Directly set the private fields defined in JsonValue (the superclass)
        setPrivateField(jsonObject, "target", target);
        // type implements java.lang.reflect.Type
        setPrivateField(jsonObject, "type", type);
        assertEquals(expected, jsonObject.isMap(), description);
    }
}