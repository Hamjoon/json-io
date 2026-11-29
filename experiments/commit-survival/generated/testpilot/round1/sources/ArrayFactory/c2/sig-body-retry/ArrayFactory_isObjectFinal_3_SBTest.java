package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ArrayFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayFactory_isObjectFinal_3_SBTest {

    @Test
    public void testIsObjectFinal() {
        // ArrayFactory requires a Class argument for its generic type.
        // Using Object.class is sufficient for this test, as we only need to
        // verify the behavior of isObjectFinal().
        ArrayFactory<Object> factory = new ArrayFactory<>(Object.class);
        assertTrue("ArrayFactory.isObjectFinal() should return true", factory.isObjectFinal());
    }
}
