package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SBDUTest {

    /** Simple POJO used for the round‑trip test. */
    public static class Employee {
        private String name;
        private int age;

        // Default constructor required for deserialization
        public Employee() { }

        public Employee(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters / setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
    }

    @Test
    public void testToJava() {
        // 1️⃣ Serialize a POJO to JSON
        Employee original = new Employee("Alice", 30);
        String json = JsonIo.toJson(original);

        // 2️⃣ Parse the JSON into a JsonObject (Map) using the "returnAsJsonObjects" option
        ReadOptions mapOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();
        @SuppressWarnings("unchecked")
        Map<String, Object> jsonMap = JsonIo.toJava(json, mapOptions).asClass(Map.class);

        // 3️⃣ Mutate the map – this is the purpose of the two‑phase API
        jsonMap.put("name", "Bob");

        // 4️⃣ Convert the mutated map back into a concrete Java object
        Employee result = JsonIo.toJava(jsonMap, new ReadOptionsBuilder().build())
                .asClass(Employee.class);

        // 5️⃣ Verify that the mutation is reflected and other fields are unchanged
        assertEquals("Bob", result.getName());
        assertEquals(30, result.getAge());

        // 6️⃣ Verify that a null JsonObject triggers the documented IllegalArgumentException
        try {
            JsonIo.toJava(null, new ReadOptionsBuilder().build());
            fail("Expected IllegalArgumentException when jsonObject is null");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }
}
