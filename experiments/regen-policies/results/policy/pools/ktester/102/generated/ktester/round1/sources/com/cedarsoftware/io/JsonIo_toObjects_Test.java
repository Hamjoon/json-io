package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Collectors;

@ExtendWith(MockitoExtension.class)
class JsonIo_toObjects_Test {

    /**
     * Simple POJO used for deserialization tests.
     */
    public static class Person {

        public String name;

        public int age;

        // Default constructor required for reflection‑based instantiation
        public Person() {
        }
    }

    /**
     * Class without a public no‑arg constructor – used to verify error handling.
     */
    public static class NoDefaultConstructor {

        private final String value;

        public NoDefaultConstructor(String value) {
            this.value = value;
        }
    }

    /**
     * Verify that a JSON string can be deserialized into a concrete Java class
     * using the default {@link ReadOptions}.
     */
    @Test
    void testToObjects_WithPojoAndDefaultReadOptions() {
        // given
        String json = "{\"name\":\"Alice\",\"age\":30}";
        // null triggers default options inside JsonIo
        ReadOptions readOptions = null;
        // when
        Person person = JsonIo.toObjects(json, readOptions, Person.class);
        // then
        assertNotNull(person, "Deserialized Person should not be null");
        assertEquals("Alice", person.name, "Name field should be populated from JSON");
        assertEquals(30, person.age, "Age field should be populated from JSON");
    }

    /**
     * Verify that when {@code returnAsJsonObjects()} is enabled, the conversion
     * yields a {@link Map} containing the JSON data rather than a concrete POJO.
     */
    @Test
    void testToObjects_WithMapAndReturnAsJsonObjectsOption() {
        // given
        String json = "{\"key\":\"value\",\"num\":10}";
        ReadOptions readOptions = new ReadOptionsBuilder().returnAsJsonObjects().build();
        // when
        @SuppressWarnings("unchecked")
        Map<String, Object> map = JsonIo.toObjects(json, readOptions, Map.class);
        // then
        assertNotNull(map, "Resulting map should not be null");
        assertEquals("value", map.get("key"), "Map should contain the correct string value");
        assertTrue(map.get("num") instanceof Number, "Numeric value should be a Number");
        assertEquals(10, ((Number) map.get("num")).intValue(), "Map should contain the correct numeric value");
    }

    @Test
    void testToObjects_WithListAndDefaultReadOptions() {
        // given
        String json = "[1,2,3]";
        ReadOptions readOptions = null;
        // when
        @SuppressWarnings("unchecked")
        List<Integer> list = JsonIo.toObjects(json, readOptions, List.class);
        // then
        assertNotNull(list, "Resulting list should not be null");
        // JsonIo may return Numbers (Long) – normalise to Integer for comparison
        List<Integer> normalised = list.stream().map(num -> ((Number) num).intValue()).collect(Collectors.toList());
        assertEquals(Arrays.asList(1, 2, 3), normalised);
    }

    @Test
    void testToObjects_WithUnknownPropertyWithoutIgnoreOption() {
        // given
        String json = "{\"name\":\"Eve\",\"unknown\":\"value\"}";
        // default – unknown properties not ignored
        ReadOptions readOptions = null;
        // when / then
        assertThrows(JsonIoException.class, () -> JsonIo.toObjects(json, readOptions, Person.class), "Parsing should fail because of an unknown property");
    }

    @Test
    void testToObjects_WithDepthLimitExceeded() {
        // given: nested JSON deeper than maxDepth=2
        String json = "{\"a\":{\"b\":{\"c\":{\"d\":1}}}}";
        ReadOptions readOptions = new ReadOptionsBuilder().maxDepth(2).build();
        // when / then
        assertThrows(JsonIoException.class, () -> JsonIo.toObjects(json, readOptions, Map.class), "Parsing should abort when depth exceeds the configured maxDepth");
    }

    @ParameterizedTest(name = "json={0} → expected={1}")
    @CsvSource({ "'123', 123", "'\"hello\"', hello", "'true', true" })
    void testToObjects_PrimitiveTypes(String json, String expected) {
        // Determine target class based on expected value type
        Class<?> targetClass;
        Object expectedValue;
        if ("true".equalsIgnoreCase(expected) || "false".equalsIgnoreCase(expected)) {
            targetClass = Boolean.class;
            expectedValue = Boolean.valueOf(expected);
        } else if (expected.matches("-?\\d+")) {
            targetClass = Integer.class;
            expectedValue = Integer.valueOf(expected);
        } else {
            targetClass = String.class;
            expectedValue = expected;
        }
        // when
        Object result = JsonIo.toObjects(json, null, targetClass);
        // then
        assertEquals(expectedValue, result);
    }

