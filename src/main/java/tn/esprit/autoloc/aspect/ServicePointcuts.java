package tn.esprit.autoloc.aspect;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/** Définition centralisée des pointcuts réutilisés par les aspects. */
@Aspect
@Component
public class ServicePointcuts {

    /** Toutes les méthodes des classes *ServiceImpl du package service. */
    @Pointcut("execution(* tn.esprit.autoloc.service.*ServiceImpl.*(..))")
    public void toutesLesMethodesDesServices() {
    }

    /** Méthodes qui modifient les données : create*, creer*, update*, delete*, affecter*. */
    @Pointcut("execution(* tn.esprit.autoloc.service.*ServiceImpl.create*(..))"
            + " || execution(* tn.esprit.autoloc.service.*ServiceImpl.creer*(..))"
            + " || execution(* tn.esprit.autoloc.service.*ServiceImpl.update*(..))"
            + " || execution(* tn.esprit.autoloc.service.*ServiceImpl.delete*(..))"
            + " || execution(* tn.esprit.autoloc.service.*ServiceImpl.affecter*(..))")
    public void methodesDeModification() {
    }
}
