package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.MetaUtils;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.HashSet;
import java.util.Set;

import static org.mockito.Mockito.CALLS_REAL_METHODS;

/**
 * Tests for {@link WriteOptionsBuilder#loadBaseNonRefs()}.
 */
public class WriteOptionsBuilder_loadBaseNonRefs_56_SBTest {

    @Test
    public void testLoadBaseNonRefs() {
        // Prepare a fake set of class names that would be read from config/nonRefs.txt
        Set<String> fakeClassNames = new HashSet<>();
        fakeClassNames.add("java.lang.String");
        fakeClassNames.add("java.util.ArrayList");

        // Mock static collaborators: MetaUtils, ClassUtilities and WriteOptionsBuilder
        try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
             MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class);
             MockedStatic<WriteOptionsBuilder> builderMock = Mockito.mockStatic(WriteOptionsBuilder.class, CALLS_REAL_METHODS)) {

            // 1. MetaUtils.loadSetDefinition(...) returns our fake set
            metaMock.when(() -> MetaUtils.loadSetDefinition("config/nonRefs.txt"))
                    .thenReturn(fakeClassNames);

            // 2. ClassUtilities.forName(...) returns the actual Class objects for the names we supplied
            classUtilMock.when(() -> ClassUtilities.forName(Mockito.eq("java.lang.String"),
                                                          Mockito.any(ClassLoader.class)))
                         .thenReturn(String.class);
            classUtilMock.when(() -> ClassUtilities.forName(Mockito.eq("java.util.ArrayList"),
                                                          Mockito.any(ClassLoader.class)))
                         .thenReturn(java.util.ArrayList.class);

            // Any other class name resolves to null (simulating a missing class)
            classUtilMock.when(() -> ClassUtilities.forName(Mockito.anyString(),
                                                          Mockito.any(ClassLoader.class)))
                         .thenReturn(null);

            // 3. Execute the method under test
            WriteOptionsBuilder.loadBaseNonRefs();

            // 4. Verify that loadBaseNonRefs itself was invoked (the call we just made)
            builderMock.verify(() -> WriteOptionsBuilder.loadBaseNonRefs());

            // 5. Verify that addPermanentNonRef was called for each successfully resolved class
            builderMock.verify(() -> WriteOptionsBuilder.addPermanentNonRef(String.class));
            builderMock.verify(() -> WriteOptionsBuilder.addPermanentNonRef(java.util.ArrayList.class));

            // 6. No other permanent‑non‑ref registrations should have occurred
            builderMock.verifyNoMoreInteractions();
        }
    }
}
