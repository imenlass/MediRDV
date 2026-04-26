package com.example.medirdv;

public class Rdv {
    public final long id;
    public final String patient;
    public final String date;
    public final String time;
    public final String motif;

    public Rdv(long id, String patient, String date, String time, String motif) {
        this.id = id;
        this.patient = patient;
        this.date = date;
        this.time = time;
        this.motif = motif;
    }
}
