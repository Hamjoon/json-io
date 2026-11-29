package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Tests for {@link WriteOptionsBuilder#getDefaultWriteOptions()}.
 */
public class WriteOptionsBuilder_getDefaultWriteOptions_1_SBDTest {

    @Test
    public void testGetDefaultWriteOptions() {
        // Obtain the default WriteOptions twice and verify they are the same instance.
        WriteOptions default1 = WriteOptionsBuilder.getDefaultWriteOptions();
        assertNotNull("Default WriteOptions should not be null", default1);
        WriteOptions default2 = WriteOptionsBuilder.getDefaultWriteOptions();
        assertSame("Default WriteOptions should be a singleton", default1, default2);

        // Verify that the default instance is immutable.
        // Find any public setter method (starts with "set") and attempt to invoke it.
        Method setter = null;
        for (Method m : default1.getClass().getMethods()) {
            if (m.getName().startsWith("set") && m.getParameterCount() == 1) {
                setter = m;
                break;
            }
        }
        assertNotNull("Expected at least one setter method on WriteOptions", setter);

        // Prepare a dummy argument appropriate for the setter's parameter type.
        Class<?> paramType = setter.getParameterTypes()[0];
        Object dummyArg;
        if (paramType.isPrimitive()) {
            if (paramType == boolean.class) {
                dummyArg = false;
            } else if (paramType == byte.class) {
                dummyArg = (byte) 0;
            } else if (paramType == short.class) {
                dummyArg = (short) 0;
            } else if (paramType == int.class) {
                dummyArg = 0;
            } else if (paramType == long.class) {
                dummyArg = 0L;
            } else if (paramType == float.class) {
                dummyArg = 0f;
            } else if (paramType == double.class) {
                dummyArg = 0d;
            } else if (paramType == char.class) {
                dummyArg = '\0';
            } else {
                dummyArg = 0; // fallback
            }
        } else {
            dummyArg = null;
        }

        // Attempt to invoke the setter and expect an UnsupportedOperationException.
        try {
            setter.invoke(default1, dummyArg);
            fail("Invoking setter '" + setter.getName() + "' on the default WriteOptions should throw UnsupportedOperationException");
        } catch (InvocationTargetException ite) {
            // The underlying method should throw UnsupportedOperationException.
            assertTrue("Expected UnsupportedOperationException, but got: " + ite.getCause(),
                    ite.getCause() instanceof UnsupportedOperationException);
        } catch (UnsupportedOperationException uoe) {
            // Some implementations may throw directly without wrapping.
            // This is acceptable.
        } catch (Exception e) {
            fail("Unexpected exception when invoking setter: " + e);
        }
    }
}
