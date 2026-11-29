package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_3_SDTest {

    /** Simple POJO used for round‑trip testing. */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required for JsonIo deserialization
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person person = (Person) o;
            return age == person.age && (name == null ? person.name == null : name.equals(person.name));
        }

        @Override
        public int hashCode() {
            int result = (name != null ? name.hashCode() : 0);
            result = 31 * result + age;
            return result;
        }
    }

    @Test
    public void testToJava() {
        // 1. Create a POJO and serialize it to JSON.
        Person original = new Person("Alice", 30);
        // JsonIo requires a WriteOptions argument; use the default options.
        WriteOptions defaultWriteOptions = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(original, defaultWriteOptions);

        // 2. Deserialize using the default options (null -> defaults).
        Person roundTrip = JsonIo.toJava(json, null).asClass(Person.class);
        assertEquals("Deserialized object should be equal to the original", original, roundTrip);

        // 3. Deserialize using ReadOptions that request JsonObjects (Map representation).
        ReadOptions mapOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        @SuppressWarnings("unchecked")
        Map<String, Object> map = JsonIo.toJava(json, mapOptions).asClass(Map.class);
        assertNotNull("Map representation must not be null", map);
        assertEquals("Name field must be present and correct", "Alice", map.get("name"));
        // JsonIo represents numbers as Long by default when reading as JsonObjects.
        Object ageObj = map.get("age");
        assertTrue("Age field must be a Number", ageObj instanceof Number);
        assertEquals("Age value must be 30", 30L, ((Number) ageObj).longValue());
    }
}
