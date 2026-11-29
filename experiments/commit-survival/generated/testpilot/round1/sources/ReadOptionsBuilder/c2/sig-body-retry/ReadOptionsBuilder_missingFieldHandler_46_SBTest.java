package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests that {@link ReadOptionsBuilder#missingFieldHandler(JsonReader.MissingFieldHandler)}
 * correctly stores the handler and that the handler is invoked during deserialization
 * when the JSON contains a field that does not exist on the target class.
 */
public class ReadOptionsBuilder_missingFieldHandler_46_SBTest {

    /** Simple bean with a single field – any extra fields in JSON are “missing”. */
    public static class TestBean {
        public String existing;
    }

    @Test
    public void testMissingFieldHandler() {
        // Capture the parameters with which the handler is invoked
        final List<String> captured = new ArrayList<>();

        // Define a MissingFieldHandler that records the call
        JsonReader.MissingFieldHandler handler = new JsonReader.MissingFieldHandler() {
            @Override
            public void fieldMissing(Object target, String fieldName, Object value) {
                // Verify that the target object is the bean we are deserialising
                assertTrue("Target should be an instance of TestBean", target instanceof TestBean);
                captured.add(fieldName + "=" + value);
            }
        };

        // Build the ReadOptions with the custom handler
        ReadOptions options = new ReadOptionsBuilder()
                .missingFieldHandler(handler)
                .build();

        // JSON contains a known field ("existing") and an unknown field ("missing")
        String json = "{\"existing\":\"hello\",\"missing\":\"world\"}";

        // Perform deserialization using JsonReader with the supplied options
        JsonReader jsonReader = new JsonReader(options);
        TestBean bean = jsonReader.read(json, TestBean.class);

        // Verify that the known field was populated
        assertEquals("hello", bean.existing);

        // Verify that the handler was called exactly once with the missing field
        assertEquals("Handler should be invoked once", 1, captured.size());
        assertEquals("missing=world", captured.get(0));
    }
}
