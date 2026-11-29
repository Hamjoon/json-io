package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ConvertableFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConvertableFactory_isObjectFinal_3_SBTest {

    @Test
    public void testIsObjectFinal() {
        // ConvertableFactory requires a Class argument in its constructor.
        // Use String.class as a concrete type for the generic parameter.
        ConvertableFactory<String> factory = new ConvertableFactory<String>(String.class) {
            // No additional implementation needed for this test.
        };

        // The method is expected to always return true.
        assertTrue("ConvertableFactory.isObjectFinal() should return true", factory.isObjectFinal());
    }
}
