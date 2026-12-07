package info.syachiku.beanconflict;

import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.NoUniqueBeanDefinitionException;
import org.springframework.beans.factory.UnsatisfiedDependencyException;
import org.springframework.beans.factory.support.BeanDefinitionOverrideException;

import static info.syachiku.beanconflict.ShippingConfigurations.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ShippingConfigurationsTest {
    @Test
    void sameNameIsRejectedWhileRegisteringDefinitions() {
        var e = assertThrows(BeanDefinitionOverrideException.class,
                () -> start(false, StandardConfig.class, ConflictingExpressConfig.class));

        String existingMethod = e.getExistingDefinition().getFactoryMethodName();
        String newMethod = e.getBeanDefinition().getFactoryMethodName();
        assertEquals("standardShippingFee", e.getBeanName());
        assertEquals(Set.of("standardFee", "expressFee"), Set.of(existingMethod, newMethod));
        System.out.printf("same-name: %s bean=%s existing=%s new=%s%n",
                e.getClass().getSimpleName(), e.getBeanName(), existingMethod, newMethod);
    }

    @Test
    void qualifierAloneCannotRepairADuplicateBeanName() {
        var e = assertThrows(BeanDefinitionOverrideException.class,
                () -> start(false, StandardConfig.class, ConflictingExpressConfig.class,
                        QualifiedConsumerConfig.class));

        assertEquals("standardShippingFee", e.getBeanName());
        System.out.printf("qualifier-only: %s%n", e.getClass().getSimpleName());
    }

    @Test
    void distinctNamesStillRequireAChoiceForSingleInjection() {
        var startupError = assertThrows(UnsatisfiedDependencyException.class,
                () -> start(false, StandardConfig.class, ExpressConfig.class,
                        UnqualifiedConsumerConfig.class));

        var e = assertInstanceOf(NoUniqueBeanDefinitionException.class,
                startupError.getMostSpecificCause());
        assertEquals(Set.of("standardShippingFee", "expressShippingFee"),
                Set.copyOf(e.getBeanNamesFound()));
        System.out.printf("distinct-unqualified: %s candidates=%s%n",
                e.getClass().getSimpleName(), e.getBeanNamesFound());
    }

    @Test
    void distinctNamesAndQualifierInjectExpressShipping() {
        try (var context = start(false, StandardConfig.class, ExpressConfig.class,
                QualifiedConsumerConfig.class)) {
            assertEquals(Set.of("standardShippingFee", "expressShippingFee"),
                    Set.of(context.getBeanNamesForType(ShippingFee.class)));
            assertEquals(500, context.getBean("standardShippingFee", ShippingFee.class).yen());
            int feeYen = context.getBean(Quote.class).feeYen();
            assertEquals(900, feeYen);
            System.out.printf("distinct-qualified: shippingFeeBeans=2 quoteYen=%d%n", feeYen);
        }
    }

    @Test
    void allowingOverridesLeavesOneDefinitionRatherThanBoth() {
        int standardThenExpress = retainedFee(StandardConfig.class, ConflictingExpressConfig.class);
        int expressThenStandard = retainedFee(ConflictingExpressConfig.class, StandardConfig.class);
        assertEquals(Set.of(500, 900), Set.of(standardThenExpress, expressThenStandard));
        System.out.printf("overrides-allowed: shippingFeeBeans=1 standardThenExpress=%d expressThenStandard=%d%n",
                standardThenExpress, expressThenStandard);
    }

    private int retainedFee(Class<?> first, Class<?> second) {
        try (var context = start(true, first, second)) {
            assertEquals(Set.of("standardShippingFee"), Set.of(context.getBeanNamesForType(ShippingFee.class)));
            return context.getBean("standardShippingFee", ShippingFee.class).yen();
        }
    }
}
