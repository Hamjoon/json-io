package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toObjects_8_STest {

    // Simple POJO used for serialization / deserialization testing
    public static class Person {
        private String name;
        private int age;

        // No‑arg constructor required by JsonIo
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters / setters (used by JsonIo via reflection)
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

        // Equality for easy assertions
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
        // Arrange – create a POJO and serialize it to JSON
        Person original = new Person("Alice", 30);
        // JsonIo requires a WriteOptions argument; passing null uses defaults
        String json = JsonIo.toJson(original, (WriteOptions) null);

        // Act – deserialize using the overload that takes ReadOptions and a root type
        // Passing null for ReadOptions uses the library defaults
        Person deserialized = JsonIo.toObjects(json, (ReadOptions) null, Person.class);

        // Assert – the deserialized object should be equal (field‑wise) but not the same instance
        assertNotSame("Deserialized instance must be a new object", original, deserialized);
        assertEquals("Deserialized object should be equal to the original", original, deserialized);
        // Additional field checks for clarity
        assertEquals("Name field should match", original.getName(), deserialized.getName());
        assertEquals("Age field should match", original.getAge(), deserialized.getAge());
    }
}
