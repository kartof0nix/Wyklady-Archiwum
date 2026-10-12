package com.pdk.data.user;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Table(name = "favorites_db")
@NoArgsConstructor
public class Favorite {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long fid;

    private Long uid;
    private String fromStation;
    private String toStation;

    public Favorite(Long uid, String fromStation, String toStation) {
        this.uid = uid;
        this.fromStation = fromStation;
        this.toStation = toStation;
    }
}

