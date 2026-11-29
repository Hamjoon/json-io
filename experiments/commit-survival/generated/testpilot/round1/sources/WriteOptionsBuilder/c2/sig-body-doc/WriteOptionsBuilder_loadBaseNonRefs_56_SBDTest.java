package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MetaUtils.class, WriteOptionsBuilder.class})
public class WriteOptionsBuilder_loadBaseNonRefs_56_SBDTest {

    @Test
    public void testLoadBaseNonRefs() throws Exception {
        // Arrange – mock the static MetaUtils call to return a controlled set of class names
        PowerMockito.mockStatic(MetaUtils.class);
        Set<String> fakeClassNames = new HashSet<>();
        fakeClassNames.add("java.lang.String");               // a class that definitely exists
        PowerMockito.when(MetaUtils.loadSetDefinition("config/nonRefs.txt"))
                    .thenReturn(fakeClassNames);

        // Spy on WriteOptionsBuilder so we can verify the internal static call
        PowerMockito.spy(WriteOptionsBuilder.class);

        // Act – invoke the method under test
        WriteOptionsBuilder.loadBaseNonRefs();

        // Assert – verify that addPermanentNonRef was called with the expected Class object
        PowerMockito.verifyStatic(WriteOptionsBuilder.class);
        WriteOptionsBuilder.addPermanentNonRef(String.class);
    }
}
