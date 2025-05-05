package cs1302.api;

import java.io.IOException;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.util.List;
import java.util.ArrayList;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * An app where the user inputs a movie then recieves game recommendations with a similar genre.
 */
public class ApiApp extends Application {

    public static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
        .version(HttpClient.Version.HTTP_2)
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build();

    public static Gson GSON = new GsonBuilder()
        .setPrettyPrinting()
        .create();

    Stage stage;
    Scene scene;
    VBox root;
    Label titleLabel;
    HBox mainHBox;
    Separator horizontal;
    Separator vertical;
    VBox leftPanel;
    Label leftLabel;
    HBox searchBar;
    TextField searchField;
    Button searchButton;
    HBox movieHBox;
    ImageView movieImage;
    VBox movieInfo;
    Label movieTitle;
    Label movieYear;
    Label movieDirector;
    Label movieRating;
    VBox rightPanel;
    Label rightLabel;
    Label genreLabel;
    HBox gamesHBox;
    VBox gameOne;
    VBox gameTwo;
    VBox gameThree;
    ImageView gameImageOne;
    ImageView gameImageTwo;
    ImageView gameImageThree;
    Label gameTitleOne;
    Label gameTitleTwo;
    Label gameTitleThree;
    String genre;

    /**
     * Constructs an {@code ApiApp} object. This default (i.e., no argument)
     * constructor is executed in Step 2 of the JavaFX Application Life-Cycle.
     */
    public ApiApp() {
        root = new VBox(5);
        titleLabel = new Label("Movie-To-Game Recommender");
        mainHBox = new HBox();
        horizontal = new Separator();
        vertical = new Separator(Orientation.VERTICAL);
        leftPanel = new VBox(10);
        leftLabel = new Label("Movie Search");
        searchBar = new HBox(5);
        searchField = new TextField("marvel");
        searchButton = new Button("Search");
        movieHBox = new HBox(10);
        movieImage = new ImageView(new Image("file:resources/default.jpg"));
        movieInfo = new VBox(5);
        movieTitle = new Label("Title:");
        movieYear = new Label("Year:");
        movieDirector = new Label("Director:");
        movieRating = new Label("IMDb Rating:");
        rightPanel = new VBox(10);
        rightLabel = new Label("Recommended Games");
        genreLabel = new Label("Based on genre:");
        gamesHBox = new HBox(30);
        gameOne = new VBox(5);
        gameTwo = new VBox(5);
        gameThree = new VBox(5);
        gameImageOne = new ImageView(new Image("file:resources/default.jpg"));
        gameImageTwo = new ImageView(new Image("file:resources/default.jpg"));
        gameImageThree = new ImageView(new Image("file:resources/default.jpg"));
        gameTitleOne = new Label("-----");
        gameTitleTwo = new Label("-----");
        gameTitleThree = new Label("-----");
    } // ApiApp

