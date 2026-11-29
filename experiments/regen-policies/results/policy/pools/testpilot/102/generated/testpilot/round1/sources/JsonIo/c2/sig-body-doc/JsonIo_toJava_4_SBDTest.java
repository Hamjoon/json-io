package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code JsonIo.toJava(InputStream, ReadOptions)} overload.
 */
public class JsonIo_toJava_4_SBDTest {

    /** Simple POJO used for deserialization. */
    public static class Person {
        public String name;
        public int age;

        // Needed for equality checks in the test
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
    public void testToJava() {
        // JSON representing a Person instance
        String json = "{\"name\":\"Alice\",\"age\":30}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Use the toJava(InputStream, ReadOptions) overload with a null ReadOptions (default options)
        Person result = JsonIo.toJava(in, null).asClass(Person.class);

        // Verify that the deserialized object matches the expected values
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);
    }
}
