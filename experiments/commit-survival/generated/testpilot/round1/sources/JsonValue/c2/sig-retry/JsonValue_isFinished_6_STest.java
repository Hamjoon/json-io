package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the {@link JsonValue#isFinished()} method.
 *
 * The implementation of {@code JsonValue} stores its finished state in a private
 * boolean field (named {@code finished} in the current library version).  This
 * test creates a concrete {@link JsonObject} instance (which extends {@code JsonValue}),
 * manipulates the private field and verifies that {@code isFinished()} reflects
 * the underlying state.
 */
public class JsonValue_isFinished_6_STest {

    @Test
    public void testIsFinished() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a concrete JsonValue instance.  JsonObject is a concrete
        //    subclass with a public no‑arg constructor, so we can instantiate it
        //    via reflection and treat it as a JsonValue.
        // --------------------------------------------------------------------
        Constructor<JsonObject> ctor = JsonObject.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        JsonValue jsonValue = ctor.newInstance();

        // --------------------------------------------------------------------
        // 2. Locate the private boolean field that holds the finished flag.
        //    In the current version of json‑io the field is named "finished".
        // --------------------------------------------------------------------
        Field finishedField = JsonValue.class.getDeclaredField("finished");
        finishedField.setAccessible(true);

        // --------------------------------------------------------------------
        // 3. Verify the default state (should be false).
        // --------------------------------------------------------------------
        finishedField.setBoolean(jsonValue, false);
        assertFalse("JsonValue should report not finished by default", jsonValue.isFinished());

        // --------------------------------------------------------------------
        // 4. Set the flag to true and verify that isFinished() now returns true.
        // --------------------------------------------------------------------
        finishedField.setBoolean(jsonValue, true);
        assertTrue("JsonValue should report finished after the flag is set", jsonValue.isFinished());
    }
}
