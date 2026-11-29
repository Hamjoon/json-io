package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_setFinished_7_SBTest {

    @Test
    public void testSetFinished() throws Exception {
        // Arrange: create a concrete JsonValue instance (JsonString is a concrete subclass)
        JsonValue jsonValue = new JsonString("dummy");

        // Use reflection to access the private 'isFinished' field
        Field finishedField = JsonValue.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);

        // Assert the initial state is false (or default)
        assertFalse("isFinished should be false before setFinished()", (Boolean) finishedField.get(jsonValue));

        // Act: invoke setFinished()
        jsonValue.setFinished();

        // Assert the state is now true
        assertTrue("isFinished should be true after setFinished()", (Boolean) finishedField.get(jsonValue));
    }
}
