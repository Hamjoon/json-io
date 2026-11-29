package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class JsonIo_deepCopy_7_SBTest {

    /** Simple POJO used for deep‑copy verification. */
    static class Person {
        public String name;
        public int age;
        public List<String> tags;

        // JsonIo requires a no‑arg constructor for deserialization
        public Person() { }

        public Person(String name, int age, List<String> tags) {
            this.name = name;
            this.age = age;
            this.tags = tags;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return age == p.age &&
                    Objects.equals(name, p.name) &&
                    Objects.equals(tags, p.tags);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age, tags);
        }
    }

    @Test
    public void testDeepCopy() {
        // Arrange – create an object graph with mutable state
        Person original = new Person(
                "Alice",
                30,
                new ArrayList<>(Arrays.asList("alpha", "beta"))
        );

        // Act – perform a deep copy using the JsonIo utility (null options = defaults)
        Person copy = JsonIo.deepCopy(original, null, null);

        // Assert – the copy is a distinct instance but equal in content
        assertNotSame("Deep copy should be a different instance", original, copy);
        assertEquals("Deep copy should be equal to the original", original, copy);
        assertEquals("Copy should be of the same runtime class", Person.class, copy.getClass());

        // Mutate the copy and verify the original remains unchanged (true deep copy)
        copy.tags.add("gamma");
        assertFalse("Original tags must not contain the newly added element",
                original.tags.contains("gamma"));
        assertTrue("Copy tags must contain the newly added element",
                copy.tags.contains("gamma"));

        copy.age = 99;
        assertEquals("Original primitive field must stay unchanged", 30, original.age);
        assertEquals("Copy primitive field reflects the mutation", 99, copy.age);
    }
}
