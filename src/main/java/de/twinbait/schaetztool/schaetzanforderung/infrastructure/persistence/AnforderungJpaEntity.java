package de.twinbait.schaetztool.schaetzanforderung.infrastructure.persistence;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "anforderung")
public class AnforderungJpaEntity {

    @Id
    private UUID id;

    private String bezeichnung;

    @Column(columnDefinition = "TEXT")
    private String beschreibung;

    private int reihenfolge;

    @Column(name = "finaler_wert")
    private BigDecimal finalerWert;

    protected AnforderungJpaEntity() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getBezeichnung() {
        return bezeichnung;
    }

    public void setBezeichnung(String bezeichnung) {
        this.bezeichnung = bezeichnung;
    }

    public String getBeschreibung() {
        return beschreibung;
    }

    public void setBeschreibung(String beschreibung) {
        this.beschreibung = beschreibung;
    }

    public int getReihenfolge() {
        return reihenfolge;
    }

    public void setReihenfolge(int reihenfolge) {
        this.reihenfolge = reihenfolge;
    }

    public BigDecimal getFinalerWert() {
        return finalerWert;
    }

    public void setFinalerWert(BigDecimal finalerWert) {
        this.finalerWert = finalerWert;
    }
}
