package br.com.louvor4.api.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Exclusão: se a música não é usada em nenhum evento/medley, o registro é apagado. Se é usada,
 * ela é "anonimizada" no lugar (título "Música excluída", demais dados nulos, deleted_at
 * preenchido) — assim todo repertório/medley que a referencia passa a exibir isso sem quebrar.
 * Sem @SQLRestriction: o lazy loading de EventSetlistItem/MedleyItem.song precisa achar o registro.
 */
@Entity
@Table(
        name = "songs",
        indexes = {
                @Index(name = "idx_songs_owner_id", columnList = "owner_id")
        }
)
public class Song implements SongData {
    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(columnDefinition = "uuid")
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false, columnDefinition = "uuid")
    private User user;

    @NotBlank
    @Size(min = 3, max = 150)
    @Column(name = "artist", length = 150)
    private String artist;

    @NotBlank
    @Size(min = 3, max = 150)
    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @NotBlank
    @Size(max = 5)
    @Pattern(regexp = "^[A-G](#|b)?m?$", message = "Tom inválido. Use C, D, E, F, G, A ou B com #, b e/ou m.")
    @Column(name = "musical_key", length = 5)
    private String key;

    @Column(name = "bpm")
    private Integer bpm;

    @Column(name = "isrc", length = 32)
    private String isrc;

    @Column(name = "album", length = 150)
    private String album;

    @Column(name = "youtube_url", length = 255)
    private String youTubeUrl;

    @Column(name = "spotify_url", length = 255)
    private String spotifyUrl;

    @Column(name = "deezer_url", length = 255)
    private String deezerUrl;

    @Column(name = "cover_url", length = 255)
    private String coverUrl;

    @Column(name = "notes", length = 1000)
    private String notes;

    @Column(name = "lyrics", columnDefinition = "TEXT")
    private String lyrics;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "chord_sheet_json", columnDefinition = "jsonb")
    private String chordSheetJson;

    @Column(name = "edit_chord_sheet_permission")
    private Boolean editChordSheetPermission = false;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "song_category_assignments",
            joinColumns = @JoinColumn(name = "song_id"),
            inverseJoinColumns = @JoinColumn(name = "song_category_id")
    )
    private Set<SongCategory> categories = new HashSet<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @PrePersist
    void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    @PreUpdate
    void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public Integer getBpm() {
        return bpm;
    }

    public void setBpm(Integer bpm) {
        this.bpm = bpm;
    }

    public String getIsrc() {
        return isrc;
    }

    public void setIsrc(String isrc) {
        this.isrc = isrc;
    }

    public String getAlbum() {
        return album;
    }

    public void setAlbum(String album) {
        this.album = album;
    }

    public String getYouTubeUrl() {
        return youTubeUrl;
    }

    public void setYouTubeUrl(String youTubeUrl) {
        this.youTubeUrl = youTubeUrl;
    }

    public String getSpotifyUrl() {
        return spotifyUrl;
    }

    public void setSpotifyUrl(String spotifyUrl) {
        this.spotifyUrl = spotifyUrl;
    }

    public String getDeezerUrl() {
        return deezerUrl;
    }

    public void setDeezerUrl(String deezerUrl) {
        this.deezerUrl = deezerUrl;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getLyrics() {
        return lyrics;
    }

    public void setLyrics(String lyrics) {
        this.lyrics = lyrics;
    }

    public String getChordSheetJson() {
        return chordSheetJson;
    }

    public void setChordSheetJson(String chordSheetJson) {
        this.chordSheetJson = chordSheetJson;
    }

    public Boolean isEditChordSheetPermission() {
        return editChordSheetPermission;
    }

    public void setEditChordSheetPermission(Boolean editChordSheetPermission) {
        this.editChordSheetPermission = editChordSheetPermission;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public Set<SongCategory> getCategories() {
        return categories;
    }

    public void setCategories(Set<SongCategory> categories) {
        this.categories = categories;
    }
}
