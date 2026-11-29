package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Test for {@link JsonIo#toObjects(InputStream, ReadOptions, Class)}.
 */
public class JsonIo_toObjects_9_SBTest {

    // Simple POJO used for the test
    public static class Person {
        private String name;
        private int age;

        // Default constructor required for deserialization
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters (optional for this test)
        public String getName() { return name; }
        public int getAge() { return age; }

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
        // Arrange: create a Person instance and serialize it to JSON
        Person expected = new Person("Alice", 30);
        // JsonIo.toJson requires a WriteOptions argument; passing null uses defaults
        String json = JsonIo.toJson(expected, (WriteOptions) null);

        // Convert JSON string to an InputStream
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Act: deserialize the JSON back to a Person object
        Person actual = JsonIo.toObjects(in, null, Person.class);

        // Assert: the deserialized object matches the original
        assertEquals("Deserialized Person should equal the original", expected, actual);
    }
}
