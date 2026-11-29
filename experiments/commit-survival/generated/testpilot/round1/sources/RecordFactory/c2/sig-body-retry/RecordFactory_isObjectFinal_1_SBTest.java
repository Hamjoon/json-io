package com.cedarsoftware.io.factory;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;

public class RecordFactory_isObjectFinal_1_SBTest {

    @Test
    public void testIsObjectFinal() throws Exception {
        // RecordFactory has a private constructor, so we obtain an instance via reflection.
        Constructor<RecordFactory> ctor = RecordFactory.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        RecordFactory factory = ctor.newInstance();

        assertTrue("RecordFactory.isObjectFinal() should always return true", factory.isObjectFinal());
    }
}
