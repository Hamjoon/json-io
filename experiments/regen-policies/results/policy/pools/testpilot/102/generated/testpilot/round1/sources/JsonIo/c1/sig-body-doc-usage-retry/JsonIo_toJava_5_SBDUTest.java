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

    @Test
    public void testToJava() {
        // ----- 1. Create a simple POJO and serialize it to JSON -----
        Employee original = new Employee("Alice", 30);
        WriteOptions writeOptions = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(original, writeOptions);
        assertNotNull("Serialized JSON should not be null", json);

        // ----- 2. Parse the JSON into a JsonObject (Map) -----
        ReadOptions mapOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();
        Map<String, Object> jsonMap = JsonIo.toJava(json, mapOptions)
                .asClass(Map.class);
        assertNotNull("Resulting JsonObject (Map) should not be null", jsonMap);
        assertEquals("Alice", jsonMap.get("name"));
        assertEquals(30, ((Number) jsonMap.get("age")).intValue());

        // ----- 3. Modify the map before converting back to a Java object -----
        jsonMap.put("name", "Bob");

        // ----- 4. Convert the modified map back to the POJO -----
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        JsonObject jsonObject = new JsonObject(jsonMap);          // wrap the map as a JsonObject
        Employee result = JsonIo.toJava(jsonObject, defaultOptions)
                .asClass(Employee.class);
        assertNotNull("Resulting Employee should not be null", result);
        assertEquals("Bob", result.getName());
        assertEquals(30, result.getAge());

        // ----- 5. Verify that passing a null JsonObject throws IllegalArgumentException -----
        try {
            JsonIo.toJava((JsonObject) null, defaultOptions);
            fail("Expected IllegalArgumentException when jsonObject is null");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }

    // Simple POJO used for the test
    public static class Employee {
        private String name;
        private int age;

        // Default constructor required by JsonIo
        public Employee() {
        }

        public Employee(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters and setters (used by JsonIo via reflection)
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

        // Equality helpers for potential future tests
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee employee = (Employee) o;
            return age == employee.age && name.equals(employee.name);
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + age;
            return result;
        }
    }
}
