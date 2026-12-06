package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * SBUT (Single-Behavior Under Test) for {@link JsonIo#toJson(Object, WriteOptions)}.
 */
public class JsonIo_toJson_1_SBUTest {

    /** Simple POJO used for JSON serialization tests. */
    static class TestBean {
        public long id;
        public String name;

        TestBean(long id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    @Test
    public void testToJson() {
        // Arrange: create a bean with a long value and a string value.
        TestBean bean = new TestBean(1234567890123456789L, "Alice");

        // Configure WriteOptions to pretty‑print and to write longs as JSON strings.
        WriteOptions options = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .build();

        // Act: serialize the bean.
        String json = JsonIo.toJson(bean, options);

        // Assert: the output should be pretty‑printed (contains newlines and indentation).
        assertThat(json, Matchers.containsString("\n"));
        assertThat(json, Matchers.containsString("  \"id\""));

        // Assert: the long value must be quoted, i.e., written as a JSON string.
        assertThat(json, Matchers.containsString("\"id\" : \"1234567890123456789\""));

        // Assert: the regular string field must appear correctly.
        assertThat(json, Matchers.containsString("\"name\" : \"Alice\""));
    }
}
