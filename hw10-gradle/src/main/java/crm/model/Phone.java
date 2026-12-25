package crm.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "phones")
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class Phone {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "number")
    private String number;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private Client client;
}
