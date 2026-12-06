package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code JsonIo.toJava(InputStream, ReadOptions)} method.
 */
public class JsonIo_toJava_4_STest {

    @Test
    public void testToJava() throws Exception {
        // Arrange – create a simple POJO and serialize it to JSON
        Person original = new Person("John", 30);
        String json = JsonIo.toJson(original);

        // Act – deserialize the JSON back to a Java object using the method under test
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        ReadOptions options = ReadOptions.builder().build();
        Object result = JsonIo.toJava(in, options);

        // Assert – the result should be a Person with the same field values
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person deserialized = (Person) result;
        assertEquals("Name should match", original.name, deserialized.name);
        assertEquals("Age should match", original.age, deserialized.age);
    }

    // Simple POJO used for the round‑trip test
    public static class Person {
        public String name;
        public int age;

        // Default constructor required for deserialization
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }
}
