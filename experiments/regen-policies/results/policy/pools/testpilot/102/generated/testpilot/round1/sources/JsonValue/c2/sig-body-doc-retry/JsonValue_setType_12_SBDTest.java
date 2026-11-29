package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.lang.reflect.TypeVariable;
import java.util.Map;

/**
 * Tests for {@link JsonValue#setType(java.lang.reflect.Type)}.
 */
public class JsonValue_setType_12_SBDTest {

    /** Simple generic holder used to obtain a TypeVariable (unresolved type). */
    private static class GenericHolder<T> { }

    @Test
    public void testSetType() throws Exception {
        // --------------------------------------------------------------------
        // 1. Verify that passing null does not change the internal type field.
        // --------------------------------------------------------------------
        JsonValue jv = new JsonValue() { };               // instantiate concrete subclass
        jv.setType(null);
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);
        assertNull("type should remain null after setType(null)", typeField.get(jv));

        // --------------------------------------------------------------------
        // 2. Set a concrete, resolvable type and verify it is stored.
        // --------------------------------------------------------------------
        jv.setType(String.class);
        assertEquals("type should be String.class after setType(String.class)",
                String.class, typeField.get(jv));

        // --------------------------------------------------------------------
        // 3. Setting the same type again must be a no‑op (still String.class).
        // --------------------------------------------------------------------
        jv.setType(String.class);
        assertEquals("type should stay String.class when set again with same value",
                String.class, typeField.get(jv));

        // --------------------------------------------------------------------
        // 4. Setting Object.class when a non‑null type is already present must be ignored.
        // --------------------------------------------------------------------
        jv.setType(Object.class);
        assertEquals("type must remain String.class after attempting to set Object.class",
                String.class, typeField.get(jv));

        // --------------------------------------------------------------------
        // 5. An unresolved type (a TypeVariable) must cause JsonIoException.
        // --------------------------------------------------------------------
        JsonValue jv2 = new JsonValue() { };              // another concrete instance
        TypeVariable<?> tv = GenericHolder.class.getTypeParameters()[0];
        try {
            jv2.setType(tv);
            fail("Expected JsonIoException for unresolved type variable");
        } catch (JsonIoException e) {
            assertThat("Exception message should mention unresolved type",
                    e.getMessage(), Matchers.containsString("Unresolved type"));
        }

        // --------------------------------------------------------------------
        // 6. Verify that the resolved type was cached as TRUE.
        // --------------------------------------------------------------------
        Field cacheField = JsonValue.class.getDeclaredField("typeResolvedCache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Boolean> cache = (Map<Object, Boolean>) cacheField.get(jv);
        assertTrue("Cache must contain entry for String.class", cache.containsKey(String.class));
        assertEquals("Cache entry for String.class must be Boolean.TRUE",
                Boolean.TRUE, cache.get(String.class));
    }
}
