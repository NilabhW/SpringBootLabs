package edu.sst.filmfestivalsubmissionportal.repository;

import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FilmEntryRepository extends JpaRepository<FilmEntry, Long> {
    // TODO: add custom query methods (Lab 02)
}
