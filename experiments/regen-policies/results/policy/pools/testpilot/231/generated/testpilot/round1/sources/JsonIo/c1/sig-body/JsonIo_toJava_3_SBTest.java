package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JavaStringBuilder;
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
        // Arrange: a simple JSON document and default read options
        String json = "{\"name\":\"John\",\"age\":30}";
        ReadOptions options = ReadOptions.builder().build();

        // Act: convert the JSON to a JavaStringBuilder representation
        JavaStringBuilder sb = JsonIo.toJava(json, options);

        // Assert: the result is not null and contains expected Java source fragments
        assertNotNull("The returned JavaStringBuilder should not be null", sb);
        String javaSource = sb.toString();

        // The generated Java source should contain the class name and the field values
        assertThat("Generated source should contain the field name \"name\"",
                javaSource, Matchers.containsString("name"));
        assertThat("Generated source should contain the value \"John\"",
                javaSource, Matchers.containsString("John"));
        assertThat("Generated source should contain the field name \"age\"",
                javaSource, Matchers.containsString("age"));
        assertThat("Generated source should contain the value 30",
                javaSource, Matchers.containsString("30"));
    }
}
