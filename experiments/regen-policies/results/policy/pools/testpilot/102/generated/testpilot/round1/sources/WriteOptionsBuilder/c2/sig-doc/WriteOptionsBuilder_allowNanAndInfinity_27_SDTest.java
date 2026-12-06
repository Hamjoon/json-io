package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

public class WriteOptionsBuilder_allowNanAndInfinity_27_SDTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // Test that enabling the flag results in a true value in the built WriteOptions
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.allowNanAndInfinity(true).build();

        Method getterTrue = optionsTrue.getClass().getMethod("isAllowNanAndInfinity");
        boolean resultTrue = (Boolean) getterTrue.invoke(optionsTrue);
        assertTrue("allowNanAndInfinity(true) should set the flag to true", resultTrue);

        // Test that disabling the flag results in a false value in the built WriteOptions
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.allowNanAndInfinity(false).build();

        Method getterFalse = optionsFalse.getClass().getMethod("isAllowNanAndInfinity");
        boolean resultFalse = (Boolean) getterFalse.invoke(optionsFalse);
        assertFalse("allowNanAndInfinity(false) should set the flag to false", resultFalse);
    }
}
