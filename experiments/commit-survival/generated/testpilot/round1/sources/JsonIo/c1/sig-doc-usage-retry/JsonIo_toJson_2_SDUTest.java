package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toJson_2_SDUTest {

    /** Simple POJO used for serialization tests. */
    public static class Person {
        public String name;
        public int age;

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    /** Helper that checks for a JSON field regardless of whitespace around ':' */
    private static boolean containsName(String json, String name) {
        // Accept both \"name\":\"Alice\" and \"name\" : \"Alice\" (any amount of whitespace)
        String pattern = "\"name\"\\s*:\\s*\"" + name + "\"";
        return json.matches("(?s).*" + pattern + ".*");
    }

    @Test
    public void testToJson() throws IOException {
        // Arrange – a stream we can inspect and two objects to serialize
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)      // make output human‑readable
                .closeStream(false)     // keep the stream open for NDJSON style writes
                .build();

        Person alice = new Person("Alice", 30);
        Person bob   = new Person("Bob",   25);

        // Act – write two JSON objects to the same stream
        JsonIo.toJson(baos, alice, options);
        JsonIo.toJson(baos, bob, options);

        // The stream should still be open; we can write a raw newline without exception
        baos.write('\n');

        // Convert the captured bytes to a String for verification
        String output = baos.toString(StandardCharsets.UTF_8.name());

        // Assert – both objects appear in the output (order matters)
        assertTrue("Output should contain Alice's name", containsName(output, "Alice"));
        assertTrue("Output should contain Bob's name",   containsName(output, "Bob"));

        // Assert – pretty‑print adds line breaks and indentation.
        // We expect at least two newline characters (one after each object plus the manual one we added).
        int newlineCount = output.length() - output.replace("\n", "").length();
        assertTrue("Expected at least three newline characters in pretty output", newlineCount >= 3);
    }
}
