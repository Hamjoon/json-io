package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Resolver#createInstance(com.cedarsoftware.io.JsonObject)}.
 */
public class Resolver_createInstance_12_SDTest {

    /** Simple POJO used for instance creation verification. */
    public static class Foo {
        public Foo() { }
    }

    /**
     * Minimal concrete implementation of the abstract {@link Resolver}
     * that provides the required abstract methods with straightforward
     * default behaviour. This is sufficient for exercising {@code createInstance}
     * in the unit test.
     */
    private static class TestResolver extends Resolver {

        public TestResolver(JsonReader reader, Class<?> javaType) {
            super(reader, javaType);
        }

        @Override
        public Class<?> resolveClass(String className) {
            try {
                return Class.forName(className);
            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        public Class<?> resolveClass(Class<?> clazz) {
            return clazz;
        }

        @Override
        public Object resolveObject(Object obj) {
            return obj;
        }

        @Override
        public Enum<?> resolveEnum(Class<? extends Enum> enumClass, String name) {
            return Enum.valueOf((Class) enumClass, name);
        }

        @Override
        public Enum<?> resolveEnum(Class<? extends Enum> enumClass, int ordinal) {
            Enum<?>[] values = enumClass.getEnumConstants();
            if (ordinal < 0 || ordinal >= values.length) {
                throw new IllegalArgumentException("Invalid ordinal for enum " + enumClass);
            }
            return values[ordinal];
        }

        @Override
        public ClassLoader resolveClassLoader(ClassLoader cl) {
            return cl;
        }
    }

    @Test
    public void testCreateInstance() {
        // ------------------------------------------------------------
        // Arrange – a mock JsonReader (its behaviour is not needed here)
        // ------------------------------------------------------------
        JsonReader mockReader = Mockito.mock(JsonReader.class);

        // ------------------------------------------------------------
        // 1) When the JsonObject contains an explicit '@type' entry,
        //    Resolver must honour that type even if a different javaType
        //    was supplied to the Resolver constructor.
        // ------------------------------------------------------------
        Resolver resolverWithOverride = new TestResolver(mockReader, Object.class);
        JsonObject jsonWithType = new JsonObject();
        jsonWithType.put("@type", Foo.class.getName());

        Object overriddenInstance = resolverWithOverride.createInstance(jsonWithType);
        assertThat("Instance should be of the type declared in '@type'",
                overriddenInstance, Matchers.instanceOf(Foo.class));

        // ------------------------------------------------------------
        // 2) When the JsonObject does NOT contain '@type', Resolver must
        //    fall back to the javaType supplied at construction time.
        // ------------------------------------------------------------
        Resolver resolverWithDefault = new TestResolver(mockReader, Foo.class);
        JsonObject jsonWithoutType = new JsonObject(); // empty map

        Object defaultInstance = resolverWithDefault.createInstance(jsonWithoutType);
        assertThat("Instance should be of the default javaType supplied to Resolver",
                defaultInstance, Matchers.instanceOf(Foo.class));
    }
}
