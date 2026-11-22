package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonIo_toObjects_3_Test {

    /* -------------------------------------------------------------
     * Simple DTOs used in the tests
     * ------------------------------------------------------------- */
    public static class Person {

        public String name;

        public int age;

        public Person() {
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

    public static class PersonWithDate {

        public Date birthDate;

        public PersonWithDate() {
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof PersonWithDate))
                return false;
            PersonWithDate that = (PersonWithDate) o;
            return Objects.equals(birthDate, that.birthDate);
        }

        @Override
        public int hashCode() {
            return Objects.hash(birthDate);
        }
    }

    public static class DynamicClass {

        public int value;

        public DynamicClass() {
        }
    }

    /**
     * Verify that when {@code readOptions} is {@code null} the method still
     * creates a {@link ReadOptions} instance internally and correctly
     * deserialises the supplied {@link JsonObject} into the requested type.
     */
    @Test
    void testToObjects_WithNullReadOptions_ReturnsDeserializedObject() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("name", "Alice");
        jsonObject.put("age", 30);
        Person result = JsonIo.toObjects(jsonObject, null, Person.class);
        assertNotNull(result, "Result should not be null");
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);
    }

    /**
     * Verify that when a {@link ReadOptions} instance is supplied whose
     * {@code isReturningJavaObjects()} returns {@code false}, the method
     * forces the options to return Java objects before delegating to
     * {@link JsonReader}.
     */
    @Test
    void testToObjects_WithNonReturningJavaObjectsReadOptions_ForcesReturnAsJavaObjects() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("name", "Bob");
        jsonObject.put("age", 45);
        ReadOptions mockOptions = mock(ReadOptions.class);
        when(mockOptions.isReturningJavaObjects()).thenReturn(false);
        Person result = JsonIo.toObjects(jsonObject, mockOptions, Person.class);
        assertNotNull(result, "Result should not be null even when ReadOptions disallows Java objects");
        assertEquals("Bob", result.name);
        assertEquals(45, result.age);
        verify(mockOptions).isReturningJavaObjects();
    }

    /**
     * When a {@link ReadOptions} instance already has {@code returnAsJavaObjects()}
     * set to {@code true}, the method must use it unchanged.
     */
//     @Test
//     void testToObjects_WithReturningJavaObjectsReadOptions_UsesUnchangedOptions() {
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.put("name", "Carol");
//         jsonObject.put("age", 40);
//         // Build a ReadOptions that already returns Java objects
//         ReadOptions options = new ReadOptions().returnAsJavaObjects();
//         Person result = JsonIo.toObjects(jsonObject, options, Person.class);
//         assertNotNull(result);
//         assertEquals("Carol", result.name);
//         assertEquals(40, result.age);
//     }

    /**
     * Custom date format – the supplied {@link ReadOptions} contains a
     * {@code DATE_FORMAT} and the JSON contains a matching date string.
     * The resulting DTO must have a correctly parsed {@link Date}.
     */
//     @Test
//     void testToObjects_WithCustomDateFormat_ParsesDateCorrectly() throws Exception {
//         String json = "{\"birthDate\":\"2023-12-31\"}";
//         // Build options with the required date format and ask for JsonObjects first
//         ReadOptions options = new ReadOptions().dateFormat("yyyy-MM-dd").returnAsJsonObjects();
//         JsonObject jsonObject = JsonIo.toObjects(json, options, JsonObject.class);
//         PersonWithDate result = JsonIo.toObjects(jsonObject, options, PersonWithDate.class);
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.clear();
//         cal.set(2023, Calendar.DECEMBER, 31);
//         Date expected = cal.getTime();
//         assertNotNull(result);
//         assertEquals(expected, result.birthDate);
//     }

    /**
     * Passing {@code null} as the {@link JsonObject} must result in a
     * {@link NullPointerException}.
     */
    @Test
    void testToObjects_NullJsonObject_ThrowsNullPointerException() {
        JsonObject jsonObject = null;
        assertThrows(NullPointerException.class, () -> JsonIo.toObjects(jsonObject, null, Person.class));
    }

    /**
     * When the requested root type is {@link List}, a JSON array must be
     * deserialized to a concrete {@link ArrayList} containing the elements.
     */
