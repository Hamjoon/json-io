package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_failOnUnknownType_30_STest {

    @Test
    public void testFailOnUnknownType() {
        // default builder – the flag should be true (the library defaults to failing on unknown types)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertTrue("Default failOnUnknownType should be true", defaultOptions.isFailOnUnknownType());

        // explicitly enable the flag
        ReadOptions enabledOptions = new ReadOptionsBuilder()
                .failOnUnknownType(true)
                .build();
        assertTrue("failOnUnknownType(true) should set the flag to true", enabledOptions.isFailOnUnknownType());

        // explicitly disable the flag (should be false again)
        ReadOptions disabledOptions = new ReadOptionsBuilder()
                .failOnUnknownType(false)
                .build();
        assertFalse("failOnUnknownType(false) should set the flag to false", disabledOptions.isFailOnUnknownType());
    }
}
