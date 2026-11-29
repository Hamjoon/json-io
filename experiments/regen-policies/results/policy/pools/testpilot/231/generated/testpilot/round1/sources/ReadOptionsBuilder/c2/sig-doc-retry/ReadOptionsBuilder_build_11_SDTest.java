package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SDTest {

    @Test
    public void testBuild() {
        // Build the ReadOptions using the builder with its default configuration
        ReadOptions options = new ReadOptionsBuilder().build();

        // Verify that the builder returned a non‑null ReadOptions instance
        assertNotNull("ReadOptions must not be null", options);

        // Verify that each of the configurable components is present (non‑null)
        // The ReadOptions class in json‑io exposes these members as public fields.
        assertNotNull("ArrayFactory must not be null", options.arrayFactory);
        assertNotNull("EnumClassFactory must not be null", options.enumClassFactory);
        assertNotNull("RecordFactory must not be null", options.recordFactory);
        assertNotNull("ThrowableFactory must not be null", options.throwableFactory);
        assertNotNull("InjectorFactory must not be null", options.injectorFactory);
        assertNotNull("FieldFilter must not be null", options.fieldFilter);
        assertNotNull("MetaUtils must not be null", options.metaUtils);
    }
}
