package tn.esprim.GestionDesFoyer.entities;

import jakarta.persistence.*;
import lombok.*;
import java.util.Set;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonFormat;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {
    @Id
    private String idReservation;
    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date anneeUniversitaire;
    private Boolean estValide;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<Etudiant> etudiants;

    @JsonIgnore
    @ManyToOne
    private Chambre chambre;
}
