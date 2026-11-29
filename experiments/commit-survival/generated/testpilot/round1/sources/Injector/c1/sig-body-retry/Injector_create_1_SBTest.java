package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link Injector#create(Field, String)}.
 */
public class Injector_create_1_SBTest {

    // Helper class with fields of different characteristics
    private static class Sample {
        private int mutable;               // non‑static, non‑final, private
        private final int immutable = 0;   // non‑static, final
    }

    @Test
    public void testCreate() throws Exception {
        // -------------------------------------------------
        // 1) Successful creation for a mutable, non‑static field
        // -------------------------------------------------
        Field mutableField = Sample.class.getDeclaredField("mutable");
        // At this point the field is not accessible (private)
        assertFalse("Field should not be accessible initially", mutableField.isAccessible());

        Injector injector = Injector.create(mutableField, "uniqueMutable");
        assertNotNull("Injector should be created for a mutable, non‑static field", injector);
        // Verify that the injector holds the original field and the supplied unique name
        assertEquals("uniqueMutable", injector.getUniqueFieldName());
        // The Injector API does not expose a getFieldName() method; use the underlying Field instead
        assertEquals("mutable", injector.getField().getName());

        // -------------------------------------------------
        // 2) Failure (null) when the field is final – unreflectSetter throws IllegalAccessException
        // -------------------------------------------------
        Field finalField = Sample.class.getDeclaredField("immutable");
        // The field is final; attempting to obtain a setter handle will fail
        assertTrue("Field must be final for this part of the test", Modifier.isFinal(finalField.getModifiers()));

        Injector injectorForFinal = Injector.create(finalField, "uniqueFinal");
        assertNull("Injector should be null when MethodHandles.unreflectSetter throws IllegalAccessException", injectorForFinal);
    }
}
