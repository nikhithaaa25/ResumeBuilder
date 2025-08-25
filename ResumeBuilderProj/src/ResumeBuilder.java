import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ResumeBuilder {

    // spacing constants for "evenly spaced" layout
    private static final double SECTION_GAP = 20;
    private static final double FIELD_GAP = 10;
    private static final double MAX_FORM_WIDTH = 920;

    private final int templateId;

    // Root containers
    private final BorderPane root = new BorderPane();
    private final StackPane previewHolder = new StackPane();

    // Action bar
    private final Button btnPreview = new Button("Preview");
    private final Button btnDownload = new Button("Download PNG");
    private final Button btnBackToForm = new Button("Edit");

    // Photo
    private Image profilePhoto;
    private final ImageView photoPreview = new ImageView();

    // ===== Form fields =====
    // Personal & contact
    private final TextField tfName = tf("Full Name");
    private final TextField tfEmail = tf("Email");
    private final TextField tfPhone = tf("Phone");
    private final TextField tfAddress = tf("Address");
    private final TextField tfLinkedIn = tf("LinkedIn URL");
    private final TextField tfGithub = tf("GitHub URL");
    private final TextField tfPlace = tf("Place (e.g., City, Country)");

    // Objective
    private final TextArea taObjective = ta("Objective / Professional Summary", 3);

    // 10th & 12th
    private final TextField tf10School = tf("10th School");
    private final TextField tf10Board = tf("10th Board");
    private final TextField tf10Year = tf("10th Year");
    private final TextField tf10Score = tf("10th Percentage / CGPA");

    private final TextField tf12School = tf("12th School");
    private final TextField tf12Board = tf("12th Board");
    private final TextField tf12Year = tf("12th Year");
    private final TextField tf12Score = tf("12th Percentage / CGPA");

    // CGPA (Mandatory)
    private final TextField tfCGPA = tf("Overall CGPA (mandatory)");

    // Higher Education (dynamic)
    private final VBox boxHigherEdu = new VBox(FIELD_GAP);

    // Work Experience (dynamic)
    private final VBox boxWork = new VBox(FIELD_GAP);

    // Skills/Hobbies/Extracurricular (dynamic lists)
    private final VBox boxSkills = new VBox(FIELD_GAP);
    private final VBox boxHobbies = new VBox(FIELD_GAP);
    private final VBox boxExtra = new VBox(FIELD_GAP);

    public ResumeBuilder(int templateId) {
        this.templateId = templateId;
    }

    public Pane buildSceneRoot() {
        buildUI();
        return root;
    }

    private void buildUI() {
        root.setPadding(new Insets(16));

        // Main form wrapper (even spacing, centered, fixed max width)
        VBox formContent = new VBox(SECTION_GAP);
        formContent.setPadding(new Insets(22));
        formContent.setFillWidth(true);
        formContent.setStyle("-fx-background-color: " + pickThemeBg(templateId) + "; "
                + "-fx-background-radius: 14; "
                + "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.10), 12, 0, 0, 6);");

        // cap width for readability and even spacing
        StackPane centered = new StackPane(formContent);
        centered.setPadding(new Insets(10));
        StackPane.setAlignment(formContent, Pos.TOP_CENTER);
        formContent.setMaxWidth(MAX_FORM_WIDTH);

        // Action bar
        HBox actions = new HBox(10, btnBackToForm, btnPreview, btnDownload);
        actions.setAlignment(Pos.CENTER_RIGHT);
        styleActionButtons();

        // Photo upload + live preview (right side of personal section)
        Button btnUploadPhoto = new Button("Upload Photo");
        btnUploadPhoto.setOnAction(e -> pickPhoto());
        formButton(btnUploadPhoto);

        photoPreview.setFitWidth(120);
        photoPreview.setFitHeight(120);
        photoPreview.setPreserveRatio(true);
        photoPreview.setStyle("-fx-background-color: rgba(0,0,0,0.05); -fx-background-radius: 8;");

        VBox photoBox = new VBox(8, btnUploadPhoto, photoPreview);
        photoBox.setAlignment(Pos.TOP_CENTER);

        // Grid with two evenly spaced columns
        GridPane grid = new GridPane();
        grid.setHgap(18);
        grid.setVgap(14);
        ColumnConstraints c1 = new ColumnConstraints();
        ColumnConstraints c2 = new ColumnConstraints();
        c1.setPercentWidth(50);
        c2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(c1, c2);

        int r = 0;

        Label banner = new Label("Resume Details");
        banner.setFont(Font.font(pickHeaderFont(templateId), 22));
        banner.setTextFill(Color.web(pickAccent(templateId)));
        grid.add(banner, 0, r, 2, 1);
        GridPane.setHalignment(banner, HPos.LEFT);
        r++;

        grid.add(sectionHeader("Objective / Summary"), 0, r, 2, 1);
        r++;
        grid.add(taObjective, 0, r, 2, 1);
        r++;

        grid.add(sectionHeader("Personal & Contact"), 0, r);
        grid.add(sectionHeader("Photo"), 1, r);
        r++;

        VBox leftPersonal = vbox(
                tfName, tfEmail, tfPhone, tfAddress, tfLinkedIn, tfGithub, tfPlace
        );
        fillWidth(leftPersonal);
        styleInputs(leftPersonal);

        grid.add(leftPersonal, 0, r);
        grid.add(photoBox, 1, r);
        r++;

        grid.add(sectionHeader("10th Details"), 0, r);
        grid.add(sectionHeader("12th Details & Overall CGPA"), 1, r);
        r++;

        VBox tenth = vbox(tf10School, tf10Board, tf10Year, tf10Score);
        styleInputs(tenth);
        VBox twelfth = vbox(tf12School, tf12Board, tf12Year, tf12Score, tfCGPA);
        styleInputs(twelfth);
        grid.add(tenth, 0, r);
        grid.add(twelfth, 1, r);
        r++;

        // Higher Education
        grid.add(sectionHeader("Higher Education (Institution, Degree, Duration)"), 0, r, 2, 1);
        r++;
        Button btnAddEdu = new Button("➕ Add Education");
        formButton(btnAddEdu);
        btnAddEdu.setOnAction(e -> boxHigherEdu.getChildren().add(eduRow("", "", "")));
        grid.add(new HBox(10, btnAddEdu), 0, r, 2, 1);
        r++;
        grid.add(boxHigherEdu, 0, r, 2, 1);
        r++;

        // Work Experience
        grid.add(sectionHeader("Work Experience"), 0, r, 2, 1);
        r++;
        Button btnAddWork = new Button("➕ Add Work");
        formButton(btnAddWork);
        btnAddWork.setOnAction(e -> boxWork.getChildren().add(workRow("", "", "", "")));
        grid.add(new HBox(10, btnAddWork), 0, r, 2, 1);
        r++;
        grid.add(boxWork, 0, r, 2, 1);
        r++;

        // Skills / Hobbies / Extracurricular
        grid.add(sectionHeader("Skills"), 0, r);
        grid.add(sectionHeader("Hobbies & Extracurricular"), 1, r);
        r++;

        Button btnAddSkill = new Button("➕ Add Skill");
        formButton(btnAddSkill);
        btnAddSkill.setOnAction(e -> {
            TextField t = tf("Skill");
            t.setStyle(inputStyle());
            t.setMaxWidth(Double.MAX_VALUE);
            boxSkills.getChildren().add(t);
        });

        Button btnAddHobby = new Button("➕ Add Hobby");
        formButton(btnAddHobby);
        btnAddHobby.setOnAction(e -> {
            TextField t = tf("Hobby");
            t.setStyle(inputStyle());
            t.setMaxWidth(Double.MAX_VALUE);
            boxHobbies.getChildren().add(t);
        });

        Button btnAddExtra = new Button("➕ Add Activity");
        formButton(btnAddExtra);
        btnAddExtra.setOnAction(e -> {
            TextField t = tf("Activity");
            t.setStyle(inputStyle());
            t.setMaxWidth(Double.MAX_VALUE);
            boxExtra.getChildren().add(t);
        });

        VBox leftSkills = vbox(new HBox(10, btnAddSkill), boxSkills);
        VBox rightHobbyExtra = vbox(
                new HBox(10, btnAddHobby, btnAddExtra),
                new Label("Hobbies:"), boxHobbies,
                new Label("Extracurricular:"), boxExtra
        );
        grid.add(leftSkills, 0, r);
        grid.add(rightHobbyExtra, 1, r);
        r++;

        formContent.getChildren().setAll(
                actions,
                grid
        );

        // Smooth, full-page scroll
        ScrollPane sp = new ScrollPane(centered);
        sp.setFitToWidth(true);
        sp.setPannable(true);
        sp.setStyle("-fx-background-color: transparent;");
        sp.getContent().setOnScroll(ev -> sp.setVvalue(sp.getVvalue() - ev.getDeltaY() * 0.003));

        root.setCenter(sp);

        // Actions
        btnBackToForm.setOnAction(e -> root.setCenter(sp));
        btnPreview.setOnAction(e -> {
            if (!validate()) return;
            Region preview = buildPreview();
            previewHolder.getChildren().setAll(preview);

            VBox previewPage = new VBox(SECTION_GAP, new HBox(10, btnBackToForm, btnDownload), previewHolder);
            previewPage.setPadding(new Insets(22));
            previewPage.setStyle("-fx-background-color: " + pickThemeBg(templateId) + "; "
                    + "-fx-background-radius: 14; "
                    + "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.10), 12, 0, 0, 6);");

            StackPane centerPreview = new StackPane(previewPage);
            StackPane.setAlignment(previewPage, Pos.TOP_CENTER);
            previewPage.setMaxWidth(MAX_FORM_WIDTH);

            ScrollPane spPrev = new ScrollPane(centerPreview);
            spPrev.setFitToWidth(true);
            spPrev.setPannable(true);
            spPrev.setStyle("-fx-background-color: transparent;");
            spPrev.getContent().setOnScroll(ev -> spPrev.setVvalue(spPrev.getVvalue() - ev.getDeltaY() * 0.003));

            root.setCenter(spPrev);
        });

        btnDownload.setOnAction(e -> exportSnapshotAsPNGThenPDF());
    }

    // ====== Preview builders: 5 distinct layouts/themes/fonts/photo positions ======
    private Region buildPreview() {
        return switch (templateId) {
            case 1 -> templateOne();
            case 2 -> templateTwo();
            case 3 -> templateThree();
            case 4 -> templateFour();
            case 5 -> templateFive();
            default -> templateOne();
        };
    }

    // T1: Pastel Pink, centered name, photo centered
    private Region templateOne() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: #fff; -fx-background-radius: 10;");

        Label name = new Label(get(tfName));
        name.setFont(Font.font("Georgia", 30));
        name.setTextFill(Color.web("#c06c84"));
        HBox nameBox = new HBox(name);
        nameBox.setAlignment(Pos.CENTER);

        ImageView pic = photoForPreview(120);
        HBox picBox = new HBox(pic);
        picBox.setAlignment(Pos.CENTER);

        Region divider = pastelDivider("#ffb6c1");

        VBox body = new VBox(8,
                fieldBlock("Objective", get(taObjective)),
                educationBlock(),
                workBlock(),
                skillsBlock(),
                hobbyBlock(),
                extraBlock(),
                contactBlock(),
                placeBlock()
        );

        root.getChildren().addAll(nameBox, picBox, divider, body);
        return root;
    }

    // T2: Pastel Green, left sidebar
    private Region templateTwo() {
        BorderPane root = new BorderPane();

        VBox side = new VBox(10);
        side.setPadding(new Insets(18));
        side.setPrefWidth(280);
        side.setStyle("-fx-background-color: #a8e6cf;");

        ImageView pic = photoForPreview(140);
        Label sideName = new Label(get(tfName));
        sideName.setFont(Font.font("Trebuchet MS", 22));
        sideName.setTextFill(Color.web("#2b4d3f"));

        VBox sideContact = new VBox(6,
                new Label("Contact"),
                new Label(get(tfEmail)),
                new Label(get(tfPhone)),
                new Label(get(tfAddress)),
                new Label(get(tfLinkedIn)),
                new Label(get(tfGithub))
        );
        for (Node n : sideContact.getChildren()) {
            if (n instanceof Label) ((Label) n).setTextFill(Color.web("#2b4d3f"));
        }

        side.getChildren().addAll(pic, sideName, new Separator(), sideContact);

        VBox main = new VBox(12);
        main.setPadding(new Insets(20));
        main.getChildren().addAll(
                fieldBlock("Objective", get(taObjective)),
                educationBlock(),
                workBlock(),
                skillsBlock(),
                hobbyBlock(),
                extraBlock(),
                placeBlock()
        );

        root.setLeft(side);
        root.setCenter(main);
        return root;
    }

    // T3: Pastel Blue, band header, photo right
    private Region templateThree() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(24));

        HBox header = new HBox(12);
        VBox left = new VBox(4);
        Label name = new Label(get(tfName));
        name.setFont(Font.font("Verdana", 28));
        name.setTextFill(Color.web("#3b5b9a"));
        Label objective = new Label(get(taObjective));
        objective.setWrapText(true);
        left.getChildren().addAll(name, objective);

        ImageView pic = photoForPreview(110);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(left, spacer, pic);

        Region band = new Region();
        band.setPrefHeight(6);
        band.setStyle("-fx-background-color: #a7c7e7; -fx-background-radius: 3;");

        VBox body = new VBox(10,
                educationBlock(),
                workBlock(),
                skillsBlock(),
                hobbyBlock(),
                extraBlock(),
                contactBlock(),
                placeBlock()
        );

        root.getChildren().addAll(header, band, body);
        return root;
    }

    // T4: Pastel Lavender, big header bar
    private Region templateFour() {
        VBox root = new VBox(12);

        HBox header = new HBox(12);
        header.setPadding(new Insets(20));
        header.setStyle("-fx-background-color: #cdb4db;");
        Label name = new Label(get(tfName));
        name.setFont(Font.font("Cambria", 28));
        name.setTextFill(Color.web("#3d2b4f"));

        ImageView pic = photoForPreview(90);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(name, spacer, pic);

        VBox content = new VBox(12);
        content.setPadding(new Insets(22));
        content.getChildren().addAll(
                fieldBlock("Objective", get(taObjective)),
                educationBlock(),
                workBlock(),
                skillsBlock(),
                hobbyBlock(),
                extraBlock(),
                contactBlock(),
                placeBlock()
        );

        root.getChildren().addAll(header, content);
        return root;
    }

    // T5: Pastel Peach, left accent bar, compact photo/title
    private Region templateFive() {
        BorderPane root = new BorderPane();

        Region bar = new Region();
        bar.setPrefWidth(8);
        bar.setStyle("-fx-background-color: #ffd6a5;");
        root.setLeft(bar);

        VBox content = new VBox(10);
        content.setPadding(new Insets(20));

        HBox title = new HBox(10);
        ImageView pic = photoForPreview(80);
        Label name = new Label(get(tfName));
        name.setFont(Font.font("Times New Roman", 30));
        name.setTextFill(Color.web("#8a5a44"));
        title.getChildren().addAll(pic, name);
        title.setAlignment(Pos.CENTER_LEFT);

        content.getChildren().addAll(
                title,
                fieldBlock("Objective", get(taObjective)),
                educationBlock(),
                workBlock(),
                skillsBlock(),
                hobbyBlock(),
                extraBlock(),
                contactBlock(),
                placeBlock()
        );

        root.setCenter(content);
        return root;
    }

    // ===== Export (Preview → PNG, PDF-ready hook) =====
    private void exportSnapshotAsPNGThenPDF() {
        if (previewHolder.getChildren().isEmpty()) {
            alert("Please click Preview first.");
            return;
        }
        WritableImage img = previewHolder.snapshot(new SnapshotParameters(), null);

        FileChooser fc = new FileChooser();
        fc.setTitle("Save Resume");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG Image", "*.png"));
        File file = fc.showSaveDialog(null);
        if (file == null) return;

        try {
            if (!file.getName().toLowerCase().endsWith(".png")) {
                file = new File(file.getAbsolutePath() + ".png");
            }
            ImageIO.write(SwingFXUtils.fromFXImage(img, null), "png", file);

            // For PDF: add iText7 / PDFBox and place this PNG on a page (see previous comments).
            alert("Saved preview as PNG:\n" + file.getAbsolutePath() + "\n\n"
                    + "Add iText7/PDFBox to export as PDF.");

        } catch (IOException ex) {
            alert("Failed to save: " + ex.getMessage());
        }
    }

    // ===== Blocks for preview text =====
    private VBox fieldBlock(String title, String text) {
        Label h = new Label(title);
        h.setFont(Font.font("Arial", 16));
        h.setTextFill(Color.web("#444"));
        Label t = new Label(text == null ? "" : text);
        t.setWrapText(true);
        VBox box = new VBox(4, h, t);
        box.setStyle("-fx-padding: 6 0 6 0;");
        return box;
    }

    private VBox educationBlock() {
        VBox edu = new VBox(6);
        Label h = new Label("Education");
        h.setFont(Font.font("Arial", 16));
        h.setTextFill(Color.web("#444"));

        VBox list = new VBox(4);
        list.getChildren().add(new Label("10th: " + joinNonEmpty(get(tf10School), get(tf10Board), get(tf10Year), get(tf10Score))));
        list.getChildren().add(new Label("12th: " + joinNonEmpty(get(tf12School), get(tf12Board), get(tf12Year), get(tf12Score))));
        list.getChildren().add(new Label("Overall CGPA: " + get(tfCGPA)));

        for (Node n : boxHigherEdu.getChildren()) {
            if (n instanceof HBox row) {
                TextField f1 = null, f2 = null, f3 = null;
                int idx = 0;
                for (Node cn : row.getChildren()) {
                    if (cn instanceof TextField tf) {
                        if (idx == 0) f1 = tf;
                        else if (idx == 1) f2 = tf;
                        else if (idx == 2) f3 = tf;
                        idx++;
                    }
                }
                String line = joinNonEmpty(f1 == null ? "" : get(f1), f2 == null ? "" : get(f2), f3 == null ? "" : get(f3));
                if (!line.isBlank()) list.getChildren().add(new Label(line));
            }
        }

        edu.getChildren().addAll(h, list);
        return edu;
    }

    private VBox workBlock() {
        VBox v = new VBox(6);
        Label h = new Label("Work Experience");
        h.setFont(Font.font("Arial", 16));
        h.setTextFill(Color.web("#444"));

        VBox list = new VBox(6);
        for (Node n : boxWork.getChildren()) {
            if (n instanceof VBox vb) {
                List<TextField> fs = new ArrayList<>();
                for (Node cn : vb.getChildren()) {
                    if (cn instanceof TextField tf) fs.add(tf);
                }
                String company = val(fs, 0), role = val(fs, 1), dur = val(fs, 2), desc = val(fs, 3);
                String title = joinNonEmpty(company, role, dur);
                if (!title.isBlank()) {
                    VBox item = new VBox(
                            new Label(title),
                            new Label(desc)
                    );
                    list.getChildren().add(item);
                }
            }
        }

        v.getChildren().addAll(h, list);
        return v;
    }

    private VBox skillsBlock() {
        VBox v = new VBox(6);
        Label h = new Label("Skills");
        h.setFont(Font.font("Arial", 16));
        h.setTextFill(Color.web("#444"));
        VBox list = new VBox(3);
        for (Node n : boxSkills.getChildren()) {
            if (n instanceof TextField tf) {
                if (!tf.getText().isBlank()) list.getChildren().add(new Label("• " + tf.getText()));
            }
        }
        v.getChildren().addAll(h, list);
        return v;
    }

    private VBox hobbyBlock() {
        VBox v = new VBox(6);
        Label h = new Label("Hobbies");
        h.setFont(Font.font("Arial", 16));
        h.setTextFill(Color.web("#444"));
        VBox list = new VBox(3);
        for (Node n : boxHobbies.getChildren()) {
            if (n instanceof TextField tf) {
                if (!tf.getText().isBlank()) list.getChildren().add(new Label("• " + tf.getText()));
            }
        }
        v.getChildren().addAll(h, list);
        return v;
    }

    private VBox extraBlock() {
        VBox v = new VBox(6);
        Label h = new Label("Extracurricular Activities");
        h.setFont(Font.font("Arial", 16));
        h.setTextFill(Color.web("#444"));
        VBox list = new VBox(3);
        for (Node n : boxExtra.getChildren()) {
            if (n instanceof TextField tf) {
                if (!tf.getText().isBlank()) list.getChildren().add(new Label("• " + tf.getText()));
            }
        }
        v.getChildren().addAll(h, list);
        return v;
    }

    private VBox contactBlock() {
        VBox v = new VBox(4,
                new Label("Contact"),
                new Label(get(tfEmail)),
                new Label(get(tfPhone)),
                new Label(get(tfAddress)),
                new Label(get(tfLinkedIn)),
                new Label(get(tfGithub))
        );
        ((Label) v.getChildren().get(0)).setFont(Font.font("Arial", 16));
        ((Label) v.getChildren().get(0)).setTextFill(Color.web("#444"));
        return v;
    }

    private VBox placeBlock() {
        return fieldBlock("Place", get(tfPlace));
    }

    // ====== row builders (even spacing + remove buttons) ======
    private HBox eduRow(String a, String b, String c) {
        TextField f1 = tf("Institution"); f1.setText(a);
        TextField f2 = tf("Degree");      f2.setText(b);
        TextField f3 = tf("Duration");    f3.setText(c);

        f1.setStyle(inputStyle()); f2.setStyle(inputStyle()); f3.setStyle(inputStyle());
        f1.setMaxWidth(Double.MAX_VALUE); f2.setMaxWidth(Double.MAX_VALUE); f3.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(f1, Priority.ALWAYS); HBox.setHgrow(f2, Priority.ALWAYS); HBox.setHgrow(f3, Priority.ALWAYS);

        HBox fields = new HBox(FIELD_GAP, f1, f2, f3);
        fields.setAlignment(Pos.CENTER_LEFT);

        Button del = new Button("🗑 Remove");
        del.setOnAction(e -> boxHigherEdu.getChildren().remove(fields));
        del.setStyle("""
            -fx-background-color: #ef9a9a;
            -fx-text-fill: white;
            -fx-background-radius: 6;
            -fx-padding: 4 8;
            -fx-cursor: hand;
        """);

        HBox row = new HBox(FIELD_GAP, fields, del);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private VBox workRow(String company, String role, String duration, String desc) {
        TextField f1 = tf("Company");     f1.setText(company);
        TextField f2 = tf("Role");        f2.setText(role);
        TextField f3 = tf("Duration");    f3.setText(duration);
        TextField f4 = tf("Description"); f4.setText(desc);

        f1.setStyle(inputStyle()); f2.setStyle(inputStyle());
        f3.setStyle(inputStyle()); f4.setStyle(inputStyle());

        f1.setMaxWidth(Double.MAX_VALUE); f2.setMaxWidth(Double.MAX_VALUE);
        f3.setMaxWidth(Double.MAX_VALUE); f4.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(f1, Priority.ALWAYS); HBox.setHgrow(f2, Priority.ALWAYS);
        HBox.setHgrow(f3, Priority.ALWAYS); HBox.setHgrow(f4, Priority.ALWAYS);

        VBox box = new VBox(FIELD_GAP, f1, f2, f3, f4);
        Button del = new Button("🗑 Remove");
        del.setOnAction(e -> boxWork.getChildren().remove(box));
        del.setStyle("""
            -fx-background-color: #ef9a9a;
            -fx-text-fill: white;
            -fx-background-radius: 6;
            -fx-padding: 4 8;
            -fx-cursor: hand;
        """);

        VBox container = new VBox(FIELD_GAP, box, del);
        container.setAlignment(Pos.CENTER_LEFT);
        return container;
    }

    private void pickPhoto() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choose Profile Photo");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File f = fc.showOpenDialog(null);
        if (f != null) {
            profilePhoto = new Image(f.toURI().toString());
            photoPreview.setImage(profilePhoto);
        }
    }

    private ImageView photoForPreview(double size) {
        ImageView iv = new ImageView();
        if (profilePhoto != null) iv.setImage(profilePhoto);
        iv.setFitWidth(size);
        iv.setFitHeight(size);
        iv.setPreserveRatio(true);
        iv.setStyle("-fx-background-color: rgba(0,0,0,0.06); -fx-background-radius: 12;");
        return iv;
    }

    private Label sectionHeader(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("Arial", 15));
        l.setTextFill(Color.web("#333"));
        return l;
    }

    private String inputStyle() {
        return "-fx-background-color: white; -fx-border-color: " + pickAccent(templateId) + ";";
    }

    private void styleActionButtons() {
        String primary = """
            -fx-background-color: #6b4f3b;
            -fx-text-fill: white;
            -fx-font-weight: bold;
            -fx-background-radius: 8;
            -fx-padding: 8 12;
            -fx-cursor: hand;
        """;
        String secondary = """
            -fx-background-color: #b08968;
            -fx-text-fill: white;
            -fx-background-radius: 8;
            -fx-padding: 8 12;
            -fx-cursor: hand;
        """;
        btnPreview.setStyle(primary);
        btnDownload.setStyle(primary);
        btnBackToForm.setStyle(secondary);
    }

    private Region pastelDivider(String color) {
        Region r = new Region();
        r.setPrefHeight(6);
        r.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 3;");
        return r;
    }

    private String pickThemeBg(int id) {
        return switch (id) {
            case 1 -> "#ffe6f0"; // pink
            case 2 -> "#e6fff2"; // green
            case 3 -> "#e6f0ff"; // blue
            case 4 -> "#f1e6ff"; // lavender
            case 5 -> "#fff1e6"; // peach
            default -> "#ffffff";
        };
    }

    private String pickAccent(int id) {
        return switch (id) {
            case 1 -> "#ffb6c1";
            case 2 -> "#a8e6cf";
            case 3 -> "#a7c7e7";
            case 4 -> "#cdb4db";
            case 5 -> "#ffd6a5";
            default -> "#cccccc";
        };
    }

    private String pickHeaderFont(int id) {
        return switch (id) {
            case 1 -> "Georgia";
            case 2 -> "Trebuchet MS";
            case 3 -> "Verdana";
            case 4 -> "Cambria";
            case 5 -> "Times New Roman";
            default -> "Arial";
        };
    }

    // Util creators
    private static TextField tf(String prompt) {
        TextField t = new TextField();
        t.setPromptText(prompt);
        t.setMaxWidth(Double.MAX_VALUE);
        return t;
    }

    private static TextArea ta(String prompt, int rows) {
        TextArea t = new TextArea();
        t.setPromptText(prompt);
        t.setPrefRowCount(rows);
        t.setWrapText(true);
        t.setMaxWidth(Double.MAX_VALUE);
        return t;
    }

    private static VBox vbox(Node... children) {
        VBox v = new VBox(FIELD_GAP, children);
        v.setFillWidth(true);
        return v;
    }

    private void styleInputs(VBox box) {
        for (Node n : box.getChildren()) {
            if (n instanceof TextField) ((TextField) n).setStyle(inputStyle());
        }
    }

    private static void fillWidth(VBox v) {
        v.setFillWidth(true);
        for (Node n : v.getChildren()) {
            if (n instanceof Region) ((Region) n).setMaxWidth(Double.MAX_VALUE);
        }
    }

    private static String get(TextField t) { return t.getText() == null ? "" : t.getText().trim(); }
    private static String get(TextArea t)  { return t.getText() == null ? "" : t.getText().trim(); }

    private static String val(List<TextField> fs, int i) { return i < fs.size() ? get(fs.get(i)) : ""; }

    private static String joinNonEmpty(String... parts) {
        List<String> list = new ArrayList<>();
        for (String p : parts) if (p != null && !p.isBlank()) list.add(p);
        return String.join(" • ", list);
    }

    private static void formButton(Button b) {
        b.setStyle("""
            -fx-background-color: #6b4f3b;
            -fx-text-fill: white;
            -fx-background-radius: 8;
            -fx-padding: 6 10;
            -fx-cursor: hand;
        """);
    }

    private static void alert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }
     private void addInlineValidation() {
        // Name: only letters + spaces
        tfName.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("[a-zA-Z ]*")) {
                tfName.setText(oldVal);
            }
        });

        // Phone: only digits, max 10
        tfPhone.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*")) {
                tfPhone.setText(oldVal);
            }
            if (newVal.length() > 10) {
                tfPhone.setText(oldVal);
            }
        });

        // Years: only 4 digits
        tf10Year.textProperty().addListener((obs, o, n) -> {
            if (!n.matches("\\d*") || n.length() > 4) {
                tf10Year.setText(o);
            }
        });
        tf12Year.textProperty().addListener((obs, o, n) -> {
            if (!n.matches("\\d*") || n.length() > 4) {
                tf12Year.setText(o);
            }
        });

        // Scores + CGPA: numbers + optional decimal
        tf10Score.textProperty().addListener((obs, o, n) -> {
            if (!n.matches("\\d*(\\.\\d*)?")) tf10Score.setText(o);
        });
        tf12Score.textProperty().addListener((obs, o, n) -> {
            if (!n.matches("\\d*(\\.\\d*)?")) tf12Score.setText(o);
        });
        tfCGPA.textProperty().addListener((obs, o, n) -> {
            if (!n.matches("\\d*(\\.\\d*)?")) tfCGPA.setText(o);
        });
    }


    // validate required fields (Name + CGPA)
    // validate required fields (Name, CGPA, Phone, 10th, 12th, Contact)
    private boolean validate() {
    // Basic info
    if (get(tfName).isBlank()) { alert("Name is required."); return false; }
    if (get(tfEmail).isBlank()) { alert("Email is required."); return false; }
    if (!get(tfEmail).matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) { alert("Invalid email format."); return false; }
    if (get(tfPhone).isBlank()) { alert("Phone number is required."); return false; }
    if (!get(tfPhone).matches("\\d{10}")) { alert("Phone number must be 10 digits."); return false; }
    if (get(tfPlace).isBlank()) { alert("Place is required."); return false; }
    if (get(tfAddress).isBlank()) { alert("Contact info is required."); return false; }

    // 10th details
    if (get(tf10School).isBlank()) { alert("10th school name is required."); return false; }
    if (get(tf10Board).isBlank()) { alert("10th board is required."); return false; }
    if (get(tf10Year).isBlank()) { alert("10th passing year is required."); return false; }
    if (!get(tf10Year).matches("\\d{4}")) { alert("10th year must be a valid year (e.g., 2018)."); return false; }
    if (get(tf10Score).isBlank()) { alert("10th percentage is required."); return false; }
    if (!get(tf10Score).matches("\\d+(\\.\\d+)?")) { alert("10th percentage must be a valid number."); return false; }

    // 12th details
    if (get(tf12School).isBlank()) { alert("12th school name is required."); return false; }
    if (get(tf12Board).isBlank()) { alert("12th board is required."); return false; }
    if (get(tf12Year).isBlank()) { alert("12th passing year is required."); return false; }
    if (!get(tf12Year).matches("\\d{4}")) { alert("12th year must be a valid year (e.g., 2020)."); return false; }
    if (get(tf12Score).isBlank()) { alert("12th percentage is required."); return false; }
    if (!get(tf12Score).matches("\\d+(\\.\\d+)?")) { alert("12th percentage must be a valid number."); return false; }


    // Overall CGPA
    if (get(tfCGPA).isBlank()) { alert("Overall CGPA is mandatory."); return false; }
    if (!get(tfCGPA).matches("\\d+(\\.\\d+)?")) { alert("CGPA must be a valid number."); return false; }

    // Photo upload
    if (profilePhoto == null) { alert("Photo upload is mandatory."); return false; }

    return true;
}

}
