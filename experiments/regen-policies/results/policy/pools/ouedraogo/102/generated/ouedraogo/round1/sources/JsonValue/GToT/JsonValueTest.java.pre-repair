package com.cedarsoftware.io;

import com.cedarsoftware.util.TypeUtilities;
import org.junit.Test;

import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonValueTest {

    /** Simple concrete implementation of the abstract JsonValue for testing purposes. */
    private static class SimpleJsonValue extends JsonValue {
        SimpleJsonValue() {
            // default constructor – nothing to initialise
        }

        SimpleJsonValue(int line, int col) {
            this.line = line;
            this.col = col;
        }

        @Override
        public boolean isArray() {
            return false;
        }

        /** Helper to expose the protected fields for test set‑up. */
        void setLine(int line) {
            this.line = line;
        }

        void setCol(int col) {
            this.col = col;
        }
    }

    /** -----------------------------------------------------------------------
     *  1. getLine() / getCol()
     *  ----------------------------------------------------------------------- */
    @Test
    public void testLineAndColumn() {
        SimpleJsonValue jv = new SimpleJsonValue(12, 34);
        assertEquals(12, jv.getLine());
        assertEquals(34, jv.getCol());

        // modify via subclass helpers
        jv.setLine(99);
        jv.setCol(100);
        assertEquals(99, jv.getLine());
        assertEquals(100, jv.getCol());
    }

    /** -----------------------------------------------------------------------
     *  2. isReference() / getReferenceId() / setReferenceId()
     *  ----------------------------------------------------------------------- */
    @Test
    public void testReferenceHandling() {
        SimpleJsonValue jv = new SimpleJsonValue();

        // initially not a reference
        assertFalse(jv.isReference());
        assertNull(jv.getReferenceId());

        // set a non‑null reference id
        jv.setReferenceId(42L);
        assertTrue(jv.isReference());
        assertEquals(Long.valueOf(42L), jv.getReferenceId());
        assertTrue(jv.isFinished());

        // set a null reference id – should clear refId but still mark finished
        jv.setReferenceId(null);
        assertFalse(jv.isReference());
        assertNull(jv.getReferenceId());
        assertTrue(jv.isFinished());
    }

    /** -----------------------------------------------------------------------
     *  3. isFinished() / setFinished()
     *  ----------------------------------------------------------------------- */
    @Test
    public void testFinishedFlag() {
        SimpleJsonValue jv = new SimpleJsonValue();
        assertFalse(jv.isFinished());

        jv.setFinished();
        assertTrue(jv.isFinished());
    }

    /** -----------------------------------------------------------------------
     *  4. setTarget() / getTarget() / setFinishedTarget()
     *  ----------------------------------------------------------------------- */
    @Test
    public void testTargetManagement() {
        SimpleJsonValue jv = new SimpleJsonValue();

        // set a non‑null target
        String target = "hello";
        Object returned = jv.setTarget(target);
        assertSame(target, returned);
        assertSame(target, jv.getTarget());
        assertEquals(String.class, jv.getRawType());

        // setFinishedTarget with finished flag true
        Integer newTarget = 123;
        returned = jv.setFinishedTarget(newTarget, true);
        assertSame(newTarget, returned);
        assertSame(newTarget, jv.getTarget());
        assertTrue(jv.isFinished());

        // setFinishedTarget with finished flag false
        jv.setFinished(); // reset to true first
        returned = jv.setFinishedTarget("again", false);
        assertSame("again", returned);
        assertFalse(jv.isFinished());
    }

    /** -----------------------------------------------------------------------
     *  5. getType() / setType()
     *  ----------------------------------------------------------------------- */
    @Test
    public void testTypeSettingAndCaching() {
        SimpleJsonValue jv = new SimpleJsonValue();

        // initially null
        assertNull(jv.getType());

        // set a concrete type – should be stored
        jv.setType(String.class);
        assertEquals(String.class, jv.getType());

        // setting the same type again must be a no‑op (no exception)
        jv.setType(String.class);
        assertEquals(String.class, jv.getType());

        // setting Object.class when a real type is already present – no‑op
        jv.setType(Object.class);
        assertEquals(String.class, jv.getType());

        // null argument – no‑op
        jv.setType(null);
        assertEquals(String.class, jv.getType());
    }

    /** -----------------------------------------------------------------------
     *  6. setType() with an unresolved TypeVariable – should throw JsonIoException
     *  ----------------------------------------------------------------------- */
    @Test(expected = JsonIoException.class)
    public void testSetTypeWithUnresolvedTypeThrows() {
        SimpleJsonValue jv = new SimpleJsonValue();

        // Create a TypeVariable (generic type parameter) which is considered unresolved
        class Generic<T> { }
        TypeVariable<?>[] vars = Generic.class.getTypeParameters();
        assertTrue(vars.length > 0);
        Type unresolved = vars[0];

        // This call must throw JsonIoException because the type is unresolved
        jv.setType(unresolved);
    }

    /** -----------------------------------------------------------------------
     *  7. getRawType() and getRawTypeName()
     *  ----------------------------------------------------------------------- */
    @Test
    public void testRawTypeAccessors() {
        SimpleJsonValue jv = new SimpleJsonValue();

        // when type is null, raw type should be null and name should be null
        assertNull(jv.getRawType());
        assertNull(jv.getRawTypeName());

        // after setting a concrete type
        jv.setType(Map.class);
        assertEquals(Map.class, jv.getRawType());
        assertEquals(Map.class.getName(), jv.getRawTypeName());

        // test with a parameterised type (e.g., HashMap<String,Integer>)
        Type paramType = new HashMap<String, Integer>() {}.getClass().getGenericSuperclass();
        // paramType is a ParameterizedType whose raw type is HashMap
        jv.setType(paramType);
        assertEquals(HashMap.class, jv.getRawType());
        assertEquals(HashMap.class.getName(), jv.getRawTypeName());
    }

    /** -----------------------------------------------------------------------
     *  8. getId() / setId() / hasId()
     *  ----------------------------------------------------------------------- */
    @Test
    public void testIdManagement() {
        SimpleJsonValue jv = new SimpleJsonValue();

        // default id is -1 and hasId() is false
        assertEquals(-1L, jv.getId());
        assertFalse(jv.hasId());

        // set a valid id (>0)
        jv.setId(5L);
        assertEquals(5L, jv.getId());
        assertTrue(jv.hasId());

        // id 0 is not considered valid
        jv.setId(0L);
        assertEquals(0L, jv.getId());
        assertFalse(jv.hasId());

        // negative ids are also invalid
        jv.setId(-10L);
        assertEquals(-10L, jv.getId());
        assertFalse(jv.hasId());
    }

    /** -----------------------------------------------------------------------
     *  9. clear()
     *  ----------------------------------------------------------------------- */
    @Test
    public void testClearResetsState() {
        SimpleJsonValue jv = new SimpleJsonValue();

        jv.setId(42L);
        jv.setReferenceId(99L);
        jv.setTarget("something");
        jv.setType(String.class);
        jv.setFinished();

        // Verify state before clear
        assertTrue(jv.hasId());
        assertTrue(jv.isReference());
        assertNotNull(jv.getTarget());
        assertEquals(String.class, jv.getType());
        assertTrue(jv.isFinished());

        // Perform clear
        jv.clear();

        // After clear, fields should be reset
        assertEquals(-1L, jv.getId());
        assertFalse(jv.hasId());
        assertFalse(jv.isReference());
        assertNull(jv.getReferenceId());
        assertNull(jv.getTarget());
        assertNull(jv.getType());
        assertFalse(jv.isFinished());
    }

    /** -----------------------------------------------------------------------
     *  10. Deprecated API – getJavaTypeName(), setJavaType(), getJavaType()
     *      (these simply delegate to the non‑deprecated methods)
     *  ----------------------------------------------------------------------- */
    @Test
    public void testDeprecatedMethodsDelegateCorrectly() {
        SimpleJsonValue jv = new SimpleJsonValue();

        // setJavaType should behave like setType
        jv.setJavaType(Integer.class);
        assertEquals(Integer.class, jv.getJavaType());
        assertEquals(Integer.class.getName(), jv.getJavaTypeName());

        // getJavaTypeName uses getRawType()
        assertEquals(Integer.class.getName(), jv.getJavaTypeName());
    }
}
