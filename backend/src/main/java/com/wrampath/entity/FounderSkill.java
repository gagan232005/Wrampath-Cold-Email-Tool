package com.wrampath.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "founder_skills", uniqueConstraints = {
        @UniqueConstraint(name = "uk_founder_skill", columnNames = {"founder_id", "skill_name"})
})
public class FounderSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "founder_id", nullable = false, foreignKey = @ForeignKey(name = "fk_founder_skills_founder"))
    private Founder founder;

    @Column(name = "skill_name", nullable = false, length = 100)
    private String skillName;

    public FounderSkill() {}

    public FounderSkill(Founder founder, String skillName) {
        this.founder = founder;
        this.skillName = skillName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Founder getFounder() { return founder; }
    public void setFounder(Founder founder) { this.founder = founder; }

    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }
}
