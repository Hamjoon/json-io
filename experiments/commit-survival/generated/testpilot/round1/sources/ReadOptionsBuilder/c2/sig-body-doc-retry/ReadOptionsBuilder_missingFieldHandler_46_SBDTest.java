package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonIo;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_missingFieldHandler_46_SBDTest {

    /** Simple POJO without the "extra" field */
    public static class Simple {
        public int a;
    }

    @Test
    public void testMissingFieldHandler() {
        // Capture the parameters passed to the handler
        final List<String> calledFieldNames = new ArrayList<>();
        final List<Object> calledValues = new ArrayList<>();
        final List<Object> calledTargets = new ArrayList<>();

        // Define a MissingFieldHandler that records its invocations
        JsonReader.MissingFieldHandler handler = (target, fieldName, value) -> {
            calledTargets.add(target);
            calledFieldNames.add(fieldName);
            calledValues.add(value);
        };

        // Build the read options with the custom handler
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .missingFieldHandler(handler);

        // JSON contains a known field "a" and an unknown field "extra"
        String json = "{\"a\":1,\"extra\":\"value\"}";

        // Perform deserialization using the correct builder method
        Simple result = (Simple) JsonIo.read(json, builder.build());

        // Verify the known field was populated correctly
        assertEquals(1, result.a);

        // Verify the handler was invoked exactly once for the unknown field
        assertEquals(1, calledFieldNames.size());
        assertEquals("extra", calledFieldNames.get(0));
        assertEquals("value", calledValues.get(0));
        assertSame(result, calledTargets.get(0));
    }
}
