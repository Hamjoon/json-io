package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toJava_3_SBUTest {

    // Simple POJO used for the test
    public static class Employee {
        private String name;
        private int age;

        // Default constructor required by JsonIo
        public Employee() {}

        public String getName() {
            return name;
        }

        public int getAge() {
            return age;
        }
    }

    @Test
    public void testToJava() {
        // Arrange – JSON representing an Employee without any type hint
        String json = "{\"name\":\"John\",\"age\":30}";

        // Act – parse the JSON using default ReadOptions
        ReadOptions options = new ReadOptionsBuilder().build();
        Employee employee = JsonIo.toJava(json, options).asClass(Employee.class);

        // Assert – the resulting object has the expected state
        assertNotNull("Employee instance should not be null", employee);
        assertEquals("Name should be deserialized correctly", "John", employee.getName());
        assertEquals("Age should be deserialized correctly", 30, employee.getAge());
    }
}
