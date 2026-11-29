package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.StackTraceElementFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class StackTraceElementFactory_isObjectFinal_2_SBTest {

    @Test
    public void testIsObjectFinal() {
        StackTraceElementFactory factory = new StackTraceElementFactory();
        assertTrue("StackTraceElementFactory.isObjectFinal() should return true", factory.isObjectFinal());
    }
}
