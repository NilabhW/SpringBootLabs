package edu.sst.filmfestivalsubmissionportal.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * A draft film entry (a "listing" in the API). Every entry belongs to exactly one existing
 * {@link FilmmakerProfile}; the foreign key {@code owner_id} persists that relationship.
 */
@Entity
@Table(name = "film_entry")
public class FilmEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 4000)
    private String synopsis;

    /** Genre or format tags, stored trimmed and lower-cased. */
    @ElementCollection
    @CollectionTable(name = "film_entry_tag", joinColumns = @JoinColumn(name = "entry_id"))
    @Column(name = "tag", nullable = false, length = 50)
    private Set<String> tags = new LinkedHashSet<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false, foreignKey = @ForeignKey(name = "fk_film_entry_owner"))
    private FilmmakerProfile owner;

    protected FilmEntry() {
        // for JPA
    }

    public FilmEntry(String title, String synopsis, Set<String> tags, FilmmakerProfile owner) {
        this.title = title;
        this.synopsis = synopsis;
        this.owner = owner;
        setTags(tags);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis;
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

    public FilmmakerProfile getOwner() {
        return owner;
    }

    public void setOwner(FilmmakerProfile owner) {
        this.owner = owner;
    }
}
