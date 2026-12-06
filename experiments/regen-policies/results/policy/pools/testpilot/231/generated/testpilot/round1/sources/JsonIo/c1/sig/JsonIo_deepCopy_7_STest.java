package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_STest {

    // Simple POJO used for the deep‑copy test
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
        // Arrange – create a mutable object graph
        List<String> originalTags = new ArrayList<>(Arrays.asList("alpha", "beta"));
        Person original = new Person("Alice", 30, originalTags);

        // Act – deep copy using default read/write options
        Person copy = JsonIo.deepCopy(original, new ReadOptions(), new WriteOptions());

        // Assert – copy is a different instance but equal in content
        assertNotSame("Copy should be a different instance", original, copy);
        assertEquals("Name should be copied", original.name, copy.name);
        assertEquals("Age should be copied", original.age, copy.age);
        assertEquals("Tags list should be copied", original.tags, copy.tags);
        assertNotSame("Tags list should be a different instance", original.tags, copy.tags);

        // Mutate the original and verify the copy remains unchanged
        original.name = "Bob";
        original.age = 31;
        original.tags.add("gamma");

        assertEquals("Copy's name must remain unchanged", "Alice", copy.name);
        assertEquals("Copy's age must remain unchanged", 30, copy.age);
        assertEquals("Copy's tags size must remain unchanged", 2, copy.tags.size());
        assertFalse("Copy's tags must not contain the newly added element",
                copy.tags.contains("gamma"));
    }
}
