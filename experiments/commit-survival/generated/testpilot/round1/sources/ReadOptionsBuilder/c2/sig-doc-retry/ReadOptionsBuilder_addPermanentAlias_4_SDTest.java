package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentAlias_4_SDTest {

    /**
     * Simple class used only for alias registration in this test.
     */
    public static class SampleClass {
    }

    @Test
    public void testAddPermanentAlias() {
        // The MetaUtils method that resolves an alias now requires a ClassLoader argument.
        ClassLoader loader = Thread.currentThread().getContextClassLoader();

        // Ensure the alias is not already registered (should be null before we add it)
        assertNull("Alias should not exist before registration",
                MetaUtils.getClassFromAlias("SampleAlias", loader));

        // Register a permanent alias for SampleClass
        ReadOptionsBuilder.addPermanentAlias(SampleClass.class, "SampleAlias");

        // Verify that the alias now resolves to the correct class
        Class<?> resolved = MetaUtils.getClassFromAlias("SampleAlias", loader);
        assertNotNull("Alias should resolve to a class after registration", resolved);
        assertEquals("Resolved class should be SampleClass", SampleClass.class, resolved);
    }
}
