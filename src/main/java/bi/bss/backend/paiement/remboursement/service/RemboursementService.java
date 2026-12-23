package bi.bss.backend.paiement.remboursement.service;

import bi.bss.backend.paiement.remboursement.client.PaymentRefundProvider;
import bi.bss.backend.paiement.remboursement.entity.*;
import bi.bss.backend.paiement.remboursement.repository.*;
import bi.bss.backend.paiement.transaction.entity.TransactionPaiement;
import bi.bss.backend.paiement.transaction.repository.TransactionPaiementRepository;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service @RequiredArgsConstructor @Transactional
public class RemboursementService {
 private final RemboursementRepository remboursements;
 private final HistoriqueRemboursementRepository historiques;
 private final TransactionPaiementRepository transactions;
 private final UtilisateurRepository utilisateurs;
 private final ObjectProvider<PaymentRefundProvider> providers;
 public record Demande(Long paiementId,BigDecimal montant,String motif,String description){}
 public record ActionRequest(String commentaire){}
 public record ConfirmationManuelle(BigDecimal montant,String referenceVerifiee,String commentaire){}
 public record RemboursementDto(Long id,String reference,Long paiementId,String referencePaiement,BigDecimal montant,BigDecimal montantExecute,String statut,String motif,String description,Instant dateCreation){}
 public record HistoriqueDto(String action,String ancienStatut,String nouveauStatut,String commentaire,Instant dateCreation){}

