package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toObjects_5_SDTest {

    // Simple POJO used for the round‑trip test
    public static class Person {
        private String name;
        private int age;

        // Default constructor required by json‑io
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters / setters (json‑io uses reflection, but they help readability)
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
            int result = (name != null ? name.hashCode() : 0);
            result = 31 * result + age;
            return result;
        }

        @Override
        public String toString() {
            return "Person{name='" + name + "', age=" + age + '}';
        }
    }

    @Test
    public void testToObjects() {
        // 1. Create a POJO and serialize it to JSON using default WriteOptions
        Person original = new Person("Alice", 30);
        WriteOptions writeOptions = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(original, writeOptions);

        // 2. Parse the JSON back into a JsonObject (Map‑of‑Map) representation
        ReadOptions readOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects(true)   // ask for a JsonObject tree instead of concrete POJOs
                .build();

        Object parsed = JsonIo.toObjects(json, readOptions);
        assertTrue("Parsed root should be a Map (JsonObject)", parsed instanceof Map);
        @SuppressWarnings("unchecked")
        JsonObject jsonObject = (JsonObject) parsed;

        // 3. Re‑materialize the original POJO from the JsonObject
        Person reconstructed = JsonIo.toObjects(jsonObject, new ReadOptionsBuilder().build(), Person.class);

        // 4. Verify that the reconstructed object matches the original
        assertEquals("Reconstructed object should be equal to the original", original, reconstructed);
    }
}
