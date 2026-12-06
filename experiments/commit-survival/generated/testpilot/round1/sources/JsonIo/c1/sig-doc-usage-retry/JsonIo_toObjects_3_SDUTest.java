package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Unit test for {@link JsonIo#toObjects(String, ReadOptions, Class)}.
 */
public class JsonIo_toObjects_3_SDUTest {

    /** Simple POJO used for deserialization testing. */
    public static class Employee {
        public String name;
        public int id;

        // No‑arg constructor required for JsonIo
        public Employee() { }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee e = (Employee) o;
            return id == e.id && (name == null ? e.name == null : name.equals(e.name));
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + id;
            return result;
        }
    }

    @Test
    public void testToObjects() {
        // JSON that includes the @type meta‑property so JsonIo can instantiate Employee.
        String json = "{"
                + "\"@type\":\"com.cedarsoftware.io.JsonIo_toObjects_3_SDUTest$Employee\","
                + "\"name\":\"Alice\","
                + "\"id\":42"
                + "}";

        // 1️⃣ Explicit root type – should return an Employee instance.
        Employee emp = JsonIo.toObjects(json, null, Employee.class);
        assertNotNull("Deserialized employee should not be null", emp);
        assertEquals("Employee name should be deserialized correctly", "Alice", emp.name);
        assertEquals("Employee id should be deserialized correctly", 42, emp.id);

        // 2️⃣ Null root type – JsonIo falls back to the type declared in @type, i.e. Employee.
        Object generic = JsonIo.toObjects(json, null, null);
        assertTrue("When root type is null, result should be an Employee (type from @type)", generic instanceof Employee);
        Employee empFromGeneric = (Employee) generic;
        assertEquals("Employee name should be deserialized correctly via generic path", "Alice", empFromGeneric.name);
        assertEquals("Employee id should be deserialized correctly via generic path", 42, empFromGeneric.id);
    }
}
