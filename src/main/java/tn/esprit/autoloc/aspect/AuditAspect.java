package tn.esprit.autoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/** Audit : trace les opérations qui modifient les données (création, modification, suppression, affectation). */
@Aspect
@Component
@Slf4j
public class AuditAspect {

    @AfterReturning("tn.esprit.autoloc.aspect.ServicePointcuts.methodesDeModification()")
    public void auditer(JoinPoint joinPoint) {
        log.info("[AUDIT] Opération de modification réussie : {}.{}()",
                joinPoint.getTarget().getClass().getSimpleName(),
                joinPoint.getSignature().getName());
    }
}
