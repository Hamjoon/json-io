package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SBDTest {

    /** Simple POJO used for deep‑copy verification. */
    public static class Person {
        private String name;
        private int age;

        // Default constructor required for deserialization
        public Person() { }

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
            int result = (name != null ? name.hashCode() : 0);
            result = 31 * result + age;
            return result;
        }
    }

    @Test
    public void testDeepCopy() {
        // 1. Verify that a non‑null object is deep‑copied correctly.
        Person original = new Person("John", 30);
        Person copy = JsonIo.deepCopy(original, null, null);

        assertNotNull("Copy should not be null", copy);
        assertEquals("Copy should be equal in content to the original", original, copy);
        assertNotSame("Copy should be a different instance", original, copy);

        // Mutate the original and ensure the copy does not reflect the change.
        original.setName("Jane");
        assertEquals("Copy's name must remain unchanged after original is mutated", "John", copy.getName());
        assertEquals("Original's name should be updated", "Jane", original.getName());

        // 2. Verify that passing a null source returns null (no exception).
        Person nullCopy = JsonIo.deepCopy(null, null, null);
        assertNull("Deep copy of null should return null", nullCopy);
    }
}
