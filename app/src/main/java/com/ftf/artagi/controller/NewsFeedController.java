package com.ftf.artagi.controller;

import android.content.Context;

import com.ftf.artagi.dao.NewsFeedDao;
import com.ftf.artagi.model.NewsFeedItem;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Controller: loads the published news and filters them by category. */
public class NewsFeedController {

    private final NewsFeedDao dao;
    private List<NewsFeedItem> all = new ArrayList<>();

    public NewsFeedController(Context context) {
        this.dao = new NewsFeedDao(context);
    }

    public void load() {
        all = dao.fetchPublished();
    }

    /** Distinct categories found in the news, in order of appearance. */
    public List<String> categories() {
        Set<String> set = new LinkedHashSet<>();
        for (NewsFeedItem n : all) {
            if (!n.getCategory().isEmpty()) set.add(n.getCategory());
        }

        return new ArrayList<>(set);
    }

    /** category == null returns every article. */
    public List<NewsFeedItem> items(String category) {
        if (category == null) return all;
        List<NewsFeedItem> out = new ArrayList<>();
        for (NewsFeedItem n : all) {
            if (category.equals(n.getCategory())) out.add(n);
        }
        return out;
    }

    public NewsFeedItem find(long id) {
        for (NewsFeedItem n : all) {
            if (n.getId() == id) return n;
        }
        return null;
    }
}