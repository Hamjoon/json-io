package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests that {@link ReadOptionsBuilder#missingFieldHandler(JsonReader.MissingFieldHandler)}
 * correctly registers a handler that is invoked when the JSON contains a field that does not
 * exist on the target object.
 */
public class ReadOptionsBuilder_missingFieldHandler_46_SDTest {

    /** Simple POJO used for deserialization. */
    public static class Person {
        public String name;
    }

    @Test
    public void testMissingFieldHandler() {
        // JSON contains a known field ("name") and an unknown field ("age").
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Capture data from the handler to verify it was called correctly.
        final boolean[] called = {false};
        final Object[] capturedTarget = new Object[1];
        final String[] capturedField = new String[1];
        final Object[] capturedValue = new Object[1];

        JsonReader.MissingFieldHandler handler = (target, fieldName, value) -> {
            called[0] = true;
            capturedTarget[0] = target;
            capturedField[0] = fieldName;
            capturedValue[0] = value;
        };

        // Build the ReadOptions with the custom handler.
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .missingFieldHandler(handler);

        // The builder creates a ReadOptions instance via build().
        ReadOptions options = builder.build();

        // Perform the read.
        JsonReader reader = new JsonReader(json, options);
        Person person = reader.readObject(Person.class);

        // Verify normal deserialization succeeded.
        assertEquals("Alice", person.name);

        // Verify the handler was invoked exactly once with the expected arguments.
        assertTrue("MissingFieldHandler should have been called", called[0]);
        assertSame("Handler should receive the deserialized target object", person, capturedTarget[0]);
        assertEquals("Handler should receive the unknown field name", "age", capturedField[0]);

        // JsonReader represents numbers as Long by default; accept any Number.
        assertThat("Handler should receive the field value as a Number",
                capturedValue[0], Matchers.instanceOf(Number.class));
        assertEquals("Handler should receive the correct numeric value",
                30L, ((Number) capturedValue[0]).longValue());
    }
}
