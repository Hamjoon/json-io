package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_10_SDTest {

    /** Simple POJO used for the conversion test. */
    public static class Person {
        private String name;
        private int age;

        // Default constructor required for deserialization
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters / setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return age == p.age && (name == null ? p.name == null : name.equals(p.name));
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + age;
            return result;
        }
    }

    @Test
    public void testToObjects() {
        // 1. Create a POJO instance.
        Person original = new Person("Alice", 30);

        // 2. Serialize the POJO to a JSON string.
        //    JsonIo.toJson now requires a WriteOptions argument; passing null uses defaults.
        String json = JsonIo.toJson(original, (WriteOptions) null);

        // 3. Parse the JSON string back into a JsonObject (Map representation).
        //    JsonIo.fromJson now requires a ReadOptions argument; passing null uses defaults.
        Object parsed = JsonIo.fromJson(json, (ReadOptions) null);
        assertTrue("Parsed object should be a JsonObject (Map)", parsed instanceof JsonObject);
        JsonObject jsonObject = (JsonObject) parsed;

        // 4. Use the legacy toObjects method to convert the JsonObject back to a Person.
        Person result = JsonIo.toObjects(jsonObject, (ReadOptions) null, Person.class);

        // 5. Verify that the resulting POJO matches the original.
        assertEquals("Deserialized Person should equal the original", original, result);
        assertEquals("Name field should be correctly restored", "Alice", result.getName());
        assertEquals("Age field should be correctly restored", 30, result.getAge());
    }
}
