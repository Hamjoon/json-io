package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link JsonIo#toJava(JsonObject, ReadOptions)}.
 */
public class JsonIo_toJava_5_SDUTest {

    /** Simple POJO used for conversion verification. */
    public static class Employee {
        public String name;
        public int age;

        // Default constructor required by JsonIo
        public Employee() {}
    }

    @Test
    public void testToJava() {
        // 1. Original JSON representing an Employee
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // 2. Parse JSON into a JsonObject (Map) using the "returnAsJsonObjects" option
        ReadOptions mapOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // JsonIo returns a JsonObject when the option is set; we cast it to Map for easier assertions
        Map<String, Object> jsonMap = JsonIo.toJava(json, mapOptions)
                .asClass(Map.class);

        // Verify the map contains the expected values
        assertNotNull("Map should not be null", jsonMap);
        assertEquals("Alice", jsonMap.get("name"));
        assertEquals(30, ((Number) jsonMap.get("age")).intValue());

        // 3. Modify the map before final conversion
        jsonMap.put("name", "Bob");

        // 4. Convert the modified map back to a concrete Java object.
        //    We need a JsonObject instance, not a plain Map, for the JsonIo.toJava(JsonObject,…) overload.
        JsonObject jsonObject = new JsonObject(jsonMap);
        ReadOptions objOptions = new ReadOptionsBuilder().build();
        Employee employee = JsonIo.toJava(jsonObject, objOptions)
                .asClass(Employee.class);

        // Verify that the modifications are reflected in the resulting object
        assertNotNull("Employee should not be null", employee);
        assertEquals("Bob", employee.name);
        assertEquals(30, employee.age);

        // 5. Verify that passing a null JsonObject throws IllegalArgumentException
        try {
            JsonIo.toJava((JsonObject) null, objOptions);
            fail("Expected IllegalArgumentException when jsonObject is null");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
