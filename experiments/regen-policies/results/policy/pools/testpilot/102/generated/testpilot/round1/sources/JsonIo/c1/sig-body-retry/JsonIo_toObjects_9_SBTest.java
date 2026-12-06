package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toObjects_9_SBTest {

    /** Simple POJO used for the round‑trip test. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required for JsonIo deserialization
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Equality helpers for assertions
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
        // JsonIo.toJson requires a WriteOptions instance; use the default constructor for defaults
        String json = JsonIo.toJson(original, new WriteOptions());
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Act – deserialize the JSON back to a Person instance using the InputStream overload
        // JsonIo.toObjects returns Object; we cast it to Person.
        Person deserialized = (Person) JsonIo.toObjects(in, new ReadOptions());

        // Assert – the deserialized object must be equal to the original
        assertNotNull("Deserialized object should not be null", deserialized);
        assertEquals("Deserialized object should match the original", original, deserialized);
    }
}
