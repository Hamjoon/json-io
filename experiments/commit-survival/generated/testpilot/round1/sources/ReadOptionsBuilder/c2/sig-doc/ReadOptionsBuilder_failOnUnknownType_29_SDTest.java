package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_failOnUnknownType_29_SDTest {

    @Test
    public void testFailOnUnknownType() throws Exception {
        // ----- true case ----------------------------------------------------
        ReadOptions optionsTrue = new ReadOptionsBuilder()
                .failOnUnknownType(true)
                .build();

        Field flagFieldTrue = ReadOptions.class.getDeclaredField("failOnUnknownType");
        flagFieldTrue.setAccessible(true);
        Object valueTrue = flagFieldTrue.get(optionsTrue);
        assertTrue("failOnUnknownType should be true when set to true", (Boolean) valueTrue);

        // ----- false case ---------------------------------------------------
        ReadOptions optionsFalse = new ReadOptionsBuilder()
                .failOnUnknownType(false)
                .build();

        Field flagFieldFalse = ReadOptions.class.getDeclaredField("failOnUnknownType");
        flagFieldFalse.setAccessible(true);
        Object valueFalse = flagFieldFalse.get(optionsFalse);
        assertFalse("failOnUnknownType should be false when set to false", (Boolean) valueFalse);
    }
}
