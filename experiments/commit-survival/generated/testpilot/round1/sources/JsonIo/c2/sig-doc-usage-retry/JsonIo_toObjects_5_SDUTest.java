package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_5_SDUTest {

    /** Simple POJO used for the round‑trip test. */
    public static class Employee {
        private String name;
        private int age;

        // No‑arg constructor required for JsonIo deserialization
        public Employee() { }

        public Employee(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters / setters (JsonIo uses reflection, but they are helpful for readability)
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee employee = (Employee) o;
            return age == employee.age && (name != null ? name.equals(employee.name) : employee.name == null);
        }

        @Override
        public int hashCode() {
            int result = (name != null ? name.hashCode() : 0);
            result = 31 * result + age;
            return result;
        }

        @Override
        public String toString() {
            return "Employee{name='" + name + '\'' + ", age=" + age + '}';
        }
    }

    @Test
    public void testToObjects() {
        // 1. Create a POJO instance.
        Employee original = new Employee("Alice", 30);

        // 2. Serialize the POJO to a JSON string.
        WriteOptions writeOptions = new WriteOptionsBuilder().build();   // default write options
        String json = JsonIo.toJson(original, writeOptions);

        // 3. Parse the JSON string back into a JsonObject (Map‑of‑Map representation).
        //    The returnJsonObjects() option tells JsonIo to keep the parsed data as JsonObject instances.
        ReadOptions readAsJsonObjects = new ReadOptionsBuilder()
                .returnJsonObjects()
                .build();

        JsonObject jsonObject = JsonIo.toObjects(json, readAsJsonObjects, JsonObject.class);
        assertNotNull("JsonObject should not be null", jsonObject);
        assertTrue("Root should contain a type field", jsonObject.containsKey("@type"));

        // 4. Convert the JsonObject back into the original POJO type.
        //    Passing null for ReadOptions uses the library defaults.
        Employee roundTrip = JsonIo.toObjects(jsonObject, null, Employee.class);
        assertNotNull("Deserialized Employee should not be null", roundTrip);

        // 5. Verify that the round‑tripped object is equal to the original.
        assertEquals("Round‑tripped Employee should be equal to the original", original, roundTrip);
    }
}
