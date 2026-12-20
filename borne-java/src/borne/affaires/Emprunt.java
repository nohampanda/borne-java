package borne.affaires;

import borne.api.BorneException;
import borne.api.TypeRecu;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Emprunt d'un usager : 1 à 10 exemplaires, même date de retour.
 */
public class Emprunt {

    public static final int DUREE_PRET_JOURS = 14;
    public static final int MAX_EXEMPLAIRES = 10;

    private final Usager usager;
    private final LocalDate dateEmprunt;
    private final LocalDate dateRetour;
    private final List<Exemplaire> exemplaires = new ArrayList<>();
    private TypeRecu typeRecu = TypeRecu.AUCUN;

    public Emprunt(Usager usager) {
        this.usager = usager;
        this.dateEmprunt = LocalDate.now();
        this.dateRetour = dateEmprunt.plusDays(DUREE_PRET_JOURS);
    }

    /**
     * Ajoute un exemplaire à l'emprunt.
     * @throws BorneException si l'emprunt est plein ou si l'exemplaire est déjà saisi
     */
    public void ajouterExemplaire(Exemplaire e) throws BorneException {
        if (estPlein()) {
            throw new BorneException("Limite de " + MAX_EXEMPLAIRES + " exemplaires atteinte.");
        }
        if (contient(e)) {
            throw new BorneException("Cet exemplaire est déjà saisi.");
        }
        exemplaires.add(e);
    }

    public boolean contient(Exemplaire e) {
        return exemplaires.contains(e);
    }

    public int getNbExemplaires() {
        return exemplaires.size();
    }

    public boolean estPlein() {
        return exemplaires.size() >= MAX_EXEMPLAIRES;
    }

    public List<Exemplaire> getExemplaires() {
        return Collections.unmodifiableList(exemplaires);
    }

    public Usager getUsager() {
        return usager;
    }

    public LocalDate getDateRetour() {
        return dateRetour;
    }

    public TypeRecu getTypeRecu() {
        return typeRecu;
    }

    public void setTypeRecu(TypeRecu typeRecu) {
        this.typeRecu = typeRecu;
    }

    /**
     * Marque chaque exemplaire de l'emprunt comme emprunté.
     */
    public void confirmer() {
        for (Exemplaire e : exemplaires) {
            e.marquerEmprunte();
        }
    }

    /**
     * @return le texte du reçu
     */
    public String genererRecu() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        StringBuilder sb = new StringBuilder();
        sb.append("Reçu de prêt\n\n");
        sb.append("Usager : ").append(usager.getPrenom()).append(' ').append(usager.getNom()).append('\n');
        sb.append("Date d'emprunt : ").append(f.format(dateEmprunt)).append('\n');
        sb.append("Date de retour : ").append(f.format(dateRetour)).append("\n\n");
        sb.append("Exemplaires empruntés (").append(exemplaires.size()).append(") :\n");
        for (Exemplaire e : exemplaires) {
            Livre livre = e.getLivre();
            sb.append(" - ").append(livre.getTitre())
              .append(" (RFID ").append(e.getRfid()).append(")\n")
              .append("   Auteur : ").append(livre.getAuteur()).append('\n')
              .append("   Édition : ").append(livre.getEdition()).append('\n')
              .append("   Année de parution : ").append(livre.getAnneeParution()).append('\n')
              .append("   Nombre de pages : ").append(livre.getNombrePages()).append('\n');
        }
        return sb.toString();
    }
}
