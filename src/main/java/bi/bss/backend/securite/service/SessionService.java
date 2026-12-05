package bi.bss.backend.securite.service;

import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.securite.entity.SessionUtilisateur;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.SessionUtilisateurRepository;
import bi.bss.backend.securite.security.JwtService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class SessionService {

    private final SessionUtilisateurRepository sessionRepository;

    public SessionService(SessionUtilisateurRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    @Transactional
    public SessionUtilisateur ouvrir(Utilisateur utilisateur, JwtService.JetonGenere jeton,
                                     String adresseIp, String appareil) {
        SessionUtilisateur session = new SessionUtilisateur();
        session.setUtilisateur(utilisateur);
        session.setJtiHash(jeton.jtiHash());
        session.setDateExpiration(jeton.expiration());
        session.setAdresseIp(adresseIp);
        session.setAppareil(appareil);
        session.setEstRevoquee(false);
        return sessionRepository.save(session);
    }

    @Transactional(readOnly = true)
    public boolean estActive(String jtiHash) {
        return sessionRepository.findByJtiHash(jtiHash)
                .map(session -> !Boolean.TRUE.equals(session.getEstRevoquee())
                        && session.getDateDeconnexion() == null
                        && session.getDateExpiration().isAfter(Instant.now()))
                .orElse(false);
    }

    @Transactional
    public void revoquerParJtiHash(String jtiHash) {
        sessionRepository.findByJtiHash(jtiHash).ifPresent(session -> {
            session.setEstRevoquee(true);
            session.setDateDeconnexion(Instant.now());
            sessionRepository.save(session);
        });
    }

    @Transactional
    public void revoquer(Long sessionId, Long utilisateurId) {
        SessionUtilisateur session = sessionRepository.findById(sessionId)
                .filter(s -> s.getUtilisateur().getId().equals(utilisateurId))
                .orElseThrow(() -> new RessourceNotFoundException("Session", sessionId));
        session.setEstRevoquee(true);
        session.setDateDeconnexion(Instant.now());
        sessionRepository.save(session);
    }

    @Transactional
    public void revoquerToutes(Long utilisateurId) {
        List<SessionUtilisateur> sessions = sessionRepository.findByUtilisateurId(utilisateurId);
        Instant maintenant = Instant.now();
        for (SessionUtilisateur session : sessions) {
            if (!Boolean.TRUE.equals(session.getEstRevoquee())) {
                session.setEstRevoquee(true);
                session.setDateDeconnexion(maintenant);
            }
        }
        sessionRepository.saveAll(sessions);
    }

    @Transactional(readOnly = true)
    public List<SessionUtilisateur> lister(Long utilisateurId) {
        return sessionRepository.findByUtilisateurId(utilisateurId).stream()
                .filter(session -> !Boolean.TRUE.equals(session.getEstRevoquee()))
                .filter(session -> session.getDateExpiration().isAfter(Instant.now()))
                .toList();
    }
}
