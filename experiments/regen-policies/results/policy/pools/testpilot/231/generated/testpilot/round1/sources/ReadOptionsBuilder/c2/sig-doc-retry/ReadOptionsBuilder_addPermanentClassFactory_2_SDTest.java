package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import java.util.Map;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentClassFactory(Class, JsonReader.ClassFactory)}.
 */
public class ReadOptionsBuilder_addPermanentClassFactory_2_SDTest {

    /** Simple POJO used only for the test. */
    public static class Dummy {
        public String value = "dummy";
    }

    /** Minimal {@link JsonReader.ClassFactory} implementation that creates a {@link Dummy}. */
    private static final JsonReader.ClassFactory DUMMY_FACTORY = new JsonReader.ClassFactory() {
        @Override
        public Object createInstance(Map<String, Object> map) {
            return new Dummy();
        }
    };

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // Arrange – obtain the private static map that holds permanent factories.
        Field factoriesField = JsonReader.class.getDeclaredField("PERMANENT_CLASS_FACTORIES");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> permanentFactories =
                (Map<Class<?>, JsonReader.ClassFactory>) factoriesField.get(null);

        // Ensure a clean state before the test runs.
        permanentFactories.remove(Dummy.class);

        // Act – add the factory via the builder.
        new ReadOptionsBuilder()
                .addPermanentClassFactory(Dummy.class, DUMMY_FACTORY);

        // Assert – the factory is now registered in the permanent map.
        assertTrue("Permanent factories should contain Dummy class",
                permanentFactories.containsKey(Dummy.class));
        assertSame("The registered factory must be the same instance that was added",
                DUMMY_FACTORY, permanentFactories.get(Dummy.class));

        // Clean‑up – remove the entry so other tests are not affected.
        permanentFactories.remove(Dummy.class);
    }
}
