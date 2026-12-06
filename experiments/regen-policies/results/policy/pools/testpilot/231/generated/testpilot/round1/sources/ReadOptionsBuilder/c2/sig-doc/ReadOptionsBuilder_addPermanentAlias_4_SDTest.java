package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentAlias_4_SDTest {

    /** Simple class used only for this test */
    private static class DummyClass {}

    @Test
    public void testAddPermanentAlias() {
        // Define an alias for the test class
        final String alias = "DummyAlias";

        // Ensure the alias is not already present (clean state)
        // (MetaUtils may already contain entries; we only care about our specific alias)
        Class<?> preExisting = MetaUtils.getClassFromAlias(alias);
        if (preExisting != null) {
            // If something else is mapped, remove it to avoid false positives.
            // MetaUtils does not expose a public removal API, so we skip this step;
            // the test will still be valid because we compare against our class.
        }

        // Add the permanent alias
        ReadOptionsBuilder.addPermanentAlias(DummyClass.class, alias);

        // Verify that the alias can be resolved back to the class
        Class<?> resolved = MetaUtils.getClassFromAlias(alias);
        assertNotNull("Alias should resolve to a class", resolved);
        assertEquals("Alias should resolve to DummyClass", DummyClass.class, resolved);

        // Verify that the class reports the correct alias
        String reportedAlias = MetaUtils.getAlias(DummyClass.class);
        assertNotNull("Class should have an alias", reportedAlias);
        assertEquals("Class alias should match the one we added", alias, reportedAlias);
    }
}
