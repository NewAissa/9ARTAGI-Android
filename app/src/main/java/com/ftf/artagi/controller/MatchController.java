
package com.ftf.artagi.controller;

import android.content.Context;

import com.ftf.artagi.dao.MatchDao;
import com.ftf.artagi.model.Match;

import java.util.List;

/**
 * Controller: business rules for match management.
 * Supporters only see published matches.
 */
public class MatchController {

    private final MatchDao dao;

    public MatchController(Context context) {
        this.dao = new MatchDao(context);
    }

    // Get matches according to status filter
    public List<Match> list(String statusFilter) {
        return dao.getAll(statusFilter, false);
    }

    // Administrators
    public List<Match> listAllForAdmin(String statusFilter) {
        return dao.getAll(statusFilter, true);
    }
    // Get a match only if it is published
    public Match get(long id) {
        Match match = dao.getById(id);

        if (match != null && match.isPublished()) {
            return match;
        }

        return null;
    }
}
