package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class JsonIo_toObjects_9_STest {

    // Simple POJO used for the round‑trip test
    public static class Sample {
        public int id;
        public String name;
        public List<String> tags;

        // No‑arg constructor required for deserialization
        public Sample() {}

        public Sample(int id, String name, List<String> tags) {
            this.id = id;
            this.name = name;
            this.tags = tags;
        }
    }

    @Test
    public void testToObjects() throws Exception {
        // Arrange – create a Sample instance and serialize it to JSON
        Sample original = new Sample(42, "TestName", Arrays.asList("alpha", "beta", "gamma"));
        String json = JsonIo.toJson(original, WriteOptions.defaultWriteOptions());

        // Act – deserialize the JSON back into a Sample instance using toObjects(...)
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        ReadOptions readOptions = new ReadOptions();   // default options
        Sample result = JsonIo.toObjects(in, readOptions, Sample.class);

        // Assert – verify that the deserialized object matches the original
        assertNotNull("Resulting object should not be null", result);
        assertEquals("Field 'id' should be equal", original.id, result.id);
        assertEquals("Field 'name' should be equal", original.name, result.name);
        assertEquals("Field 'tags' should be equal", original.tags, result.tags);
    }
}
