package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SBDTest {

    /** Simple POJO used for deep‑copy verification. */
    public static class Person {
        public String name;
        public Person friend;
        public int[] scores;
        public List<String> tags;

        public Person() { }

        public Person(String name) {
            this.name = name;
        }
    }

    @Test
    public void testDeepCopy() {
        // Build an object graph with nested objects, arrays and collections.
        Person alice = new Person("Alice");
        alice.friend = new Person("Bob");
        alice.scores = new int[]{1, 2, 3};
        alice.tags = new ArrayList<>(Arrays.asList("engineer", "gamer"));

        // Perform the deep copy using default options (null arguments).
        Person copy = JsonIo.deepCopy(alice, (ReadOptions) null, (WriteOptions) null);

        // Verify that a new instance was created.
        assertNotSame("The copy should be a different instance", alice, copy);
        assertNotSame("Nested friend should also be a different instance", alice.friend, copy.friend);
        assertNotSame("Array field should be a different instance", alice.scores, copy.scores);
        assertNotSame("List field should be a different instance", alice.tags, copy.tags);

        // Verify that primitive and object values are equal.
        assertEquals("Name should be copied", alice.name, copy.name);
        assertEquals("Friend's name should be copied", alice.friend.name, copy.friend.name);
        assertArrayEquals("Scores array should be copied", alice.scores, copy.scores);
        assertEquals("Tags list size should match", alice.tags.size(), copy.tags.size());
        assertEquals("Tags content should match", alice.tags, copy.tags);

        // Mutate the original graph and ensure the copy is unaffected (deep copy guarantee).
        alice.name = "Changed";
        alice.friend.name = "ChangedFriend";
        alice.scores[0] = 99;
        alice.tags.add("newTag");

        assertEquals("Copy's name must remain unchanged", "Alice", copy.name);
        assertEquals("Copy's friend's name must remain unchanged", "Bob", copy.friend.name);
        assertEquals("Copy's scores[0] must remain unchanged", 1, copy.scores[0]);
        assertFalse("Copy's tags must not contain the newly added element", copy.tags.contains("newTag"));
    }
}
