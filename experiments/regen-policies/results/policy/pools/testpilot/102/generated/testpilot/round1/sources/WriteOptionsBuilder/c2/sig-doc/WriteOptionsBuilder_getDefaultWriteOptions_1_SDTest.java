package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_getDefaultWriteOptions_1_SDTest {

    @Test
    public void testGetDefaultWriteOptions() {
        // Obtain the default WriteOptions twice
        WriteOptions opt1 = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptions opt2 = WriteOptionsBuilder.getDefaultWriteOptions();

        // The default options must never be null
        assertNotNull("Default WriteOptions should not be null", opt1);

        // The default options are expected to be a singleton – the same instance each call
        assertSame("Default WriteOptions should be a singleton", opt1, opt2);

        // Verify that the default instance is immutable.
        // We look for any public setter‑style method (setXxx) and ensure invoking it throws
        // UnsupportedOperationException. If no such methods exist the test still passes.
        boolean mutableMethodFound = false;
        for (java.lang.reflect.Method m : opt1.getClass().getMethods()) {
            if (m.getName().startsWith("set") && m.getParameterCount() == 1) {
                mutableMethodFound = true;
                try {
                    // Attempt to invoke the setter with a null argument (the value is irrelevant)
                    m.invoke(opt1, new Object[] { null });
                    fail("Invoking setter " + m.getName() + " on default WriteOptions should throw UnsupportedOperationException");
                } catch (java.lang.reflect.InvocationTargetException ite) {
                    // The underlying cause should be UnsupportedOperationException
                    assertTrue("Expected UnsupportedOperationException from setter " + m.getName(),
                               ite.getCause() instanceof UnsupportedOperationException);
                } catch (Exception e) {
                    fail("Unexpected exception when testing immutability: " + e);
                }
            }
        }

        // If no mutable methods are present, the default options are effectively immutable.
        // The assertion below simply records that the check was performed.
        assertTrue("Default WriteOptions immutability check completed", true);
    }
}
