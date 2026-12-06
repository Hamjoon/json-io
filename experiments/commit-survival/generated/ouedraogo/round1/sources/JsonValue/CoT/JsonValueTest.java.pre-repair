package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonValueTest {

    /**
     * Minimal concrete implementation of the abstract JsonValue class for testing purposes.
     */
    private static class TestJsonValue extends JsonValue {
        @Override
        public boolean isArray() {
            return false;
        }
    }

    /** Helper method to create a fresh instance for each test. */
    private JsonValue newInstance() {
        return new TestJsonValue();
    }

    /* -------------------------------------------------------------
     *  1.  Public getters / setters and basic state manipulation
     * ------------------------------------------------------------- */

    @Test
    public void testLineAndColAccessors() {
        JsonValue jv = newInstance();
        // use reflection to set protected fields (allowed for test purposes)
        try {
            java.lang.reflect.Field lineField = JsonValue.class.getDeclaredField("line");
            lineField.setAccessible(true);
            lineField.setInt(jv, 42);
            java.lang.reflect.Field colField = JsonValue.class.getDeclaredField("col");
            colField.setAccessible(true);
            colField.setInt(jv, 7);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
        assertEquals(42, jv.getLine());
        assertEquals(7, jv.getCol());
    }

    @Test
    public void testReferenceHandling() {
        JsonValue jv = newInstance();

        // initially not a reference
        assertFalse(jv.isReference());
        assertNull(jv.getReferenceId());

        // set a reference id
        Long ref = 123L;
        jv.setReferenceId(ref);
        assertTrue(jv.isReference());
        assertEquals(ref, jv.getReferenceId());

        // clear reference by setting null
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
    public void testTargetAndJavaTypePropagation() {
        JsonValue jv = newInstance();

        // initially null
        assertNull(jv.getTarget());
        assertNull(jv.getJavaType());

        // set a non‑null target
        String target = "hello";
        jv.setTarget(target);
        assertSame(target, jv.getTarget());
        assertEquals(String.class, jv.getJavaType());

        // set null target – javaType should stay as previously set (per implementation)
        jv.setTarget(null);
        assertNull(jv.getTarget());
        assertEquals(String.class, jv.getJavaType());
    }

    @Test
    public void testSetFinishedTargetReturnsTargetAndUpdatesState() {
        JsonValue jv = newInstance();
        Integer obj = 99;

        Object returned = jv.setFinishedTarget(obj, true);
        assertSame(obj, returned);
        assertEquals(Integer.class, jv.getJavaType());
        assertTrue(jv.isFinished());
    }

    @Test(expected = NullPointerException.class)
    public void testSetFinishedTargetWithNullThrowsNPE() {
        JsonValue jv = newInstance();
        // This should throw because the method dereferences o.getClass()
        jv.setFinishedTarget(null, false);
    }

    @Test
    public void testJavaTypeAndHintTypeInteraction() {
        JsonValue jv = newInstance();

        // hint type initially null
        assertNull(jv.getJavaType());

        // set Java type – both javaType and hintType become this type
        jv.setJavaType(Double.class);
        assertEquals(Double.class, jv.getJavaType());

        // set a different hint type – javaType stays unchanged
        jv.setHintType(Float.class);
        assertEquals(Double.class, jv.getJavaType()); // still Double
        // direct access to hintType via reflection to verify
        try {
            java.lang.reflect.Field hintField = JsonValue.class.getDeclaredField("hintType");
            hintField.setAccessible(true);
            assertEquals(Float.class, hintField.get(jv));
        } catch (Exception e) {
            fail("Reflection error: " + e);
        }
    }

    @Test
    public void testGetJavaTypeName() {
        JsonValue jv = newInstance();

        // when no type set, should return null
        assertNull(jv.getJavaTypeName());

        // after setting java type
        jv.setJavaType(java.util.Date.class);
        assertEquals(java.util.Date.class.getName(), jv.getJavaTypeName());
    }

    @Test
    public void testIdHandlingAndHasId() {
        JsonValue jv = newInstance();

        // default id is -1, hasId should be false
        assertEquals(-1L, jv.getId());
        assertFalse(jv.hasId());

        // set id to 0 – still not a valid id
        jv.setId(0L);
        assertEquals(0L, jv.getId());
        assertFalse(jv.hasId());

        // set a positive id – now hasId true
        jv.setId(5L);
        assertEquals(5L, jv.getId());
        assertTrue(jv.hasId());
    }

    @Test
    public void testClearResetsState() {
        JsonValue jv = newInstance();

        jv.setId(10L);
        jv.setJavaType(String.class);
        jv.setReferenceId(99L);

        // invoke the package‑private clear() via reflection
        try {
            java.lang.reflect.Method clearMethod = JsonValue.class.getDeclaredMethod("clear");
            clearMethod.setAccessible(true);
            clearMethod.invoke(jv);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        assertEquals(-1L, jv.getId());
        assertNull(jv.getJavaType());
        assertNull(jv.getReferenceId());
    }

    /* -------------------------------------------------------------
     *  2.  Edge cases for null handling and illegal arguments
     * ------------------------------------------------------------- */

    @Test
    public void testSetReferenceIdAcceptsNullWithoutException() {
        JsonValue jv = newInstance();
        // Should not throw
        jv.setReferenceId(null);
        assertFalse(jv.isReference());
    }

    @Test
    public void testSetTargetNullDoesNotChangeJavaType() {
        JsonValue jv = newInstance();

        jv.setJavaType(Long.class);
        jv.setTarget(null); // target becomes null but javaType remains Long
        assertNull(jv.getTarget());
        assertEquals(Long.class, jv.getJavaType());
    }

    @Test
    public void testSetHintTypeOnlyAffectsHint() {
        JsonValue jv = newInstance();

        jv.setHintType(Boolean.class);
        // javaType still null, getJavaType should fall back to hint
        assertEquals(Boolean.class, jv.getJavaType());

        // now set a concrete java type
        jv.setJavaType(Character.class);
        assertEquals(Character.class, jv.getJavaType());

        // hint remains Boolean
        try {
            java.lang.reflect.Field hintField = JsonValue.class.getDeclaredField("hintType");
            hintField.setAccessible(true);
            assertEquals(Boolean.class, hintField.get(jv));
        } catch (Exception e) {
            fail("Reflection error: " + e);
        }
    }

    @Test
    public void testMultipleSetFinishedCallsIdempotent() {
        JsonValue jv = newInstance();
        assertFalse(jv.isFinished());
        jv.setFinished();
        assertTrue(jv.isFinished());
        // calling again should keep true
        jv.setFinished();
        assertTrue(jv.isFinished());
    }
}
