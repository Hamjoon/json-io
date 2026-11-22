package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.util.TypeUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;

/**
 * Unit tests for {@link JsonValue}.
 *
 * The tests cover all public and package‑private behavior, including
 * handling of reference IDs, finished state, target handling, type
 * resolution, raw‑type helpers, ID handling and the deprecated API.
 */
public class JsonValueTest {

    /**
     * Minimal concrete implementation of {@link JsonValue} used only for testing.
     */
    private static final class SimpleJsonValue extends JsonValue {
        @Override
        public boolean isArray() {
            return false;
        }
    }

    /** Helper to create a fresh instance for each test. */
    private SimpleJsonValue newInstance() {
        return new SimpleJsonValue();
    }

    /* ---------------------------------------------------------------------- */
    /* Basic getters/setters for line/col (package‑private fields)            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void lineAndColumnCanBeSetAndRead() {
        SimpleJsonValue jv = newInstance();
        // Direct field access is allowed because the test is in the same package.
        jv.line = 12;
        jv.col = 34;
        assertEquals(12, jv.getLine());
        assertEquals(34, jv.getCol());
    }

    /* ---------------------------------------------------------------------- */
    /* Reference handling                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void referenceIdIsInitiallyAbsent() {
        SimpleJsonValue jv = newInstance();
        assertFalse(jv.isReference());
        assertNull(jv.getReferenceId());
    }

    @Test
    public void setReferenceIdMarksAsReferenceAndFinished() {
        SimpleJsonValue jv = newInstance();
        jv.setReferenceId(42L);
        assertTrue(jv.isReference());
        assertEquals(Long.valueOf(42L), jv.getReferenceId());
        assertTrue(jv.isFinished()); // setReferenceId sets isFinished = true
    }

    /* ---------------------------------------------------------------------- */
    /* Finished flag handling                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void finishedFlagCanBeToggled() {
        SimpleJsonValue jv = newInstance();
        assertFalse(jv.isFinished());
        jv.setFinished();
        assertTrue(jv.isFinished());
    }

    @Test
    public void setFinishedTargetUpdatesFinishedAndTarget() {
        SimpleJsonValue jv = newInstance();
        String payload = "payload";
        Object returned = jv.setFinishedTarget(payload, false);
        assertSame(payload, returned);
        assertEquals(payload, jv.getTarget());
        assertFalse(jv.isFinished());

        // now set finished = true
        jv.setFinishedTarget(payload, true);
        assertTrue(jv.isFinished());
    }

    /* ---------------------------------------------------------------------- */
    /* Target handling and automatic type setting                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void setTargetStoresObjectAndSetsType() {
        SimpleJsonValue jv = newInstance();
        String value = "test";
        assertNull(jv.getTarget());
        assertNull(jv.getType());

        jv.setTarget(value);
        assertSame(value, jv.getTarget());
        assertEquals(String.class, jv.getRawType());
        assertEquals(String.class.getName(), jv.getRawTypeName());
    }

    @Test
    public void setTargetWithNullDoesNotChangeType() {
        SimpleJsonValue jv = newInstance();
        jv.setTarget("something");
        Type before = jv.getType();

        jv.setTarget(null); // setting null should keep the previously resolved type
        assertNull(jv.getTarget());
        assertEquals(before, jv.getType());
    }

    @Test
    public void setTargetDoesNotOverwriteExistingResolvedTypeWithObjectClass() {
        SimpleJsonValue jv = newInstance();
        jv.setTarget("string");
        Type afterString = jv.getType();

        // Setting a target of type Object should NOT replace the existing type
        jv.setTarget(new Object());
        assertEquals(afterString, jv.getType());
    }

    /* ---------------------------------------------------------------------- */
    /* Type handling – resolved vs unresolved                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void setTypeAcceptsResolvedTypesAndCachesResult() {
        SimpleJsonValue jv = newInstance();

        // First time we set Integer.class – should resolve and cache
        jv.setType(Integer.class);
        assertEquals(Integer.class, jv.getRawType());

        // Second time with same type – should be a no‑op (cached)
        jv.setFinished(); // reset flag to ensure method runs
        jv.setType(Integer.class);
        assertEquals(Integer.class, jv.getRawType());
        assertTrue(jv.isFinished()); // finished flag unchanged (still true)
    }

    @Test
    public void setTypeIgnoresNullAndObjectClassWhenAlreadySet() {
        SimpleJsonValue jv = newInstance();

        // set a concrete type first
        jv.setType(String.class);
        assertEquals(String.class, jv.getRawType());

        // null does nothing
        jv.setType(null);
        assertEquals(String.class, jv.getRawType());

        // setting Object.class when we already have a type should be ignored
        jv.setType(Object.class);
        assertEquals(String.class, jv.getRawType());
    }

    @Test(expected = JsonIoException.class)
    public void setTypeRejectsUnresolvedTypeVariable() {
        SimpleJsonValue jv = newInstance();

        // Create a generic type variable (unresolved at runtime)
        class GenericHolder<T> { }
        TypeVariable<?>[] vars = GenericHolder.class.getTypeParameters();
        assertTrue(vars.length > 0);
        Type unresolved = vars[0];

        // The library's TypeUtilities.hasUnresolvedType should return true for this.
        // The method under test must throw JsonIoException.
        jv.setType(unresolved);
    }

    /* ---------------------------------------------------------------------- */
    /* Raw‑type helpers                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getRawTypeAndNameWorkWhenTypeIsSet() {
        SimpleJsonValue jv = newInstance();
        jv.setType(java.util.List.class);
        assertEquals(java.util.List.class, jv.getRawType());
        assertEquals(java.util.List.class.getName(), jv.getRawTypeName());
    }

    @Test
    public void getRawTypeNameReturnsNullWhenNoType() {
        SimpleJsonValue jv = newInstance();
        assertNull(jv.getRawTypeName());
    }

    /* ---------------------------------------------------------------------- */
    /* ID handling                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void idDefaultsToMinusOneAndHasIdBehavesCorrectly() {
        SimpleJsonValue jv = newInstance();
        assertEquals(-1L, jv.getId());
        assertFalse(jv.hasId());

        jv.setId(0L);
        assertEquals(0L, jv.getId());
        assertFalse(jv.hasId()); // 0 is not considered a valid id

        jv.setId(5L);
        assertEquals(5L, jv.getId());
        assertTrue(jv.hasId());
    }

    @Test
    public void clearResetsIdTypeAndReference() {
        SimpleJsonValue jv = newInstance();
        jv.setId(10L);
        jv.setReferenceId(99L);
        jv.setTarget("something");
        jv.clear();

        assertEquals(-1L, jv.getId());
        assertFalse(jv.hasId());
        assertNull(jv.getReferenceId());
        assertFalse(jv.isReference());
        assertNull(jv.getType());
        assertNull(jv.getTarget());
    }

    /* ---------------------------------------------------------------------- */
    /* Deprecated API – still functional                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void deprecatedGetJavaTypeNameDelegatesToRawTypeName() {
        SimpleJsonValue jv = newInstance();
        jv.setType(java.util.Map.class);
        // getJavaTypeName is package‑private but we can call via reflection
        String name = jv.getJavaTypeName();
        assertEquals(java.util.Map.class.getName(), name);
    }

    @Test
    public void deprecatedSetJavaTypeCallsSetType() {
        SimpleJsonValue jv = newInstance();
        jv.setJavaType(java.util.Set.class);
        assertEquals(java.util.Set.class, jv.getRawType());
    }

    @Test
    public void deprecatedGetJavaTypeReturnsRawClass() {
        SimpleJsonValue jv = newInstance();
        jv.setType(java.util.Queue.class);
        Class<?> clazz = jv.getJavaType();
        assertEquals(java.util.Queue.class, clazz);
    }
}
