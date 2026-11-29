package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link JsonIo#toObjects(String, ReadOptions, Class)}.
 */
public class JsonIo_toObjects_3_SBDUTest {

    /** Simple POJO used for deserialization tests. */
    public static class Employee {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Employee() {}
    }

    @Test
    public void testToObjects() {
        // JSON that includes the @type metadata so JsonIo knows which class to instantiate.
        String json = "{\"@type\":\"com.cedarsoftware.io.JsonIo_toObjects_3_SBDUTest$Employee\",\"name\":\"Alice\",\"age\":25}";

        // 1️⃣  Deserialize with an explicit target type.
        Employee emp = JsonIo.toObjects(json, null, Employee.class);
        assertNotNull("Deserialized employee should not be null", emp);
        assertEquals("Alice", emp.name);
        assertEquals(25, emp.age);

        // 2️⃣  Deserialize without providing a concrete POJO type – request a Map explicitly.
        // JsonIo will return a Map when the target class is Map (or a generic Object when no type is given).
        Object generic = JsonIo.toObjects(json, null, Map.class);
        assertTrue("When target type is Map, result should be a Map", generic instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) generic;
        assertEquals("Alice", map.get("name"));
        // JsonIo stores numbers as Number (usually Long for integers)
        assertEquals(25L, ((Number) map.get("age")).longValue());
        // The @type entry should also be present in the map.
        assertEquals("com.cedarsoftware.io.JsonIo_toObjects_3_SBDUTest$Employee", map.get("@type"));
    }
}
