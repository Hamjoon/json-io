package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class ReadOptionsBuilder_failOnUnknownType_30_SDUTest {

    @Test
    public void testFailOnUnknownType() throws Exception {
        // Test that enabling the flag results in a ReadOptions with failOnUnknownType == true
        ReadOptions optsTrue = new ReadOptionsBuilder()
                .failOnUnknownType(true)
                .build();

        Field flagFieldTrue = optsTrue.getClass().getDeclaredField("failOnUnknownType");
        flagFieldTrue.setAccessible(true);
        boolean flagValueTrue = (Boolean) flagFieldTrue.get(optsTrue);
        assertTrue("failOnUnknownType should be true when set to true", flagValueTrue);

        // Test that disabling the flag results in a ReadOptions with failOnUnknownType == false
        ReadOptions optsFalse = new ReadOptionsBuilder()
                .failOnUnknownType(false)
                .build();

        Field flagFieldFalse = optsFalse.getClass().getDeclaredField("failOnUnknownType");
        flagFieldFalse.setAccessible(true);
        boolean flagValueFalse = (Boolean) flagFieldFalse.get(optsFalse);
        assertFalse("failOnUnknownType should be false when set to false", flagValueFalse);
    }
}
