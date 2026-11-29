package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_failOnUnknownType_30_SBUTest {

    @Test
    public void testFailOnUnknownType() throws Exception {
        // true case
        ReadOptions optsTrue = new ReadOptionsBuilder()
                .failOnUnknownType(true)
                .build();

        // false case
        ReadOptions optsFalse = new ReadOptionsBuilder()
                .failOnUnknownType(false)
                .build();

        // Use reflection to read the private flag (covers both possible getter names)
        Field flagField = ReadOptions.class.getDeclaredField("failOnUnknownType");
        flagField.setAccessible(true);

        boolean trueFlag = (Boolean) flagField.get(optsTrue);
        boolean falseFlag = (Boolean) flagField.get(optsFalse);

        assertTrue("failOnUnknownType should be true when set to true", trueFlag);
        assertFalse("failOnUnknownType should be false when set to false", falseFlag);
    }
}
