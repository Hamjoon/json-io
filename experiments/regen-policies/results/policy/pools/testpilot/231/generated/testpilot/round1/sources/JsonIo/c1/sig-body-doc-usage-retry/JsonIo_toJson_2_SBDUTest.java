package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.hamcrest.CoreMatchers;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class JsonIo_toJson_2_SBDUTest {

    /** Simple POJO used for serialization */
    public static class Person {
        public String name;
        public int age;

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToJsonWritesAndClosesAccordingToOption() throws Exception {
        // Arrange – a simple object and a spy‑wrapped OutputStream
        Person person = new Person("Alice", 30);
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        OutputStream spyOut = spy(realOut);

        // WriteOptions: closeStream = true (default) and prettyPrint = true
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)
                .closeStream(true)
                .build();

        // Act – serialize to the spied OutputStream
        JsonIo.toJson(spyOut, person, options);

        // Assert – verify that write was invoked and the stream was closed
        // Capture the byte[] that was written
        ArgumentCaptor<byte[]> byteCaptor = ArgumentCaptor.forClass(byte[].class);
        verify(spyOut, atLeastOnce()).write(byteCaptor.capture());
        verify(spyOut, times(1)).close();

        // Reconstruct the JSON string from the captured bytes
        StringBuilder sb = new StringBuilder();
        for (byte[] chunk : byteCaptor.getAllValues()) {
            sb.append(new String(chunk, StandardCharsets.UTF_8));
        }
        String json = sb.toString();

        // The JSON should be pretty‑printed and contain the expected fields
        assertThat(json, CoreMatchers.containsString("\"name\""));
        assertThat(json, CoreMatchers.containsString("\"Alice\""));
        assertThat(json, CoreMatchers.containsString("\"age\""));
        assertThat(json, CoreMatchers.containsString("30"));
        // Pretty‑print adds newlines and indentation
        assertTrue("Expected pretty‑printed JSON to contain a newline", json.contains("\n"));
        assertTrue("Expected pretty‑printed JSON to contain indentation", json.contains("  "));
    }
}
