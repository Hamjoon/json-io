package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

public class RecordFactory_isObjectFinal_1_SBTest {

    @Test
    public void testIsObjectFinal() {
        // RecordFactory uses a singleton instance; use the public INSTANCE field instead of a private constructor.
        RecordFactory factory = RecordFactory.INSTANCE;
        assertTrue("RecordFactory.isObjectFinal() should always return true", factory.isObjectFinal());
    }
}
