package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ArrayFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_isObjectFinal_3_SBDTest {

    @Test
    public void testIsObjectFinal() {
        ArrayFactory factory = new ArrayFactory();
        assertTrue("ArrayFactory.isObjectFinal() should return true", factory.isObjectFinal());
    }
}
