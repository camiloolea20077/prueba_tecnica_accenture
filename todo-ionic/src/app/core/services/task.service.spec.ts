import { TestBed } from '@angular/core/testing';
import { TaskService } from './task.service';
import { StorageService } from './storage.service';

describe('TaskService', () => {
  let service: TaskService;
  let storageSpy: jasmine.SpyObj<StorageService>;

  beforeEach(() => {
    storageSpy = jasmine.createSpyObj('StorageService', ['get', 'set']);
    storageSpy.get.and.returnValue(null);

    TestBed.configureTestingModule({
      providers: [
        TaskService,
        { provide: StorageService, useValue: storageSpy }
      ]
    });
    service = TestBed.inject(TaskService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should start with an empty task list', (done) => {
    service.tasks$.subscribe(tasks => {
      expect(tasks.length).toBe(0);
      done();
    });
  });

  it('should add a task and emit it', (done) => {
    service.add('Comprar leche', '', null);

    service.tasks$.subscribe(tasks => {
      expect(tasks.length).toBe(1);
      expect(tasks[0].title).toBe('Comprar leche');
      expect(tasks[0].completed).toBeFalse();
      done();
    });
  });

  it('should add task with category', (done) => {
    service.add('Revisar email', 'urgente', 'cat-2');

    service.tasks$.subscribe(tasks => {
      expect(tasks[0].categoryId).toBe('cat-2');
      done();
    });
  });

  it('should toggle task completion', (done) => {
    const task = service.add('Tarea toggle', '', null);
    expect(task.completed).toBeFalse();

    service.toggle(task.id);

    service.tasks$.subscribe(tasks => {
      const toggled = tasks.find(t => t.id === task.id);
      expect(toggled?.completed).toBeTrue();
      done();
    });
  });

  it('should toggle back to incomplete', (done) => {
    const task = service.add('Tarea doble toggle', '', null);
    service.toggle(task.id);
    service.toggle(task.id);

    service.tasks$.subscribe(tasks => {
      const t = tasks.find(t => t.id === task.id);
      expect(t?.completed).toBeFalse();
      done();
    });
  });

  it('should delete a task', (done) => {
    const task = service.add('A borrar', '', null);
    service.delete(task.id);

    service.tasks$.subscribe(tasks => {
      expect(tasks.find(t => t.id === task.id)).toBeUndefined();
      done();
    });
  });

  it('should update task title and description', (done) => {
    const task = service.add('Título original', 'desc original', null);
    service.update(task.id, 'Título nuevo', 'desc nueva', null);

    service.tasks$.subscribe(tasks => {
      const updated = tasks.find(t => t.id === task.id);
      expect(updated?.title).toBe('Título nuevo');
      expect(updated?.description).toBe('desc nueva');
      done();
    });
  });

  it('should clear only completed tasks', (done) => {
    service.add('Pendiente 1', '', null);
    const t2 = service.add('Completada', '', null);
    service.toggle(t2.id);

    service.clearCompleted();

    service.tasks$.subscribe(tasks => {
      expect(tasks.length).toBe(1);
      expect(tasks[0].title).toBe('Pendiente 1');
      done();
    });
  });

  it('should filter tasks by "active"', (done) => {
    service.add('Pendiente', '', null);
    const t2 = service.add('Hecha', '', null);
    service.toggle(t2.id);
    service.setFilter('active');

    service.filteredTasks$.subscribe(tasks => {
      expect(tasks.every(t => !t.completed)).toBeTrue();
      done();
    });
  });

  it('should filter tasks by "completed"', (done) => {
    service.add('Pendiente', '', null);
    const t2 = service.add('Hecha', '', null);
    service.toggle(t2.id);
    service.setFilter('completed');

    service.filteredTasks$.subscribe(tasks => {
      expect(tasks.every(t => t.completed)).toBeTrue();
      done();
    });
  });

  it('should filter by category', (done) => {
    service.add('Trabajo task', '', 'cat-2');
    service.add('Personal task', '', 'cat-1');
    service.setCategory('cat-2');

    service.filteredTasks$.subscribe(tasks => {
      expect(tasks.every(t => t.categoryId === 'cat-2')).toBeTrue();
      done();
    });
  });

  it('should unassign category when removeByCategoryId is called', (done) => {
    service.add('Tarea con cat', '', 'cat-1');
    service.removeByCategoryId('cat-1');

    service.tasks$.subscribe(tasks => {
      expect(tasks[0].categoryId).toBeNull();
      done();
    });
  });

  it('should persist tasks to storage on every change', () => {
    service.add('Tarea A', '', null);
    expect(storageSpy.set).toHaveBeenCalled();
  });

  it('should correctly compute pendingCount$', (done) => {
    const t1 = service.add('T1', '', null);
    const t2 = service.add('T2', '', null);
    service.add('T3', '', null);
    service.toggle(t1.id);
    service.toggle(t2.id);

    service.pendingCount$.subscribe(count => {
      expect(count).toBe(1);
      done();
    });
  });
});
