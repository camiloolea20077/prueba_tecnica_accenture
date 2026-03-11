import {
  ChangeDetectionStrategy,
  Component,
  TrackByFunction,
} from "@angular/core";
import { AsyncPipe, NgFor, NgIf } from "@angular/common";
import { Router } from "@angular/router";
import {
  IonHeader,
  IonToolbar,
  IonTitle,
  IonContent,
  IonList,
  IonItem,
  IonLabel,
  IonButton,
  IonButtons,
  IonIcon,
  IonFab,
  IonFabButton,
  IonNote,
  IonItemSliding,
  IonItemOptions,
  IonItemOption,
  AlertController,
} from "@ionic/angular/standalone";
import { addIcons } from "ionicons";
import { add, trash, create, arrowBack, colorPalette } from "ionicons/icons";

import { CategoryService } from "../../../../core/services/category.service";
import { TaskService } from "../../../../core/services/task.service";
import { Category } from "../../../../core/models/task.model";

const PRESET_COLORS = [
  "#3880ff",
  "#eb445a",
  "#2dd36f",
  "#ffc409",
  "#92949c",
  "#6a64ff",
  "#ff6b35",
  "#00bcd4",
];

@Component({
  selector: "app-category-list",
  templateUrl: "category-list.page.html",
  styleUrls: ["category-list.page.scss"],
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    AsyncPipe,
    NgFor,
    NgIf,
    IonHeader,
    IonToolbar,
    IonTitle,
    IonContent,
    IonList,
    IonItem,
    IonLabel,
    IonButton,
    IonButtons,
    IonIcon,
    IonFab,
    IonFabButton,
    IonNote,
    IonItemSliding,
    IonItemOptions,
    IonItemOption,
  ],
})
export class CategoryListPage {
  readonly categories$ = this.categoryService.categories$;
  readonly trackById: TrackByFunction<Category> = (_, c) => c.id;

  constructor(
    public categoryService: CategoryService,
    private taskService: TaskService,
    private alertCtrl: AlertController,
    private router: Router,
  ) {
    addIcons({ add, trash, create, arrowBack, colorPalette });
  }

  async addCategory(): Promise<void> {
    const alert = await this.alertCtrl.create({
      header: "Nueva categoría",
      inputs: [
        { name: "name", type: "text", placeholder: "Nombre de la categoría" },
        {
          name: "color",
          type: "radio",
          label: "Color",
          options: PRESET_COLORS.map((c) => ({ label: c, value: c })),
          value: PRESET_COLORS[0],
        } as any,
      ],
      buttons: [
        { text: "Cancelar", role: "cancel" },
        {
          text: "Crear",
          handler: (data) => {
            if (!data.name?.trim()) return false;
            this.categoryService.add(data.name, data.color ?? PRESET_COLORS[0]);
            return true;
          },
        },
      ],
    });
    await alert.present();
  }

  async editCategory(category: Category): Promise<void> {
    const alert = await this.alertCtrl.create({
      header: "Editar categoría",
      inputs: [
        {
          name: "name",
          type: "text",
          value: category.name,
          placeholder: "Nombre",
        },
        {
          name: "color",
          type: "radio",
          label: "Color",
          options: PRESET_COLORS.map((c) => ({ label: c, value: c })),
          value: category.color,
        } as any,
      ],
      buttons: [
        { text: "Cancelar", role: "cancel" },
        {
          text: "Guardar",
          handler: (data) => {
            if (!data.name?.trim()) return false;
            this.categoryService.update(
              category.id,
              data.name,
              data.color ?? category.color,
            );
            return true;
          },
        },
      ],
    });
    await alert.present();
  }

  async deleteCategory(category: Category): Promise<void> {
    const confirm = await this.alertCtrl.create({
      header: "Eliminar categoría",
      message: `¿Eliminar "${category.name}"? Las tareas de esta categoría quedarán sin categoría asignada.`,
      buttons: [
        { text: "Cancelar", role: "cancel" },
        {
          text: "Eliminar",
          role: "destructive",
          handler: () => {
            this.taskService.removeByCategoryId(category.id);
            this.categoryService.delete(category.id);
          },
        },
      ],
    });
    await confirm.present();
  }

  goBack(): void {
    this.router.navigate(["/tasks"]);
  }
}
