package de.twinbait.schaetztool.schaetzanforderung.infrastructure.persistence;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "schaetzanforderung")
public class SchaetzanforderungJpaEntity {

    @Id
    private UUID id;

    @Column(name = "projekt_id")
    private UUID projektId;

    @Column(name = "projektmanager_id")
    private UUID projektmanagerId;

    private String bezeichnung;

    private String status;

    @Column(name = "erstellt_am")
    private LocalDateTime erstelltAm;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "schaetzanforderung_id")
    @OrderBy("reihenfolge ASC")
    private List<AnforderungsgruppeJpaEntity> gruppen = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "schaetzanforderung_schaetzer_email",
            joinColumns = @JoinColumn(name = "schaetzanforderung_id"))
    @Column(name = "email")
    private List<String> schaetzerEmails = new ArrayList<>();

    protected SchaetzanforderungJpaEntity() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getProjektId() {
        return projektId;
    }

    public void setProjektId(UUID projektId) {
        this.projektId = projektId;
    }

    public UUID getProjektmanagerId() {
        return projektmanagerId;
    }

    public void setProjektmanagerId(UUID projektmanagerId) {
        this.projektmanagerId = projektmanagerId;
    }

    public String getBezeichnung() {
        return bezeichnung;
    }

    public void setBezeichnung(String bezeichnung) {
        this.bezeichnung = bezeichnung;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getErstelltAm() {
        return erstelltAm;
    }

    public void setErstelltAm(LocalDateTime erstelltAm) {
        this.erstelltAm = erstelltAm;
    }

    public List<AnforderungsgruppeJpaEntity> getGruppen() {
        return gruppen;
    }

    public void setGruppen(List<AnforderungsgruppeJpaEntity> gruppen) {
        this.gruppen = gruppen;
    }

    public List<String> getSchaetzerEmails() {
        return schaetzerEmails;
    }

    public void setSchaetzerEmails(List<String> schaetzerEmails) {
        this.schaetzerEmails = schaetzerEmails;
    }
}
