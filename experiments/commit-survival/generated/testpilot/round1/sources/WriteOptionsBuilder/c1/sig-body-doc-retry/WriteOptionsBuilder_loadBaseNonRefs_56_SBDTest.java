package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_loadBaseNonRefs_56_SBDTest {

    @Test
    public void testLoadBaseNonRefs() {
        // Prepare a set that mimics the content of config/nonRefs.txt
        Set<String> classNames = new HashSet<>(Arrays.asList(
                "java.lang.String",               // a class that definitely exists
                "com.cedarsoftware.io.DoesNotExist" // a class that does NOT exist
        ));

        // Mock static collaborators
        try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
             MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class);
             MockedStatic<WriteOptionsBuilder> builderMock = Mockito.mockStatic(WriteOptionsBuilder.class,
                     Mockito.CALLS_REAL_METHODS)) {

            // 1️⃣ Stub MetaUtils.loadSetDefinition to return our prepared set
            metaMock.when(() -> MetaUtils.loadSetDefinition("config/nonRefs.txt"))
                    .thenReturn(classNames);

            // 2️⃣ Stub ClassUtilities.forName – return String.class for the known name,
            //    and null for the unknown name (simulating a missing class)
            classUtilMock.when(() -> ClassUtilities.forName("java.lang.String",
                    ClassUtilities.getClassLoader()))
                    .thenReturn(String.class);
            classUtilMock.when(() -> ClassUtilities.forName("com.cedarsoftware.io.DoesNotExist",
                    ClassUtilities.getClassLoader()))
                    .thenReturn(null);

            // 3️⃣ Intercept calls to WriteOptionsBuilder.addPermanentNonRef so we can verify them
            //    (the real implementation is not needed for this test)
            builderMock.when(() -> WriteOptionsBuilder.addPermanentNonRef(Mockito.any()))
                    .thenAnswer(invocation -> null);

            // -----------------------------------------------------------------
            // Act – invoke the method under test
            // -----------------------------------------------------------------
            WriteOptionsBuilder.loadBaseNonRefs();

            // -----------------------------------------------------------------
            // Assert – verify that addPermanentNonRef was called exactly once
            //          with the String class and that no call was made for the
            //          missing class.
            // -----------------------------------------------------------------
            builderMock.verify(() -> WriteOptionsBuilder.addPermanentNonRef(String.class),
                    Mockito.times(1));

            // Ensure no other interactions with addPermanentNonRef occurred
            builderMock.verifyNoMoreInteractions();
        }
    }
}
