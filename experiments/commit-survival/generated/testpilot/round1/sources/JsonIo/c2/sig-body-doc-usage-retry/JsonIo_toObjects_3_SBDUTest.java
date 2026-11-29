package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static org.junit.Assert.*;

public class JsonIo_toObjects_3_SBDUTest {

    /** Simple POJO used for round‑trip testing. */
    public static class Person {
        private String name;
        private int age;
        private List<String> tags;

        // No‑arg constructor required for JsonIo deserialization
        public Person() { }

        public Person(String name, int age, List<String> tags) {
            this.name = name;
            this.age = age;
            this.tags = tags;
        }

        // Getters / setters (JsonIo uses reflection, but they are handy for readability)
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

        public List<String> getTags() { return tags; }
        public void setTags(List<String> tags) { this.tags = tags; }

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

        @Override
        public String toString() {
            return "Person{name='" + name + '\'' + ", age=" + age + ", tags=" + tags + '}';
        }
    }

    @Test
    public void testToObjects() {
        // Arrange – create a POJO and serialize it to JSON using default write options
        Person original = new Person("Alice", 30, Arrays.asList("red", "blue"));
        WriteOptions writeOpts = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(original, writeOpts);

        // Act – deserialize using a non‑null ReadOptions instance
        ReadOptions readOpts = new ReadOptionsBuilder().build();
        Person fromOpts = JsonIo.toObjects(json, readOpts, Person.class);

        // Act – deserialize using a null ReadOptions (should fall back to defaults)
        Person fromNull = JsonIo.toObjects(json, null, Person.class);

        // Assert – both results must equal the original object
        assertEquals("Deserialization with explicit ReadOptions failed", original, fromOpts);
        assertEquals("Deserialization with null ReadOptions failed", original, fromNull);
    }
}
