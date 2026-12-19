package tn.tp.chifaa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "game_modules")
@Getter
@Setter
@NoArgsConstructor
public class GameModule {

    @Id
    @Column(name = "module_id", length = 5)
    private String moduleId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 50)
    private String topic;

    @Column(nullable = false)
    private boolean active = true;
}
