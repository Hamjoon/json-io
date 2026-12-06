package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.LinkedHashMap;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_unknownTypeClass_31_SBDTest {

    @Test
    public void testUnknownTypeClass() {
        // Create a fresh builder – by default the unknownTypeClass option should be null
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions defaultOptions = builder.build();
        assertNull("Default unknownTypeClass should be null", defaultOptions.getUnknownTypeClass());

        // Set a concrete class and verify that the built options contain it
        builder.unknownTypeClass(LinkedHashMap.class);
        ReadOptions setOptions = builder.build();
        assertEquals("unknownTypeClass should be set to LinkedHashMap",
                LinkedHashMap.class, setOptions.getUnknownTypeClass());

        // Reset the option to null and verify that the change is reflected
        builder.unknownTypeClass(null);
        ReadOptions clearedOptions = builder.build();
        assertNull("unknownTypeClass should be cleared to null", clearedOptions.getUnknownTypeClass());
    }
}
