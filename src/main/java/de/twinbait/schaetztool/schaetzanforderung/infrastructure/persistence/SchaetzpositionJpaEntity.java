package de.twinbait.schaetztool.schaetzanforderung.infrastructure.persistence;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "schaetzposition")
public class SchaetzpositionJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "anforderung_id")
    private UUID anforderungId;

    private BigDecimal wert;

    @Column(columnDefinition = "TEXT")
    private String kommentar;

    protected SchaetzpositionJpaEntity() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getAnforderungId() {
        return anforderungId;
    }

    public void setAnforderungId(UUID anforderungId) {
        this.anforderungId = anforderungId;
    }

    public BigDecimal getWert() {
        return wert;
    }

    public void setWert(BigDecimal wert) {
        this.wert = wert;
    }

    public String getKommentar() {
        return kommentar;
    }

    public void setKommentar(String kommentar) {
        this.kommentar = kommentar;
    }
}
