package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_STest {

    // Simple POJO used for the deep‑copy test
    public static class Person {
        public String name;
        public int age;
        public Person friend;

        // No‑arg constructor required for JsonIo deserialization
        public Person() {}

        public Person(String name, int age, Person friend) {
            this.name = name;
            this.age = age;
            this.friend = friend;
        }
    }

    @Test
    public void testDeepCopy() {
        // Build an object graph with a nested reference
        Person original = new Person("Alice", 30,
                new Person("Bob", 25, null));

        // Perform the deep copy using default read/write options
        Person copy = JsonIo.deepCopy(original, new ReadOptions(), new WriteOptions());

        // Verify that the top‑level object is a different instance but has equal data
        assertNotSame("The copy must be a different instance from the original", original, copy);
        assertEquals("Top‑level name should be copied", original.name, copy.name);
        assertEquals("Top‑level age should be copied", original.age, copy.age);

        // Verify that the nested object was also deep‑copied
        assertNotNull("Nested friend should not be null", copy.friend);
        assertNotSame("Nested friend must be a different instance", original.friend, copy.friend);
        assertEquals("Nested friend name should be copied", original.friend.name, copy.friend.name);
        assertEquals("Nested friend age should be copied", original.friend.age, copy.friend.age);

        // Mutate the original nested object and ensure the copy remains unchanged
        original.friend.name = "Charlie";
        assertEquals("Copy's nested friend name must remain unchanged after original mutation",
                "Bob", copy.friend.name);
    }
}
