package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

public class RecordFactory_isObjectFinal_1_SBTest {

    @Test
    public void testIsObjectFinal() {
        // RecordFactory uses a singleton pattern with a private constructor.
        // Access the shared instance via the public static field.
        RecordFactory factory = RecordFactory.INSTANCE;
        boolean result = factory.isObjectFinal();
        assertTrue("RecordFactory.isObjectFinal() should return true", result);
    }
}
