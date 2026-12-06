package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentClassFactory(Class, JsonReader.ClassFactory)}.
 */
public class ReadOptionsBuilder_addPermanentClassFactory_2_SDTest {

    /** Simple class used for the factory registration test. */
    public static class TestClass {
        public String value = "default";
    }

    /** Dummy factory that creates a new {@link TestClass} instance. */
    public static class DummyFactory implements JsonReader.ClassFactory {
        // The current JsonReader.ClassFactory interface defines a three‑argument create method.
        @Override
        public Object create(Class<?> cls, Map<String, Object> map, JsonReader jsonReader) {
            return new TestClass();
        }
    }

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // Arrange: create a builder and a dummy factory instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        DummyFactory factory = new DummyFactory();

        // Act: register the factory for TestClass
        builder.addPermanentClassFactory(TestClass.class, factory);

        // Use reflection to obtain the internal map that stores permanent factories.
        Field factoriesField = ReadOptionsBuilder.class.getDeclaredField("classFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, JsonReader.ClassFactory> factoriesMap =
                (Map<String, JsonReader.ClassFactory>) factoriesField.get(builder);

        // Assert: the map contains an entry keyed by the fully‑qualified class name
        // and the value is the exact factory instance we supplied.
        assertThat("Factory map should contain the TestClass entry",
                factoriesMap, Matchers.hasKey(TestClass.class.getName()));
        assertSame("Factory instance should be the one registered",
                factory, factoriesMap.get(TestClass.class.getName()));
    }
}
