package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toObjects_4_STest {

    // Simple POJO used for the round‑trip test
    public static class Sample {
        public int id;
        public String name;

        // No‑arg constructor required for JsonIo deserialization
        public Sample() {
        }

        public Sample(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Sample)) return false;
            Sample sample = (Sample) o;
            return id == sample.id && (name == null ? sample.name == null : name.equals(sample.name));
        }

        @Override
        public int hashCode() {
            int result = Integer.hashCode(id);
            result = 31 * result + (name != null ? name.hashCode() : 0);
            return result;
        }
    }

    @Test
    public void testToObjects() throws Exception {
        // Arrange – create a Sample instance and serialize it to JSON
        Sample original = new Sample(42, "Answer to everything");
        String json = JsonIo.toJson(original, WriteOptions.builder().build());

        // Convert the JSON string to an InputStream as required by the API
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Use default read options (no special configuration)
        ReadOptions readOptions = ReadOptions.builder().build();

        // Act – deserialize the JSON back into a Sample object
        Sample deserialized = JsonIo.toObjects(in, readOptions, Sample.class);

        // Assert – the deserialized object should be equal to the original
        assertEquals("Deserialized object does not match the original", original, deserialized);
    }
}
