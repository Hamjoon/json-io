package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_loadBaseNonRefs_56_SBDTest {

    @Test
    public void testLoadBaseNonRefs() {
        // Arrange – mock the static MetaUtils call to return a controlled set of class names
        try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
             // Spy on WriteOptionsBuilder static methods: call real methods unless stubbed
             MockedStatic<WriteOptionsBuilder> builderMock = Mockito.mockStatic(WriteOptionsBuilder.class,
                     Mockito.CALLS_REAL_METHODS)) {

            Set<String> fakeClassNames = new HashSet<>();
            fakeClassNames.add("java.lang.String"); // a class that definitely exists

            metaMock.when(() -> MetaUtils.loadSetDefinition("config/nonRefs.txt"))
                    .thenReturn(fakeClassNames);

            // Act – invoke the method under test (real implementation)
            WriteOptionsBuilder.loadBaseNonRefs();

            // Assert – verify that addPermanentNonRef was called with the expected Class object
            builderMock.verify(() -> WriteOptionsBuilder.addPermanentNonRef(String.class));
        }
    }
}
