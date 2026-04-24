package de.twinbait.schaetztool.projekt.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "projekt")
public class ProjektJpaEntity {

    @Id
    private UUID id;

    private String name;

    @Column(columnDefinition = "TEXT")
    private String beschreibung;

    private String kunde;

    private UUID projektmanagerId;

    private LocalDateTime erstelltAm;

    protected ProjektJpaEntity() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBeschreibung() {
        return beschreibung;
    }

    public void setBeschreibung(String beschreibung) {
        this.beschreibung = beschreibung;
    }

    public String getKunde() {
        return kunde;
    }

    public void setKunde(String kunde) {
        this.kunde = kunde;
    }

    public UUID getProjektmanagerId() {
        return projektmanagerId;
    }

    public void setProjektmanagerId(UUID projektmanagerId) {
        this.projektmanagerId = projektmanagerId;
    }

    public LocalDateTime getErstelltAm() {
        return erstelltAm;
    }

    public void setErstelltAm(LocalDateTime erstelltAm) {
        this.erstelltAm = erstelltAm;
    }
}
