package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_setTarget_8_STest {

    @Test
    public void testSetTarget() throws Exception {
        // Create a fresh JsonValue instance
        JsonValue jsonValue = new JsonValue();

        // First assignment – expect the previous target to be null
        Object firstTarget = "first";
        Object previous = jsonValue.setTarget(firstTarget);
        assertNull("The first call to setTarget should return null (no previous target).", previous);

        // Second assignment – expect the previous target to be the first object
        Object secondTarget = "second";
        Object previous2 = jsonValue.setTarget(secondTarget);
        assertSame("The second call to setTarget should return the first target.", firstTarget, previous2);

        // Verify the internal 'target' field now holds the second object
        Field targetField = JsonValue.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Object currentTarget = targetField.get(jsonValue);
        assertSame("Internal target field should now contain the second target.", secondTarget, currentTarget);

        // Setting the target to null – expect the previous target to be the second object
        Object previous3 = jsonValue.setTarget(null);
        assertSame("Setting target to null should return the previous (second) target.", secondTarget, previous3);

        // Verify the internal field is now null
        Object afterNull = targetField.get(jsonValue);
        assertNull("Internal target field should be null after setting null.", afterNull);
    }
}
