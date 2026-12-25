package com.ftf.artagi.dao;

import android.content.Context;

import com.ftf.artagi.model.NewsFeedItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Reads the published news for supporters.
 * TEMPORARY: returns demo articles. The next step replaces fetchPublished()
 * with a real query on the admin news tables (NewsDbHelper).
 */
public class NewsFeedDao {

    private final Context context;

    public NewsFeedDao(Context context) {
        this.context = context.getApplicationContext();
    }

    public List<NewsFeedItem> fetchPublished() {
        List<NewsFeedItem> list = new ArrayList<>();
        list.add(item(1, "Welcome to the 9ARTAGI app",
                "The Tunisian Football Federation application brings the match schedule, the latest news and the national squad to your phone.",
                "FEDERATION", 0, true));
        list.add(item(2, "Training camp preparations begin",
                "The technical staff starts the preparation of the next international window. The list of players will be announced by the Head Coach.",
                "FOOTBALL", 2, false));
        list.add(item(3, "Official announcement for supporters",
                "Official information for supporters will be published here first. Stay connected to follow the federation announcements.",

                "ANNOUNCEMENTS", 5, true));
        list.add(item(4, "Match schedule updated",
                "New matches were added to the calendar. Check the Matches section for dates, venues and kick-off times.",
                "GENERAL", 9, false));
        return list;
    }

    private NewsFeedItem item(long id, String title, String content, String category, int daysAgo, boolean video) {
        NewsFeedItem n = new NewsFeedItem();
        n.setId(id);
        n.setTitle(title);
        n.setContent(content);
        n.setCategory(category);
        n.setPublishedAt(System.currentTimeMillis() - daysAgo * 86_400_000L);
        if (video) {
            n.addAttachment(new NewsFeedItem.Attachment(NewsFeedItem.Attachment.VIDEO, "demo://video", "Highlights"));
        }
        return n;
    }
}