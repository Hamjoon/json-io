package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsNativeJsonObjects_20_SDTest {

    @Test
    public void testReturnAsNativeJsonObjects() {
        // By default the flag should be false
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("Default ReadOptions should not return native JSON objects",
                    defaultOptions.returnAsNativeJsonObjects());

        // After invoking returnAsNativeJsonObjects() the flag must be true
        ReadOptions nativeOptions = new ReadOptionsBuilder()
                                        .returnAsNativeJsonObjects()
                                        .build();
        assertTrue("ReadOptions should return native JSON objects after calling returnAsNativeJsonObjects()",
                   nativeOptions.returnAsNativeJsonObjects());
    }
}
