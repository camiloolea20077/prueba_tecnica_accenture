import {
  ChangeDetectionStrategy,
  Component,
  OnInit,
  TrackByFunction,
} from "@angular/core";
import { AsyncPipe, NgClass, NgFor, NgIf } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { Router } from "@angular/router";
import {
  IonHeader,
  IonToolbar,
  IonTitle,
  IonContent,
  IonList,
  IonItem,
  IonLabel,
  IonCheckbox,
  IonButton,
  IonButtons,
  IonIcon,
  IonFab,
  IonFabButton,
  IonBadge,
  IonChip,
  IonSegment,
  IonSegmentButton,
  IonNote,
  IonCard,
  IonCardContent,
  AlertController,
  ActionSheetController,
} from "@ionic/angular/standalone";
import { addIcons } from "ionicons";
import { add, trash, create, statsChart, pricetag } from "ionicons/icons";

import { TaskService } from "../../../../core/services/task.service";
import { CategoryService } from "../../../../core/services/category.service";
import { RemoteConfigService } from "../../../../core/services/remote-config.service";
import { Task, TaskFilter } from "../../../../core/models/task.model";
import { Observable, combineLatest, map } from "rxjs";

@Component({
  selector: "app-task-list",
  templateUrl: "task-list.page.html",
  styleUrls: ["task-list.page.scss"],
  standalone: true,
  // OnPush: only re-renders when inputs change or observables emit
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    AsyncPipe,
    NgFor,
    NgIf,
    NgClass,
    FormsModule,
    IonHeader,
    IonToolbar,
    IonTitle,
    IonContent,
    IonList,
    IonItem,
    IonLabel,
    IonCheckbox,
    IonButton,
    IonButtons,
    IonIcon,
    IonFab,
    IonFabButton,
    IonBadge,
    IonChip,
    IonSegment,
    IonSegmentButton,
    IonNote,
    IonCard,
    IonCardContent,
  ],
})
export class TaskListPage implements OnInit {
  readonly filteredTasks$ = this.taskService.filteredTasks$;
  readonly categories$ = this.categoryService.categories$;
  readonly pendingCount$ = this.taskService.pendingCount$;
  readonly activeFilter$ = this.taskService.activeFilter$;
  readonly selectedCatId$ = this.taskService.selectedCategoryId$;

  readonly showStats$: Observable<boolean>;
  readonly vm$: Observable<{
    totalTasks: number;
    completedTasks: number;
    completionRate: number;
  }>;

  constructor(
    public taskService: TaskService,
    public categoryService: CategoryService,
    public remoteConfig: RemoteConfigService,
    private alertCtrl: AlertController,
    private actionSheet: ActionSheetController,
    private router: Router,
  ) {
    addIcons({ add, trash, create, statsChart, pricetag });

    // Feature flag: stats panel visibility
    this.showStats$ = this.remoteConfig.flags$.pipe(
      map((flags) => flags.showStatsPanel),
    );

    this.vm$ = this.taskService.tasks$.pipe(
      map((tasks) => {
        const total = tasks.length;
        const completed = tasks.filter((t) => t.completed).length;
        return {
          totalTasks: total,
          completedTasks: completed,
          completionRate: total > 0 ? Math.round((completed / total) * 100) : 0,
        };
      }),
    );
  }

  ngOnInit(): void {}

  // trackBy avoids full list re-renders on small data changes
  readonly trackByTaskId: TrackByFunction<Task> = (_, task) => task.id;

  onFilterChange(event: CustomEvent): void {
    this.taskService.setFilter(event.detail.value as TaskFilter);
  }

  onCategoryFilter(categoryId: string | null): void {
    this.taskService.setCategory(categoryId);
  }

  toggleTask(task: Task): void {
    this.taskService.toggle(task.id);
  }

  async addTask(): Promise<void> {
    const enableDescription = this.remoteConfig.getFlag(
      "enableTaskDescription",
    );
    const categories = this.categoryService.getAll();

    const inputs: any[] = [
      {
        name: "title",
        type: "text",
        placeholder: "Título de la tarea",
        attributes: { required: true },
      },
    ];

    if (enableDescription) {
      inputs.push({
        name: "description",
        type: "textarea",
        placeholder: "Descripción (opcional)",
      });
    }

    inputs.push({
      name: "categoryId",
      type: "select",
      label: "Categoría",
      options: categories.map((c) => ({ label: c.name, value: c.id })),
    });

    const alert = await this.alertCtrl.create({
      header: "Nueva tarea",
      inputs,
      buttons: [
        { text: "Cancelar", role: "cancel" },
        {
          text: "Agregar",
          handler: (data) => {
            if (!data.title?.trim()) return false;
            this.taskService.add(
              data.title,
              data.description ?? "",
              data.categoryId ?? null,
            );
            return true;
          },
        },
      ],
    });
    await alert.present();
  }

  async showTaskOptions(task: Task): Promise<void> {
    const sheet = await this.actionSheet.create({
      header: task.title,
      buttons: [
        {
          text: "Editar",
          icon: "create",
          handler: () => this.editTask(task),
        },
        {
          text: "Eliminar",
          icon: "trash",
          role: "destructive",
          handler: () => this.taskService.delete(task.id),
        },
        { text: "Cancelar", role: "cancel" },
      ],
    });
    await sheet.present();
  }

  async editTask(task: Task): Promise<void> {
    const categories = this.categoryService.getAll();
    const alert = await this.alertCtrl.create({
      header: "Editar tarea",
      inputs: [
        {
          name: "title",
          type: "text",
          value: task.title,
          placeholder: "Título",
        },
        {
          name: "description",
          type: "textarea",
          value: task.description,
          placeholder: "Descripción",
        },
      ],
      buttons: [
        { text: "Cancelar", role: "cancel" },
        {
          text: "Guardar",
          handler: (data) => {
            if (!data.title?.trim()) return false;
            this.taskService.update(
              task.id,
              data.title,
              data.description ?? "",
              task.categoryId,
            );
            return true;
          },
        },
      ],
    });
    await alert.present();
  }

  getCategoryById(id: string | null) {
    if (!id) return null;
    return this.categoryService.getById(id);
  }

  goToCategories(): void {
    this.router.navigate(["/categories"]);
  }
}
