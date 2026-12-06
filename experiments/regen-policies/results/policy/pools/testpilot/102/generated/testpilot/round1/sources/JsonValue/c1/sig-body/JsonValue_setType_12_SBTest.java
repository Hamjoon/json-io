package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;

/**
 * Tests for {@link JsonValue#setType(java.lang.reflect.Type)}.
 */
public class JsonValue_setType_12_SBTest {

    @Test
    public void testSetType() throws Exception {
        JsonValue jv = new JsonValue();

        // Helper to read the private 'type' field via reflection
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);
        // initially null
        assertNull(typeField.get(jv));

        // 1. null argument – should be ignored
        jv.setType(null);
        assertNull(typeField.get(jv));

        // 2. set a resolved concrete type (String.class)
        jv.setType(String.class);
        assertEquals(String.class, typeField.get(jv));

        // 3. setting the same type again – should be ignored (no change)
        jv.setType(String.class);
        assertEquals(String.class, typeField.get(jv));

        // 4. setting Object.class when a concrete type is already set – should be ignored
        jv.setType(Object.class);
        assertEquals(String.class, typeField.get(jv));

        // 5. attempt to set an unresolved type (a TypeVariable) – should throw JsonIoException
        // Create a generic class to obtain a TypeVariable instance
        class Generic<T> { }
        TypeVariable<?> tv = Generic.class.getTypeParameters()[0];
        try {
            jv.setType(tv);
            fail("Expected JsonIoException for unresolved type variable");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(), Matchers.containsString("Unresolved type"));
        }

        // 6. After the exception, the original type should still be unchanged (String.class)
        assertEquals(String.class, typeField.get(jv));
    }
}