 public RemboursementDto demander(Long userId,Demande req){
  if(req.montant()==null||req.montant().signum()<=0)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Le montant doit etre positif");
  TransactionPaiement t=transactions.findByIdForUpdate(req.paiementId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Paiement introuvable"));
  if(!t.getUtilisateur().getId().equals(userId))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Paiement non autorise");
  if(!List.of(TransactionPaiement.StatutTransaction.SUCCESS.name(),TransactionPaiement.StatutTransaction.PARTIALLY_REFUNDED.name()).contains(t.getStatut()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Seul un paiement confirme et non totalement rembourse peut etre rembourse");
  if(t.getReferenceInterne()==null&&t.getReferenceExterne()==null)throw new ResponseStatusException(HttpStatus.CONFLICT,"Reference de paiement manquante");
  BigDecimal engage=remboursements.findByTransactionId(t.getId()).stream().filter(r->!List.of("REJETEE","ECHEC").contains(r.getStatut())).map(Remboursement::getMontant).reduce(BigDecimal.ZERO,BigDecimal::add);
  if(engage.add(req.montant()).compareTo(t.getMontant())>0)throw new ResponseStatusException(HttpStatus.CONFLICT,"Montant superieur au solde remboursable");
  Remboursement r=new Remboursement();r.setTransaction(t);r.setMontant(req.montant());r.setMotif(req.motif());r.setDescription(req.description());
  Remboursement saved=remboursements.save(r);historique(saved,userId,"DEMANDE",null,saved.getStatut(),req.motif());return dto(saved);
 }
 @Transactional(readOnly=true) public List<RemboursementDto> mesDemandes(Long userId){return remboursements.findByTransactionUtilisateurIdOrderByDateCreationDesc(userId).stream().map(this::dto).toList();}
 @Transactional(readOnly=true) public List<PaiementEligibleDto> paiementsEligibles(Long userId){return transactions.findByUtilisateurIdOrderByDateCreationDesc(userId).stream().filter(t->TransactionPaiement.StatutTransaction.SUCCESS.name().equals(t.getStatut())).map(t->{BigDecimal engage=remboursements.findByTransactionId(t.getId()).stream().filter(r->!List.of("REJETEE","ECHEC").contains(r.getStatut())).map(Remboursement::getMontant).reduce(BigDecimal.ZERO,BigDecimal::add);return new PaiementEligibleDto(t.getId(),t.getReferenceExterne()!=null?t.getReferenceExterne():t.getReferenceInterne(),t.getMontant(),engage,t.getMontant().subtract(engage));}).filter(t->t.restant().signum()>0).toList();}
 public record PaiementEligibleDto(Long paiementId,String reference,BigDecimal montantPaye,BigDecimal montantEngage,BigDecimal restant){}
 @Transactional(readOnly=true) public RemboursementDto obtenirVendeur(Long userId,Long id){Remboursement r=trouver(id);if(!r.getTransaction().getUtilisateur().getId().equals(userId))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Demande introuvable");return dto(r);}
 @Transactional(readOnly=true) public List<RemboursementDto> listerAdmin(){return remboursements.findAllByOrderByDateCreationDesc().stream().map(this::dto).toList();}
 public RemboursementDto decider(Long adminId,Long id,String statut,String commentaire){Remboursement r=trouver(id);if(!"DEMANDE_ENREGISTREE".equals(r.getStatut())&& !"EN_VERIFICATION".equals(r.getStatut())&& !"COMPLEMENT_REQUIS".equals(r.getStatut()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Demande deja traitee");
  if(!List.of("APPROUVEE","REJETEE","COMPLEMENT_REQUIS","EN_VERIFICATION").contains(statut))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Decision invalide");if("REJETEE".equals(statut)&&(commentaire==null||commentaire.isBlank()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Motif de rejet obligatoire");
  String old=r.getStatut();r.setStatut(statut);remboursements.save(r);historique(r,adminId,statut,old,statut,commentaire);return dto(r);}
 public RemboursementDto executer(Long adminId,Long id){Remboursement r=trouver(id);if(!List.of("APPROUVEE","REMBOURSEE_PARTIELLEMENT","ECHEC").contains(r.getStatut()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Seule une demande approuvee, en reprise ou partiellement executee peut etre executee");
  PaymentRefundProvider provider=providers.orderedStream().filter(p->p.supports(r.getTransaction().getModePaiement())).findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Aucun provider configure pour le mode du paiement initial"));
  if(!provider.available())throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Provider de remboursement non configure pour le mode du paiement initial");
  String old=r.getStatut();r.setStatut("EN_COURS");remboursements.save(r);historique(r,adminId,"EXECUTION_DEMANDEE",old,r.getStatut(),null);
  String ref=r.getTransaction().getReferenceExterne()!=null?r.getTransaction().getReferenceExterne():r.getTransaction().getReferenceInterne();
  BigDecimal restant=r.getMontant().subtract(r.getMontantExecute());
  PaymentRefundProvider.RefundResult res;
  try { String refundTarget="STRIPE_TEST".equals(r.getTransaction().getModePaiement())?r.getTransaction().getStripePaymentIntentId():ref;
   if(refundTarget==null||refundTarget.isBlank())throw new ResponseStatusException(HttpStatus.CONFLICT,"Reference de paiement du provider manquante");
   res=provider.execute(refundTarget,restant,r.getTransaction().getDevise(),r.getReferencePublique()+"-"+r.getMontantExecute().toPlainString()); }
  catch (RuntimeException ex) { historique(r,adminId,"REPONSE_PRESTATAIRE_INDETERMINEE","EN_COURS","EN_COURS","Verification de reference requise avant nouvelle tentative");return dto(r); }
  if(res==null){r.setStatut("ECHEC");remboursements.save(r);historique(r,adminId,"ECHEC_PRESTATAIRE","EN_COURS","ECHEC","Reponse prestataire vide");return dto(r);}
  if("pending".equalsIgnoreCase(res.status())){r.setReferencePrestataire(res.reference());remboursements.save(r);historique(r,adminId,"EN_ATTENTE_CONFIRMATION_PROVIDER","EN_COURS","EN_COURS",res.message());return dto(r);}
  if(!res.confirmed()){r.setStatut("ECHEC");remboursements.save(r);historique(r,adminId,"ECHEC_PRESTATAIRE","EN_COURS","ECHEC",res.message());return dto(r);}
  r.setReferencePrestataire(res.reference());r.setMontantExecute(r.getMontantExecute().add(restant));r.setStatut("REMBOURSEE");remboursements.save(r);majPaiement(r);historique(r,adminId,"CONFIRMATION_PRESTATAIRE","EN_COURS","REMBOURSEE",res.message());return dto(r);
 }
 public RemboursementDto confirmerManuellement(Long adminId,Long id,ConfirmationManuelle req){Remboursement r=trouver(id);if(!List.of("APPROUVEE","EN_COURS","REMBOURSEE_PARTIELLEMENT").contains(r.getStatut()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Demande non approuvee ou deja terminee");
  if(req.montant()==null||req.montant().signum()<=0||req.montant().compareTo(r.getMontant().subtract(r.getMontantExecute()))>0||req.referenceVerifiee()==null||req.referenceVerifiee().isBlank()||req.commentaire()==null||req.commentaire().isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Montant, reference verifiee et commentaire obligatoires");
  String old=r.getStatut();BigDecimal done=r.getMontantExecute().add(req.montant());r.setMontantExecute(done);r.setReferencePrestataire(req.referenceVerifiee());r.setStatut(done.compareTo(r.getMontant())==0?"REMBOURSEE":"REMBOURSEE_PARTIELLEMENT");remboursements.save(r);majPaiement(r);historique(r,adminId,"CONFIRMATION_MANUELLE",old,r.getStatut(),req.commentaire());return dto(r);}
 @Transactional(readOnly=true) public List<HistoriqueDto> historique(Long id){trouver(id);return historiques.findByRemboursementIdOrderByDateCreationAsc(id).stream().map(h->new HistoriqueDto(h.getAction(),h.getAncienStatut(),h.getNouveauStatut(),h.getCommentaire(),h.getDateCreation())).toList();}
 private Remboursement trouver(Long id){return remboursements.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Demande introuvable"));}
 private void historique(Remboursement r,Long actor,String action,String old,String next,String comment){var h=new HistoriqueRemboursement();h.setRemboursement(r);if(actor!=null)h.setActeur(utilisateurs.findById(actor).orElse(null));h.setAction(action);h.setAncienStatut(old);h.setNouveauStatut(next);h.setCommentaire(comment);historiques.save(h);}
 private void majPaiement(Remboursement r){BigDecimal done=remboursements.findByTransactionId(r.getTransaction().getId()).stream().map(Remboursement::getMontantExecute).reduce(BigDecimal.ZERO,BigDecimal::add);if(done.compareTo(r.getTransaction().getMontant())>=0)r.getTransaction().setStatut(TransactionPaiement.StatutTransaction.REFUNDED.name());else if(done.signum()>0)r.getTransaction().setStatut(TransactionPaiement.StatutTransaction.PARTIALLY_REFUNDED.name());transactions.save(r.getTransaction());}
 private RemboursementDto dto(Remboursement r){var t=r.getTransaction();return new RemboursementDto(r.getId(),r.getReferencePublique(),t.getId(),t.getReferenceExterne()!=null?t.getReferenceExterne():t.getReferenceInterne(),r.getMontant(),r.getMontantExecute(),r.getStatut(),r.getMotif(),r.getDescription(),r.getDateCreation());}
}
