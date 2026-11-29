package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

/**
 * Tests the {@code JsonIo.toJava(String, ReadOptions)} overload.
 */
public class JsonIo_toJava_3_SDUTest {

    @Test
    public void testToJava() {
        // -----------------------------------------------------------------
        // 1) Serialize a simple POJO to JSON
        // -----------------------------------------------------------------
        Employee original = new Employee("Alice", 30);
        // JsonIo requires a WriteOptions instance; use the default builder.
        String json = JsonIo.toJson(original, new WriteOptionsBuilder().build());

        // -----------------------------------------------------------------
        // 2) Deserialize using default options (return as Java objects)
        // -----------------------------------------------------------------
        Employee roundTrip = JsonIo.toJava(json, new ReadOptionsBuilder().build())
                                   .asClass(Employee.class);

        assertNotNull("Deserialized object must not be null", roundTrip);
        assertEquals("Name must survive round‑trip", original.name, roundTrip.name);
        assertEquals("Age must survive round‑trip", original.age, roundTrip.age);

        // -----------------------------------------------------------------
        // 3) Deserialize using the returnAsJsonObjects option (intermediate Map)
        // -----------------------------------------------------------------
        ReadOptions mapOptions = new ReadOptionsBuilder()
                                    .returnAsJsonObjects()
                                    .build();

        @SuppressWarnings("unchecked")
        Map<String, Object> map = JsonIo.toJava(json, mapOptions)
                                      .asClass(Map.class);

        assertNotNull("Map representation must not be null", map);
        assertThat("Map must contain the 'name' key", map, Matchers.hasKey("name"));
        assertThat("Map must contain the 'age' key", map, Matchers.hasKey("age"));
        assertEquals("Name value must match", "Alice", map.get("name"));
        assertEquals("Age value must match", 30, ((Number) map.get("age")).intValue());
    }

    /** Simple POJO used for the test. */
    public static class Employee {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo for deserialization
        public Employee() { }

        public Employee(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }
}
