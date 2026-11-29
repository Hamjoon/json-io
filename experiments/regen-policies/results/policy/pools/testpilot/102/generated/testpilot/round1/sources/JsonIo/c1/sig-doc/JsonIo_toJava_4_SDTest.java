package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_SDTest {

    // Simple POJO used for deserialization
    public static class Person {
        public String name;
        public int age;
    }

    @Test
    public void testToJava() throws Exception {
        // JSON that matches the Person class
        String json = "{\"name\":\"Bob\",\"age\":25}";
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

        // Spy the InputStream so we can verify that JsonIo closes it
        InputStream raw = new ByteArrayInputStream(bytes);
        InputStream in = Mockito.spy(raw);

        // Use the toJava method with a null ReadOptions (default options)
        Person person = JsonIo.toJava(in, null).asClass(Person.class);

        // Verify the object was correctly populated
        assertNotNull("Deserialized person should not be null", person);
        assertEquals("Bob", person.name);
        assertEquals(25, person.age);

        // Verify that the InputStream was closed by JsonIo (default behavior)
        Mockito.verify(in, Mockito.times(1)).close();
    }
}
