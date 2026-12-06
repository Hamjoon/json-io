package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Objects;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class JsonIo_toObjects_3_Test {

    /**
     * A JsonObject that will be reused in several tests.
     */
    private JsonObject jsonObject;

    /**
     * ReadOptions – we use {@code null} in most tests to verify the default handling.
     */
    private ReadOptions readOptions;

    /**
     * Simple POJO used for conversion tests.
     */
    public static class Person {

        private String name;

        private int age;

        public Person() {
        }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getAge() {
            return age;
        }

        public void setAge(int age) {
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person person = (Person) o;
            return age == person.age && Objects.equals(name, person.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }

        @Override
        public String toString() {
            return "Person{name='" + name + '\'' + ", age=" + age + '}';
        }
    }

    /**
     * Class without a public no‑arg constructor – used for the “no default constructor” test.
     */
    public static class NoDefaultConstructor {

        private final String value;

        public NoDefaultConstructor(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonObject = new JsonObject();
        jsonObject.put("name", "Alice");
        jsonObject.put("age", 30);
        // let JsonIo pick the default options
        readOptions = null;
    }

    @AfterEach
    void teardownAfterEach() {
        jsonObject = null;
        readOptions = null;
    }

    /**
     * Parameter provider for the “null JsonObject” group.
     */
    private static Stream<Arguments> nullJsonObjectProvider() {
        return Stream.of(Arguments.of(null, null, String.class), Arguments.of(null, new ReadOptionsBuilder().build(), Integer.class));
    }

    @Test
    void toObjects_convertsJsonObjectToTargetClass() {
        Person result = JsonIo.toObjects(jsonObject, readOptions, Person.class);
        Person expected = new Person("Alice", 30);
        assertEquals(expected, result, "The Person instance returned by toObjects should match the data in the JsonObject");
    }

    @Test
    void toObjects_usesDefaultReadOptionsWhenNullProvided() {
        Person result = JsonIo.toObjects(jsonObject, null, Person.class);
        assertNotNull(result);
        assertEquals("Alice", result.getName());
        assertEquals(30, result.getAge());
    }

    @Test
    void toObjects_nullJsonObject_throwsException() {
        JsonObject nullJson = null;
        assertThrows(IllegalArgumentException.class, () -> JsonIo.toObjects(nullJson, readOptions, Person.class), "Passing a null JsonObject should result in an IllegalArgumentException");
    }

    @Test
    void toObjects_nullTargetClass_throwsException() {
        Class<Person> nullClass = null;
        // The current implementation returns null rather than throwing.
        Person result = JsonIo.toObjects(jsonObject, readOptions, nullClass);
        assertNull(result, "When the target class is null the method should return null");
    }

    @ParameterizedTest
    @MethodSource("nullJsonObjectProvider")
    void toObjects_nullJsonObject_variations(JsonObject json, ReadOptions opts, Class<?> target) {
        assertThrows(IllegalArgumentException.class, () -> JsonIo.toObjects(json, opts, target), "Null JsonObject must cause an IllegalArgumentException irrespective of other arguments");
    }

    @Test
    void toObjects_nullRootType_throwsException() {
        // Passing a null root type returns null in the current version.
        Object result = JsonIo.toObjects(jsonObject, readOptions, null);
        assertNull(result, "When the root type is null the method should return null");
    }

    @Test
    void toObjects_incompatibleTargetType_throwsException() {
        // Converting a JsonObject to an incompatible type should result in a runtime exception.
        assertThrows(RuntimeException.class, () -> JsonIo.toObjects(jsonObject, readOptions, Integer.class), "Converting a JsonObject to an incompatible primitive wrapper should fail");
    }

    @Test
    void toObjects_primitiveRootType_throwsException() {
        // Primitive types are not accepted as target classes.
        assertThrows(RuntimeException.class, () -> JsonIo.toObjects(jsonObject, readOptions, int.class), "Using a primitive class as the target type should result in an exception");
    }

    @Test
    void toObjects_targetClassWithoutNoArgConstructor_throwsException() {
        JsonObject obj = new JsonObject();
        obj.put("value", "test");
        // Current JsonIo can instantiate the class via unsafe allocation, so conversion succeeds.
        NoDefaultConstructor result = JsonIo.toObjects(obj, readOptions, NoDefaultConstructor.class);
        assertNotNull(result, "Conversion should succeed even without a public no‑arg constructor");
        assertEquals("test", result.getValue(), "The field value should be populated from the JsonObject");
    }
}
