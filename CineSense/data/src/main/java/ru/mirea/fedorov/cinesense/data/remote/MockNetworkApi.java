package ru.mirea.fedorov.cinesense.data.remote;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MockNetworkApi implements NetworkApi {
    private static final String MOCK_SHOWS_JSON = "["
            + "{\"id\":169,\"name\":\"Breaking Bad\",\"genres\":[\"Drama\",\"Crime\",\"Thriller\"],\"status\":\"Ended\",\"premiered\":\"2008-01-20\",\"rating\":{\"average\":9.2},\"network\":{\"name\":\"AMC\"},\"image\":{\"medium\":\"https://static.tvmaze.com/uploads/images/medium_portrait/501/1253519.jpg\"},\"summary\":\"<p>A high school chemistry teacher diagnosed with inoperable lung cancer turns to manufacturing methamphetamine to secure his family's future.</p>\"},"
            + "{\"id\":2993,\"name\":\"Stranger Things\",\"genres\":[\"Drama\",\"Horror\",\"Science-Fiction\"],\"status\":\"Running\",\"premiered\":\"2016-07-15\",\"rating\":{\"average\":8.5},\"webChannel\":{\"name\":\"Netflix\"},\"image\":{\"medium\":\"https://static.tvmaze.com/uploads/images/medium_portrait/595/1489169.jpg\"},\"summary\":\"<p>When a young boy vanishes, a small town uncovers a mystery involving secret experiments and supernatural forces.</p>\"},"
            + "{\"id\":17861,\"name\":\"Dark\",\"genres\":[\"Drama\",\"Science-Fiction\",\"Mystery\"],\"status\":\"Ended\",\"premiered\":\"2017-12-01\",\"rating\":{\"average\":8.4},\"webChannel\":{\"name\":\"Netflix\"},\"image\":{\"medium\":\"https://static.tvmaze.com/uploads/images/medium_portrait/504/1262352.jpg\"},\"summary\":\"<p>A missing child sets four families on a frantic hunt for answers as they unearth a mind-bending mystery that spans three generations.</p>\"},"
            + "{\"id\":46562,\"name\":\"The Last of Us\",\"genres\":[\"Drama\",\"Action\",\"Adventure\"],\"status\":\"Running\",\"premiered\":\"2023-01-15\",\"rating\":{\"average\":8.3},\"network\":{\"name\":\"HBO\"},\"image\":{\"medium\":\"https://static.tvmaze.com/uploads/images/medium_portrait/563/1409008.jpg\"},\"summary\":\"<p>Twenty years after modern civilization has been destroyed, Joel is hired to smuggle Ellie out of an oppressive quarantine zone.</p>\"},"
            + "{\"id\":44933,\"name\":\"Severance\",\"genres\":[\"Drama\",\"Science-Fiction\",\"Thriller\"],\"status\":\"Running\",\"premiered\":\"2022-02-18\",\"rating\":{\"average\":8.4},\"webChannel\":{\"name\":\"Apple TV+\"},\"image\":{\"medium\":\"https://static.tvmaze.com/uploads/images/medium_portrait/550/1376450.jpg\"},\"summary\":\"<p>Mark leads a team of office workers whose memories have been surgically divided between their work and personal lives.</p>\"},"
            + "{\"id\":30770,\"name\":\"Chernobyl\",\"genres\":[\"Drama\",\"History\"],\"status\":\"Ended\",\"premiered\":\"2019-05-06\",\"rating\":{\"average\":8.9},\"network\":{\"name\":\"HBO\"},\"image\":{\"medium\":\"https://static.tvmaze.com/uploads/images/medium_portrait/193/482599.jpg\"},\"summary\":\"<p>The story of the 1986 nuclear accident and the brave men and women who sacrificed to save Europe from unimaginable disaster.</p>\"},"
            + "{\"id\":82,\"name\":\"Game of Thrones\",\"genres\":[\"Drama\",\"Adventure\",\"Fantasy\"],\"status\":\"Ended\",\"premiered\":\"2011-04-17\",\"rating\":{\"average\":8.9},\"network\":{\"name\":\"HBO\"},\"image\":{\"medium\":\"https://static.tvmaze.com/uploads/images/medium_portrait/498/1245274.jpg\"},\"summary\":\"<p>Noble families fight for control of the mythical land of Westeros while an ancient enemy returns.</p>\"},"
            + "{\"id\":618,\"name\":\"Better Call Saul\",\"genres\":[\"Drama\",\"Crime\",\"Legal\"],\"status\":\"Ended\",\"premiered\":\"2015-02-08\",\"rating\":{\"average\":8.6},\"network\":{\"name\":\"AMC\"},\"image\":{\"medium\":\"https://static.tvmaze.com/uploads/images/medium_portrait/501/1253515.jpg\"},\"summary\":\"<p>The trials and tribulations of criminal lawyer Jimmy McGill in the years leading up to his fateful run-in with Walter White.</p>\"},"
            + "{\"id\":335,\"name\":\"Sherlock\",\"genres\":[\"Drama\",\"Crime\",\"Mystery\"],\"status\":\"Ended\",\"premiered\":\"2010-07-25\",\"rating\":{\"average\":8.9},\"network\":{\"name\":\"BBC One\"},\"image\":{\"medium\":\"https://static.tvmaze.com/uploads/images/medium_portrait/171/428042.jpg\"},\"summary\":\"<p>A modern update finds the famous sleuth and his doctor partner solving crime in 21st century London.</p>\"},"
            + "{\"id\":15299,\"name\":\"The Boys\",\"genres\":[\"Action\",\"Crime\",\"Science-Fiction\"],\"status\":\"Running\",\"premiered\":\"2019-07-26\",\"rating\":{\"average\":8.4},\"webChannel\":{\"name\":\"Prime Video\"},\"image\":{\"medium\":\"https://static.tvmaze.com/uploads/images/medium_portrait/518/1296126.jpg\"},\"summary\":\"<p>A group of vigilantes set out to take down corrupt superheroes who abuse their superpowers.</p>\"},"
            + "{\"id\":431,\"name\":\"Friends\",\"genres\":[\"Comedy\",\"Romance\"],\"status\":\"Ended\",\"premiered\":\"1994-09-22\",\"rating\":{\"average\":8.5},\"network\":{\"name\":\"NBC\"},\"image\":{\"medium\":\"https://static.tvmaze.com/uploads/images/medium_portrait/41/104550.jpg\"},\"summary\":\"<p>Follows the personal and professional lives of six twenty to thirty-something-year-old friends living in Manhattan.</p>\"},"
            + "{\"id\":526,\"name\":\"The Office\",\"genres\":[\"Comedy\"],\"status\":\"Ended\",\"premiered\":\"2005-03-24\",\"rating\":{\"average\":8.5},\"network\":{\"name\":\"NBC\"},\"image\":{\"medium\":\"https://static.tvmaze.com/uploads/images/medium_portrait/481/1204342.jpg\"},\"summary\":\"<p>A mockumentary on a group of typical office workers at the Scranton branch of Dunder Mifflin Paper Company.</p>\"},"
            + "{\"id\":112,\"name\":\"Dexter\",\"genres\":[\"Drama\",\"Crime\",\"Mystery\"],\"status\":\"Ended\",\"premiered\":\"2006-10-01\",\"rating\":{\"average\":8.4},\"network\":{\"name\":\"Showtime\"},\"image\":{\"medium\":\"https://static.tvmaze.com/uploads/images/medium_portrait/498/1246067.jpg\"},\"summary\":\"<p>By day, mild-mannered Dexter is a blood-spatter analyst for the Miami police; by night, he hunts killers who escaped justice.</p>\"},"
            + "{\"id\":38963,\"name\":\"The Mandalorian\",\"genres\":[\"Action\",\"Adventure\",\"Science-Fiction\"],\"status\":\"Running\",\"premiered\":\"2019-11-12\",\"rating\":{\"average\":8.3},\"webChannel\":{\"name\":\"Disney+\"},\"image\":{\"medium\":\"https://static.tvmaze.com/uploads/images/medium_portrait/501/1253498.jpg\"},\"summary\":\"<p>The travels of a lone bounty hunter in the outer reaches of the galaxy, far from the authority of the New Republic.</p>\"},"
            + "{\"id\":216,\"name\":\"Rick and Morty\",\"genres\":[\"Comedy\",\"Adventure\",\"Science-Fiction\"],\"status\":\"Running\",\"premiered\":\"2013-12-02\",\"rating\":{\"average\":8.8},\"network\":{\"name\":\"Adult Swim\"},\"image\":{\"medium\":\"https://static.tvmaze.com/uploads/images/medium_portrait/571/1428971.jpg\"},\"summary\":\"<p>An animated series following the misadventures of cynical mad scientist Rick Sanchez and his grandson Morty.</p>\"},"
            + "{\"id\":44458,\"name\":\"Fallout\",\"genres\":[\"Drama\",\"Action\",\"Science-Fiction\"],\"status\":\"Running\",\"premiered\":\"2024-04-10\",\"rating\":{\"average\":8.1},\"webChannel\":{\"name\":\"Prime Video\"},\"image\":{\"medium\":\"https://static.tvmaze.com/uploads/images/medium_portrait/505/1263973.jpg\"},\"summary\":\"<p>In a future post-apocalyptic Los Angeles, citizens must live in underground bunkers to protect themselves from radiation and mutants.</p>\"}"
            + "]";

    @Override
    public List<ShowDto> fetchShows() throws Exception {
        JSONArray array = new JSONArray(MOCK_SHOWS_JSON);
        List<ShowDto> result = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            result.add(parseShow(array.getJSONObject(i)));
        }
        return result;
    }

    @Override
    public List<ShowDto> searchShows(String query) throws Exception {
        List<ShowDto> all = fetchShows();
        if (query == null || query.trim().isEmpty()) {
            return all;
        }
        String needle = query.trim().toLowerCase(Locale.ROOT);
        List<ShowDto> filtered = new ArrayList<>();
        for (ShowDto dto : all) {
            if (dto.getName().toLowerCase(Locale.ROOT).contains(needle)) {
                filtered.add(dto);
            }
        }
        return filtered;
    }

    @Override
    public ShowDto fetchShowById(int id) throws Exception {
        for (ShowDto dto : fetchShows()) {
            if (dto.getId() == id) {
                return dto;
            }
        }
        return null;
    }

    private ShowDto parseShow(JSONObject item) {
        int id = item.optInt("id", 0);
        String name = item.optString("name", "");
        List<String> genres = new ArrayList<>();
        JSONArray genresJson = item.optJSONArray("genres");
        if (genresJson != null) {
            for (int i = 0; i < genresJson.length(); i++) {
                genres.add(genresJson.optString(i));
            }
        }
        JSONObject ratingObj = item.optJSONObject("rating");
        double rating = ratingObj != null ? ratingObj.optDouble("average", 0.0) : 0.0;
        if (Double.isNaN(rating)) {
            rating = 0.0;
        }
        String premiered = item.optString("premiered", "");
        String status = item.optString("status", "");
        String networkName = "";
        JSONObject networkObj = item.optJSONObject("network");
        if (networkObj != null) {
            networkName = networkObj.optString("name", "");
        } else {
            JSONObject webChannel = item.optJSONObject("webChannel");
            if (webChannel != null) {
                networkName = webChannel.optString("name", "");
            }
        }
        String imageUrl = "";
        JSONObject imageObj = item.optJSONObject("image");
        if (imageObj != null) {
            imageUrl = imageObj.optString("medium", "");
        }
        String summary = item.optString("summary", "");
        return new ShowDto(id, name, genres, rating, premiered, status, networkName, imageUrl, summary);
    }
}
