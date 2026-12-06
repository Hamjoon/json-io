package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_setFinishedTarget_9_SBTest {

    @Test
    public void testSetFinishedTarget() throws Exception {
        // Concrete subclass that records the argument passed to setTarget
        class TestJsonValue extends JsonValue {
            private Object capturedArg;

            @Override
            public Object setTarget(Object o) {
                this.capturedArg = o;
                // Return a sentinel value so the test can verify the result of setFinishedTarget
                return "sentinel-return";
            }

            @Override
            public boolean isArray() {
                // The abstract method required by JsonValue – not relevant for this test
                return false;
            }

            Object getCapturedArg() {
                return capturedArg;
            }
        }

        TestJsonValue jsonValue = new TestJsonValue();

        // Call the method under test
        Object result = jsonValue.setFinishedTarget("myTargetObject", true);

        // Verify that the returned value is the one produced by our overridden setTarget
        assertEquals("sentinel-return", result);

        // Verify that setTarget received the correct argument
        assertEquals("myTargetObject", jsonValue.getCapturedArg());

        // Verify that the internal isFinished flag was set to true
        Field isFinishedField = JsonValue.class.getDeclaredField("isFinished");
        isFinishedField.setAccessible(true);
        assertTrue((Boolean) isFinishedField.get(jsonValue));
    }
}
