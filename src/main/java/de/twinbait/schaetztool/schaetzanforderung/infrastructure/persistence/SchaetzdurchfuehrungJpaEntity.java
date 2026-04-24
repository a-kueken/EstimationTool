package de.twinbait.schaetztool.schaetzanforderung.infrastructure.persistence;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "schaetzdurchfuehrung")
public class SchaetzdurchfuehrungJpaEntity {

    @Id
    private UUID id;

    @Column(name = "schaetzanforderung_id")
    private UUID schaetzanforderungId;

    @Column(name = "schaetzer_email")
    private String schaetzerEmail;

    @Column(name = "invite_token", unique = true)
    private String inviteToken;

    @Column(name = "invite_erstellt_am")
    private LocalDateTime inviteErstelltAm;

    private String status;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "schaetzdurchfuehrung_id")
    private List<SchaetzpositionJpaEntity> schaetzpositionen = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "schaetzdurchfuehrung_anforderung_id",
            joinColumns = @JoinColumn(name = "schaetzdurchfuehrung_id"))
    @Column(name = "anforderung_id")
    private List<UUID> anforderungIds = new ArrayList<>();

    protected SchaetzdurchfuehrungJpaEntity() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getSchaetzanforderungId() {
        return schaetzanforderungId;
    }

    public void setSchaetzanforderungId(UUID schaetzanforderungId) {
        this.schaetzanforderungId = schaetzanforderungId;
    }

    public String getSchaetzerEmail() {
        return schaetzerEmail;
    }

    public void setSchaetzerEmail(String schaetzerEmail) {
        this.schaetzerEmail = schaetzerEmail;
    }

    public String getInviteToken() {
        return inviteToken;
    }

    public void setInviteToken(String inviteToken) {
        this.inviteToken = inviteToken;
    }

    public LocalDateTime getInviteErstelltAm() {
        return inviteErstelltAm;
    }

    public void setInviteErstelltAm(LocalDateTime inviteErstelltAm) {
        this.inviteErstelltAm = inviteErstelltAm;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<SchaetzpositionJpaEntity> getSchaetzpositionen() {
        return schaetzpositionen;
    }

    public void setSchaetzpositionen(List<SchaetzpositionJpaEntity> schaetzpositionen) {
        this.schaetzpositionen = schaetzpositionen;
    }

    public List<UUID> getAnforderungIds() {
        return anforderungIds;
    }

    public void setAnforderungIds(List<UUID> anforderungIds) {
        this.anforderungIds = anforderungIds;
    }
}
