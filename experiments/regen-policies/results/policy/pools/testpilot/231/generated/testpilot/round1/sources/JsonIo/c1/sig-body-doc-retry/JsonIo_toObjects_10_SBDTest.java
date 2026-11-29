package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests the legacy {@code JsonIo.toObjects(JsonObject, ReadOptions, Class<T>)} method.
 * The method is a thin wrapper around {@code JsonIo.toJava(...).asClass(...)} and
 * should correctly convert a {@link JsonObject} representation into an instance of the
 * requested class.
 */
public class JsonIo_toObjects_10_SBDTest {

    /** Simple POJO used for conversion verification. */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required for JsonIo
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return age == p.age && (name == null ? p.name == null : name.equals(p.name));
        }

        @Override
        public int hashCode() {
            int result = (name != null ? name.hashCode() : 0);
            result = 31 * result + age;
            return result;
        }
    }

    /**
     * Verifies that {@code JsonIo.toObjects(...)} correctly transforms a {@link JsonObject}
     * (produced by {@code JsonIo.fromJson}) into a {@link Person} instance.
     */
    @Test
    public void testToObjects() {
        // JSON that represents a Person instance
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Parse the JSON into a JsonObject.
        // The current JsonIo API requires a ReadOptions argument; passing null uses defaults.
        JsonObject jsonObject = (JsonObject) JsonIo.fromJson(json, (ReadOptions) null);

        // Use the legacy toObjects method – passing null for ReadOptions to trigger default handling
        Person result = JsonIo.toObjects(jsonObject, null, Person.class);

        // Expected Person instance
        Person expected = new Person("Alice", 30);

        // Verify that the conversion produced the expected object
        assertEquals("The converted Person does not match the expected values", expected, result);
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);
    }
}
