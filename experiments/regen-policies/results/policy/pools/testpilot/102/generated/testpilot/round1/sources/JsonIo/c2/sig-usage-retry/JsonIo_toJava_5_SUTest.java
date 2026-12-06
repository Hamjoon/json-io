package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SUTest {

    /** Simple POJO used for verification */
    public static class Person {
        public String name;
        public int age;

        // default constructor required by JsonIo
        public Person() { }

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
    public void testToJava() {
        // ------------------------------------------------------------
        // 1. Build a JsonObject that represents a simple structure
        // ------------------------------------------------------------
        JsonObject json = new JsonObject();
        json.put("name", "John Doe");
        json.put("age", 42);

        // ------------------------------------------------------------
        // 2. Create default read options (no special features)
        // ------------------------------------------------------------
        ReadOptions options = new ReadOptionsBuilder().build();

        // ------------------------------------------------------------
        // 3. Convert the JsonObject to a generic Java object (a Map)
        // ------------------------------------------------------------
        Object rawResult = JsonIo.toJava(json, options);
        assertNotNull("Result of JsonIo.toJava must not be null", rawResult);
        assertTrue("Result should be a Map", rawResult instanceof Map);

        @SuppressWarnings("unchecked")
        Map<String, Object> mapResult = (Map<String, Object>) rawResult;
        assertEquals("Map should contain exactly two entries", 2, mapResult.size());
        assertEquals("Name entry should match", "John Doe", mapResult.get("name"));
        assertEquals("Age entry should match", 42, mapResult.get("age"));

        // ------------------------------------------------------------
        // 4. Verify conversion to a concrete POJO (Person) using mapToObject
        // ------------------------------------------------------------
        Person personResult = JsonIo.mapToObject(mapResult, Person.class);
        assertNotNull("Person result must not be null", personResult);
        Person expected = new Person();
        expected.name = "John Doe";
        expected.age = 42;
        assertEquals("Person fields should be populated correctly", expected, personResult);
    }
}
