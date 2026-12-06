package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link Injector#getDisplayName()}.
 */
public class Injector_getDisplayName_7_STest {

    // Simple class used to obtain a reflective Field instance.
    private static class Dummy {
        public String value;
    }

    @Test
    public void testGetDisplayName() throws Exception {
        // Obtain a Field instance from the Dummy class.
        Field field = Dummy.class.getDeclaredField("value");

        // Find a suitable Injector constructor.
        // The json‑io Injector class has a constructor that takes at least a Member (Field) and a String name,
        // but it may also require additional parameters (e.g., type, default value, etc.).
        Constructor<?> injectorCtor = null;
        for (Constructor<?> c : Injector.class.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length >= 2 &&
                java.lang.reflect.Member.class.isAssignableFrom(params[0]) &&
                String.class.isAssignableFrom(params[1])) {
                injectorCtor = c;
                break;
            }
        }
        assertNotNull("Unable to locate a suitable Injector constructor", injectorCtor);
        injectorCtor.setAccessible(true);

        // Helper to create an Injector instance with the minimal required arguments,
        // filling any extra parameters with null.
        java.util.function.BiFunction<Field, String, Injector> creator = (f, name) -> {
            try {
                int paramCount = injectorCtor.getParameterCount();
                Object[] args = new Object[paramCount];
                args[0] = f;          // the Member (Field)
                args[1] = name;       // the display name (may be null)
                // any remaining parameters are set to null
                for (int i = 2; i < paramCount; i++) {
                    args[i] = null;
                }
                return (Injector) injectorCtor.newInstance(args);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // 1) When the display name is not supplied (null), getDisplayName() should fall back to the member name.
        Injector injectorDefault = creator.apply(field, null);
        String defaultDisplay = injectorDefault.getDisplayName();
        assertEquals("When no explicit name is given, the field name should be used",
                     field.getName(), defaultDisplay);

        // 2) When an explicit display name is supplied, getDisplayName() should return that name.
        String explicitName = "customName";
        Injector injectorExplicit = creator.apply(field, explicitName);
        String explicitDisplay = injectorExplicit.getDisplayName();
        assertEquals("When an explicit name is given, it should be returned",
                     explicitName, explicitDisplay);
    }
}
