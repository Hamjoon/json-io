package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setId(long)}.
 */
public class JsonValue_setId_16_STest {

    @Test
    public void testSetId() throws Exception {
        // Arrange: create a concrete instance of the abstract JsonValue via an anonymous subclass
        JsonValue jsonValue = new JsonValue() {
            // No additional implementation needed for this test
        };

        // Use reflection to access the private/protected 'id' field
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);

        // Verify the default id is 0 (or whatever the default is)
        long defaultId = (long) idField.get(jsonValue);
        assertThat("Default id should be 0 before setId is called", defaultId, Matchers.is(0L));

        // Act: set a new id
        long expectedId = 123456789L;
        jsonValue.setId(expectedId);

        // Assert: the internal id field now holds the expected value
        long actualId = (long) idField.get(jsonValue);
        assertThat("Id should be updated by setId()", actualId, Matchers.is(expectedId));
    }
}
