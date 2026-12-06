package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toJava_3_SBUTest {

    /** Simple POJO used for JSON deserialization testing. */
    public static class Employee {
        public String name;
        public int age;

        // Default constructor required by JsonIo
        public Employee() { }

        // Convenience constructor for test readability
        public Employee(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee e = (Employee) o;
            return age == e.age && (name == null ? e.name == null : name.equals(e.name));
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
        // Arrange: a JSON representation of an Employee instance
        String json = "{\"@type\":\"com.cedarsoftware.io.JsonIo_toJava_3_SBUTest$Employee\",\"name\":\"Alice\",\"age\":30}";

        // Build default read options (no special features enabled)
        ReadOptions options = new ReadOptionsBuilder().build();

        // Act: deserialize the JSON string into an Employee object
        Employee result = JsonIo.toJava(json, options).asClass(Employee.class);

        // Assert: the deserialized object matches the expected values
        assertNotNull("Resulting Employee should not be null", result);
        assertEquals("Employee name should be deserialized correctly", "Alice", result.name);
        assertEquals("Employee age should be deserialized correctly", 30, result.age);

        // Additional sanity check using equals()
        Employee expected = new Employee("Alice", 30);
        assertEquals("Deserialized Employee should equal the expected instance", expected, result);
    }
}
