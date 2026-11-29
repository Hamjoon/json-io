package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code JsonIo.toJson(OutputStream, Object, WriteOptions)} method.
 */
public class JsonIo_toJson_2_STest {

    /** Simple POJO used for serialization testing. */
    public static class Person {
        public String name;
        public int age;

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToJson() throws Exception {
        // Arrange: create a simple object and configure WriteOptions to omit class metadata.
        Person person = new Person("Alice", 30);
        WriteOptions options = WriteOptions.builder()
                                            .writeClassName(false)   // omit the "@type" metadata
                                            .prettyPrint(false)      // produce compact JSON
                                            .build();

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Act: serialize the object to the OutputStream.
        JsonIo.toJson(out, person, options);

        // Assert: the JSON written to the stream matches the expected compact representation.
        String json = out.toString(StandardCharsets.UTF_8.name());
        assertEquals("{\"name\":\"Alice\",\"age\":30}", json);
    }
}
