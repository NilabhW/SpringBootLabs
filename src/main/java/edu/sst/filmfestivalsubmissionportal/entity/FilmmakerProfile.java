package edu.sst.filmfestivalsubmissionportal.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * A filmmaker in the festival directory. One profile can own many {@link FilmEntry} listings;
 * the relationship is owned by {@link FilmEntry#getOwner()}.
 */
@Entity
@Table(name = "filmmaker_profile",
        uniqueConstraints = @UniqueConstraint(name = "uk_filmmaker_profile_email", columnNames = "email"))
public class FilmmakerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    /** Stored trimmed and lower-cased so the unique constraint is effectively case-insensitive. */
    @Column(nullable = false, length = 254)
    private String email;

    @Column(length = 2000)
    private String bio;

    /** Genre tags, stored trimmed and lower-cased. */
    @ElementCollection
    @CollectionTable(name = "filmmaker_profile_tag", joinColumns = @JoinColumn(name = "profile_id"))
    @Column(name = "tag", nullable = false, length = 50)
    private Set<String> tags = new LinkedHashSet<>();

    protected FilmmakerProfile() {
        // for JPA
    }

    public FilmmakerProfile(String name, String email, String bio, Set<String> tags) {
        this.name = name;
        this.email = email;
        this.bio = bio;
        setTags(tags);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public Set<String> getTags() {
        return tags;
    }

    /** Replaces the tag set in place so Hibernate keeps tracking the same collection. */
    public void setTags(Set<String> tags) {
        this.tags.clear();
        if (tags != null) {
            this.tags.addAll(tags);
        }
    }
}
