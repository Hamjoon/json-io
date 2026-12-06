package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_failOnUnknownType_29_SBTest {

    @Test
    public void testFailOnUnknownType() {
        // default builder – the flag should be false (the library default)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("Default failOnUnknownType should be false", defaultOptions.isFailOnUnknownType());

        // explicitly enable the flag
        ReadOptions enabledOptions = new ReadOptionsBuilder()
                .failOnUnknownType(true)
                .build();
        assertTrue("failOnUnknownType should be true after enabling", enabledOptions.isFailOnUnknownType());

        // explicitly disable the flag again
        ReadOptions disabledOptions = new ReadOptionsBuilder()
                .failOnUnknownType(false)
                .build();
        assertFalse("failOnUnknownType should be false after disabling", disabledOptions.isFailOnUnknownType());
    }
}
