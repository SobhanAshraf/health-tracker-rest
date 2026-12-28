package ie.setu.architecture

import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.core.importer.ImportOption
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import org.junit.jupiter.api.Test

class ArchitectureTest {

    private val classes = ClassFileImporter()
        .withImportOption(ImportOption.DoNotIncludeTests())
        .importPackages("ie.setu")

    @Test
    fun `services do not depend on the web framework`() {
        noClasses().that().resideInAPackage("..services..")
            .should().dependOnClassesThat().resideInAPackage("io.javalin..")
            .check(classes)
    }

    @Test
    fun `controllers do not access tables directly`() {
        noClasses().that().resideInAPackage("..controllers..")
            .should().dependOnClassesThat().resideInAPackage("..domain.db..")
            .check(classes)
    }

    @Test
    fun `domain does not depend on upper layers`() {
        noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage("..controllers..", "..services..")
            .check(classes)
    }
}
