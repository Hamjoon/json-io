package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class JsonIo_toJson_2_SBUTest {

    // Simple POJO used for JSON serialization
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
        // -------------------------------------------------
        // 1) Verify JSON content and that the stream is closed when closeStream=true
        // -------------------------------------------------
        Person p = new Person("John", 30);

        // Use a real ByteArrayOutputStream but spy on it to verify close()
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        OutputStream spyOut = Mockito.spy(realOut);

        WriteOptions optsClose = new WriteOptionsBuilder()
                .prettyPrint(true)   // make output readable
                .closeStream(true)   // request the stream to be closed
                .build();

        JsonIo.toJson(spyOut, p, optsClose);

        // Verify that close() was invoked exactly once
        Mockito.verify(spyOut, Mockito.times(1)).close();

        // Verify JSON content (pretty‑printed)
        String json = realOut.toString("UTF-8");
        assertThat(json, startsWith("{"));
        assertThat(json, endsWith("}"));
        // pretty‑print adds spaces around ':' and commas, check for those patterns
        assertThat(json, containsString("\"name\" : \"John\""));
        assertThat(json, containsString("\"age\" : 30"));

        // -------------------------------------------------
        // 2) Verify that the stream is NOT closed when closeStream=false
        // -------------------------------------------------
        ByteArrayOutputStream realOut2 = new ByteArrayOutputStream();
        OutputStream spyOut2 = Mockito.spy(realOut2);

        WriteOptions optsNoClose = new WriteOptionsBuilder()
                .prettyPrint(false) // compact output
                .closeStream(false) // do NOT close the stream
                .build();

        JsonIo.toJson(spyOut2, p, optsNoClose);

        // close() should never be called
        Mockito.verify(spyOut2, Mockito.never()).close();

        // Verify compact JSON content
        String json2 = realOut2.toString("UTF-8");
        // compact form has no spaces around ':' and no line breaks
        assertThat(json2, is("{\"name\":\"John\",\"age\":30}"));
    }
}
