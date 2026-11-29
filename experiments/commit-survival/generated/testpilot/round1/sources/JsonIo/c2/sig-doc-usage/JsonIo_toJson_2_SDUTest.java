package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * SDU (Single-Method-Under-test) test for {@link JsonIo#toJson(java.io.OutputStream, Object, WriteOptions)}.
 */
public class JsonIo_toJson_2_SDUTest {

    /** Simple POJO used for serialization. */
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
        // Arrange – two distinct objects and options that enable pretty‑print and keep the stream open.
        Person p1 = new Person("Alice", 30);
        Person p2 = new Person("Bob", 25);

        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)      // produce multi‑line JSON
                .closeStream(false)     // do NOT close the stream after each call
                .build();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Act – write two objects sequentially to the same stream.
        JsonIo.toJson(baos, p1, options);
        JsonIo.toJson(baos, p2, options);
        // Verify the stream is still usable by writing a raw newline.
        baos.write('\n');
        baos.flush();

        // Convert the captured bytes to a String for assertions.
        String json = baos.toString(StandardCharsets.UTF_8.name());

        // Assert – pretty‑print produced line breaks.
        assertTrue("Pretty‑print should generate line breaks", json.contains("\n"));

        // Assert – both objects appear in the output.
        assertThat(json, Matchers.containsString("\"name\" : \"Alice\""));
        assertThat(json, Matchers.containsString("\"age\" : 30"));
        assertThat(json, Matchers.containsString("\"name\" : \"Bob\""));
        assertThat(json, Matchers.containsString("\"age\" : 25"));

        // Clean‑up – explicitly close the stream (it was not closed by JsonIo).
        baos.close();
    }
}
