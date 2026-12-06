package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SBUTest {

    /** Simple POJO used for the round‑trip test. */
    public static class Employee {
        private String name;
        private int age;

        // default constructor required for deserialization
        public Employee() { }

        public Employee(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // getters / setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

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
        // ------------------------------------------------------------
        // 1. Create a POJO and turn it into a JsonObject using JsonIo.
        // ------------------------------------------------------------
        Employee original = new Employee("Alice", 30);
        // Serialize to JSON string first, then parse that string into a JsonObject.
        String json = JsonIo.toJson(original);
        JsonObject jsonObj = JsonIo.toJsonObject(json);   // JsonObject representation

        // ------------------------------------------------------------
        // 2. Build a default ReadOptions instance.
        // ------------------------------------------------------------
        ReadOptions opts = new ReadOptionsBuilder().build();

        // ------------------------------------------------------------
        // 3. Use JsonIo.toJava(JsonObject, ReadOptions) to obtain a
        //    JavaObjectBuilder, then materialise the object as Employee.
        // ------------------------------------------------------------
        Employee roundTrip = JsonIo.toJava(jsonObj, opts).asClass(Employee.class);

        // ------------------------------------------------------------
        // 4. Verify that the deserialized object matches the original.
        // ------------------------------------------------------------
        assertNotNull("Resulting Employee must not be null", roundTrip);
        assertEquals("Name should be preserved through the round‑trip", original.getName(), roundTrip.getName());
        assertEquals("Age should be preserved through the round‑trip", original.getAge(), roundTrip.getAge());
        assertEquals("Full object equality should hold", original, roundTrip);
    }
}
