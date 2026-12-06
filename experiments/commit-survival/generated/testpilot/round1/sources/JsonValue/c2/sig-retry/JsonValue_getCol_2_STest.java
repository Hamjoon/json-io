package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link JsonValue#getCol()}.
 *
 * The original test tried to instantiate {@code JsonValue} directly, but
 * {@code JsonValue} is abstract.  To test the concrete behaviour we create a
 * minimal concrete subclass that simply forwards the constructor arguments to
 * the superclass.  All abstract methods are given trivial implementations – they
 * are not relevant for the {@code getCol()} test.
 */
public class JsonValue_getCol_2_STest {

    /** Minimal concrete implementation of the abstract {@code JsonValue}. */
    private static class TestJsonValue extends JsonValue {
        public TestJsonValue(String value, int line, int col) {
            super(value, line, col);
        }

        // -----------------------------------------------------------------
        // The abstract methods of JsonValue are implemented with no‑op or
        // dummy behaviour because the test only cares about the line/column
        // handling provided by the base class.
        // -----------------------------------------------------------------
        @Override
        public Object getValue() {
            return null;
        }

        @Override
        public void setValue(Object value) {
            // no‑op for test purposes
        }
    }

    @Test
    public void testGetCol() {
        int line = 12;
        int col = 34;
        JsonValue jsonValue = new TestJsonValue("sample", line, col);
        assertEquals("Column should match the value passed to constructor", col, jsonValue.getCol());
    }
}
