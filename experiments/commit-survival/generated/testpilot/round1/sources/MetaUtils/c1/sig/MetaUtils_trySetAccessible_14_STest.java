package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class MetaUtils_trySetAccessible_14_STest {

    @Test
    public void testTrySetAccessible() throws Exception {
        // -----------------------------------------------------------------
        // 1) Normal case – a real AccessibleObject (Field) should become
        //    accessible after the call.
        // -----------------------------------------------------------------
        class Dummy {
            private int secret = 42;
        }
        Field field = Dummy.class.getDeclaredField("secret");
        // sanity check – the field is not accessible initially
        assertFalse("Pre‑condition: field must not be accessible", field.isAccessible());

        // invoke the method under test
        MetaUtils.trySetAccessible(field);

        // after the call the field must be accessible
        assertTrue("Field should be made accessible", field.isAccessible());

        // -----------------------------------------------------------------
        // 2) Exceptional case – an AccessibleObject that throws a
        //    SecurityException when setAccessible(true) is called.
        //    The utility method must swallow the exception and not re‑throw.
        // -----------------------------------------------------------------
        AccessibleObject mockObj = mock(AccessibleObject.class);
        // configure the mock to throw when setAccessible(true) is invoked
        doThrow(new SecurityException("simulated security restriction"))
                .when(mockObj).setAccessible(true);
        // isAccessible can return false (default for a mock)
        when(mockObj.isAccessible()).thenReturn(false);

        // The call must not propagate the exception
        try {
            MetaUtils.trySetAccessible(mockObj);
        } catch (Exception e) {
            fail("MetaUtils.trySetAccessible should swallow SecurityException, but threw: " + e);
        }

        // Verify that setAccessible(true) was indeed attempted
        verify(mockObj, times(1)).setAccessible(true);
    }
}
