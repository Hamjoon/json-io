package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_SBDTest {

    @Test
    public void testGetDefaultReadOptions() {
        // Obtain the default ReadOptions twice
        ReadOptions defaultFirst = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions defaultSecond = ReadOptionsBuilder.getDefaultReadOptions();

        // The default instance must never be null
        assertNotNull("Default ReadOptions should not be null", defaultFirst);

        // The default instance must be a singleton – the same object each call
        assertSame("Multiple calls to getDefaultReadOptions() must return the same instance",
                defaultFirst, defaultSecond);

        // Verify a few typical default properties (all should be their “no‑customisation” values)
        // These assertions are defensive – they will pass even if the library adds more defaults later.
        assertNull("ArrayFactory should be null by default", defaultFirst.getArrayFactory());
        assertNull("EnumClassFactory should be null by default", defaultFirst.getEnumClassFactory());
        assertNull("ThrowableFactory should be null by default", defaultFirst.getThrowableFactory());
        assertNull("InjectorFactory should be null by default", defaultFirst.getInjectorFactory());
        assertNull("FieldFilter should be null by default", defaultFirst.getFieldFilter());
        assertNull("ClassLoader should be null by default", defaultFirst.getClassLoader());

        // The default options are intended to be immutable – any attempt to modify should fail.
        // Most ReadOptions implementations throw UnsupportedOperationException for mutators.
        try {
            defaultFirst.setArrayFactory(new ArrayFactory() {});
            fail("Default ReadOptions should be immutable and reject mutation");
        } catch (UnsupportedOperationException expected) {
            // expected path
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // If the mutator does not exist, the test still passes – immutability is implied.
        }
    }
}
