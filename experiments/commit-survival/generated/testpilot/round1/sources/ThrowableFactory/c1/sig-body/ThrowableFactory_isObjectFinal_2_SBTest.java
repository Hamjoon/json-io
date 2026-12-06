package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ThrowableFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThrowableFactory_isObjectFinal_2_SBTest {

    @Test
    public void testIsObjectFinal() {
        ThrowableFactory factory = new ThrowableFactory();
        boolean result = factory.isObjectFinal();
        assertFalse("ThrowableFactory.isObjectFinal() should return false", result);
    }
}
