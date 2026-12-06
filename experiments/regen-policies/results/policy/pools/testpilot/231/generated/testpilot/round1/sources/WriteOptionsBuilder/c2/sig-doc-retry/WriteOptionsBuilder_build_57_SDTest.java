package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_57_SDTest {

    @Test
    public void testBuild() {
        // ----- default options -------------------------------------------------
        // The builder can be instantiated directly – the library does not provide a static
        // builder() method in this version.
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();

        // The defaults are defined by the library; they are asserted here to
        // guarantee that the builder creates a fully‑initialised WriteOptions.
        assertEquals(0, defaultOptions.getVersion());
        assertTrue(defaultOptions.isClassMetadata());
        assertFalse(defaultOptions.isPrettyPrint());
        assertFalse(defaultOptions.isEnumUsingName());
        assertFalse(defaultOptions.isEnumUsingToString());
        assertNull(defaultOptions.getDateFormat());
        assertFalse(defaultOptions.isLongString());
        assertFalse(defaultOptions.isCompact());
        assertTrue(defaultOptions.isReferenceCache());
        assertFalse(defaultOptions.isWriteRootElementName());

        // ----- custom options --------------------------------------------------
        WriteOptions custom = new WriteOptionsBuilder()
                .withVersion(5)
                .withClassMetadata(false)
                .withPrettyPrint(true)
                .withEnumUsingName(true)
                .withEnumUsingToString(false)
                .withDateFormat("yyyy-MM-dd")
                .withLongString(true)
                .withCompact(true)
                .withReferenceCache(false)
                .withWriteRootElementName(true)
                .build();

        assertEquals(5, custom.getVersion());
        assertFalse(custom.isClassMetadata());
        assertTrue(custom.isPrettyPrint());
        assertTrue(custom.isEnumUsingName());
        assertFalse(custom.isEnumUsingToString());
        assertEquals("yyyy-MM-dd", custom.getDateFormat());
        assertTrue(custom.isLongString());
        assertTrue(custom.isCompact());
        assertFalse(custom.isReferenceCache());
        assertTrue(custom.isWriteRootElementName());

        // ----- immutability check -----------------------------------------------
        // Changing the builder after a build must not affect the already built
        // WriteOptions instance.
        WriteOptionsBuilder mutableBuilder = new WriteOptionsBuilder()
                .withVersion(1);
        WriteOptions first = mutableBuilder.build();

        // mutate the builder
        mutableBuilder.withVersion(2);
        WriteOptions second = mutableBuilder.build();

        // first instance must retain the original version
        assertEquals(1, first.getVersion());
        // second instance reflects the new version
        assertEquals(2, second.getVersion());
    }
}
