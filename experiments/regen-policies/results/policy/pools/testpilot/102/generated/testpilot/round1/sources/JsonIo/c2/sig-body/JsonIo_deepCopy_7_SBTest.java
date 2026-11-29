package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SBTest {

    // Simple POJO used for the deep‑copy test
    public static class Person {
        public String name;
        public int age;
        public List<String> tags;

        public Person() { }

        public Person(String name, int age, List<String> tags) {
            this.name = name;
            this.age = age;
            this.tags = tags;
        }
    }

    @Test
    public void testDeepCopy() {
        // ----- 1. Verify deep copy of a non‑null object -----
        Person original = new Person(
                "Alice",
                30,
                new ArrayList<>(Arrays.asList("engineer", "gamer"))
        );

        // Use default read/write options (null arguments)
        Person copy = JsonIo.deepCopy(original, null, null);

        // The copy must be a different instance
        assertNotSame("The deep‑copied object should not be the same reference as the original", original, copy);
        // Primitive / immutable fields must be equal
        assertEquals(original.name, copy.name);
        assertEquals(original.age, copy.age);
        // Collection field must be equal in content but a different instance (deep copy)
        assertEquals(original.tags, copy.tags);
        assertNotSame("The list inside the copy should be a different instance (deep copy)", original.tags, copy.tags);

        // Mutate the copy and ensure the original stays unchanged
        copy.name = "Bob";
        copy.tags.add("musician");

        assertEquals("Original name must remain unchanged", "Alice", original.name);
        assertFalse("Original tags must not contain the newly added element", original.tags.contains("musician"));
        assertTrue("Copy tags must contain the newly added element", copy.tags.contains("musician"));

        // ----- 2. Verify handling of a null source -----
        Object nullCopy = JsonIo.deepCopy(null, null, null);
        assertNull("deepCopy(null, …) should return null", nullCopy);
    }
}
