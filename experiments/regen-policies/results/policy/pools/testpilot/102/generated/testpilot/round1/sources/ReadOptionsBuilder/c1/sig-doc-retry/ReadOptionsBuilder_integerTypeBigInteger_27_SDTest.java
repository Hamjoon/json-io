package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.math.BigInteger;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBigInteger_27_SDTest {

    @Test
    public void testIntegerTypeBigInteger() throws Exception {
        // Build ReadOptions with integer type set to BigInteger
        ReadOptions options = new ReadOptionsBuilder()
                                    .integerTypeBigInteger()
                                    .build();

        // Retrieve the integer type via reflection (covers library versions that
        // expose a getter or only a private field)
        Class<?> integerType;
        try {
            // Preferred: public getter
            Method getter = options.getClass().getMethod("getIntegerType");
            integerType = (Class<?>) getter.invoke(options);
        } catch (NoSuchMethodException e) {
            // Fallback: private field named "integerType"
            Field field = options.getClass().getDeclaredField("integerType");
            field.setAccessible(true);
            integerType = (Class<?>) field.get(options);
        }

        // Verify that the integer type is indeed BigInteger
        assertEquals("Integer type should be BigInteger when integerTypeBigInteger() is used",
                     BigInteger.class,
                     integerType);
    }
}
