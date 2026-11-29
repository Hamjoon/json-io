package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptionsBuilder;   // <-- added import
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_3_SBDUTest {

    /** Simple POJO used for round‑trip testing. */
    public static class Employee {
        public String name;
        public int age;

        // Required no‑arg constructor for JsonIo
        public Employee() { }

        public Employee(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee that = (Employee) o;
            return age == that.age && (name == null ? that.name == null : name.equals(that.name));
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
        // 1️⃣ Serialize a POJO to JSON.
        Employee original = new Employee("Alice", 30);
        // JsonIo requires a WriteOptions argument; use the default builder.
        String json = JsonIo.toJson(original, new WriteOptionsBuilder().build());

        // 2️⃣ Deserialize with default ReadOptions (return as Java objects).
        Employee roundTrip = JsonIo.toJava(json, new ReadOptionsBuilder().build())
                .asClass(Employee.class);
        assertEquals("Deserialized object should equal the original", original, roundTrip);

        // 3️⃣ Deserialize with the returnAsJsonObjects option (intermediate Map representation).
        ReadOptions mapOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        @SuppressWarnings("unchecked")
        Map<String, Object> map = JsonIo.toJava(json, mapOptions).asClass(Map.class);
        assertNotNull("Map representation must not be null", map);
        assertEquals("Map should contain the correct 'name' field", "Alice", map.get("name"));
        // JsonIo may store numbers as Integer, Long, or Double – coerce to int for comparison.
        assertEquals("Map should contain the correct 'age' field",
                30, ((Number) map.get("age")).intValue());
    }
}
