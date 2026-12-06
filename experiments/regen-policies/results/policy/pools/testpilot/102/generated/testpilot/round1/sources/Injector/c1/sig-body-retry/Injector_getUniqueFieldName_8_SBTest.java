package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link Injector#getUniqueFieldName()}.
 */
public class Injector_getUniqueFieldName_8_SBTest {

    // Simple class used only to obtain a {@link Field} instance for the Injector constructor.
    private static class Dummy {
        public int someField;
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Arrange: obtain a Field object from the Dummy class.
        Field field = Dummy.class.getDeclaredField("someField");

        // The unique field name we expect to be returned.
        String expectedUniqueName = "uniqueField_123";

        // Act: create an Injector with the field and the unique name, then retrieve the name.
        // The Injector constructor that matches the available signatures is:
        //   Injector(Field field, Object target, String name, String uniqueName)
        // We pass `null` for the target (no instance needed for this test),
        // a dummy logical name ("dummy") and the expected unique name.
        Injector injector = new Injector(field, null, "dummy", expectedUniqueName);
        String actualUniqueName = injector.getUniqueFieldName();

        // Assert: the returned name matches the one supplied to the constructor.
        assertEquals("Injector should return the unique field name supplied at construction",
                     expectedUniqueName, actualUniqueName);
    }
}
