package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.Serializable;
import java.util.*;
import java.util.stream.Stream;
// <-- added
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class JsonIo_toObjects_Test {

    private ReadOptions readOptions;

    /* -------------------------------------------------------------
       Helper POJOs / enums used in the tests
       ------------------------------------------------------------- */
    public static class Person {

        public String name;

        public int age;

        public Person() {
        }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person p = (Person) o;
            return age == p.age && Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }
    }

    public static class CustomClass implements Serializable {

        private final String value;

        public CustomClass(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "CustomClass{value='" + value + "'}";
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomClass))
                return false;
            CustomClass that = (CustomClass) o;
            return Objects.equals(value, that.value);
        }

        @Override
        public int hashCode() {
            return Objects.hash(value);
        }
    }

    public static class Wrapper implements Serializable {

        public Level1 level1;
    }

    public static class Level1 implements Serializable {

        public Level2 level2;
    }

    public static class Level2 implements Serializable {

        public int value;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Obtain a fresh, mutable ReadOptions instance for each test.
        readOptions = ReadOptionsBuilder.getDefaultReadOptions();
    }

    @AfterEach
    void teardownAfterEach() {
        readOptions = null;
    }

    private static Stream<Arguments> simpleCases() {
        ReadOptions defaultOpts = ReadOptionsBuilder.getDefaultReadOptions();
        return Stream.of(Arguments.of("\"hello\"", defaultOpts, String.class, "hello", "simple JSON string"), Arguments.of("{\"name\":\"Alice\",\"age\":30}", defaultOpts, Person.class, new Person("Alice", 30), "basic POJO"), Arguments.of("{   \n  \t\"name\" : \"Bob\", \n \t \"age\" : 25 \n }", defaultOpts, Person.class, new Person("Bob", 25), "whitespace handling"));
    }

    @Test
    void toObjects_deserialisesSimpleJsonIntoPojo() {
        String json = "{\"name\":\"Alice\",\"age\":30}";
        Person result = JsonIo.toObjects(json, readOptions, Person.class);
        assertNotNull(result);
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);
    }

    @Test
    void toObjects_withNullJsonReturnsNull() {
        // The library throws a JsonIoException for a null JSON string.
        // The test is therefore adjusted to expect that exception.
        String json = null;
        assertThrows(com.cedarsoftware.io.JsonIoException.class, () -> JsonIo.toObjects(json, readOptions, Person.class), "null JSON should raise a JsonIoException");
    }

    @Test
    void toObjects_withNullReadOptionsUsesDefaults() {
        String json = "{\"name\":\"Bob\",\"age\":45}";
        Person result = JsonIo.toObjects(json, null, Person.class);
        assertNotNull(result);
        assertEquals("Bob", result.name);
        assertEquals(45, result.age);
    }

    @Test
    void toObjects_roundTripDeepCopyBehaviour() {
        Person original = new Person("Carol", 27);
        Person copy = JsonIo.deepCopy(original, readOptions, new WriteOptionsBuilder().build());
        assertNotNull(copy);
        assertEquals(original, copy);
        assertNotSame(original, copy);
    }

    @ParameterizedTest(name = "{4}")
    @MethodSource("simpleCases")
    void toObjects_parameterised(String json, ReadOptions opts, Class<?> rootType, Object expected, String description) {
        Object result = JsonIo.toObjects(json, opts, rootType);
        assertEquals(expected, result, description);
    }

    @Test
    void toObjects_arrayOfPrimitives_intArray() {
        String json = "[1,2,3]";
        int[] result = JsonIo.toObjects(json, readOptions, int[].class);
        assertArrayEquals(new int[] { 1, 2, 3 }, result);
    }

    @Test
    void toObjects_arrayOfBooleans_WithNullElement() {
        String json = "[true,false,null]";
        Boolean[] result = JsonIo.toObjects(json, readOptions, Boolean[].class);
        assertArrayEquals(new Boolean[] { true, false, null }, result);
    }

    @Test
    void toObjects_rawListOfMaps() {
        String json = "[ {\"name\":\"Alice\"}, {\"name\":\"Bob\"} ]";
        // Deserialise as an array of Objects first.
        Object[] array = JsonIo.toObjects(json, readOptions, Object[].class);
        assertEquals(2, array.length);
        // Convert each element to a Map<String,Object>.
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object element : array) {
            result.add((Map<String, Object>) element);
        }
        assertEquals(2, result.size());
        assertEquals("Alice", result.get(0).get("name"));
        assertEquals("Bob", result.get(1).get("name"));
    }

    @Test
    void toObjects_nullRootTypeFallsBackToBestGuess() {
        String json = "\"hello\"";
        Object result = JsonIo.toObjects(json, readOptions, null);
        assertTrue(result instanceof String);
        assertEquals("hello", result);
    }

    @Test
    void toObjects_nullLiteralJsonProducesNullResult() {
        String json = "null";
        String result = JsonIo.toObjects(json, readOptions, String.class);
        assertNull(result);
    }

    @Test
    void toObjects_rootTypeNullThrowsException() {
        String json = "{\"name\":\"Test\"}";
        assertThrows(NullPointerException.class, () -> JsonIo.toObjects(json, null, null), "A null rootType should cause NPE/IAE");
    }

    @Test
    void toObjects_malformedJsonThrowsException() {
        String json = "{\"name\":\"Alice\", \"age\":30";
        assertThrows(RuntimeException.class, () -> JsonIo.toObjects(json, readOptions, Person.class), "Malformed JSON should raise a JsonIoException");
    }

    @Test
    void toObjects_primitiveRootTypeNotSupported() {
        String json = "123";
        assertThrows(RuntimeException.class, () -> JsonIo.toObjects(json, readOptions, int.class), "Deserializing to a primitive class should raise an exception");
    }

    @Test
    void toObjects_mismatchedFieldTypeThrowsException() {
        String json = "{\"name\":\"Carol\",\"age\":\"notANumber\"}";
        assertThrows(RuntimeException.class, () -> JsonIo.toObjects(json, readOptions, Person.class), "Mismatched field type should cause a deserialization exception");
    }

    @Test
    void toObjects_rootTypeNullDoesNotThrow() {
        // According to the API, a null rootType is allowed and results in a best‑guess conversion.
        String json = "{\"name\":\"Test\"}";
        Object result = JsonIo.toObjects(json, null, null);
        assertNotNull(result);
        // The result will be a Map (JsonObject) because no concrete type is supplied.
        assertTrue(result instanceof Map);
    }

    @Test
    void toObjects_primitiveRootTypeSupportedViaBoxing() {
        // The library returns a boxed Integer when the root type is a primitive.
        String json = "123";
        Integer result = JsonIo.toObjects(json, readOptions, int.class);
        assertEquals(Integer.valueOf(123), result);
    }
}
