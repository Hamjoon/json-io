package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.EnumClassFactory;
import org.junit.Test;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class EnumClassFactory_fromString_2_SBTest {

    // Simple enum used for testing
    private enum SampleEnum { ONE, TWO }

    @Test
    public void testFromString() throws Exception {
        // Arrange
        EnumClassFactory factory = new EnumClassFactory();
        Method fromString = EnumClassFactory.class.getDeclaredMethod("fromString", Class.class, String.class);
        fromString.setAccessible(true);

        // Act – valid enum constant
        Enum<?> result = (Enum<?>) fromString.invoke(factory, SampleEnum.class, "ONE");

        // Assert – correct enum constant is returned
        assertEquals(SampleEnum.ONE, result);

        // Act & Assert – invalid enum constant should cause IllegalArgumentException wrapped in InvocationTargetException
        try {
            fromString.invoke(factory, SampleEnum.class, "THREE");
            fail("Expected IllegalArgumentException for unknown enum constant");
        } catch (InvocationTargetException ite) {
            assertTrue("Cause should be IllegalArgumentException", ite.getCause() instanceof IllegalArgumentException);
        }

        // Act & Assert – null name should cause NullPointerException wrapped in InvocationTargetException
        try {
            fromString.invoke(factory, SampleEnum.class, null);
            fail("Expected NullPointerException for null enum name");
        } catch (InvocationTargetException ite) {
            assertTrue("Cause should be NullPointerException", ite.getCause() instanceof NullPointerException);
        }
    }
}
