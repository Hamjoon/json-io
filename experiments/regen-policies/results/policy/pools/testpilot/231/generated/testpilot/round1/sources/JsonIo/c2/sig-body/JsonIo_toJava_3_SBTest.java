package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.options.ReadOptions;
import com.cedarsoftware.io.util.JavaStringBuilder;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJava_3_SBTest {

    @Test
    public void testToJava() {
        // Simple JSON object
        String json = "{\"name\":\"John\",\"age\":30}";

        // Build default read options (the library provides a builder)
        ReadOptions readOptions = ReadOptions.builder().build();

        // Convert JSON to a JavaStringBuilder representation
        JavaStringBuilder jsb = JsonIo.toJava(json, readOptions);
        assertNotNull("JavaStringBuilder should not be null", jsb);

        // The resulting Java source should contain the expected map construction and values
        String javaSource = jsb.toString();

        // Basic sanity checks on the generated source
        assertThat(javaSource, containsString("java.util.LinkedHashMap"));
        assertThat(javaSource, containsString("put(\"name\", \"John\")"));
        assertThat(javaSource, containsString("put(\"age\", 30)"));
    }
}
