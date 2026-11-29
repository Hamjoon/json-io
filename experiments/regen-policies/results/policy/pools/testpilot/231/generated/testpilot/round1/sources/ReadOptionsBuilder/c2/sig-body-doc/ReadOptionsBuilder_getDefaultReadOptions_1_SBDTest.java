package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_SBDTest {

    @Test
    public void testGetDefaultReadOptions() {
        // Obtain the default ReadOptions twice
        ReadOptions default1 = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions default2 = ReadOptionsBuilder.getDefaultReadOptions();

        // The default instance should never be null
        assertNotNull("Default ReadOptions should not be null", default1);

        // The method should return the same (singleton) instance each time
        assertSame("Consecutive calls should return the same ReadOptions instance",
                default1, default2);
    }
}
