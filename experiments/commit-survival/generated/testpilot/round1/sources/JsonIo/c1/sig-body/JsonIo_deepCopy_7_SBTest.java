package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.options.ReadOptions;
import com.cedarsoftware.io.options.WriteOptions;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SBTest {

    /** Simple POJO used for deep‑copy verification. */
    public static class Person {
        private String name;
        private int age;
        private List<String> tags;

        public Person() { }   // required for JsonIo deserialization

        public Person(String name, int age, List<String> tags) {
            this.name = name;
            this.age = age;
            this.tags = tags;
        }

        public String getName() { return name; }
        public int getAge() { return age; }
        public List<String> getTags() { return tags; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person person = (Person) o;
            return age == person.age &&
                    Objects.equals(name, person.name) &&
                    Objects.equals(tags, person.tags);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age, tags);
        }
    }

    @Test
    public void testDeepCopy() {
        // ----- 1. Verify a normal object is deep‑copied -----
        List<String> originalTags = new ArrayList<>();
        originalTags.add("friend");
        originalTags.add("colleague");
        Person original = new Person("Alice", 30, originalTags);

        // Use default (null) options – JsonIo will substitute its defaults internally.
        Person copy = JsonIo.deepCopy(original, (ReadOptions) null, (WriteOptions) null);

        // The copy must be a different instance but equal in content.
        assertNotSame("deepCopy should return a new instance", original, copy);
        assertEquals("deepCopy should preserve field values", original, copy);

        // Mutating the copy must not affect the original (prove deep copy, not shallow).
        copy.getTags().add("newTag");
        assertFalse("Original tags list must not contain modifications made to the copy",
                original.getTags().contains("newTag"));
        assertTrue("Copy should contain the newly added tag", copy.getTags().contains("newTag"));

        // ----- 2. Verify that copying a null reference returns null -----
        Person nullCopy = JsonIo.deepCopy(null, (ReadOptions) null, (WriteOptions) null);
        assertNull("deepCopy(null, …) must return null", nullCopy);
    }
}
