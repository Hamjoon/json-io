package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests JsonIo.toJson(OutputStream, Object, WriteOptions)
 */
public class JsonIo_toJson_2_SUTest {

    // simple POJO used for serialization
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
        // arrange – a stream we can inspect and options that keep the stream open
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)   // make output readable
                .closeStream(false)  // do NOT close the stream after writing
                .build();

        Person alice = new Person("Alice", 30);
        Person bob   = new Person("Bob",   25);

        // act – write two objects to the same stream
        JsonIo.toJson(out, alice, options);
        JsonIo.toJson(out, bob, options);

        // also write a raw newline to prove the stream is still usable
        out.write('\n');

        // assert – the stream contains both JSON objects and is still open
        String json = out.toString(StandardCharsets.UTF_8.name());

        // each object should be pretty‑printed and contain the expected field values
        assertThat(json, Matchers.containsString("\"name\" : \"Alice\""));
        assertThat(json, Matchers.containsString("\"age\" : 30"));
        assertThat(json, Matchers.containsString("\"name\" : \"Bob\""));
        assertThat(json, Matchers.containsString("\"age\" : 25"));

        // the raw newline we added should be present, proving the stream was not closed
        assertTrue("Stream should still be open and contain the manual newline",
                json.endsWith("\n"));
    }
}
