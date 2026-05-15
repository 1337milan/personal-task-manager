package ua.edu.praktika.taskmanager.ui.controller;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import ua.edu.praktika.taskmanager.data.entity.TaskPriority;
import ua.edu.praktika.taskmanager.data.entity.TaskStatus;
import ua.edu.praktika.taskmanager.service.TaskManagerFacade;
import ua.edu.praktika.taskmanager.service.dto.CategoryDto;
import ua.edu.praktika.taskmanager.service.dto.TagDto;
import ua.edu.praktika.taskmanager.service.dto.TaskDto;
import ua.edu.praktika.taskmanager.ui.navigation.NavigationManager;
import ua.edu.praktika.taskmanager.ui.viewmodel.DashboardViewModel;

/**
 * Контролер головного вікна.
 */
@Component
@Scope("prototype")
public class DashboardController {
  private final DashboardViewModel viewModel;
  private final TaskManagerFacade facade;
  private final NavigationManager navigationManager;

  @FXML private Label currentUserLabel;
  @FXML private Label statusLabel;
  @FXML private Label adminModeLabel;
  @FXML private TextField searchField;
  @FXML private ComboBox<CategoryDto> filterCategoryComboBox;
  @FXML private ComboBox<TaskPriority> filterPriorityComboBox;
  @FXML private ComboBox<TaskStatus> filterStatusComboBox;
  @FXML private CheckBox showAllTasksCheckBox;

  @FXML private TableView<TaskDto> taskTableView;
  @FXML private TableColumn<TaskDto, String> titleColumn;
  @FXML private TableColumn<TaskDto, String> categoryColumn;
  @FXML private TableColumn<TaskDto, String> statusColumn;
  @FXML private TableColumn<TaskDto, String> priorityColumn;
  @FXML private TableColumn<TaskDto, String> dueDateColumn;
  @FXML private TableColumn<TaskDto, String> tagsColumn;

  @FXML private ListView<CategoryDto> categoryListView;
  @FXML private ListView<TagDto> tagListView;
  @FXML private TextField categoryNameField;
  @FXML private TextField categoryColorField;
  @FXML private TextField tagNameField;

  @FXML private TextField taskTitleField;
  @FXML private TextArea taskDescriptionArea;
  @FXML private DatePicker taskDueDatePicker;
  @FXML private ComboBox<TaskPriority> taskPriorityComboBox;
  @FXML private ComboBox<TaskStatus> taskStatusComboBox;
  @FXML private ComboBox<CategoryDto> taskCategoryComboBox;
  @FXML private ListView<TagDto> taskTagsListView;

  public DashboardController(
      DashboardViewModel viewModel,
      TaskManagerFacade facade,
      NavigationManager navigationManager) {
    this.viewModel = viewModel;
    this.facade = facade;
    this.navigationManager = navigationManager;
  }

