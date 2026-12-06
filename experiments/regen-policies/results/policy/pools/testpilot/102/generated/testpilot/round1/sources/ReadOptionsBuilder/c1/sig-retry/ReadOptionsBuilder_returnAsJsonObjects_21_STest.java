package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_STest {

    @Test
    public void testReturnAsJsonObjects() {
        // By default the flag should be false
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("Default ReadOptions should not return JSON objects",
                    defaultOptions.returnAsJsonObjects());

        // After invoking returnAsJsonObjects() the flag must be true
        ReadOptions jsonObjectOptions = new ReadOptionsBuilder()
                                            .returnAsJsonObjects()
                                            .build();
        assertTrue("ReadOptions should return JSON objects after calling returnAsJsonObjects()",
                   jsonObjectOptions.returnAsJsonObjects());
    }
}
