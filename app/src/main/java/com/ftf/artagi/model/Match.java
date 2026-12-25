
package com.ftf.artagi.model;

public class Match {

    // Match statuses
    public static final String STATUS_SCHEDULED = "SCHEDULED";
    public static final String STATUS_PLAYED = "PLAYED";
    public static final String STATUS_LIVE = "LIVE";
    public static final String TYPE_FRIENDLY = "FRIENDLY";
    public static final String TYPE_OFFICIAL = "OFFICIAL";
    public static final String STATUS_POSTPONED = "POSTPONED";
    // Match information
    private long id;
    private String homeTeam;
    private String awayTeam;
    private String competition;
    private String venue;
    private String dateTime;
    private String type;
    private String status;

    // Match publication
    private boolean published;

    // Match score
    private Integer homeScore;
    private Integer awayScore;

    public Match() {
    }

    // Getters
    public long getId() {
        return id;
    }

    public String getHomeTeam() {
        return homeTeam;
    }

    public String getAwayTeam() {
        return awayTeam;
    }

    public String getCompetition() {
        return competition;
    }

    public String getVenue() {
        return venue;
    }

    public String getDateTime() {
        return dateTime;
    }

    public String getType() {
        return type;
    }

    public String getStatus() {
        return status;
    }

    public boolean isPublished() {
        return published;
    }

    public Integer getHomeScore() {
        return homeScore;
    }

    public Integer getAwayScore() {
        return awayScore;
    }

    // Compatibility getters for MatchDbHelper

    public String getOpponent() {
        return awayTeam;
    }

    public String getStadium() {
        return venue;
    }
    public boolean isPlayed() {
        return STATUS_PLAYED.equalsIgnoreCase(status);
    }
    public boolean isLive() {
        return STATUS_LIVE.equalsIgnoreCase(status);
    }

    public boolean isScheduled() {
        return STATUS_SCHEDULED.equalsIgnoreCase(status);
    }
    public String getMatchDate() {
        return dateTime;
    }

    // Setters
    public void setId(long id) {
        this.id = id;
    }

    public void setHomeTeam(String homeTeam) {
        this.homeTeam = homeTeam;
    }

    public void setAwayTeam(String awayTeam) {
        this.awayTeam = awayTeam;
    }

    public void setCompetition(String competition) {
        this.competition = competition;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public void setDateTime(String dateTime) {
        this.dateTime = dateTime;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }

    public void setHomeScore(Integer homeScore) {
        this.homeScore = homeScore;
    }

    public void setAwayScore(Integer awayScore) {
        this.awayScore = awayScore;
    }

    // Compatibility setters for MatchDbHelper

    public void setOpponent(String opponent) {
        this.awayTeam = opponent;
    }

    public void setStadium(String stadium) {
        this.venue = stadium;
    }

    public void setMatchDate(String matchDate) {
        this.dateTime = matchDate;
    }

    /** Converts old labels ("Upcoming", "Finished"...) to the status codes. */
    public static String normalizeStatus(String raw) {
        if (raw == null) {
            return STATUS_SCHEDULED;
        }
        switch (raw.trim().toUpperCase(java.util.Locale.ROOT)) {
            case "LIVE":
                return STATUS_LIVE;
            case "PLAYED":
            case "FINISHED":
                return STATUS_PLAYED;
            case "POSTPONED":
                return STATUS_POSTPONED;
            default:
                return STATUS_SCHEDULED;
        }
    }
}
