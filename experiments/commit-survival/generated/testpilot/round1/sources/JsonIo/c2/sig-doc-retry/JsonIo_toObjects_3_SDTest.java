package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_3_SDTest {

    /**
     * Simple POJO used for round‑trip testing of JsonIo.toObjects.
     */
    public static class Person {
        private String name;
        private int age;

        // Default constructor required for deserialization
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters and setters (used by JsonIo via reflection)
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person person = (Person) o;
            return age == person.age && (name != null ? name.equals(person.name) : person.name == null);
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + age;
            return result;
        }
    }

    @Test
    public void testToObjects() {
        // Arrange: create a Person instance and serialize it to JSON.
        Person original = new Person("Alice", 30);
        // JsonIo requires a WriteOptions argument; use the default options.
        String json = JsonIo.toJson(original, WriteOptions.defaultWriteOptions());

        // Act: deserialize the JSON back to a Person using toObjects with null ReadOptions.
        Person deserialized = JsonIo.toObjects(json, null, Person.class);

        // Assert: the deserialized object should be equal to the original.
        assertNotNull("Deserialized object must not be null", deserialized);
        assertEquals("Deserialized Person should match the original", original, deserialized);
    }
}
