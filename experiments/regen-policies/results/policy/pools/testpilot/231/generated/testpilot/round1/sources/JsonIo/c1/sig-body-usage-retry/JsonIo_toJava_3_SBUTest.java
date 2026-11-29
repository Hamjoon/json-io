package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toJava_3_SBUTest {

    /**
     * Verify that JsonIo.toJava(String, ReadOptions) correctly deserialises a JSON
     * representation back into a Java object when using the default {@link ReadOptions}
     * built by {@link ReadOptionsBuilder}. The test serialises a simple POJO,
     * deserialises it, and checks that all fields retain their original values.
     */
    @Test
    public void testToJava() {
        // Arrange – create a simple POJO and serialise it to JSON
        Person original = new Person();
        original.setName("Alice");
        original.setAge(30);
        // JsonIo requires a WriteOptions instance; use the default builder
        String json = JsonIo.toJson(original, new WriteOptionsBuilder().build());

        // Act – deserialise the JSON using the toJava method with default options
        Person deserialized = JsonIo
                .toJava(json, new ReadOptionsBuilder().build())
                .asClass(Person.class);

        // Assert – the resulting object must be non‑null and equal to the original
        assertNotNull("Deserialized object should not be null", deserialized);
        assertEquals("Name should be preserved after round‑trip", original.getName(), deserialized.getName());
        assertEquals("Age should be preserved after round‑trip", original.getAge(), deserialized.getAge());
    }

    // Simple POJO used for the round‑trip test
    public static class Person {
        private String name;
        private int age;

        public Person() { }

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
