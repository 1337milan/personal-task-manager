package ua.edu.praktika.taskmanager.ui.viewmodel;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.SelectionMode;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import ua.edu.praktika.taskmanager.data.entity.TaskPriority;
import ua.edu.praktika.taskmanager.data.entity.TaskStatus;
import ua.edu.praktika.taskmanager.service.TaskManagerFacade;
import ua.edu.praktika.taskmanager.service.dto.CategoryDto;
import ua.edu.praktika.taskmanager.service.dto.TagDto;
import ua.edu.praktika.taskmanager.service.dto.TaskDto;
import ua.edu.praktika.taskmanager.service.dto.TaskFilterDto;
import ua.edu.praktika.taskmanager.service.dto.UserDto;
import ua.edu.praktika.taskmanager.ui.util.AsyncTaskRunner;

/**
 * ViewModel для головного вікна з завданнями.
 */
@Component
@Scope("prototype")
public class DashboardViewModel {
  private final TaskManagerFacade facade;
  private final AsyncTaskRunner asyncTaskRunner;

  private final StringProperty currentUserLabel = new SimpleStringProperty("");
  private final StringProperty statusMessage = new SimpleStringProperty("");
  private final BooleanProperty busy = new SimpleBooleanProperty(false);
  private final BooleanProperty adminMode = new SimpleBooleanProperty(false);
  private final BooleanProperty showAllTasks = new SimpleBooleanProperty(false);

  private final StringProperty searchText = new SimpleStringProperty("");
  private final ObjectProperty<CategoryDto> filterCategory = new SimpleObjectProperty<>();
  private final ObjectProperty<TaskPriority> filterPriority = new SimpleObjectProperty<>();
  private final ObjectProperty<TaskStatus> filterStatus = new SimpleObjectProperty<>();

  private final ObservableList<TaskDto> tasks = FXCollections.observableArrayList();
  private final ObservableList<CategoryDto> categories = FXCollections.observableArrayList();
  private final ObservableList<TagDto> tags = FXCollections.observableArrayList();
  private final ObservableList<TagDto> selectedTags = FXCollections.observableArrayList();

  private final ObjectProperty<TaskDto> selectedTask = new SimpleObjectProperty<>();
  private final ObjectProperty<CategoryDto> selectedTaskCategory = new SimpleObjectProperty<>();
  private final ObjectProperty<TaskPriority> selectedTaskPriority =
      new SimpleObjectProperty<>(TaskPriority.MEDIUM);
  private final ObjectProperty<TaskStatus> selectedTaskStatus =
      new SimpleObjectProperty<>(TaskStatus.PLANNED);
  private final ObjectProperty<java.time.LocalDate> selectedTaskDueDate = new SimpleObjectProperty<>();
  private final StringProperty taskTitle = new SimpleStringProperty("");
  private final StringProperty taskDescription = new SimpleStringProperty("");

  private final ObjectProperty<CategoryDto> selectedCategory = new SimpleObjectProperty<>();
  private final StringProperty categoryName = new SimpleStringProperty("");
  private final StringProperty categoryColor = new SimpleStringProperty("#4F8A8B");

  private final ObjectProperty<TagDto> selectedTag = new SimpleObjectProperty<>();
  private final StringProperty tagName = new SimpleStringProperty("");

  public DashboardViewModel(TaskManagerFacade facade, AsyncTaskRunner asyncTaskRunner) {
    this.facade = facade;
    this.asyncTaskRunner = asyncTaskRunner;
  }

  public void loadDashboard() {
    statusMessage.set("Завантаження даних...");
    asyncTaskRunner.run(
        () -> {
          UserDto user = facade.getCurrentUser().orElseThrow();
          List<CategoryDto> loadedCategories = facade.getCategories();
          List<TagDto> loadedTags = facade.getTags();
          List<TaskDto> loadedTasks = facade.findTasks(buildFilter());
          return new DashboardSnapshot(user, loadedCategories, loadedTags, loadedTasks);
        },
        snapshot -> {
          currentUserLabel.set(
              "Користувач: " + snapshot.user().getDisplayName() + " (" + snapshot.user().getUsername() + ")");
          adminMode.set(snapshot.user().isAdmin());
          categories.setAll(snapshot.categories());
          tags.setAll(snapshot.tags());
          tasks.setAll(snapshot.tasks());
          statusMessage.set("Дані успішно завантажені.");
        },
        error -> statusMessage.set(error.getMessage()),
        busy);
  }

