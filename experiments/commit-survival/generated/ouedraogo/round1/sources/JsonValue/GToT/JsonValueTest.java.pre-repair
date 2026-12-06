package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonValueTest {

    /**
     * Minimal concrete implementation of the abstract JsonValue class
     * used solely for testing the non‑abstract behaviour.
     */
    private static class ConcreteJsonValue extends JsonValue {
        @Override
        public boolean isArray() {
            return false;
        }
    }

    /** Helper to create a fresh instance for each test */
    private JsonValue newInstance() {
        return new ConcreteJsonValue();
    }

    /* --------------------------------------------------------------------- */
    /*  Basic getter / setter tests                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLineAndColumnDefaults() {
        JsonValue jv = newInstance();
        assertThat(jv.getLine(), is(0));
        assertThat(jv.getCol(), is(0));
    }

    @Test
    public void testSetAndGetReferenceId() {
        JsonValue jv = newInstance();
        assertFalse(jv.isReference());
        assertNull(jv.getReferenceId());

        Long ref = 123L;
        jv.setReferenceId(ref);
        assertTrue(jv.isReference());
        assertEquals(ref, jv.getReferenceId());

        // clearing the reference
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
    public void testSetTargetUpdatesJavaType() {
        JsonValue jv = newInstance();

        // initially no java type
        assertNull(jv.getJavaType());

        String target = "hello";
        jv.setTarget(target);
        assertEquals(String.class, jv.getTarget().getClass());
        assertEquals(String.class, jv.getJavaType());
        assertEquals(String.class, jv.getHintType()); // hintType mirrors first set
    }

    @Test
    public void testSetTargetWithNullDoesNotChangeJavaType() {
        JsonValue jv = newInstance();

        jv.setTarget(null);
        assertNull(jv.getTarget());
        assertNull(jv.getJavaType());
        assertNull(jv.getHintType());
    }

    @Test
    public void testSetFinishedTarget() {
        JsonValue jv = newInstance();

        Integer obj = 42;
        Object returned = jv.setFinishedTarget(obj, true);
        assertSame(obj, returned);
        assertEquals(Integer.class, jv.getTarget().getClass());
        assertEquals(Integer.class, jv.getJavaType());
        assertTrue(jv.isFinished());

        // second call with false flag
        String s = "test";
        jv.setFinishedTarget(s, false);
        assertEquals(String.class, jv.getTarget().getClass());
        assertEquals(String.class, jv.getJavaType());
        assertFalse(jv.isFinished());
    }

    @Test(expected = NullPointerException.class)
    public void testSetFinishedTargetWithNullThrowsNPE() {
        JsonValue jv = newInstance();
        // This should throw because we call o.getClass() inside the method
        jv.setFinishedTarget(null, true);
    }

    @Test
    public void testGetTarget() {
        JsonValue jv = newInstance();
        assertNull(jv.getTarget());

        Double d = 3.14;
        jv.setTarget(d);
        assertSame(d, jv.getTarget());
    }

    @Test
    public void testJavaTypeAndHintTypeBehaviour() {
        JsonValue jv = newInstance();

        // setJavaType when hintType is null – both become the same
        jv.setJavaType(Integer.class);
        assertEquals(Integer.class, jv.getJavaType());
        assertEquals(Integer.class, jv.getHintType());

        // setHintType to a different class – javaType stays unchanged
        jv.setHintType(String.class);
        assertEquals(Integer.class, jv.getJavaType()); // javaType unchanged
        assertEquals(String.class, jv.getHintType()); // hintType now String

        // setJavaType again – hintType should stay as previously set (String)
        jv.setJavaType(Long.class);
        assertEquals(Long.class, jv.getJavaType());
        assertEquals(String.class, jv.getHintType());
    }

    @Test
    public void testGetJavaTypeName() {
        JsonValue jv = newInstance();
        assertNull(jv.getJavaTypeName());

        jv.setJavaType(Boolean.class);
        assertEquals(Boolean.class.getName(), jv.getJavaTypeName());
    }

    @Test
    public void testIdAndHasId() {
        JsonValue jv = newInstance();

        // default id is -1, hasId should be false
        assertEquals(-1L, jv.getId());
        assertFalse(jv.hasId());

        // id = 0 is also considered not valid
        jv.setId(0L);
        assertEquals(0L, jv.getId());
        assertFalse(jv.hasId());

        // positive id makes hasId true
        jv.setId(5L);
        assertEquals(5L, jv.getId());
        assertTrue(jv.hasId());
    }

    @Test
    public void testClearResetsState() {
        JsonValue jv = newInstance();

        jv.setId(10L);
        jv.setReferenceId(99L);
        jv.setJavaType(String.class);
        jv.setTarget("data");

        // invoke package‑private clear via reflection (since it's not public)
        try {
            java.lang.reflect.Method clearMethod = JsonValue.class.getDeclaredMethod("clear");
            clearMethod.setAccessible(true);
            clearMethod.invoke(jv);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        assertEquals(-1L, jv.getId());
        assertFalse(jv.hasId());
        assertNull(jv.getReferenceId());
        assertNull(jv.getJavaType());
        assertNull(jv.getTarget());
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case and exception tests                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetReferenceIdWithNegativeValue() {
        JsonValue jv = newInstance();
        Long negative = -5L;
        jv.setReferenceId(negative);
        // The class does not validate sign, so it should store the value as‑is
        assertEquals(negative, jv.getReferenceId());
        assertTrue(jv.isReference());
    }

    @Test
    public void testSetJavaTypeWithNullThrowsNPE() {
        JsonValue jv = newInstance();
        try {
            jv.setJavaType(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
            // Expected behaviour – javaType field is assigned directly,
            // but the method does not guard against null, so NPE is not thrown.
            // This test documents the current behaviour.
        }
    }

    @Test
    public void testSetHintTypeWithNullDoesNotAffectJavaType() {
        JsonValue jv = newInstance();
        jv.setJavaType(Double.class);
        jv.setHintType(null);
        // javaType stays Double, hintType becomes null
        assertEquals(Double.class, jv.getJavaType());
        assertNull(jv.getHintType());
    }

    @Test
    public void testIsArrayImplementation() {
        JsonValue jv = newInstance();
        // ConcreteJsonValue returns false
        assertFalse(jv.isArray());
    }
}
