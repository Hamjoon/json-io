package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonIo_deepCopy_7_STest {

    // Simple POJO used for deep‑copy verification
    public static class Person {
        public String name;
        public int age;
        public List<String> friends;
        public Map<String, String> attributes;

        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
            this.friends = new ArrayList<>();
            this.attributes = new HashMap<>();
        }
    }

    @Test
    public void testDeepCopy() {
        // Arrange – create a populated object graph
        Person original = new Person("Alice", 30);
        original.friends.addAll(Arrays.asList("Bob", "Carol"));
        original.attributes.put("city", "Wonderland");
        original.attributes.put("role", "Explorer");

        // Act – perform deep copy with default options (null = defaults)
        Person copy = JsonIo.deepCopy(original, null, null);

        // Assert – copy is a different instance but has equal content
        assertNotSame("Deep copy should produce a new instance", original, copy);
        assertEquals("Name should be copied", original.name, copy.name);
        assertEquals("Age should be copied", original.age, copy.age);
        assertEquals("Friends list should be copied", original.friends, copy.friends);
        assertEquals("Attributes map should be copied", original.attributes, copy.attributes);

        // Mutate the copy and verify original is unchanged (proves deep copy)
        copy.friends.add("Dave");
        copy.attributes.put("newKey", "newValue");
        assertEquals("Original friends list size should remain unchanged",
                2, original.friends.size());
        assertFalse("Original attributes should not contain new key",
                original.attributes.containsKey("newKey"));
    }
}
