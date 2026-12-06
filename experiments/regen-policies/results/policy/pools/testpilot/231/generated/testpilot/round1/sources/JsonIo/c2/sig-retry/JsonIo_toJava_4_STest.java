package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_STest {

    // Simple POJO used for the round‑trip test
    public static class Person {
        private String name;
        private int age;

        // No‑arg constructor required for JsonIo deserialization
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters / setters (JsonIo uses reflection, but they are handy for readability)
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
    public void testToJava() throws Exception {
        // Arrange – create a POJO and serialize it to JSON using default WriteOptions
        Person original = new Person("Alice", 30);
        WriteOptions writeOptions = WriteOptionsBuilder.builder().build();
        String json = JsonIo.toJson(original, writeOptions);

        // Act – deserialize using the InputStream overload with explicit ReadOptions
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        ReadOptions readOptions = new ReadOptionsBuilder().build();
        Object deserialized = JsonIo.toJava(in, readOptions);
        assertNotNull("Deserialized object should not be null", deserialized);
        assertTrue("Deserialized object should be a Person", deserialized instanceof Person);
        Person result = (Person) deserialized;

        // Assert – the round‑trip should preserve all data
        assertEquals("Round‑trip Person should be equal to the original", original, result);
    }
}