  public void applyFilters() {
    statusMessage.set("Пошук завдань...");
    asyncTaskRunner.run(
        () -> facade.findTasks(buildFilter()),
        loadedTasks -> {
          tasks.setAll(loadedTasks);
          statusMessage.set("Список завдань оновлено.");
        },
        error -> statusMessage.set(error.getMessage()),
        busy);
  }

  public void saveTask() {
    statusMessage.set("Збереження завдання...");
    asyncTaskRunner.run(
        () -> {
          facade.saveTask(buildTaskDto());
          return facade.findTasks(buildFilter());
        },
        loadedTasks -> {
          tasks.setAll(loadedTasks);
          clearTaskForm();
          statusMessage.set("Завдання збережене.");
        },
        error -> statusMessage.set(error.getMessage()),
        busy);
  }

  public void deleteSelectedTask() {
    if (selectedTask.get() == null) {
      statusMessage.set("Спочатку вибери завдання.");
      return;
    }
    asyncTaskRunner.run(
        () -> {
          facade.deleteTask(selectedTask.get().getId());
          return facade.findTasks(buildFilter());
        },
        loadedTasks -> {
          tasks.setAll(loadedTasks);
          clearTaskForm();
          statusMessage.set("Завдання видалене.");
        },
        error -> statusMessage.set(error.getMessage()),
        busy);
  }

  public void saveCategory() {
    statusMessage.set("Збереження категорії...");
    asyncTaskRunner.run(
        () -> {
          CategoryDto dto = new CategoryDto();
          if (selectedCategory.get() != null) {
            dto.setId(selectedCategory.get().getId());
          }
          dto.setName(categoryName.get());
          dto.setColor(categoryColor.get());
          facade.saveCategory(dto);
          return facade.getCategories();
        },
        loadedCategories -> {
          categories.setAll(loadedCategories);
          clearCategoryForm();
          statusMessage.set("Категорія збережена.");
        },
        error -> statusMessage.set(error.getMessage()),
        busy);
  }

  public void deleteSelectedCategory() {
    if (selectedCategory.get() == null) {
      statusMessage.set("Спочатку вибери категорію.");
      return;
    }
    asyncTaskRunner.run(
        () -> {
          facade.deleteCategory(selectedCategory.get().getId());
          return facade.getCategories();
        },
        loadedCategories -> {
          categories.setAll(loadedCategories);
          clearCategoryForm();
          statusMessage.set("Категорія видалена.");
        },
        error -> statusMessage.set(error.getMessage()),
        busy);
  }

  public void saveTag() {
    statusMessage.set("Збереження мітки...");
    asyncTaskRunner.run(
        () -> {
          TagDto dto = new TagDto();
          if (selectedTag.get() != null) {
            dto.setId(selectedTag.get().getId());
          }
          dto.setName(tagName.get());
          facade.saveTag(dto);
          return facade.getTags();
        },
        loadedTags -> {
          tags.setAll(loadedTags);
          clearTagForm();
          statusMessage.set("Мітка збережена.");
        },
        error -> statusMessage.set(error.getMessage()),
        busy);
  }

  public void deleteSelectedTag() {
    if (selectedTag.get() == null) {
      statusMessage.set("Спочатку вибери мітку.");
      return;
    }
    asyncTaskRunner.run(
        () -> {
          facade.deleteTag(selectedTag.get().getId());
          return facade.getTags();
        },
        loadedTags -> {
          tags.setAll(loadedTags);
          clearTagForm();
          statusMessage.set("Мітка видалена.");
        },
        error -> statusMessage.set(error.getMessage()),
        busy);
  }

  public void clearTaskForm() {
    selectedTask.set(null);
    taskTitle.set("");
    taskDescription.set("");
    selectedTaskDueDate.set(null);
    selectedTaskPriority.set(TaskPriority.MEDIUM);
    selectedTaskStatus.set(TaskStatus.PLANNED);
    selectedTaskCategory.set(null);
    selectedTags.clear();
  }

  public void clearFilters() {
    searchText.set("");
    filterCategory.set(null);
    filterPriority.set(null);
    filterStatus.set(null);
    showAllTasks.set(false);
    applyFilters();
  }

  public void clearCategoryForm() {
    selectedCategory.set(null);
    categoryName.set("");
    categoryColor.set("#4F8A8B");
  }

  public void clearTagForm() {
    selectedTag.set(null);
    tagName.set("");
  }

