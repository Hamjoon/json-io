package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAlias_2_SDTest {

    @Test
    public void testAddPermanentAlias() {
        // A simple class to use for the alias test
        class Dummy {}

        // Verify that the alias is not present before we add it
        WriteOptions before = WriteOptionsBuilder.builder().build();
        assertFalse("Alias should not exist before adding it",
                before.getClassAliases().containsKey("DummyAlias"));

        // Add a permanent alias for Dummy
        WriteOptionsBuilder.addPermanentAlias(Dummy.class, "DummyAlias");

        // Build a new WriteOptions instance – it should contain the permanent alias
        WriteOptions after = WriteOptionsBuilder.builder().build();
        assertTrue("Alias should exist after adding it",
                after.getClassAliases().containsKey("DummyAlias"));
        assertEquals("Alias should map to the correct class",
                Dummy.class, after.getClassAliases().get("DummyAlias"));
    }
}
