package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setReferenceId(Long)}.
 */
public class JsonValue_setReferenceId_5_SBTest {

    @Test
    public void testSetReferenceId() throws Exception {
        // Arrange – create a JsonValue instance (default constructor assumed)
        JsonValue jsonValue = new JsonValue();

        // Act – set a non‑null reference id
        Long expectedId = 123L;
        jsonValue.setReferenceId(expectedId);

        // Assert – the private field "refId" should now contain the expected value
        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);
        assertEquals("refId should be set to the supplied value", expectedId, refIdField.get(jsonValue));

        // Act – set a null reference id
        jsonValue.setReferenceId(null);

        // Assert – the private field should now be null
        assertNull("refId should be null after setting a null value", refIdField.get(jsonValue));
    }
}
