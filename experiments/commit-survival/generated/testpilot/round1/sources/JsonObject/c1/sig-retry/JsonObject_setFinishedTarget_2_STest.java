package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonObject_setFinishedTarget_2_STest {

    @Test
    public void testSetFinishedTarget() throws Exception {
        // Create a fresh JsonObject instance.
        JsonObject jo = new JsonObject();

        // -----------------------------------------------------------------
        // Access the private fields that store the target and the finished flag.
        // -----------------------------------------------------------------
        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);

        // The finished flag may be named either "finished" or "isFinished" in different versions.
        Field finishedField;
        try {
            finishedField = JsonObject.class.getDeclaredField("finished");
        } catch (NoSuchFieldException e) {
            finishedField = JsonObject.class.getDeclaredField("isFinished");
        }
        finishedField.setAccessible(true);

        // Capture the initial (pre‑set) target value – it may be a sentinel object, not null.
        Object initialTarget = targetField.get(jo);

        // -----------------------------------------------------------------
        // First invocation – no previous meaningful target, flag set to true.
        // -----------------------------------------------------------------
        Object first = new Object();
        Object ret1 = jo.setFinishedTarget(first, true);
        // The method returns the *previous* target, which is whatever the constructor set.
        assertSame("First call should return the previous target (initial sentinel)", initialTarget, ret1);
        assertSame("Target should be set to the first object", first, targetField.get(jo));
        assertTrue("Finished flag should be true after the first call", finishedField.getBoolean(jo));

        // -----------------------------------------------------------------
        // Second invocation – previous target returned, flag set to false.
        // -----------------------------------------------------------------
        Object second = new Object();
        Object previousTarget = targetField.get(jo); // this should be 'first'
        Object ret2 = jo.setFinishedTarget(second, false);
        assertSame("Second call should return the previous target (first)", previousTarget, ret2);
        assertSame("Target should now be the second object", second, targetField.get(jo));
        assertFalse("Finished flag should be false after the second call", finishedField.getBoolean(jo));
    }
}
