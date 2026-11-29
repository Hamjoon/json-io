package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonIo#toObjects(java.io.InputStream, ReadOptions, Class)}.
 */
public class JsonIo_toObjects_9_STest {

    /** Simple POJO used for deserialization testing. */
    public static class Person {
        private String name;
        private int age;

        // Required no‑arg constructor for JsonIo
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters (used by JsonIo during serialization/deserialization)
        public String getName() { return name; }
        public int getAge() { return age; }

        // Setters (used by JsonIo during deserialization)
        public void setName(String name) { this.name = name; }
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

        @Override
        public String toString() {
            return "Person{name='" + name + '\'' + ", age=" + age + '}';
        }
    }

    @Test
    public void testToObjects() throws Exception {
        // Arrange: JSON representing a Person instance
        String json = "{\"name\":\"Alice\",\"age\":30}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Act: deserialize using JsonIo with default read options
        Person result = JsonIo.toObjects(in, ReadOptions.DEFAULT, Person.class);

        // Assert: the deserialized object matches the expected Person instance
        Person expected = new Person("Alice", 30);
        assertEquals("Deserialized Person should match expected values", expected, result);
        assertEquals("Name field should be 'Alice'", "Alice", result.getName());
        assertEquals("Age field should be 30", 30, result.getAge());
    }
}
