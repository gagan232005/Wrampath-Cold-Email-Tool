package com.wrampath.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "startup_technologies", uniqueConstraints = {
        @UniqueConstraint(name = "uk_startup_tech", columnNames = {"startup_id", "technology_name"})
})
public class StartupTechnology {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "startup_id", nullable = false, foreignKey = @ForeignKey(name = "fk_startup_tech_startup"))
    private Startup startup;

    @Column(name = "technology_name", nullable = false, length = 100)
    private String technologyName;

    public StartupTechnology() {}

    public StartupTechnology(Startup startup, String technologyName) {
        this.startup = startup;
        this.technologyName = technologyName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Startup getStartup() { return startup; }
    public void setStartup(Startup startup) { this.startup = startup; }

    public String getTechnologyName() { return technologyName; }
    public void setTechnologyName(String technologyName) { this.technologyName = technologyName; }
}
