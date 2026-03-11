import { TestBed } from '@angular/core/testing';
import { CategoryService } from './category.service';
import { StorageService } from './storage.service';

describe('CategoryService', () => {
  let service: CategoryService;
  let storageSpy: jasmine.SpyObj<StorageService>;

  beforeEach(() => {
    storageSpy = jasmine.createSpyObj('StorageService', ['get', 'set']);
    storageSpy.get.and.returnValue(null); // No persisted data

    TestBed.configureTestingModule({
      providers: [
        CategoryService,
        { provide: StorageService, useValue: storageSpy }
      ]
    });
    service = TestBed.inject(CategoryService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should load default categories when storage is empty', (done) => {
    service.categories$.subscribe(cats => {
      expect(cats.length).toBeGreaterThan(0);
      done();
    });
  });

  it('should add a new category', (done) => {
    const before = service.getAll().length;
    service.add('Salud', '#ff0000');

    service.categories$.subscribe(cats => {
      expect(cats.length).toBe(before + 1);
      const added = cats.find(c => c.name === 'Salud');
      expect(added).toBeTruthy();
      expect(added?.color).toBe('#ff0000');
      done();
    });
  });

  it('should update category name and color', (done) => {
    const initial = service.getAll();
    const target = initial[0];

    service.update(target.id, 'Nombre nuevo', '#00ff00');

    service.categories$.subscribe(cats => {
      const updated = cats.find(c => c.id === target.id);
      expect(updated?.name).toBe('Nombre nuevo');
      expect(updated?.color).toBe('#00ff00');
      done();
    });
  });

  it('should delete a category', (done) => {
    const initial = service.getAll();
    const target = initial[0];

    service.delete(target.id);

    service.categories$.subscribe(cats => {
      expect(cats.find(c => c.id === target.id)).toBeUndefined();
      done();
    });
  });

  it('should retrieve a category by id', () => {
    const initial = service.getAll();
    const target = initial[0];
    const found = service.getById(target.id);
    expect(found?.id).toBe(target.id);
  });

  it('should return undefined for unknown id', () => {
    expect(service.getById('nonexistent')).toBeUndefined();
  });

  it('should persist changes to storage', () => {
    service.add('Test', '#123456');
    expect(storageSpy.set).toHaveBeenCalled();
  });
});
