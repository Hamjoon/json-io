package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonIo;
import com.cedarsoftware.util.io.ReadOptions;
import com.cedarsoftware.util.io.JavaStringBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code JsonIo.toJava(String, ReadOptions)} method.
 */
public class JsonIo_toJava_3_SBTest {

    @Test
    public void testToJava() {
        // Simple JSON object – the generated Java code should contain a map
        // and the key/value pairs from the JSON.
        String json = "{\"a\":1,\"b\":true,\"c\":\"text\"}";

        // Build default read options (no special configuration required for this test)
        ReadOptions readOptions = ReadOptions.builder().build();

        // Invoke the method under test
        JavaStringBuilder javaStringBuilder = JsonIo.toJava(json, readOptions);

        // Basic sanity checks
        assertNotNull("The returned JavaStringBuilder must not be null", javaStringBuilder);
        String javaCode = javaStringBuilder.toString();
        assertNotNull("The generated Java code must not be null", javaCode);
        assertFalse("The generated Java code must not be empty", javaCode.isEmpty());

        // Verify that the generated code contains the expected Java constructs
        // – a map implementation and the three key/value pairs.
        assertThat(javaCode, Matchers.containsString("java.util.LinkedHashMap"));
        assertThat(javaCode, Matchers.containsString("\"a\""));
        assertThat(javaCode, Matchers.containsString("1"));
        assertThat(javaCode, Matchers.containsString("\"b\""));
        assertThat(javaCode, Matchers.containsString("Boolean.TRUE"));
        assertThat(javaCode, Matchers.containsString("\"c\""));
        assertThat(javaCode, Matchers.containsString("\"text\""));
    }
}
