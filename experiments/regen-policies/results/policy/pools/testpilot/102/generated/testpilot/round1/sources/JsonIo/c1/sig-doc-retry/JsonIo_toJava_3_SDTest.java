package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptionsBuilder;   // <-- added import
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Objects;

/**
 * Tests for {@link JsonIo#toJava(String, ReadOptions)}.
 */
public class JsonIo_toJava_3_SDTest {

    /** Simple POJO used for round‑trip testing. */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required for deserialization
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person person = (Person) o;
            return age == person.age && Objects.equals(name, person.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }

        @Override
        public String toString() {
            return "Person{name='" + name + '\'' + ", age=" + age + '}';
        }
    }

    @Test
    public void testToJava() {
        // -----------------------------------------------------------------
        // 1. Serialize a POJO to JSON using the default JsonIo settings.
        // -----------------------------------------------------------------
        Person original = new Person("Alice", 30);
        // JsonIo.toJson requires a WriteOptions argument; use the default builder.
        String json = JsonIo.toJson(original, new WriteOptionsBuilder().build());

        // -----------------------------------------------------------------
        // 2. Deserialize back to the concrete class using default options.
        // -----------------------------------------------------------------
        Person roundTrip = JsonIo.toJava(json, null).asClass(Person.class);
        assertEquals("Deserialized object should be equal to the original", original, roundTrip);

        // -----------------------------------------------------------------
        // 3. Deserialize to a generic Map representation using ReadOptions.
        // -----------------------------------------------------------------
        ReadOptions mapOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        @SuppressWarnings("unchecked")
        Map<String, Object> map = JsonIo.toJava(json, mapOptions).asClass(Map.class);

        // Verify that the map contains the expected entries.
        assertThat("Map should contain the 'name' entry", map, Matchers.hasEntry("name", (Object) "Alice"));
        assertThat("Map should contain the 'age' entry", map, Matchers.hasEntry("age", (Object) 30));

        // -----------------------------------------------------------------
        // 4. Ensure that the map does not contain any unexpected keys.
        // -----------------------------------------------------------------
        assertEquals("Map should contain exactly two entries", 2, map.size());
    }
}
