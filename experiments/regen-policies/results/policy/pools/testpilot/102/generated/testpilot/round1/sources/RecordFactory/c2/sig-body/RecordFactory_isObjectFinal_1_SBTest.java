package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.RecordFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class RecordFactory_isObjectFinal_1_SBTest {

    @Test
    public void testIsObjectFinal() {
        RecordFactory factory = new RecordFactory();
        assertTrue("RecordFactory.isObjectFinal() should always return true", factory.isObjectFinal());
    }
}
