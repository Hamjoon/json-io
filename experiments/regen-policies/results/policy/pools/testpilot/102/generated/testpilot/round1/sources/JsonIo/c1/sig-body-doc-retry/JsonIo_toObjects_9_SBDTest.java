package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Tests for {@link JsonIo#toObjects(java.io.InputStream, ReadOptions, Class)}.
 */
public class JsonIo_toObjects_9_SBDTest {

    /**
     * Simple POJO used for round‑trip serialization / deserialization.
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

        // Getters / setters (Jackson / JsonIo use reflection, but they are nice to have)
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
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

    @Test
    public void testToObjects() throws Exception {
        // Arrange: create a POJO and serialize it to JSON
        Person original = new Person("Alice", 30);
        String json = JsonIo.toJson(original, WriteOptions.defaultWriteOptions());

        // Act: feed the JSON via an InputStream to the legacy toObjects method
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        Person deserialized = JsonIo.toObjects(in, null, Person.class);

        // Assert: the deserialized object matches the original
        assertEquals("Deserialized person should equal the original", original, deserialized);
    }
}
