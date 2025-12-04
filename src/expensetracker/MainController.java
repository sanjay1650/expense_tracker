package expensetracker;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.embed.swing.SwingNode;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.ChartPanel;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.SwingUtilities;
import java.io.File;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MainController {

    private BorderPane view;
    private ExpenseDAO dao;
    private TableView<Expense> table;
    private ObservableList<Expense> expenseList;

    private TextField txtAmount, txtNote;
    private DatePicker datePicker;
    private ComboBox<String> cmbCategory;
    private Label lblTotal;

    private SwingNode pieChartNode;
    private SwingNode barChartNode;

    public MainController() {
        dao = new ExpenseDAO();
        expenseList = FXCollections.observableArrayList();
        createView();
        loadData();
    }

    public Parent getView() {
        return view;
    }

    private void createView() {
        view = new BorderPane();
        view.setPadding(new Insets(10));

        // Left: Input Form
        VBox form = new VBox(10);
        form.setPadding(new Insets(10));
        form.setStyle("-fx-border-color: #ccc; -fx-border-width: 1px;");
        form.setPrefWidth(250);

        txtAmount = new TextField();
        txtAmount.setPromptText("Amount");

        cmbCategory = new ComboBox<>();
        cmbCategory.getItems().addAll("Food", "Transport", "Utilities", "Entertainment", "Health", "Other");
        cmbCategory.setPromptText("Category");
        cmbCategory.getSelectionModel().selectFirst();

        datePicker = new DatePicker(LocalDate.now());

        txtNote = new TextField();
        txtNote.setPromptText("Note");

        Button btnAdd = new Button("Add Expense");
        btnAdd.setOnAction(e -> addExpense());

        Button btnUpdate = new Button("Update Selected");
        btnUpdate.setOnAction(e -> updateExpense());

        Button btnDelete = new Button("Delete Selected");
        btnDelete.setOnAction(e -> deleteExpense());

        Button btnClear = new Button("Clear Form");
        btnClear.setOnAction(e -> clearForm());

        Button btnExport = new Button("Export to CSV");
        btnExport.setOnAction(e -> exportToCSV());

        form.getChildren().addAll(
                new Label("Add/Edit Expense"),
                new Label("Amount:"), txtAmount,
                new Label("Category:"), cmbCategory,
                new Label("Date:"), datePicker,
                new Label("Note:"), txtNote,
                new Separator(),
                btnAdd, btnUpdate, btnDelete, btnClear,
                new Separator(),
                btnExport);

        view.setLeft(form);

        // Center: Table and Charts
        TabPane tabPane = new TabPane();

        // Tab 1: List
        table = new TableView<>();
        TableColumn<Expense, Double> colAmount = new TableColumn<>("Amount");
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));

        TableColumn<Expense, String> colCat = new TableColumn<>("Category");
        colCat.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<Expense, String> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));

        TableColumn<Expense, String> colNote = new TableColumn<>("Note");
        colNote.setCellValueFactory(new PropertyValueFactory<>("note"));

        table.getColumns().addAll(colAmount, colCat, colDate, colNote);
        table.setItems(expenseList);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                populateForm(newVal);
            }
        });

        VBox listTab = new VBox(10, table);
        lblTotal = new Label("Monthly Total: 0.00");
        listTab.getChildren().add(lblTotal);
        listTab.setPadding(new Insets(10));

        tabPane.getTabs().add(new Tab("Expenses", listTab));

        // Tab 2: Analytics
        pieChartNode = new SwingNode();
        barChartNode = new SwingNode();

        VBox analyticsTab = new VBox(10, new Label("Expenses by Category"), pieChartNode, new Label("Monthly Trend"),
                barChartNode);
        analyticsTab.setPadding(new Insets(10));

        tabPane.getTabs().add(new Tab("Analytics", analyticsTab));

        view.setCenter(tabPane);
    }

    private void loadData() {
        expenseList.clear();
        expenseList.addAll(dao.getAllExpenses());
        updateTotal();
        updateCharts();
    }

    private void updateTotal() {
        double total = dao.getMonthlyTotal();
        lblTotal.setText(String.format("Monthly Total: %.2f", total));
    }

    private void addExpense() {
        try {
            double amount = Double.parseDouble(txtAmount.getText());
            String category = cmbCategory.getValue();
            String date = datePicker.getValue().toString();
            String note = txtNote.getText();

            Expense e = new Expense(0, amount, category, date, note);
            dao.insertExpense(e);
            loadData();
            clearForm();
        } catch (Exception ex) {
            showAlert("Error", "Invalid input: " + ex.getMessage());
        }
    }

    private void updateExpense() {
        Expense selected = table.getSelectionModel().getSelectedItem();
        if (selected == null)
            return;

        try {
            double amount = Double.parseDouble(txtAmount.getText());
            String category = cmbCategory.getValue();
            String date = datePicker.getValue().toString();
            String note = txtNote.getText();

            selected.setAmount(amount);
            selected.setCategory(category);
            selected.setDate(date);
            selected.setNote(note);

            dao.updateExpense(selected);
            loadData();
            clearForm();
        } catch (Exception ex) {
            showAlert("Error", "Invalid input: " + ex.getMessage());
        }
    }

    private void deleteExpense() {
        Expense selected = table.getSelectionModel().getSelectedItem();
        if (selected == null)
            return;

        dao.deleteExpense(selected.getId());
        loadData();
        clearForm();
    }

    private void clearForm() {
        txtAmount.clear();
        txtNote.clear();
        datePicker.setValue(LocalDate.now());
        cmbCategory.getSelectionModel().selectFirst();
        table.getSelectionModel().clearSelection();
    }

    private void populateForm(Expense e) {
        txtAmount.setText(String.valueOf(e.getAmount()));
        txtNote.setText(e.getNote());
        datePicker.setValue(LocalDate.parse(e.getDate()));
        cmbCategory.setValue(e.getCategory());
    }

    private void updateCharts() {
        SwingUtilities.invokeLater(() -> {
            // Pie Chart
            DefaultPieDataset pieDataset = new DefaultPieDataset();
            Map<String, Double> byCategory = expenseList.stream()
                    .collect(Collectors.groupingBy(Expense::getCategory, Collectors.summingDouble(Expense::getAmount)));
            byCategory.forEach(pieDataset::setValue);

            JFreeChart pieChart = ChartFactory.createPieChart("Expenses by Category", pieDataset, true, true, false);
            pieChartNode.setContent(new ChartPanel(pieChart));

            // Bar Chart (Simple monthly view - just showing current month total for now as
            // example, or last few expenses)
            // Let's show expenses by date for the current month
            DefaultCategoryDataset barDataset = new DefaultCategoryDataset();
            Map<String, Double> byDate = expenseList.stream()
                    .collect(Collectors.groupingBy(Expense::getDate, Collectors.summingDouble(Expense::getAmount)));

            // Sort by date
            byDate.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry -> {
                barDataset.addValue(entry.getValue(), "Expenses", entry.getKey());
            });

            JFreeChart barChart = ChartFactory.createBarChart("Daily Expenses", "Date", "Amount", barDataset);
            barChartNode.setContent(new ChartPanel(barChart));
        });
    }

    private void exportToCSV() {
        try (PrintWriter writer = new PrintWriter(new File("expenses.csv"))) {
            StringBuilder sb = new StringBuilder();
            sb.append("ID,Amount,Category,Date,Note\n");
            for (Expense e : expenseList) {
                sb.append(e.getId()).append(",");
                sb.append(e.getAmount()).append(",");
                sb.append(e.getCategory()).append(",");
                sb.append(e.getDate()).append(",");
                sb.append(e.getNote()).append("\n");
            }
            writer.write(sb.toString());
            showAlert("Success", "Data exported to expenses.csv");
        } catch (Exception e) {
            showAlert("Error", "Failed to export: " + e.getMessage());
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
