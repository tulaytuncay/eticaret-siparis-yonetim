package com.eticaret.service;

import com.eticaret.dao.CategoryDao;
import com.eticaret.exception.BusinessException;
import com.eticaret.model.Category;
import com.eticaret.model.User;
import com.eticaret.util.Validator;

import java.util.List;

/** Kategori CRUD islemleri. Okuma herkese acik, yazma yalnizca yoneticiye. */
public class CategoryService {

    private final CategoryDao categoryDao;

    public CategoryService(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

    public List<Category> listAll() {
        return categoryDao.findAll();
    }

    public Category create(User actor, String name, String description) {
        AuthorizationGuard.requireAdmin(actor);
        String n = Validator.requireText(name, "Kategori adı");
        if (categoryDao.existsByName(n, 0)) {
            throw new BusinessException("'" + n + "' adında bir kategori zaten var.");
        }
        Category c = new Category(0, n, description == null ? null : description.trim());
        categoryDao.insert(c);
        return c;
    }

    public void update(User actor, int id, String name, String description) {
        AuthorizationGuard.requireAdmin(actor);
        String n = Validator.requireText(name, "Kategori adı");
        Category c = categoryDao.findById(id).orElseThrow(() -> new BusinessException("Kategori bulunamadı."));
        if (categoryDao.existsByName(n, id)) {
            throw new BusinessException("'" + n + "' adında başka bir kategori var.");
        }
        c.setName(n);
        c.setDescription(description == null ? null : description.trim());
        categoryDao.update(c);
    }

    /** Is kurali: icinde urun bulunan kategori silinemez (aksi halde urunler kategorisiz kalir). */
    public void delete(User actor, int id) {
        AuthorizationGuard.requireAdmin(actor);
        int count = categoryDao.countProducts(id);
        if (count > 0) {
            throw new BusinessException("Bu kategoride " + count + " ürün var. Önce ürünleri başka kategoriye taşıyın veya silin.");
        }
        if (!categoryDao.deleteById(id)) {
            throw new BusinessException("Kategori bulunamadı.");
        }
    }
}
