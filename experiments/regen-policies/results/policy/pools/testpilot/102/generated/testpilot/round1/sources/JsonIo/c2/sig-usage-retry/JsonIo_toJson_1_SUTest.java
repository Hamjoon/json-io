package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toJson_1_SUTest {

    // Simple POJO used for serialization testing
    public static class TestBean {
        public int id;
        public String name;
        public long bigNumber;

        public TestBean(int id, String name, long bigNumber) {
            this.id = id;
            this.name = name;
            this.bigNumber = bigNumber;
        }
    }

    @Test
    public void testToJson() {
        // Arrange: create a bean instance and configure WriteOptions to serialize longs as strings
        // and to suppress the automatic @type metadata that JsonIo adds by default.
        TestBean bean = new TestBean(1, "test", 123L);
        WriteOptions options = new WriteOptionsBuilder()
                                    .writeLongsAsStrings(true)   // force long values to be quoted
                                    .addClassMetadata(false)      // omit the "@type" field
                                    .build();

        // Act: serialize the bean to JSON using JsonIo.toJson(Object, WriteOptions)
        String json = JsonIo.toJson(bean, options);

        // Assert: the resulting JSON should contain the long value as a quoted string
        // and the other fields should be serialized normally, without any type metadata.
        String expected = "{\"id\":1,\"name\":\"test\",\"bigNumber\":\"123\"}";
        assertEquals("JSON output does not match expected format when writing longs as strings",
                     expected, json);
    }
}
