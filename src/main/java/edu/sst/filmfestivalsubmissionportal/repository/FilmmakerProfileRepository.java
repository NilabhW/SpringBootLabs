package edu.sst.filmfestivalsubmissionportal.repository;

import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FilmmakerProfileRepository extends JpaRepository<FilmmakerProfile, Long> {

    /** Derived query: case-insensitive lookup used for the unique contact-email check. */
    Optional<FilmmakerProfile> findByEmailIgnoreCase(String email);

    /** Profiles carrying the complete tag (case-insensitive), each profile returned once. */
    @Query("""
            select distinct p from FilmmakerProfile p
            join p.tags t
            where lower(t) = lower(:tag)
            order by p.id
            """)
    List<FilmmakerProfile> findDistinctByTag(@Param("tag") String tag);
}
