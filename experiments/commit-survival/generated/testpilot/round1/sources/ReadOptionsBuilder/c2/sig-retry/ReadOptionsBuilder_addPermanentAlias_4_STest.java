package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.util.MetaUtils;   // corrected import
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentAlias(Class, String)}.
 */
public class ReadOptionsBuilder_addPermanentAlias_4_STest {

    /** Simple class used as the source for the alias. */
    public static class DummyClass {
        // no content needed
    }

    @Test
    public void testAddPermanentAlias() {
        // The alias we will register for DummyClass
        final String alias = "DummyAlias";

        // Register the permanent alias
        ReadOptionsBuilder.addPermanentAlias(DummyClass.class, alias);

        // Verify that MetaUtils now knows the alias for the class
        String retrievedAlias = MetaUtils.getClassAlias(DummyClass.class);
        assertEquals("MetaUtils should return the alias that was registered", alias, retrievedAlias);

        // Verify that the alias can be resolved back to the original class
        Class<?> resolvedClass = MetaUtils.getClassForAlias(alias);
        assertEquals("MetaUtils should resolve the alias back to the original class",
                DummyClass.class, resolvedClass);
    }
}
