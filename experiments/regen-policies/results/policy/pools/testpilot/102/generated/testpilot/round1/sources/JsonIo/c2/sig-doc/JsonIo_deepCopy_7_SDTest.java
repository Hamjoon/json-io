package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonIo_deepCopy_7_SDTest {

    /** Simple POJO used for deep‑copy verification. */
    public static class Person {
        public String name;
        public int age;
        public List<String> tags;

        public Person() { } // needed for deserialization

        public Person(String name, int age, List<String> tags) {
            this.name = name;
            this.age = age;
            this.tags = tags;
        }
    }

    @Test
    public void testDeepCopy() {
        // ----- arrange -----
        List<String> originalTags = new ArrayList<>(Arrays.asList("friend", "colleague"));
        Person original = new Person("Alice", 30, originalTags);

        // ----- act -----
        Person copy = JsonIo.deepCopy(original, (ReadOptions) null, (WriteOptions) null);
        Person nullCopy = JsonIo.deepCopy(null, (ReadOptions) null, (WriteOptions) null);

        // ----- assert deep copy semantics -----
        assertNotNull("Copy of non‑null source must not be null", copy);
        assertNotSame("Copy must be a different instance", original, copy);
        assertEquals("Name should be equal after copy", original.name, copy.name);
        assertEquals("Age should be equal after copy", original.age, copy.age);
        assertEquals("Tags list content should be equal after copy", original.tags, copy.tags);
        assertNotSame("Tags list must be a different instance", original.tags, copy.tags);

        // modify original and ensure copy is unchanged
        original.name = "Bob";
        original.tags.add("newTag");
        assertEquals("Copy's name must remain unchanged after original mutation", "Alice", copy.name);
        assertFalse("Copy's tags must not contain the newly added element", copy.tags.contains("newTag"));

        // ----- assert null handling -----
        assertNull("Copy of null source must be null", nullCopy);
    }
}
