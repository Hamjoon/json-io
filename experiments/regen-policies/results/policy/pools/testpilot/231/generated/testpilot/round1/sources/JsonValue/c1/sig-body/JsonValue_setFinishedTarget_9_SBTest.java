package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class JsonValue_setFinishedTarget_9_SBTest {

    @Test
    public void testSetFinishedTarget() throws Exception {
        // Create a concrete subclass that overrides setTarget so we can observe its behavior
        class TestJsonValue extends JsonValue {
            Object capturedArg;
            @Override
            protected Object setTarget(Object o) {
                this.capturedArg = o;
                // return a sentinel value so we can verify the return of setFinishedTarget
                return "sentinel-return";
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
