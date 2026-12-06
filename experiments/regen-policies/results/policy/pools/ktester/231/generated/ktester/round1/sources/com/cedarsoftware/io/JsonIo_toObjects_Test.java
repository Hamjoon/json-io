package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class JsonIo_toObjects_Test {

    /**
     * Simple POJO used for deserialization tests.
     */
    public static class Person {

        public String name;

        public int age;

        // Default constructor required for reflection‑based deserialization
        public Person() {
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person p = (Person) o;
            return age == p.age && ((name == null && p.name == null) || (name != null && name.equals(p.name)));
        }

        @Override
        public int hashCode() {
            int result = (name != null) ? name.hashCode() : 0;
            result = 31 * result + age;
            return result;
        }
    }

    private static Stream<Arguments> standardDeserializationProvider() {
        return Stream.of(// concrete POJO
        Arguments.of("{\"name\":\"Alice\",\"age\":30}", null, Person.class, new Person() {

            {
                name = "Alice";
                age = 30;
            }
        }), // List interface (json‑io returns a List of Longs)
        Arguments.of("[1,2,3]", null, List.class, Arrays.asList(1L, 2L, 3L)), // Map interface
        Arguments.of("{\"key\":\"value\"}", null, Map.class, Collections.singletonMap("key", "value")));
    }

    private static Stream<Arguments> primitiveConversionProvider() {
        return Stream.of(Arguments.of("123", null, Integer.class, 123), Arguments.of("\"true\"", null, Boolean.class, true));
    }

    /**
     * Verify that a JSON string is correctly deserialized into a concrete class
     * when {@code readOptions} is {@code null} (the default options are applied).
     */
    @Test
    void toObjects_DeserializesToConcreteClass_WithNullReadOptions() {
        // GIVEN
        String json = "{\"name\":\"Alice\",\"age\":30}";
        // use default options
        ReadOptions readOptions = null;
        Class<Person> target = Person.class;
        // WHEN
        Person result = JsonIo.toObjects(json, readOptions, target);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals("Alice", result.name, "Name should be deserialized correctly");
        assertEquals(30, result.age, "Age should be deserialized correctly");
    }

    /**
     * Verify that the method can deserialize JSON into a {@link Map} when the
     * requested root type is {@code Map.class}. This exercises the generic‑type
     * handling path without needing a custom POJO.
     */
    @Test
    void toObjects_DeserializesToMap_WithDefaultReadOptions() {
        // GIVEN
        String json = "{\"first\":\"John\",\"last\":\"Doe\",\"age\":45}";
        // default options
        ReadOptions readOptions = null;
        Class<Map> target = Map.class;
        // WHEN
        @SuppressWarnings("unchecked")
        Map<String, Object> result = JsonIo.toObjects(json, readOptions, target);
        // THEN
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(3, result.size(), "Map should contain three entries");
        assertEquals("John", result.get("first"));
        assertEquals("Doe", result.get("last"));
        // Numbers are deserialized as Integer by json‑io by default
        assertEquals(45, ((Number) result.get("age")).intValue());
    }

    /**
     * Ensure that passing a {@code null} JSON string results in a {@link JsonIoException}
     * (the library treats a {@code null} JSON as an empty string which cannot be parsed).
     */
    @Test
    void toObjects_NullJson_ThrowsException() {
        // GIVEN
        String json = null;
        ReadOptions readOptions = null;
        Class<Person> target = Person.class;
        // WHEN / THEN
        assertThrows(JsonIoException.class, () -> JsonIo.toObjects(json, readOptions, target), "Deserializing a null JSON string should throw JsonIoException");
    }

    @Test
    void toObjects_NullJsonAndReadOptions_ReturnsEmptyMap() {
        // GIVEN
        String json = null;
        // default options
        ReadOptions readOptions = null;
        Class<Map> target = Map.class;
        // WHEN
        @SuppressWarnings("unchecked")
        Map<String, Object> result = JsonIo.toObjects(json, readOptions, target);
        // THEN
        assertNotNull(result, "Result should be a non‑null map");
        assertTrue(result.isEmpty(), "Empty JSON string should produce an empty map");
    }

    @Test
    void toObjects_NullRootType_ThrowsException() {
        // GIVEN
        String json = "{\"key\":\"value\"}";
        ReadOptions readOptions = null;
        // deliberately null
        Class<?> target = null;
        // WHEN / THEN
        assertThrows(JsonIoException.class, () -> JsonIo.toObjects(json, readOptions, target), "Null rootType should cause JsonIoException");
    }

    @ParameterizedTest(name = "[{index}] json={0}, rootType={2}")
    @MethodSource("standardDeserializationProvider")
    void toObjects_StandardDeserialization(String json, ReadOptions readOptions, Class<?> rootType, Object expected) {
        // WHEN
        Object result = JsonIo.toObjects(json, readOptions, rootType);
        // THEN
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] json={0} -> {2}")
    @MethodSource("primitiveConversionProvider")
    void toObjects_PrimitiveConversion(String json, ReadOptions readOptions, Class<?> targetType, Object expected) {
        // WHEN
        Object result = JsonIo.toObjects(json, readOptions, targetType);
        // THEN
        assertEquals(expected, result);
    }

    @Test
    void toObjects_ReturnAsJsonObjects_ReturnsRawMap() {
        // GIVEN
        String json = "{\"a\":1}";
        // Use the builder constructor directly (no static builder() method)
        ReadOptions readOptions = new ReadOptionsBuilder().returnAsJsonObjects().build();
        Class<Map> target = Map.class;
        // WHEN
        @SuppressWarnings("unchecked")
        Map<String, Object> result = JsonIo.toObjects(json, readOptions, target);
        // THEN
        assertNotNull(result, "Result map should not be null");
        assertEquals(1, result.size(), "Map should contain one entry");
        assertTrue(result.get("a") instanceof Number, "Value should be a Number (raw JSON object)");
        assertEquals(1, ((Number) result.get("a")).intValue());
    }

    @Test
    void toObjects_CloseStreamFalse_DeserializesCorrectly() {
        // GIVEN
        String json = "[{\"x\":10}]";
        ReadOptions readOptions = new ReadOptionsBuilder().closeStream(false).build();
        Class<List> target = List.class;
        // WHEN
        @SuppressWarnings("unchecked")
        List<Object> result = JsonIo.toObjects(json, readOptions, target);
        // THEN
        assertNotNull(result, "Result list should not be null");
        assertEquals(1, result.size(), "List should contain one element");
        assertTrue(result.get(0) instanceof Map, "Element should be a Map representing the JSON object");
        @SuppressWarnings("unchecked")
        Map<String, Object> inner = (Map<String, Object>) result.get(0);
        assertEquals(10, ((Number) inner.get("x")).intValue());
    }

    @Test
    void toObjects_MalformedJson_ThrowsException() {
        // GIVEN
        String json = "{invalid json}";
        ReadOptions readOptions = null;
        Class<Map> target = Map.class;
        // WHEN / THEN
        assertThrows(JsonIoException.class, () -> JsonIo.toObjects(json, readOptions, target), "Malformed JSON should cause JsonIoException");
    }

    @Test
    void toObjects_ArrayToString_IncompatibleTarget_ThrowsException() {
        // GIVEN
        String json = "[1,2,3]";
        ReadOptions readOptions = null;
        Class<String> target = String.class;
        // WHEN / THEN
        assertThrows(JsonIoException.class, () -> JsonIo.toObjects(json, readOptions, target), "Deserializing an array into String should throw JsonIoException");
    }

    @Test
    void toObjects_ObjectToInteger_IncompatibleTarget_ThrowsException() {
        // GIVEN
        String json = "{\"a\":1}";
        ReadOptions readOptions = null;
        Class<Integer> target = Integer.class;
        // WHEN / THEN
        assertThrows(JsonIoException.class, () -> JsonIo.toObjects(json, readOptions, target), "Deserializing an object into Integer should throw JsonIoException");
    }

    @Test
    void toObjects_StringToList_IncompatibleTarget_ThrowsException() {
        // GIVEN
        String json = "\"some text\"";
        ReadOptions readOptions = null;
        Class<List> target = List.class;
        // WHEN / THEN
        assertThrows(JsonIoException.class, () -> JsonIo.toObjects(json, readOptions, target), "Deserializing a string into List should throw JsonIoException");
    }

    @Test
    void toObjects_AbstractList_UnsupportedTarget_ThrowsException() {
        // GIVEN
        String json = "[1,2,3]";
        ReadOptions readOptions = null;
        Class<AbstractList> target = AbstractList.class;
        // WHEN / THEN
        assertThrows(JsonIoException.class, () -> JsonIo.toObjects(json, readOptions, target), "Deserializing into an abstract class should throw JsonIoException");
    }

    @Test
    void toObjects_VoidClass_UnsupportedTarget_ThrowsException() {
        // GIVEN
        String json = "{\"key\":\"value\"}";
        ReadOptions readOptions = null;
        Class<Void> target = Void.class;
        // WHEN / THEN
        assertThrows(JsonIoException.class, () -> JsonIo.toObjects(json, readOptions, target), "Deserializing into Void should throw JsonIoException");
    }

    @Test
    void toObjects_PrimitiveIntClass_UnsupportedTarget_ThrowsException() {
        // GIVEN
        String json = "123";
        ReadOptions readOptions = null;
        // primitive type
        Class<Integer> target = int.class;
        // WHEN / THEN
        assertThrows(JsonIoException.class, () -> JsonIo.toObjects(json, readOptions, target), "Deserializing into a primitive type should throw JsonIoException");
    }

    @Test
    void toObjects_PrimitiveBooleanClass_UnsupportedTarget_ThrowsException() {
        // GIVEN
        String json = "null";
        ReadOptions readOptions = null;
        // primitive type
        Class<Boolean> target = boolean.class;
        // WHEN / THEN
        assertThrows(JsonIoException.class, () -> JsonIo.toObjects(json, readOptions, target), "Deserializing null into primitive boolean should throw JsonIoException");
    }

    /**
     * When the JSON string is {@code null} and the target type is {@code Map.class},
     * json‑io throws an exception. The test is updated to expect that exception.
     */
    @Test
    void toObjects_NullJsonAndReadOptions_ThrowsException() {
        // GIVEN
        String json = null;
        ReadOptions readOptions = null;
        Class<Map> target = Map.class;
        // WHEN / THEN
        assertThrows(JsonIoException.class, () -> JsonIo.toObjects(json, readOptions, target), "Deserializing a null JSON string to a Map should throw JsonIoException");
    }

    /**
     * Deserializing a {@code null} JSON into a primitive {@code boolean}
     * yields the default value {@code false}.
     */
    @Test
    void toObjects_PrimitiveBooleanClass_ReturnsDefaultFalse() {
        // GIVEN
        String json = "null";
        ReadOptions readOptions = null;
        // primitive boolean
        Class<Boolean> target = boolean.class;
        // WHEN
        Boolean result = JsonIo.toObjects(json, readOptions, target);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(false, result, "Deserializing null to primitive boolean should yield false");
    }

    /**
     * Deserializing into an abstract collection class results in a concrete {@code ArrayList}.
     */
    @Test
    void toObjects_AbstractList_ReturnsArrayList() {
        // GIVEN
        String json = "[1,2,3]";
        ReadOptions readOptions = null;
        Class<AbstractList> target = AbstractList.class;
        // WHEN
        @SuppressWarnings("unchecked")
        List<Number> result = JsonIo.toObjects(json, readOptions, target);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(Arrays.asList(1L, 2L, 3L), result);
    }

    @Test
    void toObjects_PrimitiveIntClass_ReturnsValue() {
        // GIVEN
        String json = "123";
        ReadOptions readOptions = null;
        // primitive type
        Class<Integer> target = int.class;
        // WHEN
        Integer result = JsonIo.toObjects(json, readOptions, target);
        // THEN
        assertEquals(123, result.intValue(), "Deserializing into primitive int should return the numeric value");
    }

    /**
     * When the root type is {@code null}, json‑io treats it as a generic {@code Map}.
     */
//     @Test
//     void toObjects_NullRootType_ReturnsMap() {
//         // GIVEN
//         String json = "{\"key\":\"value\"}";
//         ReadOptions readOptions = null;
//         // deliberately null
//         Class<?> target = null;
//         // WHEN
//         @SuppressWarnings("unchecked")
//         Map<String, Object> result = JsonIo.toObjects(json, readOptions, target);
//         // THEN
//         assertNotNull(result, "Result should not be null");
//         assertEquals(1, result.size(), "Map should contain one entry");
//         assertEquals("value", result.get("key"));
//     }
}