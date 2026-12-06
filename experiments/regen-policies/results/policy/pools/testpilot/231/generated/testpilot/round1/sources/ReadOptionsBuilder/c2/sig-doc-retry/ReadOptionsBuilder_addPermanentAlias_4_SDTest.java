package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentAlias_4_SDTest {

    /** Simple class used only for this test */
    private static class DummyClass {}

    @Test
    public void testAddPermanentAlias() {
        // Define an alias for the test class
        final String alias = "DummyAlias";

        // Add the permanent alias – this registers the alias globally via MetaUtils
        ReadOptionsBuilder.addPermanentAlias(DummyClass.class, alias);

        // Verify that the alias can be resolved back to the class
        Class<?> resolved = JsonWriter.getClassFromAlias(alias);
        assertNotNull("Alias should resolve to a class", resolved);
        assertEquals("Alias should resolve to DummyClass", DummyClass.class, resolved);

        // Verify that the class reports the correct alias
        String reportedAlias = JsonWriter.getAlias(DummyClass.class);
        assertNotNull("Class should have an alias", reportedAlias);
        assertEquals("Class alias should match the one we added", alias, reportedAlias);
    }
}
