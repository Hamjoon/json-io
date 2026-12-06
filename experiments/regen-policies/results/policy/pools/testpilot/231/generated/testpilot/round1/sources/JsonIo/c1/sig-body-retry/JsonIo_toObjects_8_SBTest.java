package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toObjects_8_SBTest {

    // Simple POJO used for the round‑trip test
    public static class Sample {
        public int id;
        public String name;

        // No‑arg constructor required for JsonIo deserialization
        public Sample() {}

        public Sample(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Sample)) return false;
            Sample other = (Sample) o;
            return id == other.id && ((name == null && other.name == null) || (name != null && name.equals(other.name)));
        }

        @Override
        public int hashCode() {
            int result = Integer.hashCode(id);
            result = 31 * result + (name != null ? name.hashCode() : 0);
            return result;
        }
    }

    @Test
    public void testToObjects() {
        // Arrange – create a POJO and serialize it to JSON
        Sample original = new Sample(42, "Cedar");
        String json = JsonIo.toJson(original, WriteOptions.DEFAULT);

        // Act – deserialize using the toObjects overload that takes a ReadOptions and a Class<T>
        ReadOptions readOptions = new ReadOptions();   // default options
        Sample deserialized = JsonIo.toObjects(json, readOptions, Sample.class);

        // Assert – the deserialized object should be equal to the original
        assertEquals("Deserialized object should match the original", original, deserialized);
        // Additional field‑by‑field checks to guard against accidental equals implementation changes
        assertEquals(original.id, deserialized.id);
        assertEquals(original.name, deserialized.name);
    }
}
