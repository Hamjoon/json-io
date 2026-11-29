package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the JsonIo.toObjects(InputStream, ReadOptions, Class<T>) method.
 */
public class JsonIo_toObjects_9_SBTest {

    /** Simple POJO used for serialization / deserialization tests. */
    public static class SimpleBean {
        private String name;
        private int count;

        // No‑arg constructor required for JsonIo deserialization
        public SimpleBean() { }

        public SimpleBean(String name, int count) {
            this.name = name;
            this.count = count;
        }

        public String getName() {
            return name;
        }

        public int getCount() {
            return count;
        }

        // equals / hashCode for easy assertion (optional but helpful)
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof SimpleBean)) return false;
            SimpleBean that = (SimpleBean) o;
            return count == that.count && (name != null ? name.equals(that.name) : that.name == null);
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + count;
            return result;
        }
    }

    @Test
    public void testToObjects() throws Exception {
        // Arrange: create a bean and serialize it to JSON
        SimpleBean original = new SimpleBean("test-value", 123);
        String json = JsonIo.toJson(original, WriteOptions.builder().build());

        // Convert the JSON string to an InputStream
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Act: deserialize using the method under test
        SimpleBean deserialized = JsonIo.toObjects(in, new ReadOptions(), SimpleBean.class);

        // Assert: the deserialized object matches the original
        assertEquals("Deserialized bean should equal the original", original, deserialized);
        // Additional field‑level checks (helps if equals is not overridden)
        assertEquals(original.getName(), deserialized.getName());
        assertEquals(original.getCount(), deserialized.getCount());
    }
}
