package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_SUTest {

    /** Simple POJO used for the round‑trip test. */
    public static class Person {
        private String name;
        private int age;

        // No‑arg constructor required for JsonIo deserialization
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters / setters (JsonIo uses reflection, but they are handy for assertions)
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

        @Override
        public String toString() {
            return "Person{name='" + name + '\'' + ", age=" + age + '}';
        }
    }

    @Test
    public void testToJava() throws Exception {
        // Arrange: create a POJO and serialize it to JSON using the required WriteOptions argument
        Person original = new Person("Alice", 30);
        WriteOptions writeOptions = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(original, writeOptions);

        // Convert the JSON string to an InputStream (the method under test expects an InputStream)
        InputStream jsonStream = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Use default read options (no special features)
        ReadOptions readOptions = new ReadOptionsBuilder().build();

        // Act: read the JSON back into a Person instance
        Person deserialized = JsonIo.toJava(jsonStream, readOptions).asClass(Person.class);

        // Assert: the deserialized object should be equal to the original
        assertEquals("Deserialized Person should match the original", original, deserialized);
    }
}
