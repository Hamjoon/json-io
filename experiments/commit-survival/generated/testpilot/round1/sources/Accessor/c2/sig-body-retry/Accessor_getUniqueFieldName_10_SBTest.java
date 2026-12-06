package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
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
     *
     * The {@code Accessor} constructor in the current library version requires
     * six arguments:
     * <ul>
     *   <li>the {@link Field}</li>
     *   <li>a {@link MethodHandle} (may be {@code null} for field‑only access)</li>
     *   <li>the logical name of the accessor</li>
     *   <li>the unique field name</li>
     *   <li>a {@code boolean} indicating if this accessor is a getter</li>
     *   <li>a {@code boolean} indicating if this accessor is a setter</li>
     * </ul>
     * For the purpose of this test we only care about the unique field name, so
     * the other arguments are supplied with harmless defaults.
     */
    private static class ConcreteAccessor extends Accessor {
        ConcreteAccessor(Field field, String uniqueFieldName) {
            super(field,
                  /* methodHandle */ (MethodHandle) null,
                  /* name */ field.getName(),
                  /* uniqueFieldName */ uniqueFieldName,
                  /* isGetter */ false,
                  /* isSetter */ false);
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
        assertEquals("The unique field name should be returned unchanged.",
                     expectedUniqueName, actualUniqueName);
    }
}
