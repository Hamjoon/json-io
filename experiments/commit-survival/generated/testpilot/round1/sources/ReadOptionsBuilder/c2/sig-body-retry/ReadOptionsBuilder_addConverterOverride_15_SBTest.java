package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.AbstractMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addConverterOverride_15_SBTest {

    @Test
    public void testAddConverterOverride() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Dynamically load the Convert functional interface (it may not be on the compile‑time classpath)
        Class<?> convertClass = Class.forName("com.cedarsoftware.io.Convert");

        // Create a proxy instance that implements Convert<Integer> and performs Integer → String conversion
        Object intToString = Proxy.newProxyInstance(
                convertClass.getClassLoader(),
                new Class[]{convertClass},
                (proxy, method, args) -> {
                    // The single abstract method of Convert receives the source value as its first argument
                    Object source = args[0];
                    return source == null ? null : source.toString();
                });

        // Use reflection to call builder.addConverterOverride(int.class, String.class, <Convert>)
        Method addConverterOverride = ReadOptionsBuilder.class.getMethod(
                "addConverterOverride", Class.class, Class.class, convertClass);
        addConverterOverride.invoke(builder, int.class, String.class, intToString);

        // Use reflection to reach the internal map that stores overrides
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // options has a field named "converterOptions"
        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        // converterOptions has a field named "converterOverrides"
        Field overridesField = converterOptions.getClass().getDeclaredField("converterOverrides");
        overridesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<AbstractMap.SimpleImmutableEntry<Class<?>, Class<?>>, Object> overrides =
                (Map<AbstractMap.SimpleImmutableEntry<Class<?>, Class<?>>, Object>) overridesField.get(converterOptions);

        // Assert – the map contains the expected entry with wrapper class Integer
        AbstractMap.SimpleImmutableEntry<Class<?>, Class<?>> expectedKey =
                new AbstractMap.SimpleImmutableEntry<>(Integer.class, String.class);

        assertTrue("Converter overrides should contain the expected key", overrides.containsKey(expectedKey));
        assertSame("Stored conversion function should be the same instance supplied",
                intToString, overrides.get(expectedKey));
    }
}
