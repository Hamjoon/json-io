package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsNativeJsonObjects_20_SDUTest {

    @Test
    public void testReturnAsNativeJsonObjects() {
        // Default builder should produce a ReadOptions with the flag disabled
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("By default, returnAsNativeJsonObjects should be false",
                defaultOptions.isReturnAsNativeJsonObjects());

        // After invoking returnAsNativeJsonObjects(), the flag must be enabled
        ReadOptions nativeOptions = new ReadOptionsBuilder()
                .returnAsNativeJsonObjects()
                .build();
        assertTrue("After calling returnAsNativeJsonObjects(), the flag must be true",
                nativeOptions.isReturnAsNativeJsonObjects());
    }
}
