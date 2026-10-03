package ru.mirea.fedorov.cinesense.data.repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import ru.mirea.fedorov.cinesense.domain.models.Show;
import ru.mirea.fedorov.cinesense.domain.repository.ShowRepository;

public class ShowRepositoryImpl implements ShowRepository {
    private final List<Show> stubShows;

    public ShowRepositoryImpl() {
        this.stubShows = Arrays.asList(
                new Show(
                        169,
                        "Breaking Bad",
                        Arrays.asList("Drama", "Crime", "Thriller"),
                        9.2,
                        "2008",
                        "Ended",
                        "AMC",
                        "https://static.tvmaze.com/uploads/images/medium_portrait/501/1253519.jpg",
                        "A high school chemistry teacher diagnosed with inoperable lung cancer turns to manufacturing methamphetamine to secure his family's future."
                ),
                new Show(
                        2993,
                        "Stranger Things",
                        Arrays.asList("Drama", "Horror", "Science-Fiction"),
                        8.5,
                        "2016",
                        "Running",
                        "Netflix",
                        "https://static.tvmaze.com/uploads/images/medium_portrait/595/1489169.jpg",
                        "When a young boy vanishes in a small town, a mystery unfolds involving secret experiments, supernatural forces, and one strange little girl."
                ),
                new Show(
                        17861,
                        "Dark",
                        Arrays.asList("Drama", "Science-Fiction", "Mystery"),
                        8.4,
                        "2017",
                        "Ended",
                        "Netflix",
                        "https://static.tvmaze.com/uploads/images/medium_portrait/504/1262352.jpg",
                        "A missing child sets four families on a frantic hunt for answers as they unearth a mind-bending mystery that spans three generations."
                ),
                new Show(
                        46562,
                        "The Last of Us",
                        Arrays.asList("Drama", "Action", "Adventure"),
                        8.3,
                        "2023",
                        "Running",
                        "HBO",
                        "https://static.tvmaze.com/uploads/images/medium_portrait/563/1409008.jpg",
                        "Twenty years after modern civilization has been destroyed, Joel is hired to smuggle Ellie out of an oppressive quarantine zone."
                ),
                new Show(
                        44933,
                        "Severance",
                        Arrays.asList("Drama", "Science-Fiction", "Thriller"),
                        8.4,
                        "2022",
                        "Running",
                        "Apple TV+",
                        "https://static.tvmaze.com/uploads/images/medium_portrait/550/1376450.jpg",
                        "Mark leads a team of office workers whose memories have been surgically divided between their work and personal lives."
                ),
                new Show(
                        30770,
                        "Chernobyl",
                        Arrays.asList("Drama", "History"),
                        8.9,
                        "2019",
                        "Ended",
                        "HBO",
                        "https://static.tvmaze.com/uploads/images/medium_portrait/193/482599.jpg",
                        "The story of the 1986 nuclear accident and the brave men and women who sacrificed to save Europe from unimaginable disaster."
                )
        );
    }

    @Override
    public List<Show> getShows() {
        return new ArrayList<>(stubShows);
    }

    @Override
    public List<Show> searchShows(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getShows();
        }
        String needle = query.trim().toLowerCase(Locale.ROOT);
        List<Show> matched = new ArrayList<>();
        for (Show show : stubShows) {
            if (show.getTitle().toLowerCase(Locale.ROOT).contains(needle)) {
                matched.add(show);
            }
        }
        return matched;
    }

    @Override
    public Show getShowById(int id) {
        for (Show show : stubShows) {
            if (show.getId() == id) {
                return show;
            }
        }
        return null;
    }

    @Override
    public boolean isOfflineFallback() {
        return true;
    }
}
