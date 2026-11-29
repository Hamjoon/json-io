package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SDTest {

    /**
     * Verify that {@code WriteOptionsBuilder.addPermanentNonStandardGetter} forwards the request
     * to the internal {@link AccessorFactory}.  The test replaces the private static
     * {@code accessorFactory} field with a Mockito mock, invokes the method under test and
     * then checks that the mock received the expected call.
     */
    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // --- arrange ---------------------------------------------------------
        // Obtain the private static field that holds the AccessorFactory instance.
        Field factoryField = WriteOptionsBuilder.class.getDeclaredField("accessorFactory");
        factoryField.setAccessible(true);

        // Keep the original factory so we can restore it after the test.
        Object originalFactory = factoryField.get(null);

        // Create a mock AccessorFactory.
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        // Replace the static field with the mock.
        factoryField.set(null, mockFactory);

        // Sample class used only for the method signature – the actual class is irrelevant
        // because we are only checking that the factory receives the correct arguments.
        class Sample {
            public int getTheValue() { return 42; }
        }

        // --- act -------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonStandardGetter(Sample.class, "value", "getTheValue");

        // --- assert ----------------------------------------------------------
        // Verify that the mock factory was asked to add the non‑standard getter with the
        // exact parameters we supplied.
        Mockito.verify(mockFactory).addNonStandardGetter(Sample.class, "value", "getTheValue");

        // --- cleanup ---------------------------------------------------------
        // Restore the original factory to avoid side‑effects for other tests.
        factoryField.set(null, originalFactory);
    }
}
