package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.StackTraceElementFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class StackTraceElementFactory_isObjectFinal_2_STest {

    @Test
    public void testIsObjectFinal() {
        StackTraceElementFactory factory = new StackTraceElementFactory();
        // StackTraceElement instances are immutable, therefore the factory should report them as final.
        assertTrue("StackTraceElementFactory.isObjectFinal() should return true for immutable StackTraceElement objects",
                factory.isObjectFinal());
    }
}
