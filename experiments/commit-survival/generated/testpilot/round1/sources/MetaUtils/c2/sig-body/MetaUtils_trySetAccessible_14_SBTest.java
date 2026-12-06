package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import java.lang.reflect.AccessibleObject;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MetaUtils#trySetAccessible(AccessibleObject)}.
 */
public class MetaUtils_trySetAccessible_14_SBTest {

    @Test
    public void testTrySetAccessible() {
        // --------------------------------------------------------------------
        // 1) Normal case – the AccessibleObject accepts the request.
        // --------------------------------------------------------------------
        AccessibleObject normal = Mockito.mock(AccessibleObject.class);
        // invoke the method under test – it should simply forward the call.
        MetaUtils.trySetAccessible(normal);
        // verify that setAccessible(true) was indeed called.
        Mockito.verify(normal).setAccessible(true);

        // --------------------------------------------------------------------
        // 2) Exceptional case – setAccessible throws an exception.
        //    The method must swallow the exception and still return normally.
        // --------------------------------------------------------------------
        AccessibleObject throwing = Mockito.mock(AccessibleObject.class);
        // configure the mock to throw when setAccessible(true) is invoked.
        Mockito.doThrow(new RuntimeException("simulated failure"))
               .when(throwing).setAccessible(true);

        // The call must not propagate the exception.
        try {
            MetaUtils.trySetAccessible(throwing);
        } catch (Exception e) {
            fail("MetaUtils.trySetAccessible should ignore exceptions, but threw: " + e);
        }

        // Verify that the method attempted to set accessibility even though it failed.
        Mockito.verify(throwing).setAccessible(true);
    }
}
