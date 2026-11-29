package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Injector#getName()}.
 */
public class Injector_getName_5_STest {

    /**
     * Verifies that {@link Injector#getName()} returns the name supplied to the constructor,
     * and falls back to the underlying member's name when the supplied name is {@code null}.
     */
    @Test
    public void testGetName() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // A simple class with a public field that we can reflect on.
        class Dummy {
            public String myField;
        }

        // Obtain the Field object for Dummy.myField.
        Field field = Dummy.class.getDeclaredField("myField");

        // Create an Injector with an explicit name.
        Injector injectorWithName = new Injector(field, "explicitName", true);

        // Create an Injector with a null name – the implementation should fall back
        // to the field's own name ("myField").
        Injector injectorWithNullName = new Injector(field, null, true);

        // ----- Act & Assert ---------------------------------------------------
        // Explicit name should be returned unchanged.
        assertEquals("explicitName", injectorWithName.getName());

        // When the supplied name is null, the field's name should be used.
        assertEquals("myField", injectorWithNullName.getName());
    }
}