  @FXML
  public void initialize() {
    currentUserLabel.textProperty().bind(viewModel.currentUserLabelProperty());
    statusLabel.textProperty().bind(viewModel.statusMessageProperty());
    adminModeLabel.visibleProperty().bind(viewModel.adminModeProperty());
    adminModeLabel.managedProperty().bind(viewModel.adminModeProperty());
    showAllTasksCheckBox.visibleProperty().bind(viewModel.adminModeProperty());
    showAllTasksCheckBox.managedProperty().bind(viewModel.adminModeProperty());
    showAllTasksCheckBox.selectedProperty().bindBidirectional(viewModel.showAllTasksProperty());

    searchField.textProperty().bindBidirectional(viewModel.searchTextProperty());
    filterCategoryComboBox.valueProperty().bindBidirectional(viewModel.filterCategoryProperty());
    filterPriorityComboBox.valueProperty().bindBidirectional(viewModel.filterPriorityProperty());
    filterStatusComboBox.valueProperty().bindBidirectional(viewModel.filterStatusProperty());

    categoryNameField.textProperty().bindBidirectional(viewModel.categoryNameProperty());
    categoryColorField.textProperty().bindBidirectional(viewModel.categoryColorProperty());
    tagNameField.textProperty().bindBidirectional(viewModel.tagNameProperty());

    taskTitleField.textProperty().bindBidirectional(viewModel.taskTitleProperty());
    taskDescriptionArea.textProperty().bindBidirectional(viewModel.taskDescriptionProperty());
    taskDueDatePicker.valueProperty().bindBidirectional(viewModel.selectedTaskDueDateProperty());
    taskPriorityComboBox.valueProperty().bindBidirectional(viewModel.selectedTaskPriorityProperty());
    taskStatusComboBox.valueProperty().bindBidirectional(viewModel.selectedTaskStatusProperty());
    taskCategoryComboBox.valueProperty().bindBidirectional(viewModel.selectedTaskCategoryProperty());

    filterPriorityComboBox.getItems().setAll(TaskPriority.values());
    filterStatusComboBox.getItems().setAll(TaskStatus.values());
    taskPriorityComboBox.getItems().setAll(TaskPriority.values());
    taskStatusComboBox.getItems().setAll(TaskStatus.values());

    filterCategoryComboBox.setItems(viewModel.getCategories());
    taskCategoryComboBox.setItems(viewModel.getCategories());
    categoryListView.setItems(viewModel.getCategories());
    tagListView.setItems(viewModel.getTags());
    taskTagsListView.setItems(viewModel.getTags());
    taskTagsListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

    taskTableView.setItems(viewModel.getTasks());
    titleColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTitle()));
    categoryColumn.setCellValueFactory(
        cell -> new SimpleStringProperty(cell.getValue().getCategoryName() == null ? "-" : cell.getValue().getCategoryName()));
    statusColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStatus().name()));
    priorityColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getPriority().name()));
    dueDateColumn.setCellValueFactory(
        cell -> new SimpleStringProperty(cell.getValue().getDueDate() == null ? "-" : cell.getValue().getDueDate().toString()));
    tagsColumn.setCellValueFactory(cell -> new SimpleStringProperty(String.join(", ", cell.getValue().getTagNames())));

    taskTableView
        .getSelectionModel()
        .selectedItemProperty()
        .addListener((observable, oldValue, newValue) -> {
          viewModel.setSelectedTask(newValue);
          syncSelectedTagsInView();
        });
    categoryListView
        .getSelectionModel()
        .selectedItemProperty()
        .addListener((observable, oldValue, newValue) -> viewModel.setSelectedCategory(newValue));
    tagListView
        .getSelectionModel()
        .selectedItemProperty()
        .addListener((observable, oldValue, newValue) -> viewModel.setSelectedTag(newValue));
    taskTagsListView
        .getSelectionModel()
        .getSelectedItems()
        .addListener((ListChangeListener<? super TagDto>) change -> viewModel.setSelectedTags(taskTagsListView.getSelectionModel().getSelectedItems()));

    Platform.runLater(viewModel::loadDashboard);
  }

  private void syncSelectedTagsInView() {
    taskTagsListView.getSelectionModel().clearSelection();
    for (TagDto tag : viewModel.getSelectedTags()) {
      taskTagsListView.getSelectionModel().select(tag);
    }
  }

  @FXML
  public void handleApplyFilters() {
    viewModel.applyFilters();
  }

  @FXML
  public void handleClearFilters() {
    viewModel.clearFilters();
  }

  @FXML
  public void handleSaveTask() {
    viewModel.saveTask();
  }

  @FXML
  public void handleDeleteTask() {
    viewModel.deleteSelectedTask();
  }

  @FXML
  public void handleClearTask() {
    taskTableView.getSelectionModel().clearSelection();
    viewModel.clearTaskForm();
    syncSelectedTagsInView();
  }

  @FXML
  public void handleSaveCategory() {
    viewModel.saveCategory();
  }

  @FXML
  public void handleDeleteCategory() {
    viewModel.deleteSelectedCategory();
  }

  @FXML
  public void handleClearCategory() {
    categoryListView.getSelectionModel().clearSelection();
    viewModel.clearCategoryForm();
  }

  @FXML
  public void handleSaveTag() {
    viewModel.saveTag();
  }

  @FXML
  public void handleDeleteTag() {
    viewModel.deleteSelectedTag();
  }

  @FXML
  public void handleClearTag() {
    tagListView.getSelectionModel().clearSelection();
    viewModel.clearTagForm();
  }

  @FXML
  public void handleReload() {
    viewModel.loadDashboard();
  }

  @FXML
  public void handleLogout() {
    facade.logout();
    navigationManager.showLogin();
  }
}
