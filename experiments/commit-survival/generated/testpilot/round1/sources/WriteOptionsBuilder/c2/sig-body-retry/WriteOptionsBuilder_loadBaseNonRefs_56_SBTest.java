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
import com.cedarsoftware.util.ClassUtilities;          // <-- added
import com.cedarsoftware.util.MetaUtils;              // <-- added
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.MockedStatic;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests the static {@code loadBaseNonRefs()} method of {@link WriteOptionsBuilder}.
 * The test verifies that:
 * <ul>
 *   <li>Classes listed in the mocked {@code nonRefs.txt} are looked up via {@code ClassUtilities.forName}.</li>
 *   <li>When a class is found, {@code WriteOptionsBuilder.addPermanentNonRef(Class)} is invoked.</li>
 *   <li>When a class cannot be resolved, a diagnostic message is printed to {@code System.out}.</li>
 * </ul>
 */
public class WriteOptionsBuilder_loadBaseNonRefs_56_SBTest {

    @Test
    public void testLoadBaseNonRefs() {
        // -----------------------------------------------------------------
        // Arrange – mock the static collaborators used by loadBaseNonRefs()
        // -----------------------------------------------------------------
        Set<String> classNames = new HashSet<>();
        classNames.add("java.lang.String");          // resolvable
        classNames.add("non.existent.Class");        // not resolvable

        // Mock MetaUtils.loadSetDefinition(...), ClassUtilities and WriteOptionsBuilder static methods
        try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
             MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class);
             MockedStatic<WriteOptionsBuilder> builderMock = Mockito.mockStatic(WriteOptionsBuilder.class)) {

            metaMock.when(() -> MetaUtils.loadSetDefinition("config/nonRefs.txt"))
                    .thenReturn(classNames);

            // Mock ClassUtilities.getClassLoader() – return the current context loader
            ClassLoader ctxLoader = Thread.currentThread().getContextClassLoader();
            classUtilMock.when(ClassUtilities::getClassLoader).thenReturn(ctxLoader);

            // Mock ClassUtilities.forName for each entry
            classUtilMock.when(() -> ClassUtilities.forName("java.lang.String", ctxLoader))
                    .thenReturn(String.class);
            classUtilMock.when(() -> ClassUtilities.forName("non.existent.Class", ctxLoader))
                    .thenReturn(null);

            // -----------------------------------------------------------------
            // Capture System.out to verify the diagnostic message for the missing class
            // -----------------------------------------------------------------
            PrintStream originalOut = System.out;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            System.setOut(new PrintStream(baos));

            try {
                // -----------------------------------------------------------------
                // Act – invoke the method under test
                // -----------------------------------------------------------------
                WriteOptionsBuilder.loadBaseNonRefs();

                // -----------------------------------------------------------------
                // Assert – verify that addPermanentNonRef was called correctly
                // -----------------------------------------------------------------
                builderMock.verify(() -> WriteOptionsBuilder.addPermanentNonRef(String.class), Mockito.times(1));
                // No call should be made with a null argument
                builderMock.verify(() -> WriteOptionsBuilder.addPermanentNonRef(null), Mockito.never());

                // -----------------------------------------------------------------
                // Assert – verify the warning message for the undefined class
                // -----------------------------------------------------------------
                String outContent = baos.toString();
                assertThat(outContent,
                        Matchers.containsString(
                                "Class: non.existent.Class undefined.  Cannot be used as non-referenceable class, listed in resources/nonRefs.txt"));
            } finally {
                // Restore original System.out regardless of test outcome
                System.setOut(originalOut);
            }
        }
    }
}
