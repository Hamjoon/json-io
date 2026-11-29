package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.AliasApplier;
import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.MetaUtils;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ReadOptionsBuilder_loadBaseAliasMappings_51_SBTest {

    // a simple class used for the alias mapping test
    public static class MyClass {}

    @Test
    public void testLoadBaseAliasMappings() {
        // ----- arrange -------------------------------------------------------
        // 1. Prepare the alias map that MetaUtils.loadMapDefinition will return
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put(MyClass.class.getName(), "MyAlias");

        // 2. Mock static methods of MetaUtils
        try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
             // 3. Mock static methods of ClassUtilities
             MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class)) {

            metaMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt"))
                    .thenReturn(aliasMap);

            // ClassUtilities.getClassLoader is used only to pass to forName; any loader works
            ClassLoader dummyLoader = Thread.currentThread().getContextClassLoader();
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class))
                    .thenReturn(dummyLoader);

            // ClassUtilities.forName should resolve our test class name to MyClass.class
            classUtilMock.when(() -> ClassUtilities.forName(MyClass.class.getName(), dummyLoader))
                    .thenReturn(MyClass.class);

            // 4. Create a mock AliasApplier
            AliasApplier aliasApplier = mock(AliasApplier.class);

            // ----- act -----------------------------------------------------------
            ReadOptionsBuilder.loadBaseAliasMappings(aliasApplier);

            // ----- assert --------------------------------------------------------
            // Capture the arguments passed to aliasApplier.apply
            ArgumentCaptor<Class<?>> classCaptor = ArgumentCaptor.forClass(Class.class);
            ArgumentCaptor<String> aliasCaptor = ArgumentCaptor.forClass(String.class);
            verify(aliasApplier, times(4)).apply(classCaptor.capture(), aliasCaptor.capture());

            // Expected classes and aliases
            Class<?>[] expectedClasses = new Class<?>[] {
                    MyClass.class,
                    java.lang.reflect.Array.newInstance(MyClass.class, 0).getClass(),
                    java.lang.reflect.Array.newInstance(java.lang.reflect.Array.newInstance(MyClass.class, 0).getClass(), 0).getClass(),
                    java.lang.reflect.Array.newInstance(
                            java.lang.reflect.Array.newInstance(
                                    java.lang.reflect.Array.newInstance(MyClass.class, 0).getClass(), 0).getClass(), 0).getClass()
            };
            String[] expectedAliases = new String[] {
                    "MyAlias",
                    "MyAlias[]",
                    "MyAlias[][]",
                    "MyAlias[][][]"
            };

            // Verify that each expected pair was applied (order is not guaranteed)
            for (int i = 0; i < expectedClasses.length; i++) {
                assertTrue("Expected class not applied: " + expectedClasses[i],
                        classCaptor.getAllValues().contains(expectedClasses[i]));
                assertTrue("Expected alias not applied: " + expectedAliases[i],
                        aliasCaptor.getAllValues().contains(expectedAliases[i]));
            }
        }
    }
}
