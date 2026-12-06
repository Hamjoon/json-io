package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.Map;
import java.util.Objects;

import static org.junit.Assert.*;

public class JsonIo_toJava_3_SDTest {

    /** Simple POJO used for JSON deserialization */
    public static class Person {
        private String name;
        private int age;

        // Default constructor required by JsonIo
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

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
        // JSON representing a Person
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // 1. Default behavior – return a fully instantiated POJO
        Person pojo = JsonIo.toJava(json, null).asClass(Person.class);
        assertNotNull("Deserialized Person should not be null", pojo);
        assertEquals("Alice", pojo.getName());
        assertEquals(30, pojo.getAge());

        // 2. Using ReadOptions to request a JsonObject (Map) representation
        ReadOptions mapOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        @SuppressWarnings("unchecked")
        Map<String, Object> map = JsonIo.toJava(json, mapOptions).asClass(Map.class);
        assertNotNull("Map representation should not be null", map);
        assertEquals("Alice", map.get("name"));
        // JsonIo returns numbers as Integer by default
        assertEquals(30, ((Number) map.get("age")).intValue());

        // 3. Verify that the map can be converted back to the POJO using the same builder
        String jsonFromMap = JsonIo.toJson(map, null); // JsonIo requires a WriteOptions argument
        Person pojoFromMap = JsonIo.toJava(jsonFromMap, null).asClass(Person.class);
        assertEquals("Round‑trip conversion should preserve data", pojo, pojoFromMap);
    }
}
