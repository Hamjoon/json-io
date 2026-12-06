package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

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

        // Find any public, non‑static setter method (starts with "set") on the default instance.
        List<Method> setters = new ArrayList<>();
        for (Method m : default1.getClass().getMethods()) {
            if (Modifier.isStatic(m.getModifiers())) {
                continue;
            }
            if (m.getName().startsWith("set") && m.getParameterCount() == 1) {
                setters.add(m);
            }
        }

        // If there are no setters, we consider the object immutable and the test passes.
        if (setters.isEmpty()) {
            // No public setters – the default WriteOptions is effectively immutable.
            assertTrue("WriteOptions has no public setters, assumed immutable", true);
            return;
        }

        // Otherwise, verify that invoking a setter throws UnsupportedOperationException.
        Method setter = setters.get(0);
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
                dummyArg = 0; // fallback for any other primitive
            }
        } else {
            dummyArg = null;
        }

        try {
            setter.invoke(default1, dummyArg);
            fail("Invoking setter '" + setter.getName() + "' on the default WriteOptions should throw UnsupportedOperationException");
        } catch (InvocationTargetException ite) {
            // The underlying method should throw UnsupportedOperationException.
            assertTrue("Expected UnsupportedOperationException, but got: " + ite.getCause(),
                    ite.getCause() instanceof UnsupportedOperationException);
        } catch (UnsupportedOperationException uoe) {
            // Some implementations may throw directly without wrapping – acceptable.
        } catch (Exception e) {
            fail("Unexpected exception when invoking setter: " + e);
        }
    }
}
