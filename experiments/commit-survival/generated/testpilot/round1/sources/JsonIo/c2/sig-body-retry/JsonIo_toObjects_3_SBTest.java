package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonIo_toObjects_3_SBTest {

    /** Simple POJO used for the round‑trip test. */
    public static class Person {
        private String name;
        private int age;
        private java.util.List<String> tags;

        // No‑arg constructor required by JsonIo
        public Person() { }

        public Person(String name, int age, java.util.List<String> tags) {
            this.name = name;
            this.age = age;
            this.tags = tags;
        }

        // Getters / setters (used by JsonIo via reflection)
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

        public java.util.List<String> getTags() { return tags; }
        public void setTags(java.util.List<String> tags) { this.tags = tags; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return age == p.age &&
                   java.util.Objects.equals(name, p.name) &&
                   java.util.Objects.equals(tags, p.tags);
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(name, age, tags);
        }
    }

    @Test
    public void testToObjects() {
        // Arrange – create a POJO and serialize it to JSON
        Person original = new Person("Alice", 30,
                java.util.Arrays.asList("engineer", "gamer"));
        // JsonIo requires a WriteOptions argument; passing null uses defaults
        String json = JsonIo.toJson(original, null);

        // Act – deserialize the JSON back to a Person instance
        Person deserialized = JsonIo.toObjects(json, (ReadOptions) null, Person.class);

        // Assert – the deserialized object must be equal to the original
        assertNotNull("Deserialized object should not be null", deserialized);
        assertThat("Deserialized object should equal the original", deserialized, is(equalTo(original)));
        // Additional field‑level checks for clearer failure messages
        assertEquals("Name field mismatch", original.getName(), deserialized.getName());
        assertEquals("Age field mismatch", original.getAge(), deserialized.getAge());
        assertThat("Tags list mismatch", deserialized.getTags(), containsInAnyOrder("engineer", "gamer"));
    }
}