    /** {@inheritDoc} */
    @Override
    public void init() {

        // connecting components
        root.getChildren().addAll(titleLabel, horizontal, mainHBox);
        mainHBox.getChildren().addAll(leftPanel, vertical, rightPanel);
        leftPanel.getChildren().addAll(leftLabel, searchBar, movieHBox);
        searchBar.getChildren().addAll(searchField, searchButton);
        movieHBox.getChildren().addAll(movieImage, movieInfo);
        movieInfo.getChildren().addAll(movieTitle, movieYear, movieDirector, movieRating);
        rightPanel.getChildren().addAll(rightLabel, genreLabel, gamesHBox);
        gamesHBox.getChildren().addAll(gameOne, gameTwo, gameThree);
        gameOne.getChildren().addAll(gameImageOne, gameTitleOne);
        gameTwo.getChildren().addAll(gameImageTwo, gameTitleTwo);
        gameThree.getChildren().addAll(gameImageThree, gameTitleThree);

        // searchButton
        searchButton.setOnAction(event -> runThread(() -> searchMovie()));

        // styling
        root.setAlignment(Pos.CENTER);
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 23));
        titleLabel.setPadding(new Insets(5));
        leftLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        rightLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        mainHBox.setHgrow(leftPanel, Priority.ALWAYS);
        mainHBox.setHgrow(vertical, Priority.ALWAYS);
        mainHBox.setHgrow(rightPanel, Priority.ALWAYS);
        leftPanel.setAlignment(Pos.TOP_CENTER);
        searchBar.setAlignment(Pos.TOP_CENTER);
        movieHBox.setAlignment(Pos.CENTER);
        movieInfo.setAlignment(Pos.CENTER_LEFT);
        rightPanel.setAlignment(Pos.TOP_CENTER);
        gamesHBox.setAlignment(Pos.TOP_CENTER);
        movieImage.setFitWidth(80);
        movieImage.setFitHeight(115);
        gameImageOne.setFitWidth(115);
        gameImageOne.setFitHeight(115);
        gameImageTwo.setFitWidth(115);
        gameImageTwo.setFitHeight(115);
        gameImageThree.setFitWidth(115);
        gameImageThree.setFitHeight(115);
        gameTitleOne.setFont(Font.font("System", 10));
        gameTitleTwo.setFont(Font.font("System", 10));
        gameTitleThree.setFont(Font.font("System", 10));
        gameOne.setAlignment(Pos.TOP_CENTER);
        gameTwo.setAlignment(Pos.TOP_CENTER);
        gameThree.setAlignment(Pos.TOP_CENTER);
    }

    /** {@inheritDoc} */
    @Override
    public void start(Stage stage) {
        this.stage = stage;
        scene = new Scene(root, 800, 250);
        stage.setTitle("ApiApp!");
        stage.setScene(scene);
        stage.setOnCloseRequest(event -> Platform.exit());
        stage.sizeToScene();
        stage.show();
        Platform.runLater(() -> stage.setResizable(false));
    } // start

    /**
     * Searches the OMDb API for the inputted movie then finds games with similar genres.
     */
    private void searchMovie() {
        try {
            OMDbResponse omdbResponse = getOMDbResponse(getOMDbQuery());
            Platform.runLater(() -> movieTitle.setText("Title: " + omdbResponse.Title));
            Platform.runLater(() -> movieYear.setText("Year: " + omdbResponse.Year));
            Platform.runLater(() -> genreLabel.setText("Based on genre: " + omdbResponse.Genre));
            Platform.runLater(() -> movieDirector.setText("Director: " + omdbResponse.Director));
            Platform.runLater(() -> movieRating.setText("IMDb Rating: " + omdbResponse.imdbRating));
            movieImage.setImage(new Image(omdbResponse.Poster));
            String[] genres = omdbResponse.Genre.split(",");
            genre = genres[0].trim().toLowerCase();

            System.out.println(getRAWGQuery());
            RAWGResponse rawgResponse = getRAWGResponse(getRAWGQuery());

            if (rawgResponse.results.length > 3) {
                List<String> gameNames = new ArrayList<>();
                List<Image> gameImages = new ArrayList<>();
                for (RAWGResult result : rawgResponse.results) {
                    gameNames.add(result.name);
                    gameImages.add(new Image(result.background_image));
                }
                int one = (int)(Math.random() * gameImages.size());
                int two = (int)(Math.random() * gameImages.size());
                int three = (int)(Math.random() * gameImages.size());
                gameImageOne.setImage(gameImages.get(one));
                gameImageTwo.setImage(gameImages.get(two));
                gameImageThree.setImage(gameImages.get(three));
                Platform.runLater(() -> gameTitleOne.setText(gameNames.get(one)));
                Platform.runLater(() -> gameTitleTwo.setText(gameNames.get(two)));
                Platform.runLater(() -> gameTitleThree.setText(gameNames.get(three)));
            } else {
                gameImageOne.setImage(new Image("file:resources/default.jpg"));
                gameImageTwo.setImage(new Image("file:resources/default.jpg"));
                gameImageThree.setImage(new Image("file:resources/default.jpg"));
                Platform.runLater(() -> gameTitleOne.setText("n/a"));
                Platform.runLater(() -> gameTitleTwo.setText("n/a"));
                Platform.runLater(() -> gameTitleThree.setText("n/a"));
            }
        } catch (IOException | InterruptedException e) {
            searchButton.setDisable(false);
            System.err.println(e.getMessage());
        }
    }

     /**
     * Constructs a URL-encoded query URI string.
     *
     * @return URL-encoded query URI string
     */
    private String getOMDbQuery() {
        String movie = URLEncoder.encode(searchField.getText(), StandardCharsets.UTF_8);
        String endpoint = "https://www.omdbapi.com/?t=";
        String key = "&apikey=718993a6";
        return endpoint + movie + key;
    }

    /**
     * Makes a request to the OMDb API and parses the JSON-formatted response string.
     *
     * @param query URL-encoded query URI string
     * @return parsed JSON-formatted response string
     * @throws IOException if response is not successful
     * @throws InterruptedException
     */
    private OMDbResponse getOMDbResponse(String query) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(query)).build();
        HttpResponse<String> response = HTTP_CLIENT.send(request, BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException(response.toString());
        } else {
            return GSON.fromJson(response.body(), OMDbResponse.class);
        }
    }

    /**
     * Constructs a URL-encoded query URI string.
     *
     * @return URL-encoded query URI string
     */
    private String getRAWGQuery() {
        String game = URLEncoder.encode(genre, StandardCharsets.UTF_8);
        String endpoint = "https://api.rawg.io/api/games?genres=";
        String key = "&key=5750c16d5efd4e73a056468712aaa0f3";
        return endpoint + game + key;
    }

    /**
     * Makes a request to the RAWG Video Games API and parses the JSON-formatted response string.
     *
     * @param query URL-encoded query URI string
     * @return parsed JSON-formatted response string
     * @throws IOException if response is not successful
     * @throws InterruptedException
     */
    private RAWGResponse getRAWGResponse(String query) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(query)).build();
        HttpResponse<String> response = HTTP_CLIENT.send(request, BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException(response.toString());
        } else {
            return GSON.fromJson(response.body(), RAWGResponse.class);
        }
    }

    /**
     * Creates and runs a new thread.
     *
     * @param r task to run in thread
     */
    private void runThread(Runnable r) {
        Thread t = new Thread(r);
        t.setDaemon(true);
        t.start();
    }

} // ApiApp
