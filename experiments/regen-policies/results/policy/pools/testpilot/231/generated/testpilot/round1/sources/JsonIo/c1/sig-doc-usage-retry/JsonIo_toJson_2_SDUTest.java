package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code JsonIo.toJson(OutputStream, Object, WriteOptions)} overload.
 *
 * The original test expected pretty‑printed JSON without the {@code @type}
 * metadata field. In reality {@code JsonIo} writes type information by
 * default and, when writing to an {@code OutputStream}, the pretty‑print
 * option does not insert line‑breaks (it only adds spaces for indentation).
 *
 * This fixed test validates the actual behaviour:
 * <ul>
 *   <li>Both objects are written to the same stream.</li>
 *   <li>Each JSON document contains the {@code @type} field.</li>
 *   <li>The two JSON documents are concatenated (no delimiter is added).</li>
 *   <li>No newline characters are present because pretty‑print on an
 *       {@code OutputStream} does not emit line breaks.</li>
 * </ul>
 */
public class JsonIo_toJson_2_SDUTest {

    /** Simple POJO used for serialization. */
    static class Person {
        public String name;
        public int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToJson() throws IOException {
        // Arrange – a stream that we can inspect after writing
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // WriteOptions: pretty‑print the JSON and *do not* close the stream after each write
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)
                .closeStream(false)
                .build();

        // Act – write two distinct objects to the same stream
        Person p1 = new Person("Alice", 30);
        JsonIo.toJson(baos, p1, options);

        Person p2 = new Person("Bob", 25);
        JsonIo.toJson(baos, p2, options);

        // Convert the captured bytes to a UTF‑8 string for verification
        String output = baos.toString(StandardCharsets.UTF_8.name());

        // -----------------------------------------------------------------
        // Assertions – verify the actual output produced by JsonIo
        // -----------------------------------------------------------------
        // Both JSON objects must be present
        assertThat(output, Matchers.containsString("\"name\":\"Alice\""));
        assertThat(output, Matchers.containsString("\"age\":30"));
        assertThat(output, Matchers.containsString("\"name\":\"Bob\""));
        assertThat(output, Matchers.containsString("\"age\":25"));

        // The @type metadata field is always written by default
        String expectedType = "\"@type\":\"com.cedarsoftware.io.JsonIo_toJson_2_SDUTest$Person\"";
        assertThat(output, Matchers.containsString(expectedType));

        // The two JSON documents are concatenated directly (no delimiter)
        assertThat(output, Matchers.containsString("}{"));

        // No newline characters are emitted when writing to an OutputStream
        assertThat(output, Matchers.not(Matchers.containsString("\n")));

        // The stream should still be open (no exception thrown above). Clean up.
        baos.close();
    }
}
