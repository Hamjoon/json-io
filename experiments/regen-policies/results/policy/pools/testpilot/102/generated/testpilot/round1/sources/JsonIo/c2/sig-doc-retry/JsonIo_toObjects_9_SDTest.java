package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toObjects_9_SDTest {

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
            Person p = (Person) o;
            return age == p.age && (name == null ? p.name == null : name.equals(p.name));
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + age;
            return result;
        }
    }

    @Test
    public void testToObjects() throws Exception {
        // Arrange – create a POJO and serialize it to JSON
        Person original = new Person("Alice", 30);
        WriteOptions writeOpts = WriteOptions.builder().build();          // default write options
        String json = JsonIo.toJson(original, writeOpts);

        // Act – feed the JSON via an InputStream to the legacy toObjects method
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        ReadOptions readOpts = new ReadOptions();                         // default read options
        Person result = JsonIo.toObjects(in, readOpts, Person.class);

        // Assert – the deserialized object must be equal to the original
        assertEquals("Deserialized person should match the original", original, result);
        // Additional field‑level checks for clarity
        assertEquals("Alice", result.getName());
        assertEquals(30, result.getAge());
    }
}
