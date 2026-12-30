package tn.esprit.autoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collection;

/**
 * Journalisation des appels aux méthodes des services :
 * @Before, @After, @AfterReturning et @AfterThrowing.
 */
@Aspect
@Component
@Slf4j
public class LoggingAspect {

    /** Avant l'exécution : nom de la méthode et arguments. */
    @Before("tn.esprit.autoloc.aspect.ServicePointcuts.toutesLesMethodesDesServices()")
    public void avantExecution(JoinPoint joinPoint) {
        log.info("[BEFORE] Appel de {}.{}() avec les arguments {}",
                joinPoint.getTarget().getClass().getSimpleName(),
                joinPoint.getSignature().getName(),
                Arrays.toString(joinPoint.getArgs()));
    }

    /** Après l'exécution, qu'elle réussisse ou échoue (équivalent d'un finally). */
    @After("tn.esprit.autoloc.aspect.ServicePointcuts.toutesLesMethodesDesServices()")
    public void apresExecution(JoinPoint joinPoint) {
        log.info("[AFTER] Fin de {}.{}()",
                joinPoint.getTarget().getClass().getSimpleName(),
                joinPoint.getSignature().getName());
    }

    /** Après un retour normal : on journalise le résultat (taille s'il s'agit d'une liste). */
    @AfterReturning(pointcut = "tn.esprit.autoloc.aspect.ServicePointcuts.toutesLesMethodesDesServices()",
            returning = "resultat")
    public void apresRetour(JoinPoint joinPoint, Object resultat) {
        String description;
        if (resultat == null) {
            description = "aucun résultat (void ou null)";
        } else if (resultat instanceof Collection<?> collection) {
            description = collection.size() + " élément(s)";
        } else {
            description = resultat.toString();
        }
        log.info("[AFTER-RETURNING] {}() a retourné : {}", joinPoint.getSignature().getName(), description);
    }

    /** Après une exception : on journalise le type et le message de l'erreur. */
    @AfterThrowing(pointcut = "tn.esprit.autoloc.aspect.ServicePointcuts.toutesLesMethodesDesServices()",
            throwing = "exception")
    public void apresException(JoinPoint joinPoint, Throwable exception) {
        log.error("[AFTER-THROWING] {}() a levé {} : {}",
                joinPoint.getSignature().getName(),
                exception.getClass().getSimpleName(),
                exception.getMessage());
    }
}
