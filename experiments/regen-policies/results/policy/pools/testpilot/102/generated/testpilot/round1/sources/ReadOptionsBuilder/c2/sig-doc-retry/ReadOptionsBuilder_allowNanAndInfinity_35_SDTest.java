package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_allowNanAndInfinity_35_SDTest {

    @Test
    public void testAllowNanAndInfinity() {
        // default (no call) should be false
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("Default allowNanAndInfinity should be false", defaultOptions.isAllowNanAndInfinity());

        // explicitly enable
        ReadOptions enabled = new ReadOptionsBuilder()
                .allowNanAndInfinity(true)
                .build();
        assertTrue("allowNanAndInfinity(true) should enable the flag", enabled.isAllowNanAndInfinity());

        // explicitly disable
        ReadOptions disabled = new ReadOptionsBuilder()
                .allowNanAndInfinity(false)
                .build();
        assertFalse("allowNanAndInfinity(false) should disable the flag", disabled.isAllowNanAndInfinity());

        // chaining: later call overrides earlier call
        ReadOptions chained = new ReadOptionsBuilder()
                .allowNanAndInfinity(true)
                .allowNanAndInfinity(false)
                .build();
        assertFalse("Later call to allowNanAndInfinity should override earlier call", chained.isAllowNanAndInfinity());
    }
}
