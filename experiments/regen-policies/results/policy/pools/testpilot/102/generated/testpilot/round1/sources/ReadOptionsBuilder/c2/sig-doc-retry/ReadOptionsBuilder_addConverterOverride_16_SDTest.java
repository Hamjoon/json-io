package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addConverterOverride_16_SDTest {

    @Test
    public void testAddConverterOverride() throws Exception {
        // Arrange – create a builder and dummy source/target classes
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        class Source {}
        class Target {}

        // -----------------------------------------------------------------
        // The library’s Convert interface is not visible to the compiler in
        // this version of the code base, therefore we obtain it via reflection
        // and create a proxy instance that implements it.
        // -----------------------------------------------------------------
        Method addMethod = ReadOptionsBuilder.class.getMethod(
                "addConverterOverride",
                Class.class,
                Class.class,
                Object.class);                     // third param is the Convert interface (type erased to Object)

        // The third parameter type of the method is the functional interface we need.
        Class<?> convertInterface = addMethod.getParameterTypes()[2];

        // Create a proxy that implements the Convert interface.
        // The Convert interface has a single method (convert) that receives the source
        // object and a ReadOptions instance and returns the converted object.
        Object convertProxy = Proxy.newProxyInstance(
                convertInterface.getClassLoader(),
                new Class<?>[]{convertInterface},
                (proxy, method, args) -> new Target());

        // Act – invoke the method via reflection (fluent API should return the same builder)
        Object returned = addMethod.invoke(builder, Source.class, Target.class, convertProxy);
        assertSame("addConverterOverride should return the same builder instance", builder, returned);

        // Use reflection to inspect the private converterOverrides field
        Field field = ReadOptionsBuilder.class.getDeclaredField("converterOverrides");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<Class<?>, Object>> overrides =
                (Map<Class<?>, Map<Class<?>, Object>>) field.get(builder);

        // The map must not be null and must contain an entry for our source/target pair
        assertNotNull("converterOverrides map should not be null", overrides);
        assertTrue("converterOverrides should contain the source class key", overrides.containsKey(Source.class));

        Map<Class<?>, Object> inner = overrides.get(Source.class);
        assertNotNull("Inner map for source class should not be null", inner);
        assertTrue("Inner map should contain the target class key", inner.containsKey(Target.class));

        // Verify that the stored Convert instance is the same we supplied
        Object stored = inner.get(Target.class);
        assertSame("Stored Convert instance should be the one supplied", convertProxy, stored);
    }
}
