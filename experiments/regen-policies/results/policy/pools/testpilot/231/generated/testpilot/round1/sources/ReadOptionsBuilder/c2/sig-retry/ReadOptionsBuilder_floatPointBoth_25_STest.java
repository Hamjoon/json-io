package com.cedarsoftware.io;

import com.cedarsoftware.util.io.FloatPointMode;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_25_STest {

    @Test
    public void testFloatPointBoth() throws Exception {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – invoke the method under test and verify fluent return
        ReadOptionsBuilder returned = builder.floatPointBoth();
        assertSame("floatPointBoth() should return the same builder instance for chaining", builder, returned);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert – the internal FloatPointMode must be set to BOTH
        // (the field name in ReadOptions is "floatPointMode"; use reflection to avoid
        //  depending on a public getter that may not exist)
        Field modeField = ReadOptions.class.getDeclaredField("floatPointMode");
        modeField.setAccessible(true);
        Object modeValue = modeField.get(options);

        assertNotNull("floatPointMode field should not be null after calling floatPointBoth()", modeValue);
        assertEquals("floatPointMode should be set to FloatPointMode.BOTH",
                FloatPointMode.BOTH, modeValue);
    }
}
