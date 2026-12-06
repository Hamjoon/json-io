package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

/**
 * Fixed test for JsonIo.toJava handling of JsonObject round‑tripping.
 */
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

        // 2. First phase – parse JSON into a JsonObject (which implements Map) with returnAsJsonObjects()
        JsonObject jsonObject = JsonIo
                .toJava(json, new ReadOptionsBuilder()
                        .returnAsJsonObjects()
                        .build())
                .asClass(JsonObject.class);

        // Verify the map contains the expected values
        assertEquals("Alice", jsonObject.get("name"));
        assertEquals(30, ((Number) jsonObject.get("age")).intValue());

        // 3. Modify the map before the second conversion phase
        jsonObject.put("name", "Bob");

        // 4. Second phase – convert the modified JsonObject back to a concrete Java object
        Employee employee = JsonIo
                .toJava(jsonObject, new ReadOptionsBuilder().build())
                .asClass(Employee.class);

        // 5. Assertions on the resulting Employee instance
        assertNotNull(employee);
        assertEquals("Bob", employee.getName());   // name should reflect the modification
        assertEquals(30, employee.getAge());       // age should remain unchanged

        // 6. Verify that passing a null JsonObject throws IllegalArgumentException
        try {
            JsonIo.toJava((JsonObject) null, new ReadOptionsBuilder().build());
            fail("Expected IllegalArgumentException when jsonObject is null");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
