package it.unina.bugboard.util;

import it.unina.bugboard.model.Utente;

public class UtenteSession {

    private static UtenteSession instance;

    private Utente utente;
    private String token;

    private UtenteSession() {}

    public static UtenteSession getInstance() {
        if (instance == null) {
            instance = new UtenteSession();
        }
        return instance;
    }

    public UtenteSession impostaSessione(Utente utente, String token) {
        this.utente = utente;
        this.token = token;
        return this;
    }

    public UtenteSession pulisciSessione() {
        this.utente = null;
        this.token = null;
        return this;
    }

    public Utente getUtente() {
        return utente;
    }

    public String getNameUtente(){ return utente.getNome(); }

    public Long getIdUtente(){ return utente.getId();}

    public String getToken() {
        return token;
    }

    // Metodi helper
    public boolean isAdmin(){
        return utente != null && utente.isAmministratore();
    }
}
