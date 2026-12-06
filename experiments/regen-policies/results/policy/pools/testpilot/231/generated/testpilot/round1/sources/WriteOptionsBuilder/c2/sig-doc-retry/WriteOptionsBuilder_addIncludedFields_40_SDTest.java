package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_40_SDTest {

    // Simple bean used for serialization tests
    public static class TestBean {
        public int a = 42;
        public String b = "hidden";
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // Arrange: create a bean instance
        TestBean bean = new TestBean();

        // Act: configure WriteOptionsBuilder to include only field "a" for TestBean
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        List<String> included = Collections.singletonList("a");
        builder.addIncludedFields(TestBean.class, included);
        WriteOptions options = builder.build();

        // Serialize the bean using the configured options
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out, options);
        writer.write(bean);
        String json = out.toString(StandardCharsets.UTF_8.name());

        // Assert: JSON contains the included field and does NOT contain the excluded field
        assertTrue("JSON should contain field \"a\"", json.contains("\"a\":"));
        assertFalse("JSON should NOT contain field \"b\"", json.contains("\"b\":"));
    }
}
