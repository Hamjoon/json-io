package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_isFinished_6_SBTest {

    @Test
    public void testIsFinished() throws Exception {
        // Use a concrete subclass of JsonValue (JsonObject) for instantiation
        JsonValue jsonValue = new JsonObject();

        // By default the internal flag should be false
        assertFalse("isFinished() should return false by default", jsonValue.isFinished());

        // Use reflection to manipulate the private 'isFinished' field
        Field finishedField = JsonValue.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);

        // Set the flag to true and verify the getter reflects the change
        finishedField.setBoolean(jsonValue, true);
        assertTrue("isFinished() should return true after field is set to true", jsonValue.isFinished());

        // Set the flag back to false and verify again
        finishedField.setBoolean(jsonValue, false);
        assertFalse("isFinished() should return false after field is set back to false", jsonValue.isFinished());
    }
}
