package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonReader_toJava_3_SDUTest {

    /** Simple POJO used for the conversion test */
    public static class Person {
        public String name;
        public int age;

        // default constructor required for JsonReader
        public Person() { }
    }

    @Test
    public void testToJava() {
        // JSON that represents a Person instance
        String json = "{\"name\":\"Bob\",\"age\":25}";

        // Build default read options (no special features)
        ReadOptions options = new ReadOptionsBuilder().build();

        // JsonReader expects an InputStream (or Reader). Convert the JSON string to a byte stream.
        ByteArrayInputStream input = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        JsonReader reader = new JsonReader(input, options);

        // Convert the parsed JSON root to a Person object.
        // The second argument (root) is not used by JsonReader for this overload,
        // so we pass null.
        Type targetType = Person.class;
        Object result = reader.toJava(targetType, null);

        // Verify that the conversion produced a Person with the expected values
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person person = (Person) result;
        assertEquals("Bob", person.name);
        assertEquals(25, person.age);
    }
}
