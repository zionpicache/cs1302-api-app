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

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * REPLACE WITH NON-SHOUTING DESCRIPTION OF YOUR APP.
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
        searchField = new TextField("oppenheimer");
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
        gameImageOne.setFitWidth(80);
        gameImageOne.setFitHeight(115);
        gameImageTwo.setFitWidth(80);
        gameImageTwo.setFitHeight(115);
        gameImageThree.setFitWidth(80);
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
        scene = new Scene(root, 635, 250);
        stage.setTitle("ApiApp!");
        stage.setScene(scene);
        stage.setOnCloseRequest(event -> Platform.exit());
        stage.sizeToScene();
        stage.show();
        Platform.runLater(() -> stage.setResizable(false));
    } // start

    private void searchMovie() {
        try {
            searchButton.setDisable(true);

            OMDbResponse omdbResponse = getOMDbResponse(getQuery());
            genre = omdbResponse.Genre;
            Platform.runLater(() -> movieTitle.setText("Title: " + omdbResponse.Title));
            Platform.runLater(() -> movieYear.setText("Year: " + omdbResponse.Year));
            Platform.runLater(() -> genreLabel.setText("Based on genre: " + omdbResponse.Genre));
            Platform.runLater(() -> movieDirector.setText("Director: " + omdbResponse.Director));
            Platform.runLater(() -> movieRating.setText("IMDb Rating: " + omdbResponse.imdbRating));
            movieImage.setImage(new Image(omdbResponse.Poster));

            searchButton.setDisable(false);
        } catch (IOException | InterruptedException e) {
            searchButton.setDisable(false);
            System.err.println(e.getMessage());
        }
    }

    private String getQuery() {
        String movie = URLEncoder.encode(searchField.getText(), StandardCharsets.UTF_8);
        String endpoint = "https://www.omdbapi.com/?t=";
        String key = "&apikey=718993a6";
        return endpoint + movie + key;
    }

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
