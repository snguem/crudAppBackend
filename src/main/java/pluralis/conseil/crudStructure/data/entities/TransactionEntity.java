package pluralis.conseil.crudStructure.data.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import pluralis.conseil.crudStructure.data.enums.TypeTransaction;

import java.time.LocalDate;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Table(name = "transactions")
@Builder
public class TransactionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(nullable = false)
    private Integer id;

    private boolean active;

    @CreationTimestamp
    @Column(updatable = false, name = "created_at")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate createdAt;

    private LocalDate dateTansaction;

    private String categorie;

    private Double montant;

    private String description;

    @Enumerated(EnumType.STRING)
    private TypeTransaction type;


    @ManyToOne(fetch = FetchType.LAZY)
    private UserEntity user;

}
