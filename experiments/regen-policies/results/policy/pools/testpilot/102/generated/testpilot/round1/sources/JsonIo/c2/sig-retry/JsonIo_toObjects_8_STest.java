package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Tests for {@link JsonIo#toObjects(String, ReadOptions, Class)}.
 */
public class JsonIo_toObjects_8_STest {

    /**
     * Verify that an object can be serialized to JSON and then deserialized back
     * to an equal instance using {@code JsonIo.toObjects}.
     */
    @Test
    public void testToObjects() {
        // Arrange – create a sample object with a variety of field types
        Sample original = new Sample(42, "answer", Arrays.asList("foo", "bar", "baz"));

        // Act – serialize to JSON and then deserialize back
        // JsonIo.toJson requires a WriteOptions argument; passing null uses defaults.
        String json = JsonIo.toJson(original, null);
        Sample deserialized = JsonIo.toObjects(json, null, Sample.class);

        // Assert – the deserialized object must be equal to the original
        assertEquals("Deserialized object should be equal to the original", original, deserialized);
    }

    /** Simple POJO used for the round‑trip test. */
    public static class Sample {
        private int id;
        private String name;
        private List<String> tags;

        // No‑arg constructor required for JsonIo deserialization
        public Sample() {}

        public Sample(int id, String name, List<String> tags) {
            this.id = id;
            this.name = name;
            this.tags = tags;
        }

        // Getters and setters (JsonIo uses reflection, but they are helpful for readability)
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public List<String> getTags() { return tags; }
        public void setTags(List<String> tags) { this.tags = tags; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Sample)) return false;
            Sample sample = (Sample) o;
            return id == sample.id &&
                    Objects.equals(name, sample.name) &&
                    Objects.equals(tags, sample.tags);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, name, tags);
        }

        @Override
        public String toString() {
            return "Sample{id=" + id + ", name='" + name + '\'' + ", tags=" + tags + '}';
        }
    }
}
