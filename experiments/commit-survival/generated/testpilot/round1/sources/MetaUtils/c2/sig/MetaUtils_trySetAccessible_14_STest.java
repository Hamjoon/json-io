package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import java.lang.reflect.AccessibleObject;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MetaUtils_trySetAccessible_14_STest {

    @Test
    public void testTrySetAccessible() {
        // Normal case – setAccessible should be called with true
        AccessibleObject normalMock = mock(AccessibleObject.class);
        MetaUtils.trySetAccessible(normalMock);
        verify(normalMock, times(1)).setAccessible(true);

        // Exceptional case – setAccessible throws a SecurityException which must be swallowed
        AccessibleObject exceptionMock = mock(AccessibleObject.class);
        doThrow(new SecurityException("access denied")).when(exceptionMock).setAccessible(true);

        // The call must not propagate the exception
        try {
            MetaUtils.trySetAccessible(exceptionMock);
        } catch (Exception e) {
            fail("MetaUtils.trySetAccessible should swallow SecurityException, but threw: " + e);
        }

        // Verify that setAccessible was still attempted
        verify(exceptionMock, times(1)).setAccessible(true);
    }
}
