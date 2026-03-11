import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, combineLatest, map } from 'rxjs';
import { Task, TaskFilter } from '../models/task.model';
import { StorageService } from './storage.service';

const STORAGE_KEY = 'todo_tasks';

@Injectable({ providedIn: 'root' })
export class TaskService {

  private readonly _tasks$ = new BehaviorSubject<Task[]>([]);
  private readonly _filter$ = new BehaviorSubject<TaskFilter>('all');
  private readonly _selectedCategoryId$ = new BehaviorSubject<string | null>(null);

  readonly tasks$: Observable<Task[]> = this._tasks$.asObservable();
  readonly activeFilter$: Observable<TaskFilter> = this._filter$.asObservable();
  readonly selectedCategoryId$: Observable<string | null> = this._selectedCategoryId$.asObservable();

  /**
   * Combined filtered view — updated reactively whenever tasks, filter
   * or selected category changes. No manual refresh needed.
   */
  readonly filteredTasks$: Observable<Task[]> = combineLatest([
    this._tasks$,
    this._filter$,
    this._selectedCategoryId$
  ]).pipe(
    map(([tasks, filter, categoryId]) => {
      let result = tasks;

      if (categoryId) {
        result = result.filter(t => t.categoryId === categoryId);
      }

      switch (filter) {
        case 'active':    return result.filter(t => !t.completed);
        case 'completed': return result.filter(t => t.completed);
        default:          return result;
      }
    })
  );

  readonly pendingCount$: Observable<number> = this._tasks$.pipe(
    map(tasks => tasks.filter(t => !t.completed).length)
  );

  constructor(private storage: StorageService) {
    this.load();
  }

  private load(): void {
    const stored = this.storage.get<Task[]>(STORAGE_KEY);
    this._tasks$.next(stored ?? []);
  }

  private persist(tasks: Task[]): void {
    this.storage.set(STORAGE_KEY, tasks);
  }

  setFilter(filter: TaskFilter): void {
    this._filter$.next(filter);
  }

  setCategory(categoryId: string | null): void {
    this._selectedCategoryId$.next(categoryId);
  }

  add(title: string, description: string, categoryId: string | null): Task {
    const now = Date.now();
    const task: Task = {
      id: `task-${now}`,
      title: title.trim(),
      description: description?.trim() || undefined,
      completed: false,
      categoryId,
      createdAt: now,
      updatedAt: now
    };
    const updated = [task, ...this._tasks$.getValue()];
    this._tasks$.next(updated);
    this.persist(updated);
    return task;
  }

  toggle(id: string): void {
    const updated = this._tasks$.getValue().map(t =>
      t.id === id ? { ...t, completed: !t.completed, updatedAt: Date.now() } : t
    );
    this._tasks$.next(updated);
    this.persist(updated);
  }

  update(id: string, title: string, description: string, categoryId: string | null): void {
    const updated = this._tasks$.getValue().map(t =>
      t.id === id
        ? { ...t, title: title.trim(), description: description?.trim(), categoryId, updatedAt: Date.now() }
        : t
    );
    this._tasks$.next(updated);
    this.persist(updated);
  }

  delete(id: string): void {
    const updated = this._tasks$.getValue().filter(t => t.id !== id);
    this._tasks$.next(updated);
    this.persist(updated);
  }

  clearCompleted(): void {
    const updated = this._tasks$.getValue().filter(t => !t.completed);
    this._tasks$.next(updated);
    this.persist(updated);
  }

  removeByCategoryId(categoryId: string): void {
    const updated = this._tasks$.getValue().map(t =>
      t.categoryId === categoryId ? { ...t, categoryId: null } : t
    );
    this._tasks$.next(updated);
    this.persist(updated);
  }
}
