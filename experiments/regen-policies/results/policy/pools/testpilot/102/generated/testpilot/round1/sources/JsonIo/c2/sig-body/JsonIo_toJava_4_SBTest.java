package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.options.ReadOptions;
import com.cedarsoftware.io.options.ReadOptionsBuilder;
import com.cedarsoftware.io.stream.JavaStreamBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_SBTest {

    /** Simple POJO used for serialization / deserialization */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required for JsonIo deserialization
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return age == p.age && (name == null ? p.name == null : name.equals(p.name));
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + age;
            return result;
        }
    }

    @Test
    public void testToJava() throws Exception {
        // Arrange – create a POJO and serialize it to JSON
        Person original = new Person("Alice", 30);
        String json = JsonIo.toJson(original);

        // Convert the JSON string to an InputStream (the method under test expects an InputStream)
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Build default read options (no special configuration needed for this simple case)
        ReadOptions readOptions = new ReadOptionsBuilder().build();

        // Act – deserialize the JSON back into a Java object using the InputStream overload
        JavaStreamBuilder builder = JsonIo.toJava(in, readOptions);
        Object result = builder.readObject();   // generic read; we know it should be a Person

        // Assert – the deserialized object matches the original POJO
        assertNotNull("Deserialized object must not be null", result);
        assertTrue("Deserialized object should be of type Person", result instanceof Person);
        Person deserialized = (Person) result;
        assertEquals("Name field should be preserved", original.name, deserialized.name);
        assertEquals("Age field should be preserved", original.age, deserialized.age);
        assertEquals("Whole object equality", original, deserialized);
    }
}
