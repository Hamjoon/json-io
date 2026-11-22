package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class JsonIo_toObjects_3_Test {

    /**
     * Simple POJO used in the tests.
     */
    public static class Person {

        public String name;

        public int age;

        // Default constructor required for JsonIo to instantiate the class
        public Person() {
        }
    }

    /**
     * Verify that a {@link JsonObject} can be converted to a concrete POJO
     * when {@code readOptions} is {@code null} (the method should use the
     * default {@link ReadOptions} internally).
     */
    @Test
    void toObjects_convertsJsonObjectToConcreteClass_usingDefaultReadOptions() {
        // GIVEN
        JsonObject json = new JsonObject();
        json.put("name", "Alice");
        json.put("age", 30);
        // WHEN
        Person result = JsonIo.toObjects(json, null, Person.class);
        // THEN
        assertNotNull(result, "Resulting Person should not be null");
        assertEquals("Alice", result.name, "Name should be populated from JsonObject");
        assertEquals(30, result.age, "Age should be populated from JsonObject");
    }

    /**
     * Verify that a {@link JsonObject} can be converted to a {@link Map}
     * when the caller explicitly requests a {@code Map.class}.
     */
    @Test
    void toObjects_convertsJsonObjectToMap() {
        // GIVEN
        JsonObject json = new JsonObject();
        json.put("key1", "value1");
        json.put("key2", 42);
        // WHEN
        @SuppressWarnings("unchecked")
        Map<String, Object> result = JsonIo.toObjects(json, null, Map.class);
        // THEN
        assertNotNull(result, "Resulting Map should not be null");
        assertEquals(2, result.size(), "Map should contain two entries");
        assertEquals("value1", result.get("key1"));
        assertEquals(42, result.get("key2"));
    }

    /**
     * Verify that providing a non‑null {@link ReadOptions} instance does not
     * interfere with the conversion.
     */
    @Test
    void toObjects_respectsProvidedReadOptions() {
        // GIVEN
        JsonObject json = new JsonObject();
        json.put("name", "Bob");
        json.put("age", 45);
        // Use the builder to obtain a mutable ReadOptions instance
        ReadOptions readOptions = new ReadOptionsBuilder().build();
        // WHEN
        Person result = JsonIo.toObjects(json, readOptions, Person.class);
        // THEN
        assertNotNull(result);
        assertEquals("Bob", result.name);
        assertEquals(45, result.age);
    }

    /**
     * {@code jsonObject} is {@code null}. The builder constructor should reject
     * this via {@link Convention#throwIfNull} and throw an {@link IllegalArgumentException}.
     */
    @Test
    void testNullJsonObject_throwsIllegalArgumentException() {
        // GIVEN
        JsonObject json = null;
        ReadOptions readOptions = null;
        Class<String> rootType = String.class;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> JsonIo.toObjects(json, readOptions, rootType), "Passing a null JsonObject must result in IllegalArgumentException");
    }

    /**
     * {@code rootType} is {@code null}. The conversion path eventually calls
     * {@code TypeHolder.forClass(null)} which validates the argument and throws
     * an {@link IllegalArgumentException}.
     */
    @Test
    void testNullRootType_throwsIllegalArgumentException() {
        // GIVEN
        // empty but non‑null
        JsonObject json = new JsonObject();
        ReadOptions readOptions = null;
        Class<?> rootType = null;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> JsonIo.toObjects(json, readOptions, rootType), "Passing a null rootType must result in IllegalArgumentException");
    }

    /**
     * The JsonObject contains a value that cannot be coerced to the target
     * class (e.g., a String where an int is expected). The underlying
     * {@link JsonReader} should raise a {@link JsonIoException}.
     */
    @Test
    void testIncompatibleConversion_throwsJsonIoException() {
        // GIVEN
        JsonObject json = new JsonObject();
        json.put("name", "Charlie");
        // incompatible with int field
        json.put("age", "notANumber");
        // WHEN / THEN
        assertThrows(JsonIoException.class, () -> JsonIo.toObjects(json, null, Person.class), "Incompatible field type should trigger JsonIoException");
    }

    /**
     * Attempting to convert to a primitive type (e.g., {@code int.class}) is not
     * supported by the {@code asClass} pathway and must result in an
     * {@link IllegalArgumentException}.
     */
    @Test
    void testPrimitiveWrapperConversion_throwsIllegalArgumentException() {
        // GIVEN
        JsonObject json = new JsonObject();
        json.put("value", 123);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> JsonIo.toObjects(json, null, int.class), "Converting to a primitive type should result in IllegalArgumentException");
    }
}
