package cs1302.api;

import java.net.http.HttpClient;

import javafx.application.Application;
import javafx.application.Platform;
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

    /**
     * Constructs an {@code ApiApp} object. This default (i.e., no argument)
     * constructor is executed in Step 2 of the JavaFX Application Life-Cycle.
     */
    public ApiApp() {
        root = new VBox(5);
        titleLabel = new Label("Movie-To-Game Recommender");
        mainHBox = new HBox(5);
        horizontal = new Separator();
        vertical = new Separator(Orientation.VERTICAL);

        leftPanel = new VBox(5);
        leftLabel = new Label("Movie Search");
        searchBar = new HBox(5);
        searchField = new TextField("oppenheimer");
        searchButton = new Button("Search");
        movieHBox = new HBox(5);
        movieImage = new ImageView();
        movieInfo = new VBox(5);
        movieTitle = new Label("Title: ");
        movieYear = new Label("Year: ");
        movieDirector = new Label("Director: ");
        movieRating = new Label("IMDB Rating: ");

        rightPanel = new VBox(5);
        rightLabel = new Label("Recommended Games");
        genreLabel = new Label("Based on genre: ");
        gamesHBox = new HBox(5);
        gameOne = new VBox(5);
        gameTwo = new VBox(5);
        gameThree = new VBox(5);
        gameImageOne = new ImageView();
        gameImageTwo = new ImageView();
        gameImageThree = new ImageView();
        gameTitleOne = new Label("game");
        gameTitleTwo = new Label("game");
        gameTitleThree = new Label("game");

    } // ApiApp

    /** {@inheritDoc} */
    @Override
    public void init() {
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

        root.setAlignment(Pos.CENTER);
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        titleLabel.setPadding(new Insets(5));
        mainHBox.setHgrow(rightPanel, Priority.ALWAYS);
        leftPanel.setAlignment(Pos.TOP_CENTER);
        searchBar.setAlignment(Pos.TOP_CENTER);
        rightPanel.setAlignment(Pos.TOP_CENTER);
        gamesHBox.setAlignment(Pos.TOP_CENTER);
    }

    /** {@inheritDoc} */
    @Override
    public void start(Stage stage) {
        this.stage = stage;
        scene = new Scene(root, 500, 250);

        stage.setTitle("ApiApp!");
        stage.setScene(scene);
        stage.setOnCloseRequest(event -> Platform.exit());
        stage.sizeToScene();
        stage.show();
        Platform.runLater(() -> stage.setResizable(false));
    } // start

} // ApiApp
