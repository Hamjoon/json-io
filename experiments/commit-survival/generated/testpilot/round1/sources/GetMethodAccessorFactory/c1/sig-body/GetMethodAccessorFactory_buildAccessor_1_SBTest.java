package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertNotNull;

public class GetMethodAccessorFactory_buildAccessor_1_SBTest {

    @Test
    public void testBuildAccessor() throws Exception {
        // -----------------------------------------------------------------
        // Helper class whose field will be used for the test
        // -----------------------------------------------------------------
        class TestBean {
            private int value;
        }

        Field field = TestBean.class.getDeclaredField("value");

        // -----------------------------------------------------------------
        // 1) Non‑standard getter supplied via the map – should use that name
        // -----------------------------------------------------------------
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        Map<String, String> fieldToGetter = new HashMap<>();
        fieldToGetter.put("value", "customGetValue");
        nonStandardGetters.put(TestBean.class, fieldToGetter);

        try (MockedStatic<Accessor> mocked = Mockito.mockStatic(Accessor.class)) {
            // Stub the static factory method – we only care that it is called
            mocked.when(() -> Accessor.createMethodAccessor(Mockito.any(Field.class),
                                                            Mockito.anyString(),
                                                            Mockito.anyString()))
                  .thenReturn(Mockito.mock(Accessor.class));

            Accessor accessor = new GetMethodAccessorFactory()
                    .buildAccessor(field, nonStandardGetters, "uniqueField1");

            // Verify that the accessor was created with the custom method name
            mocked.verify(() -> Accessor.createMethodAccessor(field,
                                                              "customGetValue",
                                                              "uniqueField1"));
            assertNotNull("Accessor should not be null when custom getter is used", accessor);
        }

        // -----------------------------------------------------------------
        // 2) No non‑standard getter – should fall back to the conventional name
        // -----------------------------------------------------------------
        Map<Class<?>, Map<String, String>> emptyMap = Collections.emptyMap();

        try (MockedStatic<Accessor> mocked = Mockito.mockStatic(Accessor.class)) {
            mocked.when(() -> Accessor.createMethodAccessor(Mockito.any(Field.class),
                                                            Mockito.anyString(),
                                                            Mockito.anyString()))
                  .thenReturn(Mockito.mock(Accessor.class));

            Accessor accessor = new GetMethodAccessorFactory()
                    .buildAccessor(field, emptyMap, "uniqueField2");

            // Expected conventional getter name: "get" + capitalized field name
            mocked.verify(() -> Accessor.createMethodAccessor(field,
                                                              "getValue",
                                                              "uniqueField2"));
            assertNotNull("Accessor should not be null when default getter is used", accessor);
        }
    }
}
