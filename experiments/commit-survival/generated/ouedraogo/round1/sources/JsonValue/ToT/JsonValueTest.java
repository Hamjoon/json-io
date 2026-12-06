package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValueTest {

    /** Simple concrete implementation of the abstract JsonValue for testing purposes. */
    private static class SimpleJsonValue extends JsonValue {
        @Override
        public boolean isArray() {
            return false;
        }
    }

    /** Another concrete implementation that reports itself as an array. */
    private static class ArrayJsonValue extends JsonValue {
        @Override
        public boolean isArray() {
            return true;
        }
    }

    /** Helper to create a fresh instance for each test. */
    private JsonValue newInstance() {
        return new SimpleJsonValue();
    }

    @Test
    public void testLineAndColumnAccessors() {
        JsonValue jv = newInstance();
        // protected fields are accessible because test is in the same package
        jv.line = 7;
        jv.col = 13;
        assertEquals(7, jv.getLine());
        assertEquals(13, jv.getCol());
    }

    @Test
    public void testReferenceIdHandling() {
        JsonValue jv = newInstance();

        // initially no reference
        assertFalse(jv.isReference());
        assertNull(jv.getReferenceId());

        // set a reference id
        jv.setReferenceId(42L);
        assertTrue(jv.isReference());
        assertEquals(Long.valueOf(42L), jv.getReferenceId());

        // reset to null reference
        jv.setReferenceId(null);
        assertFalse(jv.isReference());
        assertNull(jv.getReferenceId());
    }

    @Test
    public void testFinishedFlag() {
        JsonValue jv = newInstance();
        assertFalse(jv.isFinished());

        jv.setFinished();
        assertTrue(jv.isFinished());
    }

    @Test
    public void testSetTargetUpdatesJavaTypeAndTarget() {
        JsonValue jv = newInstance();

        // set a non‑null target
        String text = "hello";
        jv.setTarget(text);
        assertSame(text, jv.getTarget());
        assertEquals(String.class, jv.getJavaType());
        assertEquals("java.lang.String", jv.getJavaTypeName());

        // set a null target – javaType should stay unchanged
        jv.setTarget(null);
        assertNull(jv.getTarget());
        assertEquals(String.class, jv.getJavaType());
    }

    @Test
    public void testSetFinishedTarget() {
        JsonValue jv = newInstance();

        Integer value = Integer.valueOf(99);
        Object returned = jv.setFinishedTarget(value, true);

        assertSame(value, returned);
        assertSame(value, jv.getTarget());
        assertEquals(Integer.class, jv.getJavaType());
        assertTrue(jv.isFinished());
    }

    @Test
    public void testJavaTypeAndHintTypeLogic() {
        JsonValue jv = newInstance();

        // set hint first – hint should stay after java type is set
        jv.setHintType(Double.class);
        assertEquals(Double.class, jv.hintType);
        assertNull(jv.javaType);

        jv.setJavaType(Float.class);
        assertEquals(Float.class, jv.javaType);
        assertEquals(Double.class, jv.hintType);
        assertEquals(Float.class, jv.getJavaType());
        assertEquals("java.lang.Float", jv.getJavaTypeName());

        // when hint is null, setJavaType also sets hint
        JsonValue jv2 = newInstance();
        jv2.setJavaType(Long.class);
        assertEquals(Long.class, jv2.javaType);
        assertEquals(Long.class, jv2.hintType);
    }

    @Test
    public void testGetJavaTypeNameWhenNoType() {
        JsonValue jv = newInstance();
        assertNull(jv.getJavaTypeName());
    }

    @Test
    public void testIdAndHasIdLogic() {
        JsonValue jv = newInstance();

        // default id is -1 → not a valid id
        assertEquals(-1L, jv.getId());
        assertFalse(jv.hasId());

        // id = 0 is also not considered valid
        jv.setId(0L);
        assertEquals(0L, jv.getId());
        assertFalse(jv.hasId());

        // any positive id is valid
        jv.setId(123L);
        assertEquals(123L, jv.getId());
        assertTrue(jv.hasId());
    }

    @Test
    public void testClearResetsState() {
        JsonValue jv = newInstance();

        jv.setId(10L);
        jv.setTarget("temp");
        jv.setReferenceId(5L);

        // verify state is set
        assertEquals(10L, jv.getId());
        assertEquals("temp", jv.getTarget());
        assertEquals(Long.valueOf(5L), jv.getReferenceId());

        // clear should reset id, javaType and refId
        jv.clear();

        assertEquals(-1L, jv.getId());
        assertNull(jv.javaType);
        assertNull(jv.refId);
    }

    @Test
    public void testIsArrayImplementations() {
        JsonValue arrayJv = new ArrayJsonValue();
        JsonValue nonArrayJv = new SimpleJsonValue();

        assertTrue(arrayJv.isArray());
        assertFalse(nonArrayJv.isArray());
    }
}
