package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.util.TypeUtilities;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;

import static org.junit.Assert.*;

public class JsonValueTest {

    /** Simple concrete implementation of the abstract JsonValue for testing purposes. */
    private static class TestJsonValue extends JsonValue {
        @Override
        public boolean isArray() {
            return false;
        }
    }

    private TestJsonValue jsonValue;

    @Before
    public void setUp() {
        jsonValue = new TestJsonValue();
    }

    /* --------------------------------------------------------------
     *  Basic getters / setters for line / column
     * -------------------------------------------------------------- */
    @Test
    public void testLineAndColumnAccessors() {
        // line and col have package‑private visibility; we can set them directly.
        jsonValue.line = 10;
        jsonValue.col = 20;

        assertEquals(10, jsonValue.getLine());
        assertEquals(20, jsonValue.getCol());
    }

    /* --------------------------------------------------------------
     *  Reference handling
     * -------------------------------------------------------------- */
    @Test
    public void testReferenceHandling() {
        assertFalse(jsonValue.isReference());
        assertNull(jsonValue.getReferenceId());

        jsonValue.setReferenceId(42L);
        assertTrue(jsonValue.isReference());
        assertEquals(Long.valueOf(42L), jsonValue.getReferenceId());
        assertTrue(jsonValue.isFinished());   // setReferenceId marks the value as finished
    }

    /* --------------------------------------------------------------
     *  Finished flag handling
     * -------------------------------------------------------------- */
    @Test
    public void testFinishedFlag() {
        assertFalse(jsonValue.isFinished());

        jsonValue.setFinished();
        assertTrue(jsonValue.isFinished());

        jsonValue.isFinished = false; // reset manually for next part
        jsonValue.setReferenceId(1L); // setReferenceId also flips the flag
        assertTrue(jsonValue.isFinished());
    }

    /* --------------------------------------------------------------
     *  Target handling – setTarget and setFinishedTarget
     * -------------------------------------------------------------- */
    @Test
    public void testSetTargetUpdatesType() {
        String payload = "payload";
        Object returned = jsonValue.setTarget(payload);

        assertSame(payload, returned);
        assertSame(payload, jsonValue.getTarget());
        assertEquals(String.class, jsonValue.getType());
        assertEquals(String.class, jsonValue.getRawType());
        assertEquals(String.class.getName(), jsonValue.getRawTypeName());
    }

    @Test
    public void testSetFinishedTargetRespectsIsFinishedFlag() {
        Integer number = 123;
        jsonValue.setFinishedTarget(number, true);
        assertTrue(jsonValue.isFinished());
        assertSame(number, jsonValue.getTarget());
        assertEquals(Integer.class, jsonValue.getType());

        jsonValue.isFinished = false; // reset
        jsonValue.setFinishedTarget(number, false);
        assertFalse(jsonValue.isFinished());
    }

    /* --------------------------------------------------------------
     *  Type handling – setType, caching and unresolved types
     * -------------------------------------------------------------- */
    @Test
    public void testSetTypeWithResolvedClass() {
        // First set a concrete type
        jsonValue.setType(String.class);
        assertEquals(String.class, jsonValue.getType());

        // Setting the same type again must be a no‑op and must not throw
        jsonValue.setType(String.class);
        assertEquals(String.class, jsonValue.getType());

        // Setting Object.class when a concrete type is already present must be ignored
        jsonValue.setType(Object.class);
        assertEquals(String.class, jsonValue.getType());
    }

    @Test(expected = JsonIoException.class)
    public void testSetTypeWithUnresolvedTypeThrowsException() {
        // Obtain a TypeVariable (e.g., the type parameter of a generic class)
        class Generic<T> { }
        TypeVariable<?>[] typeParams = Generic.class.getTypeParameters();
        assertTrue(typeParams.length > 0);
        Type unresolved = typeParams[0]; // this is a TypeVariable, considered unresolved

        // This call must raise JsonIoException because the type is unresolved
        jsonValue.setType(unresolved);
    }

    /* --------------------------------------------------------------
     *  Id handling – hasId, setId, clear
     * -------------------------------------------------------------- */
    @Test
    public void testIdHandling() {
        // default id is -1 → hasId() false
        assertFalse(jsonValue.hasId());

        jsonValue.setId(0L);
        assertFalse(jsonValue.hasId()); // 0 is not a valid id

        jsonValue.setId(5L);
        assertTrue(jsonValue.hasId());
        assertEquals(5L, jsonValue.getId());
    }

    @Test
    public void testClearResetsState() {
        jsonValue.setId(10L);
        jsonValue.setReferenceId(99L);
        jsonValue.setTarget("something");
        jsonValue.isFinished = true;

        jsonValue.clear();

        assertEquals(-1L, jsonValue.getId());
        assertNull(jsonValue.getReferenceId());
        assertNull(jsonValue.getTarget());
        assertNull(jsonValue.getType());
        assertFalse(jsonValue.isFinished());
    }

    /* --------------------------------------------------------------
     *  Deprecated API – ensure they delegate to the new methods
     * -------------------------------------------------------------- */
    @Test
    public void testDeprecatedMethodsDelegateCorrectly() {
        jsonValue.setTarget(new java.util.Date());

        // getJavaTypeName() should return the same as getRawTypeName()
        assertEquals(jsonValue.getRawTypeName(), jsonValue.getJavaTypeName());

        // getJavaType() should return the same as getRawType()
        assertEquals(jsonValue.getRawType(), jsonValue.getJavaType());

        // setJavaType() should behave like setType()
        jsonValue.setJavaType(String.class);
        assertEquals(String.class, jsonValue.getType());
    }

    /* --------------------------------------------------------------
     *  getRawTypeName when type is null
     * -------------------------------------------------------------- */
    @Test
    public void testGetRawTypeNameWhenTypeIsNull() {
        assertNull(jsonValue.getRawTypeName());
    }

    /* --------------------------------------------------------------
     *  Ensure abstract method isArray works as overridden
     * -------------------------------------------------------------- */
    @Test
    public void testIsArrayImplementation() {
        assertFalse(jsonValue.isArray());
    }
}
