import { Injectable } from "@angular/core";
import { BehaviorSubject, Observable } from "rxjs";
import { Category } from "../models/task.model";
import { StorageService } from "./storage.service";

const STORAGE_KEY = "todo_categories";

const DEFAULT_CATEGORIES: Category[] = [
  { id: "cat-1", name: "Personal", color: "#3880ff", createdAt: Date.now() },
  { id: "cat-2", name: "Trabajo", color: "#eb445a", createdAt: Date.now() },
  { id: "cat-3", name: "Compras", color: "#2dd36f", createdAt: Date.now() },
];

@Injectable({ providedIn: "root" })
export class CategoryService {
  private readonly _categories$ = new BehaviorSubject<Category[]>([]);
  readonly categories$: Observable<Category[]> =
    this._categories$.asObservable();

  constructor(private storage: StorageService) {
    this.load();
  }

  private load(): void {
    const stored = this.storage.get<Category[]>(STORAGE_KEY);
    this._categories$.next(stored ?? DEFAULT_CATEGORIES);
    if (!stored) {
      this.persist(DEFAULT_CATEGORIES);
    }
  }

  private persist(categories: Category[]): void {
    this.storage.set(STORAGE_KEY, categories);
  }

  getAll(): Category[] {
    return this._categories$.getValue();
  }

  getById(id: string): Category | undefined {
    return this._categories$.getValue().find((c) => c.id === id);
  }

  add(name: string, color: string): Category {
    const category: Category = {
      id: `cat-${Date.now()}`,
      name: name.trim(),
      color,
      createdAt: Date.now(),
    };
    const updated = [...this._categories$.getValue(), category];
    this._categories$.next(updated);
    this.persist(updated);
    return category;
  }

  update(id: string, name: string, color: string): void {
    const updated = this._categories$
      .getValue()
      .map((c) => (c.id === id ? { ...c, name: name.trim(), color } : c));
    this._categories$.next(updated);
    this.persist(updated);
  }

  delete(id: string): void {
    const updated = this._categories$.getValue().filter((c) => c.id !== id);
    this._categories$.next(updated);
    this.persist(updated);
  }
}
