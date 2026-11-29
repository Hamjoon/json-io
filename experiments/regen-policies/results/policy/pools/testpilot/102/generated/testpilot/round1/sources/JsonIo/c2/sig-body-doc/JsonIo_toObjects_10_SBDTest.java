package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toObjects_10_SBDTest {

    @Test
    public void testToObjects() {
        // Build a JsonObject (the library treats JsonObject as a Map<String,Object>)
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("name", "Alice");
        map.put("age", 30);
        JsonObject jsonObject = (JsonObject) map;   // cast to the library's JsonObject type

        // Convert the JsonObject to a POJO using the legacy toObjects method
        Person result = JsonIo.toObjects(jsonObject, null, Person.class);

        // Verify the conversion succeeded and fields were populated correctly
        assertNotNull("Resulting object must not be null", result);
        assertEquals("Alice", result.getName());
        assertEquals(30, result.getAge());
    }

    // Simple POJO used for the conversion test
    public static class Person {
        private String name;
        private int age;

        public Person() { }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getAge() {
            return age;
        }

        public void setAge(int age) {
            this.age = age;
        }
    }
}
