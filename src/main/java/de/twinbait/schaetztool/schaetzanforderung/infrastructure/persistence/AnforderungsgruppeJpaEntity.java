package de.twinbait.schaetztool.schaetzanforderung.infrastructure.persistence;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "anforderungsgruppe")
public class AnforderungsgruppeJpaEntity {

    @Id
    private UUID id;

    private String bezeichnung;

    @Column(columnDefinition = "TEXT")
    private String beschreibung;

    private int reihenfolge;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "anforderungsgruppe_id")
    @OrderBy("reihenfolge ASC")
    private List<AnforderungJpaEntity> anforderungen = new ArrayList<>();

    protected AnforderungsgruppeJpaEntity() {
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

    public List<AnforderungJpaEntity> getAnforderungen() {
        return anforderungen;
    }

    public void setAnforderungen(List<AnforderungJpaEntity> anforderungen) {
        this.anforderungen = anforderungen;
    }
}
