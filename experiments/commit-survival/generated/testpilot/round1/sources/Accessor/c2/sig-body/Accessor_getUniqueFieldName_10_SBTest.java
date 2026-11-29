package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link Accessor#getUniqueFieldName()} method.
 */
public class Accessor_getUniqueFieldName_10_SBTest {

    // Simple class used only to obtain a reflective Field instance.
    private static class Sample {
        private String value;
    }

    /**
     * A concrete subclass of {@link Accessor} that simply forwards the constructor
     * arguments to the protected {@code Accessor} constructor. This allows us to
     * instantiate an {@code Accessor} for testing purposes.
     */
    private static class ConcreteAccessor extends Accessor {
        ConcreteAccessor(Field field, String uniqueFieldName) {
            super(field, uniqueFieldName);
        }
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Arrange: obtain a reflective Field and define the expected unique name.
        Field field = Sample.class.getDeclaredField("value");
        String expectedUniqueName = "myUniqueField";

        // Act: create a concrete Accessor instance and retrieve the unique field name.
        Accessor accessor = new ConcreteAccessor(field, expectedUniqueName);
        String actualUniqueName = accessor.getUniqueFieldName();

        // Assert: the returned name must match the one supplied to the constructor.
        assertEquals("The unique field name should be returned unchanged.", expectedUniqueName, actualUniqueName);
    }
}
