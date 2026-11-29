package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SDUTest {

    /** Simple POJO used for the conversion test. */
    public static class Employee {
        private String name;
        private int age;

        // Default constructor required by JsonIo
        public Employee() {}

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
    }

    @Test
    public void testToJava() {
        // 1. Original JSON representing an Employee
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // 2. First phase – parse JSON into a JsonObject (Map) with returnAsJsonObjects()
        Map<String, Object> jsonMap = JsonIo
                .toJava(json, new ReadOptionsBuilder()
                        .returnAsJsonObjects()
                        .build())
                .asClass(Map.class);

        // Verify the map contains the expected values
        assertEquals("Alice", jsonMap.get("name"));
        assertEquals(30, ((Number) jsonMap.get("age")).intValue());

        // 3. Modify the map before the second conversion phase
        jsonMap.put("name", "Bob");

        // 4. Second phase – convert the modified map back to a concrete Java object
        Employee employee = JsonIo
                .toJava(jsonMap, new ReadOptionsBuilder().build())
                .asClass(Employee.class);

        // 5. Assertions on the resulting Employee instance
        assertNotNull(employee);
        assertEquals("Bob", employee.getName());   // name should reflect the modification
        assertEquals(30, employee.getAge());       // age should remain unchanged

        // 6. Verify that passing a null JsonObject throws IllegalArgumentException
        try {
            JsonIo.toJava(null, new ReadOptionsBuilder().build());
            fail("Expected IllegalArgumentException when jsonObject is null");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
