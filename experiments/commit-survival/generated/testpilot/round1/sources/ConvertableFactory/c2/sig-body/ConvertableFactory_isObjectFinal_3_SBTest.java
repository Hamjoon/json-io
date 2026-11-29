package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ConvertableFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConvertableFactory_isObjectFinal_3_SBTest {

    @Test
    public void testIsObjectFinal() {
        // ConvertableFactory may be abstract; create an anonymous concrete instance.
        ConvertableFactory factory = new ConvertableFactory() {
            // No additional implementation needed for this test.
        };

        // The method is expected to always return true.
        assertTrue("ConvertableFactory.isObjectFinal() should return true", factory.isObjectFinal());
    }
}
