package edu.sst.filmfestivalsubmissionportal.repository;

import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FilmmakerProfileRepository extends JpaRepository<FilmmakerProfile, Long> {
    // TODO: add custom query methods (Lab 02)
}
