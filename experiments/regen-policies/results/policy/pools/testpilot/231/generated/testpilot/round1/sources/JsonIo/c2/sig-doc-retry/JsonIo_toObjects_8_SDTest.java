package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_8_SDTest {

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

        // equals() makes the assertion concise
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
    public void testToObjects() {
        // Arrange – create a POJO and turn it into JSON using the modern API
        Person original = new Person("Alice", 30);
        // JsonIo.toJson now requires a WriteOptions argument; use the default options
        String json = JsonIo.toJson(original, new WriteOptions());

        // Act – read the JSON back using the legacy toObjects method
        Person recovered = JsonIo.toObjects(json, (ReadOptions) null, Person.class);

        // Assert – the recovered object must be equal to the original
        assertNotNull("Deserialized object should not be null", recovered);
        assertEquals("Deserialized object should match the original", original, recovered);
    }
}
