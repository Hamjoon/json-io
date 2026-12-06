package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests the {@link JsonValue#getId()} method.
 */
public class JsonValue_getId_15_SBTest {

    @Test
    public void testGetId() throws Exception {
        // Create an instance of JsonValue using reflection (covers cases where the constructor is not public)
        JsonValue jsonValue = JsonValue.class.getDeclaredConstructor().newInstance();

        // Set the private 'id' field to a known value
        long expectedId = 123456789L;
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.setLong(jsonValue, expectedId);

        // Verify that getId() returns the value we set
        assertThat("JsonValue#getId() should return the value stored in the private 'id' field",
                jsonValue.getId(), Matchers.is(expectedId));
    }
}
