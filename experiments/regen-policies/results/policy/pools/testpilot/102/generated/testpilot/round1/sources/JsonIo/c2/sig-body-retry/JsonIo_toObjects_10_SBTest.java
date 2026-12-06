package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_10_SBTest {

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
    public void testToObjects() {
        // Arrange – create a POJO and turn it into a JsonObject
        Person original = new Person("Alice", 30);
        String json = JsonIo.toJson(original, WriteOptions.DEFAULT); // serialize to JSON string
        JsonObject jsonObject = new JsonObject(json);                // parse string into JsonObject

        // Act – convert the JsonObject back to a Person instance
        Person result = JsonIo.toObjects(jsonObject, new ReadOptions(), Person.class);

        // Assert – the deserialized object must be equal to the original
        assertEquals("Deserialized Person should equal the original", original, result);
        // Additional sanity checks on individual fields
        assertEquals("Name field should be preserved", original.name, result.name);
        assertEquals("Age field should be preserved", original.age, result.age);
    }
}
