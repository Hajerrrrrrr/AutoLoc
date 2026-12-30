# Atelier 7 : requêtes keyword, requêtes JPQL et AOP

## Dépendances (pom.xml)
Spring Boot 4 : `spring-boot-starter-aspectj` (anciennement `spring-boot-starter-aop`). Si elle n'est pas résolue, utiliser `spring-boot-starter-aop`.
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-aspectj</artifactId>
</dependency>
```
Puis Maven > Reload project.

## Endpoints (préfixe /api)
| Requête | Endpoint |
|---|---|
| Keyword 1 | GET /api/requetes/contrats/par-client?nom=..&prenom=.. |
| Keyword 2 | GET /api/requetes/reservations/par-client-vehicule?clientId=..&vehiculeId=..&debut=AAAA-MM-JJ&fin=AAAA-MM-JJ |
| Keyword 3 | GET /api/requetes/agences/contrat-superieur-a?montant=.. |
| JPQL 1 | GET /api/requetes/vehicules/disponibles?ville=..&categorie=CITADINE&debut=..&fin=.. |
| JPQL 2 | GET /api/requetes/agences/chiffre-affaires |
| JPQL 3 | GET /api/requetes/contrats/echeance?heures=48 |
| JPQL 4 | GET /api/requetes/clients/top5 |

## Choix
- Échéance d'un contrat = date de fin de sa réservation ; « sous N heures » = fin comprise entre aujourd'hui et la date de (maintenant + N h). Seuls les contrats valides sont retenus.
- Disponibilité : on exclut les véhicules en MAINTENANCE et ceux ayant une réservation non annulée qui chevauche la période (debutRes <= fin ET finRes >= debut).
- Chiffre d'affaires : uniquement les agences ayant au moins un contrat.

## AOP (package aspect)
| Advice | Classe | Rôle |
|---|---|---|
| @Before, @After, @AfterReturning, @AfterThrowing | LoggingAspect | trace des appels des services |
| @Around | PerformanceAspect | durée d'exécution (WARN si > 500 ms) |
| @AfterReturning sur pointcut create/update/delete/affecter | AuditAspect | audit des modifications |
| (pointcuts) | ServicePointcuts | pointcuts partagés |
Configuration : config/AopConfig.java (@EnableAspectJAutoProxy). Cible : toutes les classes `*ServiceImpl`.
