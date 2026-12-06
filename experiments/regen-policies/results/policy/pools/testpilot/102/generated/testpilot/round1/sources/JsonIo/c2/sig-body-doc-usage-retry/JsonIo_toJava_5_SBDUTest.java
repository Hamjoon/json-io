package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.util.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SBDUTest {

    /** Simple POJO used for the conversion test. */
    public static class Employee {
        public String name;
        public int age;

        // default constructor required by JsonIo
        public Employee() {}

        public Employee(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // equals / hashCode for easy assertion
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
        // 1. Create an Employee instance and serialize it to JSON.
        Employee original = new Employee("Alice", 30);
        String json = JsonIo.toJson(original, new WriteOptionsBuilder().build());

        // 2. Parse the JSON into a JsonObject (which is a Map‑like structure).
        ReadOptions mapOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        JsonObject jsonMap = JsonIo.toJava(json, mapOptions)
                .asClass(JsonObject.class);

        // Verify that the map contains the expected entries.
        assertEquals("Alice", jsonMap.get("name"));
        assertEquals(30, ((Number) jsonMap.get("age")).intValue());

        // 3. Modify the map – change the employee's name.
        jsonMap.put("name", "Bob");

        // 4. Convert the modified map back to an Employee instance.
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        Employee modified = JsonIo.toJava(jsonMap, defaultOptions)
                .asClass(Employee.class);

        // 5. Assert that the conversion reflects the modification.
        assertEquals("Bob", modified.name);
        assertEquals(30, modified.age);
        assertNotEquals(original, modified);

        // 6. Verify that passing a null JsonObject throws IllegalArgumentException.
        try {
            JsonIo.toJava((JsonObject) null, defaultOptions);
            fail("Expected IllegalArgumentException when jsonObject is null");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
