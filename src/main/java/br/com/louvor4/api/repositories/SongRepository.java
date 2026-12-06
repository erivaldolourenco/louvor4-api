package br.com.louvor4.api.repositories;

import br.com.louvor4.api.models.Song;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SongRepository extends JpaRepository<Song, UUID> {
    List<Song> findByUser_IdAndDeletedAtIsNull(UUID userId);
    /** Inclui músicas excluídas (anonimizadas): use só para leitura vinda de evento/medley. */
    Optional<Song> getSongById(UUID songId);
    Optional<Song> findByIdAndDeletedAtIsNull(UUID songId);
    long countByUser_IdAndDeletedAtIsNull(UUID userId);
    boolean existsByIdAndUser_Id(UUID id, UUID userId);
    boolean existsByIdAndEditChordSheetPermissionTrue(UUID id);

    // Update em JPQL para não passar pela Bean Validation da entidade (artist/key ficam nulos).
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update Song s set
                s.title = :title, s.artist = null, s.key = null, s.bpm = null, s.isrc = null,
                s.album = null, s.youTubeUrl = null, s.spotifyUrl = null, s.deezerUrl = null,
                s.coverUrl = null, s.notes = null, s.lyrics = null, s.chordSheetJson = null,
                s.editChordSheetPermission = false, s.deletedAt = :now, s.updatedAt = :now
            where s.id = :songId
            """)
    void anonymizeAsDeleted(@Param("songId") UUID songId,
                            @Param("title") String title,
                            @Param("now") LocalDateTime now);

    @Modifying
    @Query(value = "delete from song_category_assignments where song_id = :songId", nativeQuery = true)
    void deleteCategoryAssignments(@Param("songId") UUID songId);
}
