package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonIo#toJson(Object, WriteOptions)}.
 */
public class JsonIo_toJson_1_SBUTest {

    /** Simple POJO used for serialization tests. */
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
        // Arrange – create a bean with a long value that we want emitted as a JSON string.
        TestBean bean = new TestBean(1, "test", 1234567890123456789L);

        // Build WriteOptions:
        //   * writeLongsAsStrings – forces the long to be quoted.
        //   * writeClassName(false) – suppresses the default @type metadata.
        //   * prettyPrint(true) – makes the output multi‑line so we can verify pretty‑printing.
        WriteOptions options = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .writeClassName(false)
                .prettyPrint(true)
                .build();

        // Act – serialize the bean.
        String json = JsonIo.toJson(bean, options);

        // Assert – the long value must be quoted.
        assertThat(json, Matchers.containsString("\"bigNumber\":\"1234567890123456789\""));

        // Assert – pretty‑print should introduce line breaks.
        assertThat(json, Matchers.containsString("\n"));

        // Assert – no class metadata should be present.
        assertFalse("Class metadata should be omitted", json.contains("@type"));
    }
}
