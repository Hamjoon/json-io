package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link JsonValue#isFinished()} method.
 */
public class JsonValue_isFinished_6_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue}
     * class used only for the purpose of this test.
     */
    private static class TestJsonValue extends JsonValue {
        private Object value;

        public TestJsonValue() {
            super();               // invoke the protected constructor of JsonValue
        }

        @Override
        public Object getValue() {
            return value;
        }

        @Override
        public void setValue(Object value) {
            this.value = value;
        }
    }

    @Test
    public void testIsFinished() throws Exception {
        // Create an instance of the concrete test subclass.
        JsonValue jsonValue = new TestJsonValue();

        // Access the private boolean field that backs the isFinished() method.
        Field finishedField = JsonValue.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);

        // Verify that when the field is true, isFinished() returns true.
        finishedField.setBoolean(jsonValue, true);
        assertTrue("isFinished() should return true when the internal flag is true",
                jsonValue.isFinished());

        // Verify that when the field is false, isFinished() returns false.
        finishedField.setBoolean(jsonValue, false);
        assertFalse("isFinished() should return false when the internal flag is false",
                jsonValue.isFinished());
    }
}
