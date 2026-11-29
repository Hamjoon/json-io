package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_10_SDTest {

    /** Simple POJO used for the round‑trip test. */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required for deserialization
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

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
        // Arrange – create a POJO and obtain its JsonObject representation
        Person original = new Person("Alice", 30);

        // JsonIo now requires a WriteOptions argument for toJson()
        String json = JsonIo.toJson(original, (WriteOptions) null);   // JSON string (not used further)

        // Obtain a JsonObject (Map‑like) representation directly from the POJO
        JsonObject jsonObject = JsonIo.toJsonObject(original);

        // Act – convert the JsonObject back to a Person using the legacy toObjects method
        Person restored = JsonIo.toObjects(jsonObject, (ReadOptions) null, Person.class);

        // Assert – the restored instance must be equal to the original
        assertNotNull("Restored object should not be null", restored);
        assertEquals("Restored object should match the original", original, restored);
        // Additionally verify individual fields (helps when equals is not overridden)
        assertEquals("Name field should be preserved", original.name, restored.name);
        assertEquals("Age field should be preserved", original.age, restored.age);
    }
}
