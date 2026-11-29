package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_5_SDTest {

    /** Simple POJO used for the round‑trip test. */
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
            int result = (name == null ? 0 : name.hashCode());
            result = 31 * result + age;
            return result;
        }
    }

    @Test
    public void testToObjects() {
        // 1. Create a POJO instance and serialize it to JSON.
        Person original = new Person("Alice", 30);
        String json = JsonIo.toJson(original);

        // 2. Parse the JSON back into a JsonObject (Map‑of‑Map) representation.
        ReadOptions readOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();
        Object parsed = JsonIo.toObjects(json, readOptions);
        assertTrue("Parsed root should be a JsonObject", parsed instanceof JsonObject);
        JsonObject jsonObject = (JsonObject) parsed;

        // 3. Convert the JsonObject back into a typed Java object.
        Person reconstructed = JsonIo.toObjects(jsonObject, null, Person.class);

        // 4. Verify that the reconstructed object matches the original.
        assertEquals("Reconstructed object should be equal to the original", original, reconstructed);

        // 5. (Optional) Verify that the JsonObject contains the type metadata that JsonIo uses.
        assertTrue("JsonObject should contain a 'type' entry", jsonObject.containsKey("type"));
        assertEquals("type entry should match the fully qualified class name",
                Person.class.getName(), jsonObject.get("type"));
    }
}
