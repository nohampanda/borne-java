package borne.api;

import java.time.LocalDate;

public record Pret(String codeRfid, String titre, String auteur, LocalDate dateRetour) { }