  public void setSelectedTask(TaskDto taskDto) {
    selectedTask.set(taskDto);
    if (taskDto == null) {
      clearTaskForm();
      return;
    }
    taskTitle.set(taskDto.getTitle());
    taskDescription.set(taskDto.getDescription());
    selectedTaskDueDate.set(taskDto.getDueDate());
    selectedTaskPriority.set(taskDto.getPriority());
    selectedTaskStatus.set(taskDto.getStatus());
    selectedTaskCategory.set(
        categories.stream().filter(category -> category.getId().equals(taskDto.getCategoryId())).findFirst().orElse(null));
    selectedTags.setAll(
        tags.stream().filter(tag -> taskDto.getTagIds().contains(tag.getId())).toList());
  }

  public void setSelectedCategory(CategoryDto categoryDto) {
    selectedCategory.set(categoryDto);
    if (categoryDto == null) {
      clearCategoryForm();
      return;
    }
    categoryName.set(categoryDto.getName());
    categoryColor.set(categoryDto.getColor());
  }

  public void setSelectedTag(TagDto tagDto) {
    selectedTag.set(tagDto);
    if (tagDto == null) {
      clearTagForm();
      return;
    }
    tagName.set(tagDto.getName());
  }

  public void setSelectedTags(List<TagDto> selectedItems) {
    selectedTags.setAll(selectedItems);
  }

  public SelectionMode getTagSelectionMode() {
    return SelectionMode.MULTIPLE;
  }

  private TaskDto buildTaskDto() {
    TaskDto dto = new TaskDto();
    if (selectedTask.get() != null) {
      dto.setId(selectedTask.get().getId());
    }
    dto.setTitle(taskTitle.get());
    dto.setDescription(taskDescription.get());
    dto.setDueDate(selectedTaskDueDate.get());
    dto.setPriority(selectedTaskPriority.get());
    dto.setStatus(selectedTaskStatus.get());
    dto.setCategoryId(selectedTaskCategory.get() == null ? null : selectedTaskCategory.get().getId());
    dto.setTagIds(selectedTags.stream().map(TagDto::getId).toList());
    return dto;
  }

  private TaskFilterDto buildFilter() {
    TaskFilterDto filter = new TaskFilterDto();
    filter.setSearchText(searchText.get());
    filter.setCategoryId(filterCategory.get() == null ? null : filterCategory.get().getId());
    filter.setPriority(filterPriority.get());
    filter.setStatus(filterStatus.get());
    filter.setShowAllTasks(showAllTasks.get());
    return filter;
  }

  public StringProperty currentUserLabelProperty() {
    return currentUserLabel;
  }

  public StringProperty statusMessageProperty() {
    return statusMessage;
  }

  public BooleanProperty busyProperty() {
    return busy;
  }

  public BooleanProperty adminModeProperty() {
    return adminMode;
  }

  public BooleanProperty showAllTasksProperty() {
    return showAllTasks;
  }

  public StringProperty searchTextProperty() {
    return searchText;
  }

  public ObjectProperty<CategoryDto> filterCategoryProperty() {
    return filterCategory;
  }

  public ObjectProperty<TaskPriority> filterPriorityProperty() {
    return filterPriority;
  }

  public ObjectProperty<TaskStatus> filterStatusProperty() {
    return filterStatus;
  }

  public ObservableList<TaskDto> getTasks() {
    return tasks;
  }

  public ObservableList<CategoryDto> getCategories() {
    return categories;
  }

  public ObservableList<TagDto> getTags() {
    return tags;
  }

  public ObservableList<TagDto> getSelectedTags() {
    return selectedTags;
  }

  public StringProperty taskTitleProperty() {
    return taskTitle;
  }

  public StringProperty taskDescriptionProperty() {
    return taskDescription;
  }

  public ObjectProperty<java.time.LocalDate> selectedTaskDueDateProperty() {
    return selectedTaskDueDate;
  }

  public ObjectProperty<TaskPriority> selectedTaskPriorityProperty() {
    return selectedTaskPriority;
  }

  public ObjectProperty<TaskStatus> selectedTaskStatusProperty() {
    return selectedTaskStatus;
  }

  public ObjectProperty<CategoryDto> selectedTaskCategoryProperty() {
    return selectedTaskCategory;
  }

  public StringProperty categoryNameProperty() {
    return categoryName;
  }

  public StringProperty categoryColorProperty() {
    return categoryColor;
  }

  public StringProperty tagNameProperty() {
    return tagName;
  }

  private record DashboardSnapshot(
      UserDto user, List<CategoryDto> categories, List<TagDto> tags, List<TaskDto> tasks) {}
}
