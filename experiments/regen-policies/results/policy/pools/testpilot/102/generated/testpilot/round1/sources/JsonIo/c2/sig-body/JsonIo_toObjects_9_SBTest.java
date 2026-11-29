package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

public class JsonIo_toObjects_9_SBTest {

    // Simple POJO used for the round‑trip test
    public static class Sample {
        public int id;
        public String name;

        // No‑arg constructor required for deserialization
        public Sample() { }

        public Sample(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    @Test
    public void testToObjects() throws Exception {
        // Arrange – create a sample object and serialize it to JSON
        Sample original = new Sample(42, "Answer to everything");
        String json = JsonIo.write(original);                     // default WriteOptions
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Act – deserialize using the overload that takes an InputStream, ReadOptions and a root type
        ReadOptions readOptions = ReadOptions.builder().build(); // default read options
        Sample deserialized = JsonIo.toObjects(in, readOptions, Sample.class);

        // Assert – the deserialized object must be equal to the original
        assertEquals("Id should be preserved after round‑trip", original.id, deserialized.id);
        assertEquals("Name should be preserved after round‑trip", original.name, deserialized.name);
    }
}