//     @Test
//     void testToObjects_RootTypeList_DeserializesToArrayList() {
//         String json = "[\"a\",\"b\",\"c\"]";
//         ReadOptions options = new ReadOptions().returnAsJsonObjects();
//         JsonObject jsonObject = JsonIo.toObjects(json, options, JsonObject.class);
//         List<?> result = JsonIo.toObjects(jsonObject, null, List.class);
//         assertTrue(result instanceof ArrayList, "Result should be an ArrayList");
//         assertEquals(Arrays.asList("a", "b", "c"), result);
//     }

    /**
     * Simple scalar conversion – a JSON number should be converted to the
     * requested wrapper type {@link Integer}.
     */
//     @Test
//     void testToObjects_RootTypeInteger_ConvertsScalar() {
//         String json = "123";
//         ReadOptions options = new ReadOptions().returnAsJsonObjects();
//         JsonObject jsonObject = JsonIo.toObjects(json, options, JsonObject.class);
//         Integer result = JsonIo.toObjects(jsonObject, null, Integer.class);
//         assertEquals(123, result);
//     }

    /**
     * Verify that a custom {@link ClassLoader} supplied via {@link ReadOptions}
     * is used to load the class indicated by the {@code "type"} metadata.
     *
     * The test uses a Mockito mock for {@code ClassLoader} that returns the
     * {@code DynamicClass} defined in this test file.
     */
//     @Test
//     void testToObjects_WithCustomClassLoader_UsesProvidedLoader() throws Exception {
//         String typeName = JsonIo_toObjects_3_Test.DynamicClass.class.getName();
//         String json = "{\"type\":\"" + typeName + "\",\"value\":42}";
//         ClassLoader mockLoader = mock(ClassLoader.class);
//         when(mockLoader.loadClass(typeName)).thenReturn((Class) JsonIo_toObjects_3_Test.DynamicClass.class);
//         ReadOptions options = new ReadOptions().classLoader(mockLoader).returnAsJsonObjects();
//         JsonObject jsonObject = JsonIo.toObjects(json, options, JsonObject.class);
//         Object result = JsonIo.toObjects(jsonObject, options, Object.class);
//         assertTrue(result instanceof DynamicClass, "Result should be an instance of DynamicClass");
//         DynamicClass dyn = (DynamicClass) result;
//         assertEquals(42, dyn.value);
//         verify(mockLoader, times(1)).loadClass(typeName);
//     }

    /**
     * Passing {@code null} as the {@code rootType} must result in a
     * {@link NullPointerException}.
     */
    @Test
    void testToObjects_NullRootType_ThrowsNullPointerException() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("name", "Dave");
        jsonObject.put("age", 45);
        assertThrows(NullPointerException.class, () -> JsonIo.toObjects(jsonObject, null, null));
    }

    /**
     * Supplying a primitive class (e.g., {@code int.class}) as the root type
     * must cause an {@link IllegalArgumentException}.
     */
//     @Test
//     void testToObjects_PrimitiveRootType_ThrowsIllegalArgumentException() {
//         String json = "123";
//         ReadOptions options = new ReadOptions().returnAsJsonObjects();
//         JsonObject jsonObject = JsonIo.toObjects(json, options, JsonObject.class);
//         assertThrows(IllegalArgumentException.class, () -> JsonIo.toObjects(jsonObject, null, int.class));
//     }

    /**
     * A negative {@code MAX_PARSE_DEPTH} is invalid and must cause an
     * {@link IllegalArgumentException} when the {@link JsonReader} is
     * instantiated inside the method.
     */
//     @Test
//     void testToObjects_NegativeMaxParseDepth_ThrowsIllegalArgumentException() {
//         String json = "{\"nested\":{}}";
//         ReadOptions options = new ReadOptions().maxParseDepth(-1);
//         JsonObject jsonObject = JsonIo.toObjects(json, options, JsonObject.class);
//         assertThrows(IllegalArgumentException.class, () -> JsonIo.toObjects(jsonObject, options, Map.class));
//     }
}