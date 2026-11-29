package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the legacy {@code JsonIo.toObjects(InputStream, ReadOptions, Class<T>)} method.
 */
public class JsonIo_toObjects_9_SDTest {

    /** Simple POJO used for serialization / deserialization tests. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() { }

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

    @Test
    public void testToObjects() throws Exception {
        // Arrange: a JSON representation of a Person instance
        String json = "{\"name\":\"Alice\",\"age\":30}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Act: deserialize using the legacy toObjects method
        Person result = JsonIo.toObjects(in, null, Person.class);

        // Assert: the resulting object matches the expected state
        Person expected = new Person("Alice", 30);
        assertEquals("Deserialized Person does not match expected", expected, result);
        assertEquals("Name field mismatch", "Alice", result.name);
        assertEquals("Age field mismatch", 30, result.age);
    }
}
