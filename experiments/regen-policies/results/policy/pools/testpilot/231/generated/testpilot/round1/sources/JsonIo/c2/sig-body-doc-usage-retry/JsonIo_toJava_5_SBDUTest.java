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
        // 1️⃣ Serialize a POJO to JSON (WriteOptions are required in this version)
        Employee original = new Employee("Alice", 30);
        WriteOptions writeOptions = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(original, writeOptions);

        // 2️⃣ Parse the JSON into a JsonObject (Map) using the "returnAsJsonObjects" option
        ReadOptions mapOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();
        JsonObject jsonObject = JsonIo.toJava(json, mapOptions);
        @SuppressWarnings("unchecked")
        Map<String, Object> jsonMap = jsonObject.asClass(Map.class);

        // 3️⃣ Mutate the map – this is the purpose of the two‑phase API
        jsonMap.put("name", "Bob");

        // 4️⃣ Convert the mutated JsonObject back into a concrete Java object
        Employee result = JsonIo.toJava(jsonObject, new ReadOptionsBuilder().build())
                .asClass(Employee.class);

        // 5️⃣ Verify that the mutation is reflected and other fields are unchanged
        assertEquals("Bob", result.getName());
        assertEquals(30, result.getAge());

        // 6️⃣ Verify that a null JsonObject triggers the documented IllegalArgumentException
        try {
            JsonIo.toJava((JsonObject) null, new ReadOptionsBuilder().build());
            fail("Expected IllegalArgumentException when jsonObject is null");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }
}
