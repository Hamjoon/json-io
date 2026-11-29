package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JavaStringBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonIo#toJava(String, ReadOptions)}.
 */
public class JsonIo_toJava_3_SBTest {

    @Test
    public void testToJava() {
        // Simple JSON object – we only need to verify that the conversion succeeds
        // and that the generated Java source contains the expected field names and values.
        String json = "{\"name\":\"John\",\"age\":30}";

        // Use default read options – the constructor creates a sensible default instance.
        ReadOptions options = new ReadOptions();

        // Call the method under test.
        JavaStringBuilder jsb = JsonIo.toJava(json, options);

        // Basic sanity checks.
        assertNotNull("Resulting JavaStringBuilder must not be null", jsb);
        String javaSource = jsb.toString();
        assertNotNull("Generated Java source must not be null", javaSource);
        assertFalse("Generated Java source must not be empty", javaSource.isEmpty());

        // Verify that the generated source contains the JSON field names and values.
        // We do not assert the exact formatting because it may change between library versions.
        assertThat(javaSource, Matchers.containsString("\"name\""));
        assertThat(javaSource, Matchers.containsString("\"John\""));
        assertThat(javaSource, Matchers.containsString("\"age\""));
        assertThat(javaSource, Matchers.containsString("30"));
    }
}
