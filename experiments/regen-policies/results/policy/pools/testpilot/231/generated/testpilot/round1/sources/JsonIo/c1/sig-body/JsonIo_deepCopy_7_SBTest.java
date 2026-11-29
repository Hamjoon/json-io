package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link JsonIo#deepCopy(Object, ReadOptions, WriteOptions)}.
 */
public class JsonIo_deepCopy_7_SBTest {

    /** Simple POJO used for deep‑copy verification. */
    public static class Person {
        public String name;
        public List<String> tags;

        public Person() { }

        public Person(String name, List<String> tags) {
            this.name = name;
            this.tags = tags;
        }
    }

    @Test
    public void testDeepCopy() {
        // 1. Verify that a null source returns null.
        assertNull(JsonIo.deepCopy(null, null, null));

        // 2. Create a mutable object graph.
        Person original = new Person();
        original.name = "Bob";
        original.tags = new ArrayList<>(Arrays.asList("alpha", "beta"));

        // 3. Perform the deep copy using default options (null arguments).
        Person copy = JsonIo.deepCopy(original, null, null);

        // 4. The copy must be a different instance.
        assertNotSame("Copy should be a different instance", original, copy);

        // 5. Primitive / immutable fields must be equal.
        assertEquals("Name should be copied", original.name, copy.name);

        // 6. Collections must be deep‑copied (different object, same contents).
        assertNotSame("Tags list should be a different instance", original.tags, copy.tags);
        assertEquals("Tags list contents should be equal", original.tags, copy.tags);

        // 7. Mutating the original after copying must not affect the copy.
        original.tags.add("gamma");
        assertEquals("Original tags size should reflect mutation", 3, original.tags.size());
        assertEquals("Copy tags size must remain unchanged", 2, copy.tags.size());
        assertFalse("Copy should not contain the newly added element",
                copy.tags.contains("gamma"));
    }
}
