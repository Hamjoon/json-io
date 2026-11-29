package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_STest {

    // Simple POJO used for deserialization test
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by JsonIo
        public Person() { }

        // Convenience constructor for test readability
        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Equality helpers for assertions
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
    public void testToJava() throws Exception {
        // Arrange: create JSON representing a Person instance
        String json = "{\"@type\":\"com.cedarsoftware.io.JsonIo_toJava_4_STest$Person\",\"name\":\"Alice\",\"age\":30}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Act: deserialize using JsonIo.toJava with default ReadOptions
        // The builder() method is not available in the version of ReadOptionsBuilder used,
        // so we instantiate the builder directly.
        ReadOptions options = new ReadOptionsBuilder().build();
        Object result = JsonIo.toJava(in, options);

        // Assert: result is a Person with expected field values
        assertNotNull("Deserialized object should not be null", result);
        assertTrue("Deserialized object should be of type Person", result instanceof Person);
        Person person = (Person) result;
        assertEquals("Alice", person.name);
        assertEquals(30, person.age);

        // Additional sanity check using equals()
        Person expected = new Person("Alice", 30);
        assertEquals("Deserialized Person should equal expected instance", expected, person);
    }
}
