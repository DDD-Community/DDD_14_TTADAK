package com.ttadak.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.library.dependencies.SliceAssignment;
import com.tngtech.archunit.library.dependencies.SliceIdentifier;
import java.util.List;

/** {@code docs/architecture.md}의 의존 방향. 아직 클래스가 없는 계층이 있어서 검사할 클래스가 없는 규칙도 통과시킨다. */
@AnalyzeClasses(packages = ArchitectureTest.ROOT, importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    static final String ROOT = "com.ttadak";

    @ArchTest
    static final ArchRule 계층의_의존은_한_방향으로만_흐른다 = layeredArchitecture().consideringOnlyDependenciesInLayers()
        .withOptionalLayers(true)
        .layer("presentation")
        .definedBy(ROOT + "..presentation..")
        .layer("application")
        .definedBy(ROOT + "..application..")
        .layer("implement")
        .definedBy(ROOT + "..implement..")
        .layer("infrastructure")
        .definedBy(ROOT + "..infrastructure..")
        .layer("external")
        .definedBy(ROOT + "..external..")
        .layer("listener")
        .definedBy(ROOT + "..listener..")
        .layer("scheduler")
        .definedBy(ROOT + "..scheduler..")
        .whereLayer("presentation")
        .mayNotBeAccessedByAnyLayer()
        // 리스너와 스케줄러는 표현 계층처럼 일을 시작하는 입구라, 응용 계층과 구현 계층을 부른다.
        .whereLayer("listener")
        .mayNotBeAccessedByAnyLayer()
        .whereLayer("scheduler")
        .mayNotBeAccessedByAnyLayer()
        .whereLayer("application")
        .mayOnlyBeAccessedByLayers("presentation", "listener", "scheduler")
        // 외부 연동 계층은 구현 계층의 인터페이스를 구현한다. 인터페이스와 record만인지는 아래의 규칙이 본다.
        .whereLayer("implement")
        .mayOnlyBeAccessedByLayers("presentation", "listener", "scheduler", "application", "external")
        // 응용 계층은 건너뛰기의 예외로 인프라 계층을 참조하지 않는다.
        .whereLayer("infrastructure")
        .mayOnlyBeAccessedByLayers("presentation", "implement")
        // 외부 연동 계층은 Spring이 연결한다.
        .whereLayer("external")
        .mayNotBeAccessedByAnyLayer();

    @ArchTest
    static final ArchRule 외부_연동_계층은_구현_계층의_인터페이스와_record만_참조한다 = noClasses().that()
        .resideInAPackage(ROOT + "..external..")
        .should()
        .dependOnClassesThat(
            JavaClass.Predicates.resideInAPackage(ROOT + "..implement..")
                .and(DescribedPredicate.not(JavaClass.Predicates.INTERFACES))
                .and(DescribedPredicate.not(DescribedPredicate.describe("records", JavaClass::isRecord)))
        )
        .allowEmptyShould(true);

    @ArchTest
    static final ArchRule 도메인_계층은_다른_계층을_참조하지_않는다 = noClasses().that()
        .resideInAPackage(ROOT + "..domain..")
        .should()
        .dependOnClassesThat()
        .resideInAnyPackage(
            ROOT + "..presentation..",
            ROOT + "..application..",
            ROOT + "..implement..",
            ROOT + "..infrastructure..",
            ROOT + "..external..",
            ROOT + "..listener..",
            ROOT + "..scheduler.."
        )
        .allowEmptyShould(true);

    @ArchTest
    static final ArchRule 응용_계층의_클래스는_다른_응용_계층의_클래스를_부르지_않는다 = noClasses().that()
        .resideInAPackage(ROOT + "..application..")
        .should(callAnotherApplicationClass())
        .allowEmptyShould(true);

    @ArchTest
    static final ArchRule 도메인_계층_사이에_순환이_없다 = slices().assignedFrom(domains())
        .should()
        .beFreeOfCycles()
        .ignoreDependency(
            DescribedPredicate.not(JavaClass.Predicates.resideInAPackage(ROOT + "..domain..")),
            DescribedPredicate.alwaysTrue()
        )
        .allowEmptyShould(true);

    @ArchTest
    static final ArchRule 도메인_안의_패키지_사이에_순환이_없다 = slices().matching(ROOT + ".(*).(*)..")
        .should()
        .beFreeOfCycles()
        .allowEmptyShould(true);

    @ArchTest
    static final ArchRule 위_도메인은_아래_도메인을_응용_계층에서_Reader로만_부른다 = noClasses().that()
        .resideInAPackage(ROOT + "..")
        .should(dependOnLowerDomainOtherThanReader())
        .allowEmptyShould(true);

    /** 위에서 아래의 차례. {@code docs/architecture.md}의 "도메인" 그림과 같다. */
    private static final List<String> DOMAIN_ORDER = List.of("member", "material", "section", "study");

    private static SliceAssignment domains() {
        return new SliceAssignment() {

            @Override
            public SliceIdentifier getIdentifierOf(JavaClass javaClass) {
                String packageName = javaClass.getPackageName();
                if (!packageName.startsWith(ROOT + ".")) {
                    return SliceIdentifier.ignore();
                }
                String domain = packageName.substring(ROOT.length() + 1).split("\\.")[0];

                return SliceIdentifier.of(domain);
            }

            @Override
            public String getDescription() {
                return "도메인";
            }

        };
    }

    /** 입력 DTO는 값이라 호출의 대상에서 뺀다. 중첩 클래스는 바깥 클래스와 한 클래스로 본다. */
    private static ArchCondition<JavaClass> callAnotherApplicationClass() {
        DescribedPredicate<JavaClass> application = JavaClass.Predicates.resideInAPackage(ROOT + "..application..");
        DescribedPredicate<JavaClass> dto = JavaClass.Predicates.resideInAPackage(ROOT + "..application..dto..");

        return new ArchCondition<>("call another application class") {

            @Override
            public void check(JavaClass origin, ConditionEvents events) {
                origin.getDirectDependenciesFromSelf()
                    .stream()
                    .filter(dependency -> {
                        JavaClass target = dependency.getTargetClass().getBaseComponentType();

                        return application.test(target) && !dto.test(target)
                            && !outermost(target).equals(outermost(origin));
                    })
                    .forEach(
                        dependency -> events
                            .add(SimpleConditionEvent.satisfied(dependency, dependency.getDescription()))
                    );
            }

        };
    }

    /** 아래 도메인의 기록을 바꾸는 일은 이벤트로 하므로(ADR-0008), 위 도메인은 아래 도메인을 읽기만 한다. */
    private static ArchCondition<JavaClass> dependOnLowerDomainOtherThanReader() {
        DescribedPredicate<JavaClass> application = JavaClass.Predicates.resideInAPackage(ROOT + "..application..");
        DescribedPredicate<JavaClass> implement = JavaClass.Predicates.resideInAPackage(ROOT + "..implement..");

        return new ArchCondition<>("depend on a lower domain other than its Reader") {

            @Override
            public void check(JavaClass origin, ConditionEvents events) {
                int originOrder = domainOrder(origin);
                if (originOrder < 0) {
                    return;
                }
                boolean isApplication = application.test(origin);

                origin.getDirectDependenciesFromSelf()
                    .stream()
                    .filter(dependency -> {
                        JavaClass target = dependency.getTargetClass().getBaseComponentType();
                        if (domainOrder(target) <= originOrder) {
                            return false;
                        }
                        boolean isReader = implement.test(target)
                            && outermost(target).getSimpleName().endsWith("Reader");

                        return !(isApplication && isReader);
                    })
                    .forEach(
                        dependency -> events
                            .add(SimpleConditionEvent.satisfied(dependency, dependency.getDescription()))
                    );
            }

        };
    }

    private static int domainOrder(JavaClass javaClass) {
        String packageName = javaClass.getPackageName();
        if (!packageName.startsWith(ROOT + ".")) {
            return -1;
        }
        String domain = packageName.substring(ROOT.length() + 1).split("\\.")[0];

        return DOMAIN_ORDER.indexOf(domain);
    }

    private static JavaClass outermost(JavaClass javaClass) {
        return javaClass.getEnclosingClass()
            .map(ArchitectureTest::outermost)
            .orElse(javaClass);
    }

}
