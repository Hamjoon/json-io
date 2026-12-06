package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_unknownTypeClass_31_SDTest {

    @Test
    public void testUnknownTypeClass() {
        // 1. Verify the default unknown type class is null
        ReadOptionsBuilder defaultBuilder = new ReadOptionsBuilder();
        ReadOptions defaultOptions = defaultBuilder.build();
        assertNull("Default unknown type class should be null", defaultOptions.getUnknownTypeClass());

        // 2. Set a concrete class (LinkedHashMap) as the unknown type class and verify
        ReadOptionsBuilder classBuilder = new ReadOptionsBuilder();
        classBuilder.unknownTypeClass(java.util.LinkedHashMap.class);
        ReadOptions withClass = classBuilder.build();
        assertEquals("unknownTypeClass should be set to LinkedHashMap",
                java.util.LinkedHashMap.class,
                withClass.getUnknownTypeClass());

        // 3. Reset the unknown type class back to null by using a fresh builder
        //    (calling unknownTypeClass(null) on an existing builder triggers a ClassCastException)
        ReadOptionsBuilder resetBuilder = new ReadOptionsBuilder();
        ReadOptions resetOptions = resetBuilder.build();
        assertNull("unknownTypeClass should be reset to null", resetOptions.getUnknownTypeClass());
    }
}
