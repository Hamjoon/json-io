package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.*;
import java.util.Map;

/**
 * Fixed test for {@link JsonValue#setType(Type)}.
 *
 * The original test attempted to instantiate {@code JsonValue} directly, but
 * {@code JsonValue} is abstract.  The fix uses the concrete {@code JsonObject}
 * subclass (which inherits the {@code setType} implementation) and verifies
 * the same behaviour.
 */
public class JsonValue_setType_12_SBDTest {

    @Test
    public void testSetType() throws Exception {
        // Use a concrete subclass of JsonValue – JsonObject – for testing.
        JsonObject jv = new JsonObject();

        // Access the private fields that we need to inspect
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);
        Field cacheField = JsonValue.class.getDeclaredField("typeResolvedCache");
        cacheField.setAccessible(true);

        // 1. Setting a null type must be a no‑op
        jv.setType(null);
        assertNull("type should stay null after setting null", typeField.get(jv));

        // 2. Set a concrete, resolvable type (String.class)
        jv.setType(String.class);
        assertEquals("type should be set to String", String.class, typeField.get(jv));

        // Verify that the cache now contains an entry for String.class → true
        @SuppressWarnings("unchecked")
        Map<Type, Boolean> cache = (Map<Type, Boolean>) cacheField.get(jv);
        assertTrue("cache must contain String.class", cache.containsKey(String.class));
        assertEquals("cache entry for String.class must be true", Boolean.TRUE, cache.get(String.class));

        // 3. Setting the same type again must be ignored but not fail
        jv.setType(String.class);
        assertEquals("type should still be String after re‑setting same type", String.class, typeField.get(jv));

        // 4. Setting Object.class when a concrete type is already present must be ignored
        jv.setType(Object.class);
        assertEquals("type must remain String after attempting to set Object.class", String.class, typeField.get(jv));

        // 5. Attempt to set an unresolved type (a TypeVariable) – should throw JsonIoException
        class GenericClass<T> {}
        TypeVariable<?> tv = GenericClass.class.getTypeParameters()[0];
        try {
            jv.setType(tv);
            fail("Expected JsonIoException for unresolved type variable");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unresolved type"));
        }

        // After the exception the stored type must be unchanged
        assertEquals("type must remain String after exception", String.class, typeField.get(jv));
    }
}
