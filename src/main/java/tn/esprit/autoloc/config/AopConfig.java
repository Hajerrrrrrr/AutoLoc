package tn.esprit.autoloc.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Active la programmation orientée aspect (AOP) avec AspectJ.
 * proxyTargetClass = true : les services sont proxifiés par héritage de classe (CGLIB).
 */
@Configuration
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class AopConfig {
}
