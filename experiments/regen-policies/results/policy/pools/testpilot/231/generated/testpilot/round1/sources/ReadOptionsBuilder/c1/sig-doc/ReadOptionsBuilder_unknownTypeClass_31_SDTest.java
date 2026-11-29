package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_unknownTypeClass_31_SDTest {

    @Test
    public void testUnknownTypeClass() {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // By default the unknown type class should be null
        ReadOptions defaultOptions = builder.build();
        assertNull("Default unknown type class should be null", defaultOptions.getUnknownTypeClass());

        // Set a concrete class (LinkedHashMap) as the unknown type class
        builder.unknownTypeClass(java.util.LinkedHashMap.class);
        ReadOptions withClass = builder.build();
        assertEquals("unknownTypeClass should be set to LinkedHashMap",
                java.util.LinkedHashMap.class,
                withClass.getUnknownTypeClass());

        // Reset the unknown type class back to null
        builder.unknownTypeClass(null);
        ReadOptions resetOptions = builder.build();
        assertNull("unknownTypeClass should be reset to null", resetOptions.getUnknownTypeClass());
    }
}
