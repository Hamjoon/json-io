package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;

/**
 * Tests for {@link JsonIo#toJava(String, ReadOptions)}.
 */
public class JsonIo_toJava_3_SDUTest {

    /** Simple POJO used for JSON deserialization tests. */
    public static class Employee {
        public String name;
        public int age;

        // Default constructor required by JsonIo
        public Employee() {}
    }

    @Test
    public void testToJava() {
        // JSON representation of an Employee
        String json = "{\"name\":\"John Doe\",\"age\":30}";

        // 1️⃣ Default options (explicitly built)
        ReadOptions defaultOpts = new ReadOptionsBuilder().build();
        Employee empFromDefault = JsonIo.toJava(json, defaultOpts).asClass(Employee.class);
        assertEquals("John Doe", empFromDefault.name);
        assertEquals(30, empFromDefault.age);

        // 2️⃣ Null ReadOptions – JsonIo should fall back to defaults
        Employee empFromNull = JsonIo.toJava(json, null).asClass(Employee.class);
        assertEquals("John Doe", empFromNull.name);
        assertEquals(30, empFromNull.age);

        // 3️⃣ Return as JsonObjects (Map) and then convert back to Employee
        ReadOptions mapOpts = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        Map<String, Object> map = JsonIo.toJava(json, mapOpts).asClass(Map.class);
        // Verify the intermediate map contains the expected entries
        assertThat(map, Matchers.hasEntry("name", "John Doe"));
        // JsonIo parses numbers as Integer by default
        assertThat(map, Matchers.hasEntry("age", 30));

        // Convert the map back to a strongly‑typed Employee
        // First serialize the map back to JSON, then deserialize it.
        String mapJson = JsonIo.toJson(map);
        Employee empFromMap = JsonIo.toJava(mapJson, new ReadOptionsBuilder().build()).asClass(Employee.class);
        assertEquals("John Doe", empFromMap.name);
        assertEquals(30, empFromMap.age);
    }
}
