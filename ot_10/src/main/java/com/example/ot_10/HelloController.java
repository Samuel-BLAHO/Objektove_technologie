package com.example.ot_10;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.*;

public class HelloController {
    @FXML private TextField nameText;
    @FXML private TextField surnameText;
    @FXML private ComboBox<Course> courseCombo;
    @FXML private DatePicker datePicker;
    @FXML TableView<Enrollment> tableView;
    @FXML TableColumn<Enrollment, String  > nameCol ;
    @FXML TableColumn<Enrollment,  String> surnameCol ;
    @FXML TableColumn<Enrollment,  String> courseCol ;
    @FXML TableColumn<Enrollment, String > dateCol ;
    private ObservableList<Enrollment> enrollments= FXCollections.observableArrayList();
    private ObservableList<Course> courses= FXCollections.observableArrayList();
    private Enrollment selectedEnrollment;

    private String URL="jdbc:mysql://localhost/javacourse";
    private String USERNAME="root";
    private String PASSWORD="";

    public void initialize(){
        tableView.setItems(enrollments);
        courseCombo.setItems(courses);

        nameCol.setCellValueFactory(c->c.getValue().nameProperty());
        surnameCol.setCellValueFactory(c->c.getValue().surnameProperty());
        courseCol.setCellValueFactory(c->c.getValue().getCourse().nameProperty());
        dateCol.setCellValueFactory(c->c.getValue().dateProperty());

        try {
            getCourses();
            getEnrollments();
        }catch (SQLException e){System.out.println(e.getMessage());}

        tableView.setOnMouseClicked(event ->{
            if (tableView.getSelectionModel().getSelectedIndex()!=-1){
                Enrollment enro=tableView.getSelectionModel().getSelectedItem();
                nameText.setText(enro.getName());
                surnameText.setText(enro.getSurname());
                datePicker.getEditor().setText(enro.getDate());
                courseCombo.getSelectionModel().select(enro.getCourse());
                selectedEnrollment= enro;
            }
        });
    }

    private void getCourses() throws SQLException {
        Connection conn = DriverManager.getConnection(URL,USERNAME,PASSWORD);
        String sql="SELECT id,name FROM course";
        PreparedStatement ps=conn.prepareStatement(sql);
        ResultSet rs= ps.executeQuery();
        while (rs.next()){
            courses.add(new Course(
                    rs.getInt("id"),
                    rs.getString("name")
            ));
            System.out.println("Načítaný kurz ID: " + rs.getInt("id"));
        }
    }
    private void getEnrollments() throws SQLException {
        enrollments.clear();

        String sql = "SELECT id, name, surname, date, course_id " +
                "FROM enrollment";

        try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Course c = null;

                for (Course course : courses) {
                    if (course.getId() == rs.getInt("course_id")) {
                        c = course;
                        break;
                    }
                }

                enrollments.add(new Enrollment(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("surname"),
                        c,
                        rs.getString("date")
                ));
            }
        }
    }
    public void add(){
        String sql="INSERT INTO enrollment(name, surname, date, course_id) " +
                "VALUES(?,?,?,?) ";
        try (Connection conn = DriverManager.getConnection(URL,USERNAME,PASSWORD);
             PreparedStatement ps=conn.prepareStatement(sql)){
            ps.setString(1,nameText.getText());
            ps.setString( 2,surnameText.getText() );
            ps.setString( 3,datePicker.getValue().toString() );
            ps.setInt(4, courseCombo.getValue().getId());
            ps.execute();
            getEnrollments();
            tableView.refresh();
        }catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }

    public void update(){
        String sql="UPDATE enrollment SET name=?, surname=?, date=?, course_id=? " +
                "WHERE id=?";
        try (Connection conn = DriverManager.getConnection(URL,USERNAME,PASSWORD);
             PreparedStatement ps=conn.prepareStatement(sql)) {
            ps.setString(1, nameText.getText());
            ps.setString(2, surnameText.getText());
            ps.setString(3, datePicker.getEditor().getText());
            ps.setInt(4, courseCombo.getValue().getId());
            ps.setInt(5, tableView.getSelectionModel().getSelectedItem().getId());
            ps.executeUpdate();
            getEnrollments();
            tableView.refresh();
        }catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }

    public void remove(){
        try{
            if (tableView.getSelectionModel().getSelectedItem()!=null){
                Alert a= new Alert(Alert.AlertType.CONFIRMATION,"chces naozaj zmazat?",
                ButtonType.YES,ButtonType.NO);
                a.setTitle("Pozor");
                if (a.showAndWait().get()==ButtonType.YES){
                    Connection conn = DriverManager.getConnection(URL,USERNAME,PASSWORD);
                    String sql="DELETE FROM enrollment " +
                            "WHERE id=?";
                    PreparedStatement ps=conn.prepareStatement(sql);
                    ps.setInt(1,selectedEnrollment.getId());
                    ps.executeUpdate();
                    conn.close();
                    getEnrollments();
                    tableView.refresh();
                }

            }

        }catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }
}
