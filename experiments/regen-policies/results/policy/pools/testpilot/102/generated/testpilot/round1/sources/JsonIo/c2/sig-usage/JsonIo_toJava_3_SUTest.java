package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toJava_3_SUTest {

    @Test
    public void testToJava() {
        // Arrange – a simple JSON representation of a Person
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Build default read options (no special features enabled)
        ReadOptions options = new ReadOptionsBuilder().build();

        // Act – deserialize the JSON into a Person instance
        Person person = JsonIo.toJava(json, options).asClass(Person.class);

        // Assert – the resulting object matches the JSON data
        assertNotNull("Deserialized person should not be null", person);
        assertEquals("Name should be deserialized correctly", "Alice", person.getName());
        assertEquals("Age should be deserialized correctly", 30, person.getAge());
    }

    // Simple POJO used for the test
    public static class Person {
        private String name;
        private int age;

        // No‑arg constructor required for JsonIo
        public Person() {
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getAge() {
            return age;
        }

        public void setAge(int age) {
            this.age = age;
        }
    }
}