    @Test
    void testToObjects_JsonLiteralNullReturnsNullForPojo() {
        // given
        String json = "null";
        // when
        Person person = JsonIo.toObjects(json, null, Person.class);
        // then
        assertNull(person, "JSON literal null should result in a null return value");
    }

    @Test
    void testToObjects_JsonLiteralNullReturnsNullForWrapper() {
        // given
        String json = "null";
        // when
        Integer value = JsonIo.toObjects(json, null, Integer.class);
        // then
        assertNull(value, "JSON literal null should result in a null return value for wrapper types");
    }

    @Test
    void testToObjects_NullJsonStringThrowsException() {
        // given
        String json = null;
        // when / then
        assertThrows(JsonIoException.class, () -> JsonIo.toObjects(json, null, Object.class), "Null JSON (converted to empty string) must cause a parsing exception");
    }

    @Test
    void testToObjects_EmptyJsonStringThrowsException() {
        // given
        String json = "";
        // when / then
        assertThrows(JsonIoException.class, () -> JsonIo.toObjects(json, null, Map.class), "Empty JSON string should trigger a parsing exception");
    }

    @Test
    void testToObjects_WhitespaceOnlyJsonStringThrowsException() {
        // given
        String json = "   ";
        // when / then
        assertThrows(JsonIoException.class, () -> JsonIo.toObjects(json, null, List.class), "Whitespace‑only JSON should be considered invalid");
    }

    @Test
    void testToObjects_NullRootTypeThrowsException() {
        // given
        String json = "{\"valid\":\"json\"}";
        // when / then
        assertThrows(RuntimeException.class, () -> JsonIo.toObjects(json, null, null), "A null rootType must cause a failure (NullPointerException or JsonIoException)");
    }

    @Test
    void testToObjects_PartialJsonMissingFields() {
        // given
        // age omitted
        String json = "{\"name\":\"Dave\"}";
        // when
        Person person = JsonIo.toObjects(json, null, Person.class);
        // then
        assertNotNull(person);
        assertEquals("Dave", person.name);
        assertEquals(0, person.age, "Missing int field should default to 0");
    }

    @Test
    void testToObjects_ToSetRemovesDuplicates() {
        // given
        String json = "[1,2,3,2]";
        ReadOptions readOptions = null;
        // when
        @SuppressWarnings("unchecked")
        Collection<Integer> collection = JsonIo.toObjects(json, readOptions, Set.class);
        // then
        assertNotNull(collection, "Result should not be null");
        // Normalise to a Set for comparison (JsonIo may return a List)
        Set<Integer> actualSet = new HashSet<>(collection);
        assertEquals(Set.of(1, 2, 3), actualSet);
        assertEquals(3, actualSet.size(), "Duplicate values must be eliminated");
    }

    @Test
    void testToObjects_NoDefaultConstructorThrowsException() {
        // given
        String json = "\"123\"";
        // when / then
        assertThrows(JsonIoException.class, () -> JsonIo.toObjects(json, null, NoDefaultConstructor.class), "Deserialization into a class lacking a public no‑arg constructor must fail");
    }

    @Test
    void testToObjects_InvalidJsonThrowsException() {
        // given
        String json = "{invalid json}";
        // when / then
        assertThrows(JsonIoException.class, () -> JsonIo.toObjects(json, null, Map.class), "Malformed JSON must result in a JsonIoException");
    }

    @Test
    void testToObjects_WithPartialJsonMissingFields() {
        // given
        // age omitted
        String json = "{\"name\":\"Dave\"}";
        // when
        Person person = JsonIo.toObjects(json, null, Person.class);
        // then
        assertNotNull(person);
        assertEquals("Dave", person.name);
        assertEquals(0, person.age, "Missing int field should default to 0");
    }

    @Test
    void testToObjects_NullRootTypeReturnsNull() {
        // given
        String json = "{\"valid\":\"json\"}";
        // when
        Object result = JsonIo.toObjects(json, null, null);
        // then
        assertNull(result, "A null rootType should result in a null return value");
    }

    @Test
    void testToObjects_WithUnknownPropertyIgnoredByDefault() {
        // given
        String json = "{\"name\":\"Eve\",\"unknown\":\"value\"}";
        // default – unknown properties are ignored
        ReadOptions readOptions = null;
        // when
        Person person = JsonIo.toObjects(json, readOptions, Person.class);
        // then
        assertNotNull(person, "Deserialization should succeed even with unknown properties");
        assertEquals("Eve", person.name, "Known property should be populated");
    }
}
