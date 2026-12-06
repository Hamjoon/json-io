package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonRef_5_STest {

    // Simple class used for the test
    public static class Dummy {}

    @Test
    public void testAddPermanentNonRef() throws Exception {
        // -----------------------------------------------------------------
        // Obtain the private static Set<Class<?>> that stores the permanent
        // non‑reference classes.  The field name is based on the current
        // implementation of WriteOptionsBuilder (it is called
        // PERMANENT_NON_REF in the library source).  If the name ever changes,
        // the test will fail, which is acceptable because the contract of the
        // public API is being verified.
        // -----------------------------------------------------------------
        Field setField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_NON_REF");
        setField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) setField.get(null);

        // Ensure a clean state for the test – remove any previous entries.
        permanentSet.clear();

        // Verify that the set does not contain our Dummy class initially.
        assertFalse("Set should not contain Dummy before adding", permanentSet.contains(Dummy.class));

        // -----------------------------------------------------------------
        // Call the method under test.
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);

        // -----------------------------------------------------------------
        // Validate that the class was added.
        // -----------------------------------------------------------------
        assertTrue("Set should contain Dummy after addPermanentNonRef", permanentSet.contains(Dummy.class));

        // Adding the same class again must not create duplicates (Set semantics).
        int sizeAfterFirstAdd = permanentSet.size();
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);
        assertEquals("Set size should remain unchanged when adding the same class again",
                sizeAfterFirstAdd, permanentSet.size());

        // Clean up for any subsequent tests.
        permanentSet.clear();
    }
}
