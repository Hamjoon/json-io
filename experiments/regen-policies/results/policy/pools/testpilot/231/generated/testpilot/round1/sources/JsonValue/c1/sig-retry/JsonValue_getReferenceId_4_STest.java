package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#getReferenceId()}.
 */
public class JsonValue_getReferenceId_4_STest {

    @Test
    public void testGetReferenceId() throws Exception {
        // --------------------------------------------------------------------
        // 1. Use a concrete subclass of JsonValue (JsonObject) because JsonValue
        //    itself is abstract and cannot be instantiated directly.
        // --------------------------------------------------------------------
        JsonValue jsonValue = new JsonObject();   // JsonObject extends JsonValue

        // --------------------------------------------------------------------
        // 2. Verify the default state – reference id should be null.
        // --------------------------------------------------------------------
        assertThat("Reference id should be null for a freshly created JsonValue",
                jsonValue.getReferenceId(), Matchers.nullValue());

        // --------------------------------------------------------------------
        // 3. Use reflection to set the private 'referenceId' field to a known value.
        // --------------------------------------------------------------------
        Field refIdField = JsonValue.class.getDeclaredField("referenceId");
        refIdField.setAccessible(true);
        Long expectedId = 123L;
        refIdField.set(jsonValue, expectedId);

        // --------------------------------------------------------------------
        // 4. Verify that getReferenceId() now returns the value we injected.
        // --------------------------------------------------------------------
        assertThat("Reference id should reflect the value set via reflection",
                jsonValue.getReferenceId(), Matchers.is(expectedId));
    }
}
