package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.RecordFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class RecordFactory_isObjectFinal_2_STest {

    @Test
    public void testIsObjectFinal() {
        RecordFactory factory = new RecordFactory();
        // RecordFactory is intended for Java records, which are implicitly final.
        // The isObjectFinal() method should therefore return true.
        assertTrue("RecordFactory.isObjectFinal() should return true for record handling", factory.isObjectFinal());
    }
}
