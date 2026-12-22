package edu.sst.filmfestivalsubmissionportal.repository;

import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FilmEntryRepository extends JpaRepository<FilmEntry, Long> {

    /** Listings carrying the complete tag (case-insensitive), each listing returned once. */
    @Query("""
            select distinct e from FilmEntry e
            join e.tags t
            where lower(t) = lower(:tag)
            order by e.id
            """)
    List<FilmEntry> findDistinctByTag(@Param("tag") String tag);

    /** Derived query traversing the {@code owner} association to its id (owner_id column). */
    List<FilmEntry> findByOwner_Id(Long ownerId);
}
