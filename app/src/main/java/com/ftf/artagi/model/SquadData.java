
package com.ftf.artagi.model;

import java.util.List;

public class SquadData {

    private final long id;
    private final long matchId;
    private final String formation;
    private final List<Player> players;
    private final List<String> roles;

    public SquadData(long id,
                     long matchId,
                     String formation,
                     List<Player> players,
                     List<String> roles) {

        this.id = id;
        this.matchId = matchId;
        this.formation = formation;
        this.players = players;
        this.roles = roles;
    }

    public long getId() {
        return id;
    }

    public long getMatchId() {
        return matchId;
    }

    public String getFormation() {
        return formation;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public List<String> getRoles() {
        return roles;
    }
}
