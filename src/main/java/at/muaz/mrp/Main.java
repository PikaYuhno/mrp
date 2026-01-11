package at.muaz.mrp;

import at.muaz.mrp.http.*;
import at.muaz.mrp.controller.*;
import at.muaz.mrp.repository.*;
import at.muaz.mrp.service.*;
import at.muaz.mrp.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        String jdbcUrl = System.getenv().getOrDefault("JDBC_URL", "jdbc:postgresql://localhost:5432/mrp");
        String jdbcUser = System.getenv().getOrDefault("JDBC_USER", "mrp");
        String jdbcPass = System.getenv().getOrDefault("JDBC_PASS", "mrp");

        Database db = new Database(jdbcUrl, jdbcUser, jdbcPass);
        TokenService tokens = new TokenService();
        UserRepository userRepo = new UserRepository(db);
        MediaRepository mediaRepo = new MediaRepository(db);
        RatingRepository ratingRepo = new RatingRepository(db);
        FavoriteRepository favoriteRepo = new FavoriteRepository(db);
        RatingLikeRepository ratingLikeRepo = new RatingLikeRepository(db);

        // Initialize services
        UserService userService = new UserService(userRepo, tokens);
        MediaService mediaService = new MediaService(mediaRepo, userRepo, ratingRepo, favoriteRepo);
        RecommendationService recommendationService = new RecommendationService(mediaRepo, ratingRepo, userRepo);
        LeaderboardService leaderboardService = new LeaderboardService(userRepo, ratingRepo);
        RatingLikeService ratingLikeService = new RatingLikeService(ratingLikeRepo, ratingRepo);

        // Initialize controllers with services
        UserController userCtrl = new UserController(userService);
        MediaController mediaCtrl = new MediaController(mediaService);
        RatingController ratingCtrl = new RatingController(mediaService);
        FavoritesController favoritesCtrl = new FavoritesController(mediaService);
        RecommendationController recommendationCtrl = new RecommendationController(recommendationService);
        LeaderboardController leaderboardCtrl = new LeaderboardController(leaderboardService);
        RatingLikeController ratingLikeCtrl = new RatingLikeController(ratingLikeService);

        Router router = new Router();
        router.get("/health", (ex, p) -> HttpUtil.send(ex, 200, java.util.Map.of("status","ok")));

// Public
        router.post("/api/users/register", userCtrl::register);
        router.post("/api/users/login", userCtrl::login);

// Protected
        AuthMiddleware auth = new AuthMiddleware(tokens);
        router.get("/api/users/:username/profile", auth.requireAuth(userCtrl::profile));
        router.put("/api/users/:username/profile", auth.requireAuth(userCtrl::updateProfile));
        router.post("/api/media", auth.requireAuth(mediaCtrl::create));
        router.get("/api/media/:id", auth.requireAuth(mediaCtrl::get));
        router.put("/api/media/:id", auth.requireAuth(mediaCtrl::update));
        router.delete("/api/media/:id", auth.requireAuth(mediaCtrl::delete));
        router.get("/api/media", auth.requireAuth(mediaCtrl::search));
        router.get("/api/media/:id/rating", auth.requireAuth(mediaCtrl::getUserRatingForMedia));
        router.get("/api/media/:id/is-favorited", auth.requireAuth(mediaCtrl::isMediaFavorited));

        // Rating endpoints
        router.post("/api/media/:mediaId/rate", auth.requireAuth(ratingCtrl::rate));
        router.put("/api/ratings/:ratingId", auth.requireAuth(ratingCtrl::updateRating));
        router.delete("/api/ratings/:ratingId", auth.requireAuth(ratingCtrl::deleteRating));
        router.get("/api/users/:username/ratings", auth.requireAuth(ratingCtrl::getUserRatings));

        // Rating like endpoints
        router.post("/api/ratings/:ratingId/like", auth.requireAuth(ratingLikeCtrl::likeRating));
        router.delete("/api/ratings/:ratingId/like", auth.requireAuth(ratingLikeCtrl::unlikeRating));
        router.get("/api/ratings/:ratingId/likes", auth.requireAuth(ratingLikeCtrl::getRatingLikes));
        router.get("/api/ratings/:ratingId/like-status", auth.requireAuth(ratingLikeCtrl::getUserRatingLikeStatus));

        // Favorites endpoints
        router.post("/api/media/:mediaId/favorite", auth.requireAuth(favoritesCtrl::addFavorite));
        router.delete("/api/media/:mediaId/favorite", auth.requireAuth(favoritesCtrl::removeFavorite));
        router.get("/api/users/:username/favorites", auth.requireAuth(favoritesCtrl::getUserFavorites));

        // Recommendations endpoint
        router.get("/api/recommendations", auth.requireAuth(recommendationCtrl::getRecommendations));

        // Leaderboard endpoint
        router.get("/api/leaderboard", auth.requireAuth(leaderboardCtrl::getLeaderboard));

        HttpServerFactory.start(port, router);
        System.out.println("MRP listening on http://localhost:" + port);
    }
}