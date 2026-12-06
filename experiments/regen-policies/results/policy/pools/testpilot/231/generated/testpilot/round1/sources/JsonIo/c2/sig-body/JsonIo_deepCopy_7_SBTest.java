package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonIo_deepCopy_7_SBTest {

    // Simple POJO used for deep‑copy verification
    public static class Person {
        private int id;
        private String name;
        private List<String> tags;

        // No‑arg constructor required for JsonIo deserialization
        public Person() {}

        public Person(int id, String name, List<String> tags) {
            this.id = id;
            this.name = name;
            this.tags = tags;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public List<String> getTags() { return tags; }

        // Equality based on field values (not identity)
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return id == p.id &&
                   Objects.equals(name, p.name) &&
                   Objects.equals(tags, p.tags);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, name, tags);
        }
    }

    @Test
    public void testDeepCopy() {
        // 1. Verify that a non‑null object is deep‑copied correctly
        Person original = new Person(42, "Alice", new ArrayList<>(Arrays.asList("red", "blue")));
        Person copy = JsonIo.deepCopy(original, null, null);

        // The copy must be a different instance but equal in content
        assertNotSame("deepCopy should return a new instance", original, copy);
        assertEquals("deepCopy should preserve field values", original, copy);

        // Mutating the copy must not affect the original (true deep copy)
        copy.getTags().add("green");
        assertEquals("Original list size should remain unchanged after mutating copy",
                     2, original.getTags().size());
        assertEquals("Copy list size should reflect the mutation",
                     3, copy.getTags().size());

        // 2. Verify that passing a null source returns null (no exception)
        Person nullCopy = JsonIo.deepCopy(null, null, null);
        assertNull("deepCopy(null, …) should return null", nullCopy);
    }
}
