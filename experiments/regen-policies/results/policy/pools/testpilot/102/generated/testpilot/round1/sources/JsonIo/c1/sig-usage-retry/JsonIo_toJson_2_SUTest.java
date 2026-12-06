package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;   // only the needed matcher
import static org.mockito.Mockito.*;

public class JsonIo_toJson_2_SUTest {

    // Simple POJO used for serialization
    public static class Person {
        public String name;
        public long age; // we will ask JsonIo to write this as a string

        public Person(String name, long age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToJson() throws Exception {
        // Arrange – create a person instance and a spied ByteArrayOutputStream
        Person p = new Person("Alice", 123L);
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        OutputStream out = spy(realOut);

        // Build WriteOptions: pretty‑print, write longs as strings, and do NOT close the stream
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .closeStream(false)
                .build();

        // Act – serialize the object
        JsonIo.toJson(out, p, options);

        // Assert – verify JSON content
        String json = realOut.toString("UTF-8");
        // pretty‑print adds newlines and indentation; we just check key parts
        assertThat(json, containsString("\"name\" : \"Alice\""));
        // because writeLongsAsStrings is true, the age must be quoted
        assertThat(json, containsString("\"age\" : \"123\""));
        // ensure the output ends with a newline (pretty printer adds it)
        assertTrue(json.endsWith("\n"));

        // Verify that the stream was NOT closed by JsonIo (closeStream = false)
        verify(out, never()).close();

        // Verify that some write calls were made (at least one byte written)
        verify(out, atLeastOnce()).write(any(byte[].class), anyInt(), anyInt());
    }
}
