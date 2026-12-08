package com.example.ot_databazebs;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.*;
import java.time.LocalDate;

public class HelloController {
    @FXML
    private TableView<Expense> tableView;
    @FXML
    private TableColumn<Expense, Number> priceCol;
    @FXML
    private TableColumn<Expense, String> dateCol;
    @FXML
    private TableColumn<Expense, String> shopCol;
    @FXML
    private TableColumn<Expense, String> categoryCol;
    @FXML private Label label;
    @FXML private Spinner<Integer> priceSpinner;
    @FXML private ComboBox<Shop> shopComboBox;
    @FXML private ComboBox<Category> categoryComboBox;
    @FXML private DatePicker datePicker;
    private Expense selectedExpense;

    private ObservableList<Expense> expenses= FXCollections.observableArrayList();
    private ObservableList<Shop> shops= FXCollections.observableArrayList();
    private ObservableList<Category> categories= FXCollections.observableArrayList();

    private String URL="jdbc:mysql://localhost/javadata";
    private String USERNAME="root";
    private String PASSWORD="";

    public void initialize(){
        tableView.setItems(expenses);
        shopComboBox.setItems(shops);
        categoryComboBox.setItems(categories);
        priceSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0,10000000,0)
        );

        priceCol.setCellValueFactory(c->c.getValue().priceProperty());
        dateCol.setCellValueFactory(c->c.getValue().dateProperty());
        shopCol.setCellValueFactory(c->c.getValue().getShop().nameProperty());
        categoryCol.setCellValueFactory(c->c.getValue().getCategory().nameProperty());

        tableView.setOnMouseClicked(event -> {
            Expense expense= tableView.getSelectionModel().getSelectedItem();
            if (expense!=null ){
                priceSpinner.getValueFactory().setValue(expense.getPrice());
                datePicker.setValue(LocalDate.parse(expense.getDate()) );
                shopComboBox.setValue(expense.getShop());
                categoryComboBox.setValue(expense.getCategory());
                selectedExpense=expense;
            }
        });
        getCategory();
        getShop();
        getExpense();
    }

    public void getExpense(){
        expenses.clear();
        String sql="SELECT e.id,e.price,e.date," +
                "s.name AS shop_name, s.id AS shop_id," +
                "c.name AS category_name,c.id AS category_id " +
                "FROM expense e " +
                "JOIN shop s ON e.shop_id=s.id " +
                "JOIN category c ON e.category_id = c.id " +
                "ORDER BY e.id";
        try(Connection conn= DriverManager.getConnection(URL,USERNAME,PASSWORD);
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()){
                Category category =new Category(
                        rs.getInt("category_id"),
                        rs.getString("category_name")
                );

                Shop shop =new Shop(
                        rs.getInt("shop_id"),
                        rs.getString("shop_name")
                );
                expenses.add(new Expense(
                        rs.getInt("id"),
                        rs.getInt("price"),
                        rs.getString("date"),
                        shop,
                        category
                ));
                tableView.refresh();

            }

        }catch (SQLException e){
            label.setText(e.getMessage());
            System.out.println(e.getMessage());

        }
    }
    public void getShop(){
        shops.clear();
        String sql="SELECT id,name FROM shop";
        try(Connection conn= DriverManager.getConnection(URL,USERNAME,PASSWORD);
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()){
                shops.add(new Shop(
                        rs.getInt("id"),
                        rs.getString("name")
                ));
            }

        }catch (SQLException e){
            label.setText(e.getMessage());
            System.out.println(e.getMessage());
        }
    }

    public void getCategory(){
        categories.clear();
        String sql="SELECT id,name FROM category";
        try(Connection conn= DriverManager.getConnection(URL,USERNAME,PASSWORD);
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
            while(rs.next()){
                categories.add(new Category(
                        rs.getInt("id"),
                        rs.getString("name")
                ));
            }

        }catch (SQLException e){
            label.setText(e.getMessage());
            System.out.println(e.getMessage());
        }
    }

    public void add(){
        String sql="INSERT INTO expense(price,date,shop_id,category_id) " +
                " VALUES(?,?,?,?)";
        try(Connection conn= DriverManager.getConnection(URL,USERNAME,PASSWORD);
            PreparedStatement ps = conn.prepareStatement(sql)){

            ps.setInt(1,priceSpinner.getValue());
            ps.setString(2,datePicker.getValue().toString());
            ps.setInt(3,shopComboBox.getValue().getId());
            ps.setInt(4,categoryComboBox.getValue().getId());
            ps.executeUpdate();
            getExpense();
            selectedExpense=null;
        }catch (SQLException e){
            label.setText(e.getMessage());
            System.out.println(e.getMessage());
        }
    }
    public void save() {
        String sql = "UPDATE expense SET price=?,date=?,shop_id=?,category_id=? " +
                " WHERE id=?";
        try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, priceSpinner.getValue());
            ps.setString(2, datePicker.getValue().toString());
            ps.setInt(3, shopComboBox.getValue().getId());
            ps.setInt(4, categoryComboBox.getValue().getId());
            ps.setInt(5, selectedExpense.getId());
            ps.executeUpdate();
            getExpense();
            selectedExpense = null;
        } catch (SQLException e) {
            label.setText(e.getMessage());
            System.out.println(e.getMessage());
        }
    }
    public void delete(){
        if (selectedExpense==null)return;

        Alert a= new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle("Deletace");
        a.setHeaderText("Are you sure?");
        a.setContentText(String.valueOf(selectedExpense.getId()));
        if (a.showAndWait().orElse(ButtonType.CANCEL)!=ButtonType.OK)return;

        String sql = "DELETE FROM expense WHERE id=?";
        try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, selectedExpense.getId());
            ps.executeUpdate();
            getExpense();
            selectedExpense = null;
        } catch (SQLException e) {
            label.setText(e.getMessage());
            System.out.println(e.getMessage());
        }
    }


}