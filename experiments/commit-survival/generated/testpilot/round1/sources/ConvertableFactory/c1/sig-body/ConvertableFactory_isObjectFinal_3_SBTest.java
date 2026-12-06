package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ConvertableFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code isObjectFinal()} method of {@link ConvertableFactory}.
 */
public class ConvertableFactory_isObjectFinal_3_SBTest {

    @Test
    public void testIsObjectFinal() {
        // Use a real‑method mock in case ConvertableFactory is abstract.
        ConvertableFactory factory = Mockito.mock(ConvertableFactory.class, Mockito.CALLS_REAL_METHODS);
        assertTrue("ConvertableFactory.isObjectFinal() should return true", factory.isObjectFinal());
    }
}
