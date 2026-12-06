package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toObjects_9_SDTest {

    /** Simple POJO used for the test */
    public static class Person {
        public String name;
        public int age;

        // Needed for assertEquals comparison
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
    public void testToObjects() throws Exception {
        // JSON that matches the Person POJO (no @type needed because we supply the root class)
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Convert the JSON string into an InputStream
        ByteArrayInputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Call the deprecated toObjects method with a null ReadOptions (default options are used)
        Person result = JsonIo.toObjects(in, null, Person.class);

        // Verify that the deserialization produced the expected object
        assertNotNull("Resulting object should not be null", result);
        assertEquals("Name field should be deserialized correctly", "Alice", result.name);
        assertEquals("Age field should be deserialized correctly", 30, result.age);

        // Also verify that equals works as expected (sanity check)
        Person expected = new Person();
        expected.name = "Alice";
        expected.age = 30;
        assertEquals("Deserialized object should equal the expected instance", expected, result);
    }
}
