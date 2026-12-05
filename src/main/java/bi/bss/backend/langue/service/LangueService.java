package bi.bss.backend.langue.service;

import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.langue.dto.LangueDtos;
import bi.bss.backend.langue.entity.Langue;
import bi.bss.backend.langue.entity.PreferenceLangueUtilisateur;
import bi.bss.backend.langue.entity.Traduction;
import bi.bss.backend.langue.repository.LangueRepository;
import bi.bss.backend.langue.repository.PreferenceLangueUtilisateurRepository;
import bi.bss.backend.langue.repository.TraductionRepository;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import bi.bss.backend.securite.security.SecuriteUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LangueService {

    private final LangueRepository langueRepository;
    private final TraductionRepository traductionRepository;
    private final PreferenceLangueUtilisateurRepository preferenceRepository;
    private final UtilisateurRepository utilisateurRepository;

    public LangueService(LangueRepository langueRepository,
                         TraductionRepository traductionRepository,
                         PreferenceLangueUtilisateurRepository preferenceRepository,
                         UtilisateurRepository utilisateurRepository) {
        this.langueRepository = langueRepository;
        this.traductionRepository = traductionRepository;
        this.preferenceRepository = preferenceRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    @Transactional(readOnly = true)
    public List<LangueDtos.LangueReponse> listerLangues() {
        return langueRepository.findAll().stream().map(this::mapperLangue).toList();
    }

    @Transactional
    public LangueDtos.LangueReponse creerLangue(LangueDtos.LangueRequete requete) {
        if (Boolean.TRUE.equals(requete.estDefaut())) {
            langueRepository.findByEstDefautTrue().ifPresent(defaut -> {
                defaut.setEstDefaut(false);
                langueRepository.save(defaut);
            });
        }
        Langue langue = new Langue();
        langue.setCode(requete.code().toUpperCase());
        langue.setLibelle(requete.libelle());
        langue.setEstDefaut(Boolean.TRUE.equals(requete.estDefaut()));
        return mapperLangue(langueRepository.save(langue));
    }

    @Transactional(readOnly = true)
    public List<LangueDtos.TraductionReponse> listerTraductions(String codeLangue) {
        return traductionRepository.findByLangueCode(codeLangue).stream().map(this::mapperTraduction).toList();
    }

    @Transactional(readOnly = true)
    public LangueDtos.TraductionReponse traduire(String codeLangue, String cle) {
        return traductionRepository.findByCleAndLangueCode(cle, codeLangue)
                .map(this::mapperTraduction)
                .orElseThrow(() -> new RessourceNotFoundException(
                        "Traduction " + cle + " pour la langue " + codeLangue));
    }

    @Transactional
    public LangueDtos.TraductionReponse creerTraduction(LangueDtos.TraductionRequete requete) {
        Langue langue = langueRepository.findByCode(requete.langueCode().toUpperCase())
                .orElseThrow(() -> new RessourceNotFoundException("Langue", requete.langueCode()));
        Traduction traduction = traductionRepository
                .findByCleAndLangueCode(requete.cle(), langue.getCode())
                .orElseGet(Traduction::new);
        traduction.setCle(requete.cle());
        traduction.setLangue(langue);
        traduction.setTexte(requete.texte());
        traduction.setContexte(requete.contexte());
        return mapperTraduction(traductionRepository.save(traduction));
    }

    @Transactional(readOnly = true)
    public LangueDtos.PreferenceLangueReponse preferenceCourante() {
        Long utilisateurId = SecuriteUtils.utilisateurId();
        return preferenceRepository.findByUtilisateurId(utilisateurId)
                .map(preference -> new LangueDtos.PreferenceLangueReponse(
                        preference.getLangue().getCode(), preference.getLangue().getLibelle()))
                .orElseGet(() -> langueRepository.findByEstDefautTrue()
                        .map(langue -> new LangueDtos.PreferenceLangueReponse(langue.getCode(),
                                langue.getLibelle()))
                        .orElseThrow(() -> new RessourceNotFoundException("Langue par defaut")));
    }

    @Transactional
    public LangueDtos.PreferenceLangueReponse definirPreference(LangueDtos.PreferenceLangueRequete requete) {
        Utilisateur utilisateur = utilisateurRepository.findById(SecuriteUtils.utilisateurId())
                .orElseThrow(() -> new RessourceNotFoundException("Utilisateur", SecuriteUtils.utilisateurId()));
        Langue langue = langueRepository.findByCode(requete.codeLangue().toUpperCase())
                .orElseThrow(() -> new RessourceNotFoundException("Langue", requete.codeLangue()));
        PreferenceLangueUtilisateur preference = preferenceRepository
                .findByUtilisateurId(utilisateur.getId())
                .orElseGet(PreferenceLangueUtilisateur::new);
        preference.setUtilisateur(utilisateur);
        preference.setLangue(langue);
        preferenceRepository.save(preference);
        return new LangueDtos.PreferenceLangueReponse(langue.getCode(), langue.getLibelle());
    }

    private LangueDtos.LangueReponse mapperLangue(Langue langue) {
        return new LangueDtos.LangueReponse(langue.getId(), langue.getCode(), langue.getLibelle(),
                langue.getEstDefaut());
    }

    private LangueDtos.TraductionReponse mapperTraduction(Traduction traduction) {
        return new LangueDtos.TraductionReponse(traduction.getId(), traduction.getCle(),
                traduction.getLangue().getCode(), traduction.getTexte(), traduction.getContexte());
    }
}
