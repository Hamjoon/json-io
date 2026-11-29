package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toObjects_10_SDTest {

    /** Simple POJO used for the round‑trip test. */
    public static class Person {
        private String name;
        private int age;

        // Default constructor required for deserialization
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters / setters (Jackson‑style) – JsonIo uses reflection on fields, but they help readability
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
            int result = (name != null ? name.hashCode() : 0);
            result = 31 * result + age;
            return result;
        }
    }

    @Test
    public void testToObjects() {
        // Arrange – create a POJO and serialize it to a JsonObject
        Person original = new Person("Alice", 30);
        String json = JsonIo.toJson(original);                     // JSON string
        // JsonIo.toJava returns a generic Object; we know the JSON represents a map → cast to JsonObject
        JsonObject jsonObject = (JsonObject) JsonIo.toJava(json); // legacy map representation

        // Act – use the legacy toObjects method (ReadOptions may be null)
        Person roundTrip = JsonIo.toObjects(jsonObject, null, Person.class);

        // Assert – the deserialized object must be equal to the original
        assertEquals("Deserialized Person should equal the original", original, roundTrip);
        // Additional field‑level checks for clarity
        assertEquals("Name field should be preserved", original.getName(), roundTrip.getName());
        assertEquals("Age field should be preserved", original.getAge(), roundTrip.getAge());
    }
}
