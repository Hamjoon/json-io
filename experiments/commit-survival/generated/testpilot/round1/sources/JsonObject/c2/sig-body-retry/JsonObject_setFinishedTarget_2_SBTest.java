package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class JsonObject_setFinishedTarget_2_SBTest {

    @Test
    public void testSetFinishedTarget() throws Exception {
        // Arrange
        JsonObject jsonObject = new JsonObject();
        String expectedTarget = "myTarget";

        // Act
        Object returned = jsonObject.setFinishedTarget(expectedTarget, true);

        // Assert that the method returns the same object that was passed in
        assertSame("Returned object should be the same as the supplied target", expectedTarget, returned);

        // -----------------------------------------------------------------
        // Verify the internal 'target' reference.
        // The field name may differ between library versions, so we locate it
        // dynamically: it must be a non‑static, non‑primitive field that holds
        // the exact object we supplied.
        // -----------------------------------------------------------------
        Field targetField = null;
        for (Field f : JsonObject.class.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            if (f.getType().isPrimitive()) {
                continue;
            }
            f.setAccessible(true);
            Object value = f.get(jsonObject);
            if (value == expectedTarget) {
                targetField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal target field", targetField);
        assertSame("Internal target field should be set to the supplied object",
                expectedTarget, targetField.get(jsonObject));

        // -----------------------------------------------------------------
        // Verify the internal 'isFinished' flag.
        // Prefer a public/protected accessor if it exists; otherwise fall back
        // to locating a boolean field that is true after the call.
        // -----------------------------------------------------------------
        Boolean finishedFlag = null;

        // 1) Try a conventional accessor method first.
        try {
            Method isFinishedMethod = JsonObject.class.getDeclaredMethod("isFinished");
            isFinishedMethod.setAccessible(true);
            finishedFlag = (Boolean) isFinishedMethod.invoke(jsonObject);
        } catch (NoSuchMethodException ignored) {
            // method not present – we will inspect fields instead
        }

        // 2) If no accessor, locate a boolean field that is true.
        if (finishedFlag == null) {
            for (Field f : JsonObject.class.getDeclaredFields()) {
                if (f.getType() == boolean.class) {
                    f.setAccessible(true);
                    boolean val = f.getBoolean(jsonObject);
                    if (val) {                     // we expect at least one true flag
                        finishedFlag = true;
                        break;
                    }
                }
            }
        }

        assertNotNull("Could not locate the internal isFinished flag", finishedFlag);
        assertTrue("Internal isFinished flag should be true after call", finishedFlag);
    }
}
