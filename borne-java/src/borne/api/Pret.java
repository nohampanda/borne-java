package borne.api;

import java.time.LocalDate;

public record Pret(
        String codeRfid,
        String titre,
        String auteur,
        String edition,
        int anneeParution,
        int nombrePages,
        boolean disponible,
        LocalDate dateRetour) { }
