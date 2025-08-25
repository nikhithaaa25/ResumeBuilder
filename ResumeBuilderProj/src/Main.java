import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class Main extends Application {

    // Template names for each design
    private final String[] templateNames = {
            "Pastel Bloom",    // 1 - pastel pink
            "Mint Whisper",    // 2 - pastel green
            "Ocean Mist",      // 3 - pastel blue
            "Lavender Haze",   // 4 - pastel lavender
            "Sunny Dusk"       // 5 - pastel peach
    };

    @Override
    public void start(Stage primaryStage) {
        // ===== Template Selection Scene (Beige & Brown UI) =====
        BorderPane chooserRoot = new BorderPane();
        chooserRoot.setPadding(new Insets(24));
        chooserRoot.setStyle("-fx-background-color: #f5efe6;"); // beige

        Label title = new Label("Choose Your Resume Template");
        title.setFont(Font.font("Georgia", 26));
        title.setTextFill(Color.web("#6b4528ff")); // brown
        BorderPane.setAlignment(title, Pos.CENTER);
        chooserRoot.setTop(title);

        // two rows: top (1..3), second row centered (4..5)
        VBox all = new VBox(22);
        all.setAlignment(Pos.CENTER);

        HBox row1 = new HBox(20);
        row1.setAlignment(Pos.CENTER);
        row1.getChildren().addAll(
                buildTemplateCard(1, primaryStage),
                buildTemplateCard(2, primaryStage),
                buildTemplateCard(3, primaryStage)
        );

        HBox row2 = new HBox(20);
        row2.setAlignment(Pos.CENTER); // center templates 4 and 5
        row2.getChildren().addAll(
                buildTemplateCard(4, primaryStage),
                buildTemplateCard(5, primaryStage)
        );

        all.getChildren().addAll(row1, row2);
        chooserRoot.setCenter(all);

        Label tip = new Label("Tip: Preview the template with your data, then Download as PDF.");
        tip.setTextFill(Color.web("#6b4f3b"));
        BorderPane.setAlignment(tip, Pos.CENTER);
        BorderPane.setMargin(tip, new Insets(10, 0, 0, 0));
        chooserRoot.setBottom(tip);

        Scene chooserScene = new Scene(chooserRoot, 1100, 720);
        primaryStage.setTitle("Resume Builder — Template Selection");
        primaryStage.setScene(chooserScene);
        primaryStage.show();
    }

    private VBox buildTemplateCard(int id, Stage stage) {
        String bg;
        switch (id) {
            case 1: bg = "#ffe6f0"; break; // pastel pink
            case 2: bg = "#e6fff2"; break; // pastel green
            case 3: bg = "#e6f0ff"; break; // pastel blue
            case 4: bg = "#f1e6ff"; break; // pastel lavender
            default: bg = "#fff1e6";       // pastel peach
        }

        VBox card = new VBox(10);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(16));
        card.setPrefSize(260, 220);
        card.setStyle(
                "-fx-background-color: " + bg + ";" +
                "-fx-background-radius: 16;" +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.12), 12, 0, 0, 6);"
        );

        // Use template name from the array
        Label name = new Label(templateNames[id - 1]);
        name.setFont(Font.font("Verdana", 16));
        name.setTextFill(Color.web("#444"));

        // mini visual mockup (thumbnail)
        Region mock = buildMiniMockup(id);
        mock.setPrefSize(220, 130);

        Button useBtn = new Button("Use Template");
        useBtn.setStyle(buttonBrown());
        useBtn.setOnAction(e -> openBuilder(stage, id));

        card.getChildren().addAll(name, mock, useBtn);
        return card;
    }

    private Region buildMiniMockup(int id) {
        // simple shapes to hint layout, colors/accents per template
        StackPane p = new StackPane();
        p.setStyle("-fx-background-color: rgba(255,255,255,0.85); -fx-background-radius: 12; -fx-border-color: rgba(0,0,0,0.12); -fx-border-radius: 12;");
        Pane canvas = new Pane();
        canvas.setPrefSize(220, 130);

        switch (id) {
            case 1 -> { // centered name + circle photo
                Region nameBand = rect(140, 16, "#c06c84"); nameBand.relocate(40, 14);
                Region photo = circle(44, "#ffb6c1"); photo.relocate(88, 40);
                Region line1 = rect(160, 6, "#ddd"); line1.relocate(30, 94);
                Region line2 = rect(120, 6, "#ddd"); line2.relocate(50, 108);
                canvas.getChildren().addAll(nameBand, photo, line1, line2);
            }
            case 2 -> { // left sidebar
                Region side = rect(60, 130, "#a8e6cf"); side.relocate(0, 0);
                Region photo = circle(36, "#7fcfb1"); photo.relocate(12, 12);
                Region name = rect(120, 12, "#2b4d3f"); name.relocate(80, 14);
                Region l1 = rect(120, 6, "#ddd"); l1.relocate(80, 40);
                Region l2 = rect(120, 6, "#ddd"); l2.relocate(80, 54);
                Region l3 = rect(120, 6, "#ddd"); l3.relocate(80, 68);
                canvas.getChildren().addAll(side, photo, name, l1, l2, l3);
            }
            case 3 -> { // header band, photo right
                Region band = rect(220, 16, "#a7c7e7"); band.relocate(0, 8);
                Region name = rect(150, 12, "#3b5b9a"); name.relocate(10, 10);
                Region photo = circle(32, "#8bb0de"); photo.relocate(176, 4);
                Region l1 = rect(200, 6, "#ddd"); l1.relocate(10, 40);
                Region l2 = rect(200, 6, "#ddd"); l2.relocate(10, 54);
                Region l3 = rect(160, 6, "#ddd"); l3.relocate(10, 68);
                canvas.getChildren().addAll(band, name, photo, l1, l2, l3);
            }
            case 4 -> { // large header color
                Region header = rect(220, 34, "#cdb4db"); header.relocate(0, 0);
                Region name = rect(130, 14, "#3d2b4f"); name.relocate(10, 10);
                Region photo = circle(28, "#b59dca"); photo.relocate(180, 4);
                Region l1 = rect(200, 6, "#ddd"); l1.relocate(10, 48);
                Region l2 = rect(180, 6, "#ddd"); l2.relocate(10, 62);
                Region l3 = rect(160, 6, "#ddd"); l3.relocate(10, 76);
                canvas.getChildren().addAll(header, name, photo, l1, l2, l3);
            }
            default -> { // left accent bar, compact title with photo
                Region bar = rect(8, 130, "#ffd6a5"); bar.relocate(0, 0);
                Region photo = circle(22, "#ffc48a"); photo.relocate(18, 8);
                Region title = rect(120, 12, "#8a5a44"); title.relocate(50, 10);
                Region l1 = rect(180, 6, "#ddd"); l1.relocate(20, 40);
                Region l2 = rect(180, 6, "#ddd"); l2.relocate(20, 54);
                Region l3 = rect(150, 6, "#ddd"); l3.relocate(20, 68);
                canvas.getChildren().addAll(bar, photo, title, l1, l2, l3);
            }
        }
        p.getChildren().add(canvas);
        return p;
    }

    private Region rect(double w, double h, String color) {
        Region r = new Region();
        r.setPrefSize(w, h);
        r.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 6;");
        return r;
    }

    private Region circle(double d, String color) {
        Region r = new Region();
        r.setPrefSize(d, d);
        r.setStyle("-fx-background-color: " + color + "; -fx-background-radius: " + (d / 2) + ";");
        return r;
    }

    private void openBuilder(Stage stage, int templateId) {
        ResumeBuilder builder = new ResumeBuilder(templateId);
        Scene builderScene = new Scene(builder.buildSceneRoot(), 1100, 720);
        stage.setTitle("Resume Builder — " + templateNames[templateId - 1]);
        stage.setScene(builderScene);
    }

    private String buttonBrown() {
        return """
               -fx-background-color: #624632ff;
               -fx-text-fill: white;
               -fx-font-weight: bold;
               -fx-background-radius: 8;
               -fx-padding: 8 14;
               -fx-cursor: hand;
               """;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
