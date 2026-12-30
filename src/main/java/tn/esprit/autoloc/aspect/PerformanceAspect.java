package tn.esprit.autoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/** @Around : mesure le temps d'exécution de chaque méthode de service. */
@Aspect
@Component
@Slf4j
public class PerformanceAspect {

    private static final long SEUIL_LENTEUR_MS = 500;

    @Around("tn.esprit.autoloc.aspect.ServicePointcuts.toutesLesMethodesDesServices()")
    public Object mesurerDuree(ProceedingJoinPoint joinPoint) throws Throwable {
        long debut = System.currentTimeMillis();
        try {
            // Exécution de la vraie méthode du service
            return joinPoint.proceed();
        } finally {
            long duree = System.currentTimeMillis() - debut;
            if (duree > SEUIL_LENTEUR_MS) {
                log.warn("[AROUND] {}() a été LENTE : {} ms", joinPoint.getSignature().getName(), duree);
            } else {
                log.info("[AROUND] {}() exécutée en {} ms", joinPoint.getSignature().getName(), duree);
            }
        }
    }
}
