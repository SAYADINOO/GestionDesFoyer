package tn.esprim.GestionDesFoyer.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ReservationExecutionAspect {
    private static final Logger logger = LoggerFactory.getLogger(ReservationExecutionAspect.class);

    @Around("execution(* tn.esprim.GestionDesFoyer.services.ReservationServiceImpl.ajouterReservation(..))")
    public Object mesurerTempsAjoutReservation(ProceedingJoinPoint joinPoint) throws Throwable {
        long debut = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long dureeMs = (System.nanoTime() - debut) / 1_000_000;
            logger.info("{} exécutée en {} ms", joinPoint.getSignature().toShortString(), dureeMs);
        }
    }
}
