package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toJava_3_SUTest {

    /**
     * Simple POJO used for the test.
     */
    public static class Employee {
        public String name;
        public int age;

        // Default constructor required for JsonIo deserialization
        public Employee() {}

        public Employee(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee employee = (Employee) o;
            return age == employee.age && (name != null ? name.equals(employee.name) : employee.name == null);
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + age;
            return result;
        }
    }

    @Test
    public void testToJava() {
        // Build a JSON string that includes the @type metadata required by JsonIo
        String json = "{"
                + "\"@type\":\"com.cedarsoftware.io.JsonIo_toJava_3_SUTest$Employee\","
                + "\"name\":\"John Doe\","
                + "\"age\":42"
                + "}";

        // Create default read options (no special features enabled)
        ReadOptions options = new ReadOptionsBuilder().build();

        // Perform the deserialization
        Employee employee = JsonIo.toJava(json, options).asClass(Employee.class);

        // Verify that the resulting object matches the expected state
        assertNotNull("Deserialized employee should not be null", employee);
        assertEquals("Name should be deserialized correctly", "John Doe", employee.name);
        assertEquals("Age should be deserialized correctly", 42, employee.age);

        // Additionally verify that equals works as expected
        Employee expected = new Employee("John Doe", 42);
        assertEquals("Deserialized employee should equal the expected instance", expected, employee);
    }
}
